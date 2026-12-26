#
# SPDX-FileCopyrightText: Copyright The Thingsboard Authors
# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
#

from contextlib import ExitStack
from edge_api import ROOT, Client, database, docker, env_args, image_id, register, server, start, wait_for


def smoke(network, cloud, name):
    image = image_id(name)
    with ExitStack() as stack:
        label = network + "-" + name
        _, _, settings = register(cloud, label)
        settings.update(database(stack, label + "-db", network, "tb_edge"))
        settings.update(TB_QUEUE_TYPE="in-memory", JAVA_OPTS="-Xmx768m", loadDemo="false")
        args = env_args(settings)
        if name == "tb-edge-node":
            args += ["-v", f"{ROOT}/docker-edge/tb-edge/conf:/config:ro"]
            docker("run", "--rm", "--network", network, *args, "-e", "INSTALL_TB_EDGE=true", image)
        cid = start(stack, label, network, "-p", "127.0.0.1::9090", *args, image)
        client = Client(docker("port", cid, "9090/tcp"))

        def ready():
            if docker("inspect", "-f", "{{.State.Running}}", cid) != "true":
                raise RuntimeError("Edge exited during startup")
            return client.login()

        try:
            wait_for(ready, name, 600)
            client.check_ui()
            print("SMOKE_OK", name, image, flush=True)
        except Exception:
            print(docker("logs", "--tail", "20", cid)[-1600:])
            raise


if __name__ == "__main__":
    with server() as fixture:
        for variant in ("tb-edge", "tb-edge-node"):
            smoke(*fixture, variant)
