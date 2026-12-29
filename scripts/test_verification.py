import contextlib
import importlib.util
import io
import json
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch


def load_script(name):
    spec = importlib.util.spec_from_file_location(name.replace("-", "_"), Path(__file__).with_name(name))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


release = load_script("verify-release-apk.py")
osv = load_script("check-sbom-osv.py")


class VerificationTest(unittest.TestCase):
    def test_exact_checksum_entry(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "SHA256SUMS.txt"
            digest = "a" * 64
            path.write_text(f"{digest}  MonetSU-54.27.0101.apk\n")
            self.assertEqual(release.expected_sha256(path, "MonetSU-54.27.0101.apk"), digest)
            with self.assertRaises(ValueError):
                release.expected_sha256(path, "other.apk")
            path.write_text(f"{digest}  MonetSU-54.27.0101.apk\n" * 2)
            with self.assertRaises(ValueError):
                release.expected_sha256(path, "MonetSU-54.27.0101.apk")

    def test_maven_inventory_deduplicates(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "example.cdx.json"
            row = {"group": "org.example", "name": "sample", "version": "1", "purl": "pkg:maven/org.example/sample@1"}
            path.write_text(json.dumps({"bomFormat": "CycloneDX", "components": [row, row]}))
            self.assertEqual(osv.dependencies(path), [("org.example:sample", "1")])

    def test_empty_inventory_is_not_success(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "example.cdx.json"
            path.write_text('{"bomFormat":"CycloneDX","components":[]}')
            with self.assertRaises(ValueError):
                osv.dependencies(path)

    def test_osv_complete_result_counts_matches(self):
        response = io.BytesIO(b'{"results":[{},{"vulns":[{"id":"TEST-ADVISORY"}]}]}')
        with patch.object(osv.urllib.request, "urlopen", return_value=contextlib.nullcontext(response)):
            self.assertEqual(osv.query([("a:b", "1"), ("c:d", "2")]), (1, 1))

    def test_osv_incomplete_response_is_not_clean(self):
        response = io.BytesIO(b'{"results":[]}')
        with patch.object(osv.urllib.request, "urlopen", return_value=contextlib.nullcontext(response)):
            with self.assertRaises(ValueError):
                osv.query([("a:b", "1")])


if __name__ == "__main__":
    unittest.main()
