#
# SPDX-FileCopyrightText: Copyright The Thingsboard Authors
# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
#

import json
import os
import re
import socket
import tempfile
from contextlib import contextmanager
from pathlib import Path

from edge_api import ROOT, Client, docker, image_id, wait_for

CONF = ROOT / "docker-edge/tb-edge/conf"
PROXY = Path(__file__).resolve().parent / "src/test/resources/haproxy.cfg"


def reserve_directory(path):
    path.mkdir(mode=0o700, exist_ok=False)


def check_port(port):
    with socket.socket() as sock:
        try:
            sock.bind(("127.0.0.1", port))
        except (OSError, OverflowError) as error:
            raise ValueError(f"HAProxy port unavailable: {port}") from error


def services_for(profile):
    if profile not in ("postgres", "hybrid"):
        raise ValueError("Unknown database")
    names = {"postgres", "zookeeper", "kafka", "redis", "tb-edge1", "haproxy"}
    return names | {"cassandra"} if profile == "hybrid" else names


def topology(profile, image, cloud, http, mqtt):
    names = services_for(profile)
    check_port(http)
    check_port(mqtt)
    if http and http == mqtt:
        raise ValueError(f"Duplicate HAProxy port: {http}")
    base = ROOT / "docker-edge"
    files = ["docker-compose.yml", "docker-compose.redis.yml", f"docker-compose.{profile}.yml"]
    flags = [arg for file in files for arg in ("-f", str(base / file))]
    source = json.loads(docker("compose", "-p", "nf003config", *flags, "config", "--format", "json"))
    services = {key: value for key, value in source["services"].items() if key in names}
    for service in services.values():
        for field in ("ports", "container_name", "volumes", "restart", "networks"):
            service.pop(field, None)
    edge = services["tb-edge1"]
    edge.update(image=image, pull_policy="never", volumes=[f"{CONF}:/config:ro"])
    edge["environment"].update(cloud, JAVA_OPTS="-Xmx768m", HTTP_BIND_PORT="8080", loadDemo="false")
    services["haproxy"] = dict(image="haproxy:lts-alpine", depends_on=["tb-edge1"],
                               volumes=[f"{PROXY}:/usr/local/etc/haproxy/haproxy.cfg:ro"],
                               ports=[f"127.0.0.1:{http or ''}:8080", f"127.0.0.1:{mqtt or ''}:1883"])
    if profile == "hybrid":
        services["cassandra"]["environment"] = dict(MAX_HEAP_SIZE="768M", HEAP_NEWSIZE="128M")
    return {"services": services}


def validate(config, profile, image):
    services = config["services"]
    if set(services) != services_for(profile) or services["tb-edge1"]["image"] != image:
        raise ValueError("Wrong service set or image")
    ports = services["haproxy"].get("ports", [])
    if len(ports) != 2 or any(not re.fullmatch(rf"127\.0\.0\.1:\d*:{target}", port)
                              for port, target in zip(ports, (8080, 1883))):
        raise ValueError("HAProxy must expose only local HTTP and MQTT")
    mounts = {"tb-edge1": [f"{CONF}:/config:ro"],
              "haproxy": [f"{PROXY}:/usr/local/etc/haproxy/haproxy.cfg:ro"]}
    for name, service in services.items():
        if (service.get("scale", 1) != 1 or service.get("deploy", {}).get("replicas", 1) != 1
                or service.get("volumes", []) != mounts.get(name, [])
                or service.get("container_name") or service.get("network_mode")
                or (name != "haproxy" and service.get("ports"))):
            raise ValueError(f"Unsafe service: {name}")


class EdgeStack:
    def __init__(self, path, project):
        self.args = ("compose", "-p", project, "-f", str(path))

    def compose(self, *args, **kwargs):
        return docker(*self.args, *args, **kwargs)

    def cid(self, service):
        ids = self.compose("ps", "-q", service).splitlines()
        if len(ids) != 1:
            raise RuntimeError(f"Expected one running {service}, found {len(ids)}")
        return ids[0]

    def port(self, target):
        return self.compose("port", "haproxy", str(target))

    def start(self, network, profile, image):
        deps = sorted(services_for(profile) - {"tb-edge1", "haproxy"})
        self.compose("up", "-d", *deps)
        db = self.cid("postgres")
        wait_for(lambda: docker("exec", db, "pg_isready", "-h", "127.0.0.1", "-U", "postgres",
                                "-d", "tb_edge", check=False).endswith("accepting connections"), "PostgreSQL")
        if profile == "hybrid":
            cassandra = self.cid("cassandra")
            wait_for(lambda: "system_schema" in docker("exec", cassandra, "cqlsh", "-e",
                                                       "DESCRIBE KEYSPACES", check=False), "Cassandra")
        # Schema creation and widget import can take longer than a regular Compose operation.
        print("INSTALL_START", profile, flush=True)
        output = self.compose("run", "--rm", "-T", "--no-deps", "-e", "INSTALL_TB_EDGE=true",
                              "tb-edge1", timeout=900)
        if "Installation finished successfully!" not in output:
            raise RuntimeError("Missing installation confirmation")
        print("INSTALL_OK", profile, flush=True)
        self.compose("up", "-d", "tb-edge1", "haproxy")
        self.node = self.cid("tb-edge1")
        docker("network", "connect", network, self.node)
        if docker("inspect", "-f", "{{.Image}}", self.node) != image:
            raise RuntimeError("Running image differs from build")
        for service in services_for(profile):
            self.cid(service)
        self.client = Client(self.port(8080))
        wait_for(self.login, "Edge login through HAProxy", 600)
        self.client.check_ui()
        print("STACK_OK", profile, image, flush=True)

    def login(self):
        if docker("inspect", "-f", "{{.State.Running}}", self.node) != "true":
            raise RuntimeError("Edge stopped before accepting connections")
        return self.client.login()


@contextmanager
def running(network, profile, settings):
    image = image_id("tb-edge-node")
    config = topology(profile, image, settings, int(os.getenv("EDGE_HTTP_PORT", "0")),
                      int(os.getenv("EDGE_MQTT_PORT", "0")))
    validate(config, profile, image)
    with tempfile.TemporaryDirectory() as work:
        path = Path(work) / "edge stack"
        reserve_directory(path)
        file = path / "compose.json"
        file.write_text(json.dumps(config))
        stack = EdgeStack(file, network + "-local")
        stack.compose("config", "--quiet")
        try:
            stack.start(network, profile, image)
            yield stack
        except Exception:
            logs = stack.compose("logs", "--tail", "100", "tb-edge1", check=False)
            for line in [s for s in logs.splitlines() if "ERROR" in s or "Caused by:" in s][-6:]:
                if not any(value in line for value in (settings["CLOUD_ROUTING_SECRET"], settings["CLOUD_ROUTING_KEY"])):
                    print(line[:280])
            raise
        finally:
            # Only anonymous volumes of this freshly generated project exist.
            stack.compose("down", "-v", "--timeout", "15")
