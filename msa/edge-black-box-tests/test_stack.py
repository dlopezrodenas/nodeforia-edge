#
# SPDX-FileCopyrightText: Copyright The Thingsboard Authors
# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
#

import socket
import tempfile
import unittest
from pathlib import Path

from edge_stack import topology, validate, reserve_directory, check_port


class EdgeStackTest(unittest.TestCase):
    def test_profiles(self):
        for profile in ("postgres", "hybrid"):
            config = topology(profile, "sample", {}, 0, 0)
            validate(config, profile, "sample")
            services = config["services"]
            self.assertEqual(profile == "hybrid", "cassandra" in services)
            self.assertEqual(["haproxy"], [k for k, v in services.items() if v.get("ports")])
            self.assertFalse(any("tb-edge2" in str(v) for v in services.values()))
        with self.assertRaises(ValueError):
            topology("invalid", "sample", {}, 0, 0)

    def test_reject_unsafe_configuration(self):
        for override in (dict(scale=2), dict(ports=["8080"]), dict(image="stale"),
                         dict(volumes=["/previous:/data"]), dict(deploy={"replicas": 3})):
            config = topology("postgres", "sample", {}, 0, 0)
            config["services"]["tb-edge1"].update(override)
            with self.assertRaises(ValueError):
                validate(config, "postgres", "sample")

    def test_conflicts(self):
        with socket.socket() as sock:
            sock.bind(("127.0.0.1", 0))
            port = sock.getsockname()[1]
            with self.assertRaisesRegex(ValueError, str(port)):
                check_port(port)
        with tempfile.TemporaryDirectory() as work:
            path = Path(work) / "previous"
            reserve_directory(path)
            sentinel = path / "existing"
            sentinel.write_text("keep")
            with self.assertRaises(FileExistsError):
                reserve_directory(path)
            self.assertEqual("keep", sentinel.read_text())
