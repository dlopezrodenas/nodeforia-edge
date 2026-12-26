# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
"""Prueba de aceptación 002. Requiere Docker local, dpkg-deb y la pareja coordinada."""
import json
import os
from pathlib import Path
import subprocess
import tempfile
import time
import urllib.error
import urllib.request
import uuid


SERVER_IMAGE = os.environ["SERVER_IMAGE"]
JAVA_IMAGE = os.environ["JAVA_IMAGE"]
DEB = Path(os.environ["EDGE_DEB"]).resolve(strict=True)
PREFIX = "nf002-" + uuid.uuid4().hex[:8]
CLOUD = PREFIX + "-cloud"
LOCAL = PREFIX + "-local"
containers = []
networks = []


def docker(*args, check=True):
    result = subprocess.run(["docker", *args], capture_output=True, text=True)
    if check and result.returncode:
        raise RuntimeError(f"Docker {args[0]}: {result.stderr[-500:]}")
    return result.stdout.strip()


def wait_for(predicate, timeout=180):
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        try:
            if value := predicate():
                return value
        except (urllib.error.URLError, TimeoutError, ConnectionError):
            pass
        time.sleep(1)
    raise TimeoutError(f"Sin resultado en {timeout}s: línea {predicate.__code__.co_firstlineno}")


def start(name, network, *args):
    docker("run", "-d", "--name", name, "--network", network, *args)
    containers.append(name)


def env(**values):
    return [arg for key, value in values.items() for arg in ("-e", f"{key}={value}")]


def database(name, network, db):
    password = uuid.uuid4().hex
    start(name, network, "--tmpfs", "/var/lib/postgresql/data",
          *env(POSTGRES_PASSWORD=password, POSTGRES_DB=db), "postgres:16-alpine")
    wait_for(lambda: docker("exec", name, "pg_isready", "-h", "127.0.0.1", "-U", "postgres",
                            "-d", db, check=False).endswith("accepting connections"))
    return env(SPRING_DATASOURCE_URL=f"jdbc:postgresql://{name}:5432/{db}",
               SPRING_DATASOURCE_USERNAME="postgres", SPRING_DATASOURCE_PASSWORD=password,
               DATABASE_TS_TYPE="sql", CACHE_TYPE="caffeine", HTTP_BIND_PORT=9090)


class Client:
    def __init__(self, name, token=None):
        self.name = name
        self.refresh_url()
        self.token = token
        if not token:
            self.token = wait_for(self.login, 300)

    def refresh_url(self):
        # Docker puede reasignar el puerto efímero al cambiar la red por defecto.
        self.url = "http://" + docker("port", self.name, "9090/tcp") + "/api/"

    def login(self):
        if docker("inspect", "--format", "{{.State.Running}}", self.name) != "true":
            raise RuntimeError(f"{self.name} detenido")
        session = self.request("auth/login", {"username": "tenant@nodeforia.tech", "password": "tenant"},
                               transient=(401, 403, 404, 503))
        return session and session["token"]

    def request(self, path, body=None, *, method=None, status=200, transient=()):
        headers = {"Content-Type": "application/json"}
        if self.token:
            headers["X-Authorization"] = "Bearer " + self.token
        data = json.dumps(body).encode() if body is not None else None
        request = urllib.request.Request(self.url + path, data, headers, method=method)
        try:
            with urllib.request.urlopen(request, timeout=60) as response:
                assert response.status == status, (path, response.status, status)
                raw = response.read()
                return json.loads(raw) if raw else None
        except urllib.error.HTTPError as error:
            if error.code in transient or error.code == status:
                return None
            raise RuntimeError(f"{self.name} {path}: HTTP {error.code}, esperaba {status}") from None

    def tree(self, customer):
        return self.request(f"customer/{customer['id']}/sections/tree")

    def snapshot(self, customer):
        return sorted((s["id"]["id"], s["name"], (s.get("parentSectionId") or {}).get("id"),
                       s["version"]) for s in self.tree(customer))

    def section(self, customer, name, parent=None, existing=None):
        return self.request("section", {**(existing or {}), "name": name, "customerId": customer,
                                        "parentSectionId": parent["id"] if parent else None})

    def delete(self, section, status=200):
        self.request("section/" + section["id"]["id"], method="DELETE", status=status)

    def entity(self, kind, customer, name, section):
        return self.request(kind, {"name": name, "type": "default", "customerId": customer,
                                   "sectionIds": [section]})["id"]


def server():
    name = PREFIX + "-server"
    options = database(name + "-db", CLOUD, "nodeforia")
    options += env(EDGES_ENABLED="true", NF_QUEUE_TYPE="in-memory")
    docker("run", "--rm", "--network", CLOUD, *options, *env(INSTALL_TB="true", LOAD_DEMO="true"), SERVER_IMAGE)
    start(name, CLOUD, "--network-alias", "server", "-p", "127.0.0.1::9090", *options, SERVER_IMAGE)
    return Client(name)


