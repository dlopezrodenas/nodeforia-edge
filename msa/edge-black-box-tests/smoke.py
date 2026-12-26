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
            installer = start(stack, label + "-install", network, *args, "-e", "INSTALL_TB_EDGE=true", image)
            if docker("wait", installer, timeout=900) != "0":
                raise RuntimeError("Node installation failed")
        cid = start(stack, label, network, "-p", "127.0.0.1::9090", *args, image)
        client = Client(docker("port", cid, "9090/tcp"))

        def running():
            if docker("inspect", "-f", "{{.State.Running}}", cid) != "true":
                raise RuntimeError("Edge exited during startup")
            return True

        def ready():
            running()
            return client.login()

        try:
            if name == "tb-edge":
                def installed():
                    running()
                    return docker("exec", cid, "sh", "-c",
                                  "test -f /data/.firstlaunch && echo installed", check=False)
                wait_for(installed, "Standalone installation", 900)
            print("INSTALL_OK", name, flush=True)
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
