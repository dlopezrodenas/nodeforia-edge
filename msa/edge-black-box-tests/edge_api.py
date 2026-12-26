#
# SPDX-FileCopyrightText: Copyright The Thingsboard Authors
# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
#

"""Disposable NodeForIA fixture shared by image smoke tests and Compose tests."""
import json
import os
import re
import subprocess
import time
import uuid
from contextlib import ExitStack, contextmanager
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen

ROOT = Path(__file__).resolve().parents[2]


def docker(*args, check=True, timeout=360):
    try:
        result = subprocess.run(["docker", *args], capture_output=True, text=True, timeout=timeout)
    except subprocess.TimeoutExpired:
        raise TimeoutError(f"docker {args[0]} exceeded {timeout}s") from None
    if check and result.returncode:
        # Do not log command arguments, configuration, tokens or environment variables.
        raise RuntimeError(f"docker {args[0]} failed: {result.stderr[-500:]}")
    return result.stdout.strip()


def wait_for(probe, description, seconds=300, clock=time.monotonic):
    deadline = clock() + seconds
    while clock() < deadline:
        try:
            value = probe()
            if value:
                return value
        except (URLError, ConnectionError, TimeoutError):
            pass
        time.sleep(2)
    raise TimeoutError(description)


def image_id(name):
    expected = (ROOT / "msa" / name / "target/image.id").read_text().strip()
    if not re.fullmatch("sha256:[a-f0-9]{64}", expected):
        raise ValueError("Invalid image ID")
    if docker("image", "inspect", "--format", "{{.Id}}", expected) != expected:
        raise ValueError("Image mismatch")
    return expected


class Client:
    def __init__(self, address):
        self.origin = "http://" + address
        self.token = None

    def login(self):
        session = self.api("auth/login", {"username": "tenant@nodeforia.tech", "password": "tenant"},
                           transient=(302, 401, 403, 404, 502, 503, 504))
        if session:
            self.token = session["token"]
        return self.token

    def api(self, path, body=None, method=None, transient=(), expected=200):
        headers = {"Content-Type": "application/json"}
        if self.token:
            headers["X-Authorization"] = "Bearer " + self.token
        data = json.dumps(body).encode() if body is not None else None
        request = Request(self.origin + "/api/" + path, data, headers, method=method)
        try:
            with urlopen(request, timeout=15) as response:
                status, raw = response.status, response.read()
        except HTTPError as error:
            status, raw = error.code, b""
        if status in transient:
            return None
        if status not in ((expected,) if isinstance(expected, int) else expected):
            raise RuntimeError(f"{request.get_method()} {path}: {status}, expected {expected}")
        return json.loads(raw) if raw else None

    def require_denied(self, path):
        self.api(path, expected=(403, 404))

    def new_user(self, authority, tenant, customer=None):
        user = self.api("user?sendActivationMail=false",
                        dict(email=uuid.uuid4().hex + "@example.org", authority=authority,
                             tenantId=tenant, customerId=customer))
        link = self.api(f"user/{user['id']['id']}/activationLinkInfo")["value"]
        activation = link.split("activateToken=")[1].split("&")[0]
        client = Client(self.origin.removeprefix("http://"))
        client.token = client.api("noauth/activate?sendActivationMail=false",
                                  dict(activateToken=activation, password=uuid.uuid4().hex + "Z9!"))["token"]
        if client.api("auth/user")["id"] != user["id"]:
            raise RuntimeError("Wrong user")
        return client

    def check_ui(self):
        with urlopen(self.origin + "/", timeout=15) as response:
            html = response.read().decode()
        script = re.search(r'src="/?(main[^"/]*\.js)"', html)
        if not script:
            raise RuntimeError("Missing Angular entry point")
        with urlopen(self.origin + "/" + script[1], timeout=15) as response:
            if "javascript" not in response.headers["Content-Type"] or not response.read(64):
                raise RuntimeError("Missing UI bundle")
        if self.api("auth/user")["authority"] != "TENANT_ADMIN":
            raise RuntimeError("Unexpected user")


def env_args(settings):
    return [arg for key, value in settings.items() for arg in ("-e", f"{key}={value}")]


def start(stack, name, network, *args):
    cid = docker("run", "-d", "--name", name, "--network", network, *args)
    stack.callback(docker, "rm", "-fv", cid, check=False)
    return cid


def database(stack, name, network, db):
    password = uuid.uuid4().hex
    start(stack, name, network, "--tmpfs", "/var/lib/postgresql/data",
          *env_args(dict(POSTGRES_PASSWORD=password, POSTGRES_DB=db)), "postgres:16-alpine")
    wait_for(lambda: docker("exec", name, "pg_isready", "-h", "127.0.0.1", "-U", "postgres",
                            "-d", db, check=False).endswith("accepting connections"), "PostgreSQL")
    return dict(SPRING_DATASOURCE_URL=f"jdbc:postgresql://{name}:5432/{db}",
                SPRING_DATASOURCE_USERNAME="postgres", SPRING_DATASOURCE_PASSWORD=password,
                DATABASE_TS_TYPE="sql", CACHE_TYPE="caffeine", HTTP_BIND_PORT="9090")


def register(cloud, name):
    customer = cloud.api("customer", {"title": name})["id"]["id"]
    edge = cloud.api("edge", dict(name=name, type="default", routingKey=uuid.uuid4().hex,
                                  secret=uuid.uuid4().hex))
    cloud.api(f"customer/{customer}/edge/{edge['id']['id']}", {})
    return customer, edge["id"]["id"], dict(CLOUD_RPC_HOST="server", CLOUD_RPC_PORT="7070",
                                            CLOUD_ROUTING_KEY=edge["routingKey"],
                                            CLOUD_ROUTING_SECRET=edge["secret"],
                                            CLOUD_RECONNECT_MAX_TIMEOUT="9000")


@contextmanager
def server():
    name = "nf003-" + uuid.uuid4().hex[:12]
    image = docker("image", "inspect", "--format", "{{.Id}}", os.environ["SERVER_IMAGE"])
    print("Server", name, image, flush=True)
    with ExitStack() as stack:
        docker("network", "create", name)
        stack.callback(docker, "network", "rm", name, check=False)
        settings = database(stack, name + "-db", name, "nodeforia")
        settings.update(EDGES_ENABLED="true", NF_QUEUE_TYPE="in-memory")
        installer = start(stack, name + "-install", name, *env_args(settings),
                          "-e", "INSTALL_TB=true", "-e", "LOAD_DEMO=true", image)
        if docker("wait", installer, timeout=600) != "0":
            raise RuntimeError("Server installation failed")
        cid = start(stack, name + "-cloud", name, "--network-alias", "server",
                    "-p", "127.0.0.1::9090", *env_args(settings), image)
        cloud = Client(docker("port", cid, "9090/tcp"))
        wait_for(cloud.login, "Server login", 600)
        yield name, cloud