def edge(cloud, root, number):
    name = PREFIX + "-e" + str(number)
    customer = cloud.request("customer", {"title": name + "-customer"})["id"]
    record = cloud.request("edge", {"name": name, "type": "default", "routingKey": uuid.uuid4().hex,
                                    "secret": uuid.uuid4().hex})
    edge_id = record["id"]["id"]
    cloud.request(f"customer/{customer['id']}/edge/{edge_id}", {})
    print("START", name, customer["id"], edge_id, flush=True)
    settings = database(name + "-db", LOCAL, "tb_edge")
    settings += env(CLOUD_RPC_HOST="server", CLOUD_RPC_PORT=7070, CLOUD_ROUTING_KEY=record["routingKey"],
                    CLOUD_ROUTING_SECRET=record["secret"], CLOUD_RECONNECT_MAX_TIMEOUT=9000,
                    TB_QUEUE_TYPE="in-memory", MQTT_ENABLED="false", COAP_ENABLED="false", SNMP_ENABLED="false")
    base = "/usr/share/tb-edge"
    java = ["--user", "0:0", "--entrypoint", "java", "--mount", f"type=bind,src={root},dst={base},readonly",
            *settings, JAVA_IMAGE, "-Xmx768m", f"-Dinstall.data_dir={base}/data",
            f"-Dspring.config.location=file:{base}/conf/tb-edge.yml"]
    launcher = ["-cp", f"{base}/bin/tb-edge.jar", "org.springframework.boot.loader.launch.PropertiesLauncher"]
    docker("run", "--rm", "--network", LOCAL, *java, "-Dloader.main=tech.nodeforia.server.TbEdgeInstallApplication",
           "-Dinstall.load_demo=false", "-Dinstall.upgrade=false", "-Dspring.jpa.hibernate.ddl-auto=none", *launcher)
    start(name, LOCAL, "-p", "127.0.0.1::9090", *java, "-Dloader.main=tech.nodeforia.server.TbEdgeApplication", *launcher)
    docker("network", "connect", CLOUD, name)
    client = Client(name)
    wait_for(lambda: client.request(f"customer/{customer['id']}/sections/tree", transient=(404,)) == [])
    return client, customer, edge_id


def exercise(host, customer, prefix):
    root = host.section(customer, prefix + "Root")
    child = host.section(customer, prefix + "Child", root)
    leaf = host.section(customer, prefix + "Leaf", child)
    moved = host.section(customer, prefix + "Moved", root, leaf)
    assert moved["parentSectionId"] == root["id"]
    host.delete(root, 400)
    host.delete(child)
    sibling = host.section(customer, prefix + "Sibling", root)
    parent = host.entity("asset", customer, prefix + "Parent", root["id"])
    source = host.entity("asset", customer, prefix + "Source", moved["id"])
    target = host.entity("device", customer, prefix + "Target", moved["id"])
    ancestor = host.entity("device", customer, prefix + "Ancestor", root["id"])
    other = host.entity("device", customer, prefix + "Other", sibling["id"])
    for src, dst, status in [(source, target, 200), (parent, target, 200),
                             (source, ancestor, 400), (source, other, 400)]:
        host.request("relation", {"from": src, "to": dst, "type": "Contains", "typeGroup": "COMMON"}, status=status)
    print("RELATIONS_OK", prefix, flush=True)
    return target["id"], moved["id"]


def scope(host, customer):
    rows = host.tree(customer)
    branch = next(s["id"] for s in rows if s["name"].endswith("Moved"))
    other = next(s["id"] for s in rows if s["name"].endswith("Sibling"))
    allowed = host.entity("device", customer, host.name + "Visible", branch)["id"]
    denied = host.entity("device", customer, host.name + "Hidden", other)["id"]
    user = host.request("user?sendActivationMail=false", {
        "email": host.name + "@example.org", "authority": "CUSTOMER_USER", "customerId": customer,
        "tenantId": rows[0]["tenantId"], "sectionIds": [branch]})
    link = host.request("user/" + user["id"]["id"] + "/activationLinkInfo")["value"]
    activation = link.split("activateToken=")[1].split("&")[0]
    session = host.request("noauth/activate?sendActivationMail=false",
                           {"activateToken": activation, "password": uuid.uuid4().hex + "Z9!"})
    scoped = Client(host.name, session["token"])
    assert [s["id"] for s in scoped.tree(customer)] == [branch]
    page = scoped.request(f"customer/{customer['id']}/devices?pageSize=100&page=0")
    ids = {d["id"]["id"] for d in page["data"]}
    assert allowed in ids and denied not in ids and len(ids) == page["totalElements"]
    assert scoped.request("device/" + allowed)["sectionIds"] == [branch]
    scoped.request("device/" + denied, status=403)
    print("SCOPE_OK", host.name, flush=True)


