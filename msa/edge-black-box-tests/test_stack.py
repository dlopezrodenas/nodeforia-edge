#
# SPDX-FileCopyrightText: Copyright The Thingsboard Authors
# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
#

import socket
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
from urllib.error import HTTPError

from acceptance import compare_samples, storage_query
from edge_api import Client, wait_for
from edge_stack import check_port, reserve_directory, topology, validate


class EdgeStackTest(unittest.TestCase):
    def test_deadline_and_fatal_errors(self):
        ticks = iter([1, 2, 6])
        with patch("edge_api.time.sleep"):
            with self.assertRaisesRegex(TimeoutError, "startup"):
                wait_for(lambda: False, "startup", 5, lambda: next(ticks))
        def stopped():
            raise RuntimeError("stopped")

        with self.assertRaisesRegex(RuntimeError, "stopped"):
            wait_for(stopped, "startup")

    def test_proxy_cannot_publish_outside_loopback(self):
        config = topology("postgres", "sample", {}, 0, 0)
        config["services"]["haproxy"]["ports"] = ["0.0.0.0:80:8080"]
        with self.assertRaises(ValueError):
            validate(config, "postgres", "sample")

    def test_denial_requires_a_real_access_denial(self):
        client = Client("127.0.0.1")
        for code in (403, 404, 401, 500):
            with patch("edge_api.urlopen", side_effect=HTTPError("", code, "", {}, None)):
                if code in (403, 404):
                    client.require_denied("device/test")
                else:
                    with self.assertRaises(RuntimeError):
                        client.require_denied("device/test")
        with patch("edge_api.urlopen") as mock:
            mock.return_value.__enter__.return_value.status = 200
            with self.assertRaises(RuntimeError):
                client.require_denied("device/test")

    def test_storage_probe(self):
        device = "be905160-9e13-11ee-95ce-7fbe33660b1e"
        sample = {"ts": 1704067200000, "value": 23}
        sql = storage_query("postgres", device, sample)
        cql = storage_query("hybrid", device, sample)
        self.assertIn("key_dictionary", sql)
        self.assertIn("thingsboard.ts_kv_cf", cql)
        for query in (sql, cql):
            for value in (device, "nf003", "1704067200000"):
                self.assertIn(value, query)
        with self.assertRaises(ValueError):
            storage_query("hybrid", "invalid", sample)

    def test_exact_delivery(self):
        samples = [{"ts": 1001, "value": "23"}, {"ts": 1002, "value": "24"}]
        self.assertTrue(compare_samples(samples, list(reversed(samples))))
        self.assertFalse(compare_samples(samples, samples[:1]))
        self.assertFalse(compare_samples(samples, samples + samples[:1]))
        self.assertFalse(compare_samples(samples, [samples[0], {"ts": 1002, "value": "23"}]))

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
