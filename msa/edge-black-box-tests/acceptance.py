#
# SPDX-FileCopyrightText: Copyright The Thingsboard Authors
# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
#

import json
import sys
import time
from uuid import UUID

from edge_api import Client, docker, register, server, wait_for
from edge_stack import running, services_for


def compare_samples(expected, actual):
    def ordered(samples):
        return sorted((entry["ts"], str(entry["value"])) for entry in samples)
    return ordered(expected) == ordered(actual)


def storage_query(profile, device, sample):
    services_for(profile)
    entity, ts = UUID(device), int(sample["ts"])
    if profile == "hybrid":
        return ("SELECT long_v FROM thingsboard.ts_kv_cf WHERE entity_type='DEVICE' "
                f"AND entity_id={entity} AND key='nf003' AND ts={ts} ALLOW FILTERING;")
    return ("SELECT long_v FROM ts_kv t JOIN key_dictionary k ON k.key_id=t.key "
            f"WHERE t.entity_id='{entity}' AND k.key='nf003' AND t.ts={ts};")


def verify_storage(stack, profile, device, sample):
    query = storage_query(profile, device, sample)
    if profile == "hybrid":
        output = docker("exec", stack.cid("cassandra"), "cqlsh", "-e", query)
    else:
        output = docker("exec", stack.cid("postgres"), "psql", "-U", "postgres", "-d", "tb_edge",
                        "-At", "-c", query)
    if [line.strip() for line in output.splitlines()].count(str(sample["value"])) != 1:
        raise RuntimeError(f"Missing sample in {profile}")
    print("STORAGE_OK", profile, flush=True)


def verify_samples(client, device, samples, end=None):
    path = (f"plugins/telemetry/DEVICE/{device}/values/timeseries?keys=nf003"
            f"&startTs={samples[0]['ts'] - 1}&endTs={end or samples[-1]['ts'] + 1}&agg=NONE")
    wait_for(lambda: compare_samples(samples, client.api(path).get("nf003", [])), "Telemetry " + device, 120)


def publish(stack, token, sample):
    port = stack.port(1883).split(":")[-1]
    message = json.dumps({"ts": sample["ts"], "values": {"nf003": sample["value"]}})
    docker("run", "--rm", "--network", "host", "--entrypoint", "mosquitto_pub", "eclipse-mosquitto:2",
           "-h", "127.0.0.1", "-p", port, "-u", token, "-q", "1",
           "-t", "v1/devices/me/telemetry", "-m", message, timeout=30)


def isolation(cloud, client, name, device):
    admin = Client(cloud.origin.removeprefix("http://"))
    admin.token = admin.api("auth/login", dict(username="sysadmin@nodeforia.tech", password="sysadmin"))["token"]
    tenant = admin.api("tenant", {"title": name + "-other"})["id"]
    admin.new_user("TENANT_ADMIN", tenant).require_denied("device/" + device)
    other, other_edge, _ = register(cloud, name + "-other")
    owner = {"entityType": "CUSTOMER", "id": other}
    cloud.new_user("CUSTOMER_USER", cloud.api("auth/user")["tenantId"], owner).require_denied("device/" + device)
    hidden = cloud.api("device", dict(name=name + "-hidden", type="default", customerId=owner))["id"]["id"]
    cloud.api(f"edge/{other_edge}/device/{hidden}", {})
    client.require_denied("device/" + hidden)
    print("ISOLATION_OK", flush=True)
    return hidden


def exercise(stack, cloud, name, customer, edge, profile):
    device = cloud.api("device", dict(name=name, type="default",
                                      customerId={"entityType": "CUSTOMER", "id": customer}))["id"]["id"]
    cloud.api(f"edge/{edge}/device/{device}", {})
    client = stack.client
    wait_for(lambda: client.api("device/" + device, transient=(404,)), "Device sync")
    token = cloud.api(f"device/{device}/credentials")["credentialsId"]
    samples = [{"ts": int(time.time() * 1000), "value": 23}]
    publish(stack, token, samples[0])
    verify_samples(client, device, samples)
    stack.compose("restart", "tb-edge1")
    client.token = None
    wait_for(stack.login, "Login after restart", 600)
    verify_samples(client, device, samples)
    verify_storage(stack, profile, device, samples[0])
    print("PERSISTENCE_OK", device, flush=True)
    verify_samples(cloud, device, samples)
    hidden = isolation(cloud, client, name, device)
    docker("network", "disconnect", name, stack.node)
    samples.append({"ts": int(time.time() * 1000), "value": 24})
    publish(stack, token, samples[1])
    publish(stack, token, samples[1])
    verify_samples(client, device, samples)
    verify_samples(cloud, device, samples[:1], end=samples[-1]["ts"] + 1)
    docker("network", "connect", name, stack.node)
    verify_samples(cloud, device, samples)
    client.require_denied("device/" + hidden)
    print("RESYNC_OK", flush=True)
    cloud.api(f"edge/{edge}/device/{device}", method="DELETE")
    wait_for(lambda: client.api("device/" + device, transient=(404,)) is None, "Device revocation")
    client.require_denied("device/" + device)
    cloud.api("device/" + device)
    print("REVOCATION_OK", flush=True)


def main(profile):
    services_for(profile)
    with server() as (name, cloud):
        customer, edge, settings = register(cloud, name)
        with running(name, profile, settings) as stack:
            exercise(stack, cloud, name, customer, edge, profile)


if __name__ == "__main__":
    main(sys.argv[1])