def check_replica(host, customer, cloud):
    def sql(client, query):
        db = "nodeforia" if client == cloud else "tb_edge"
        return docker("exec", client.name + "-db", "psql", "-U", "postgres", "-d", db,
                      "-v", "ON_ERROR_STOP=1", "-Atc", query)

    customer_id = uuid.UUID(customer["id"])
    assert sql(host, "select distinct customer_id from section") == str(customer_id)
    query = ("select id, version, deleted, parent_section_id, mutation_id from section "
             f"where customer_id='{customer_id}' order by id")
    wait_for(lambda: sql(host, query) == sql(cloud, query))
    assert sql(host, "select count(*) from section where not deleted and pending_upload") == "0"
    deleted = sql(host, "select name from section where deleted order by name").splitlines()
    assert deleted == (["Cloud1Child"] if host.name.endswith("-e1") else ["Conflict", "Local2Child"]), deleted
    print("REPLICA_OK", host.name, deleted, flush=True)


def run(root):
    cloud = server()
    pairs = [edge(cloud, root, i) for i in (1, 2)]
    (e1, c1, id1), (e2, c2, _) = pairs

    def connected(edge_id, state):
        attrs = cloud.request(f"plugins/telemetry/EDGE/{edge_id}/values/attributes/SERVER_SCOPE?keys=active")
        return any(row.get("value") is state for row in attrs)

    def network(enable):
        for host, _, _ in pairs:
            docker("network", "connect" if enable else "disconnect", CLOUD, host.name)
            host.refresh_url()
        wait_for(lambda: all(connected(edge_id, enable) for _, _, edge_id in pairs))
        print("ONLINE" if enable else "OFFLINE", flush=True)

    conflict = cloud.section(c2, "Conflict")
    wait_for(lambda: len(e2.tree(c2)) == 1)
    network(False)
    device, section = exercise(cloud, c1, "Cloud1")
    cloud.request(f"edge/{id1}/device/{device}", {})
    local_device, local_section = exercise(e2, c2, "Local2")
    cloud.section(c2, "Cloud2")
    cloud.delete(conflict)
    e2.section(c2, "Offline edit", existing=conflict)
    assert not e1.tree(c1) and len(e2.tree(c2)) == 4
    network(True)
    baselines = {}
    for host, customer, _ in pairs:
        expected = 3 if host == e1 else 4
        wait_for(lambda: len(host.tree(customer)) == expected and host.snapshot(customer) == cloud.snapshot(customer))
        rows = host.snapshot(customer)
        ids = {row[0] for row in rows}
        assert len(ids) == expected and all(not row[2] or row[2] in ids for row in rows)
        assert conflict["id"]["id"] not in ids
        baselines[host] = rows
        print("CONVERGED", host.name, rows, flush=True)
    wait_for(lambda: (e1.request("device/" + device, transient=(404,)) or {}).get("sectionIds") == [section])
    wait_for(lambda: (cloud.request("device/" + local_device, transient=(404,)) or {}).get("sectionIds") == [local_section])
    e2.request("device/" + device, status=404)
    print("ASSIGNMENT_OK", device, section, flush=True)
    for host, customer, edge_id in pairs:
        record = cloud.request("edge/" + edge_id)
        branch = next(row["id"] for row in host.tree(customer) if row["name"].endswith("Moved"))
        cloud.request("edge", {**record, "sectionId": branch})
        assert cloud.request("edge/" + edge_id)["sectionId"] == branch
        print("EDGE_SCOPE", edge_id, branch["id"], flush=True)
    network(False)
    network(True)
    for host, customer, edge_id in pairs:
        cloud.request("edge/sync/" + edge_id, edge_id)
        assert host.snapshot(customer) == cloud.snapshot(customer) == baselines[host]
        check_replica(host, customer, cloud)
        print("RESYNC_OK", host.name, flush=True)
        scope(host, customer)
    for host in (cloud, e1, e2):
        logs = docker("logs", host.name)
        assert "TransactionSynchronization.afterCompletion threw exception" not in logs, host.name


if __name__ == "__main__":
    if not __debug__:
        raise RuntimeError("Se requieren las aserciones de Python")
    with tempfile.TemporaryDirectory(prefix="nf002-") as work:
        subprocess.run(["dpkg-deb", "-x", DEB, work], check=True)
        try:
            for net in (CLOUD, LOCAL):
                docker("network", "create", net)
                networks.append(net)
            run(Path(work) / "usr/share/tb-edge")
        except Exception:
            for name in containers:
                if os.getenv("NF002_LOGS"):
                    with (Path(os.environ["NF002_LOGS"]) / (name + ".log")).open("w") as log:
                        subprocess.run(["docker", "logs", name], stdout=log, stderr=log)
                if name.endswith("-db"):
                    db = "nodeforia" if "server" in name else "tb_edge"
                    print(name, docker("exec", name, "psql", "-U", "postgres", "-d", db, "-Atc",
                                       "select name,version,deleted,parent_section_id from section", check=False))
                    print(name, docker("exec", name, "psql", "-U", "postgres", "-d", db, "-Atc",
                                       "select name,section_id from device left join device_section on device_id=id "
                                       "where name like 'Cloud1%' or name like 'Local2%'", check=False))
            raise
        finally:
            for name in reversed(containers):
                docker("rm", "-fv", name, check=False)
            for net in networks:
                docker("network", "rm", net, check=False)
