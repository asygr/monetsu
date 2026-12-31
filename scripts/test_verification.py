import contextlib
import importlib.util
import io
import json
import tempfile
import unittest
import zipfile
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


class SupplementalReleaseTest(unittest.TestCase):
    TAG = "v59.27.0101"
    COMMIT = "b" * 40

    def inventories(self, tag, names):
        rows = [{"name": name} for name in names]
        return ({"tagName": tag, "isDraft": False, "isPrerelease": False, "assets": rows},
                {"tag_name": tag, "prerelease": False, "assets": rows + [{"name": tag + ".zip"}]})

    def sbom(self, tag=None, commit=None):
        return {
            "bomFormat": "CycloneDX",
            "specVersion": "1.5",
            "metadata": {
                "component": {"type": "application", "name": "MonetSU",
                              "version": (tag or self.TAG)[1:]},
                "properties": [{"name": "monetsu:sourceCommit", "value": commit or self.COMMIT}],
            },
            "components": [{"name": "demo", "version": "1", "bom-ref": "demo",
                            "purl": "pkg:maven/example/demo@1"}],
        }

    def test_releases_with_helper_require_all_actual_assets(self):
        for tag in ("v58.27.0101", "v60.27.0101"):
            with self.subTest(tag=tag):
                self.check_required_assets(tag)

    def check_required_assets(self, tag):
        main, helper, sbom = release.release_names(tag)
        names = [release.CHECKSUMS, main, helper, sbom]
        github, gitee = self.inventories(tag, names)
        self.assertEqual(release.plan_assets(tag, github, gitee), names)
        for missing in (helper, sbom):
            pair = self.inventories(tag, [n for n in names if n != missing])
            with self.assertRaisesRegex(ValueError, "Required"):
                release.plan_assets(tag, *pair)

    def test_plan_rejects_mirror_disagreement_and_unknown_apk(self):
        main, helper, sbom = release.release_names(self.TAG)
        names = [release.CHECKSUMS, main, helper, sbom]
        github, gitee = self.inventories(self.TAG, names)
        gitee["assets"] = [a for a in gitee["assets"] if a["name"] != helper]
        with self.assertRaisesRegex(ValueError, "inventories differ"):
            release.plan_assets(self.TAG, github, gitee)
        github, gitee = self.inventories(self.TAG, names + ["other.apk"])
        with self.assertRaisesRegex(ValueError, "Unexpected"):
            release.plan_assets(self.TAG, github, gitee)
        github, gitee = self.inventories(self.TAG, names + [main])
        with self.assertRaisesRegex(ValueError, "Duplicate"):
            release.plan_assets(self.TAG, github, gitee)
        github, gitee = self.inventories(self.TAG, names)
        gitee["tag_name"] = "v42.0.0"
        with self.assertRaisesRegex(ValueError, "tag/state"):
            release.plan_assets(self.TAG, github, gitee)

    def test_future_sbom_required_helper_optional_and_legacy_without_assets(self):
        main, helper, sbom = release.release_names(self.TAG)
        names = [release.CHECKSUMS, main, sbom]
        self.assertEqual(release.plan_assets(self.TAG, *self.inventories(self.TAG, names)), names)
        with self.assertRaisesRegex(ValueError, "Required"):
            release.plan_assets(self.TAG, *self.inventories(self.TAG, names[:-1]))
        old = "v54.27.0101"
        old_main, _, _ = release.release_names(old)
        names = [release.CHECKSUMS, old_main]
        self.assertEqual(release.plan_assets(old, *self.inventories(old, names)), names)

    def setup_files(self, directory, tag=None):
        tag = tag or self.TAG
        github, gitee = Path(directory) / "github", Path(directory) / "gitee"
        github.mkdir()
        gitee.mkdir()
        main, helper, sbom = release.release_names(tag)
        payloads = {main: b"mock-main", helper: b"mock-helper",
                    sbom: json.dumps(self.sbom(tag)).encode()}
        names = [release.CHECKSUMS, main, helper, sbom]
        for name, contents in payloads.items():
            for base in (github, gitee):
                (base / name).write_bytes(contents)
        entries = {name: release.sha256(github / name) for name in payloads}
        self.write_checksums(github, gitee, entries)
        return github, gitee, names, entries

    @staticmethod
    def write_checksums(github, gitee, entries):
        checksums = "".join(f"{digest}  {name}\n" for name, digest in entries.items())
        for base in (github, gitee):
            (base / release.CHECKSUMS).write_text(checksums)

    def verify_set(self, tag, github, gitee, names):
        with patch.object(release, "verify", return_value="59270101"), \
                patch.object(release, "verify_apk_identity", return_value="59270101"), \
                contextlib.redirect_stdout(io.StringIO()):
            release.verify_release(tag, *self.inventories(tag, names),
                                   github, gitee, Path("/mock/tools"), self.COMMIT)

    def test_valid_future_inventory_then_missing_manifest_entry(self):
        with tempfile.TemporaryDirectory() as directory:
            github, gitee, names, entries = self.setup_files(directory)
            self.verify_set(self.TAG, github, gitee, names)
            _, helper, sbom = release.release_names(self.TAG)
            for missing in (helper, sbom):
                self.write_checksums(github, gitee, {k: v for k, v in entries.items() if k != missing})
                with self.assertRaisesRegex(ValueError, "Missing .*SHA-256"):
                    self.verify_set(self.TAG, github, gitee, names)

    def test_manifest_duplicate_or_unpublished_attachment_fails(self):
        with tempfile.TemporaryDirectory() as directory:
            github, gitee, names, entries = self.setup_files(directory)
            entries["old.apk"] = "a" * 64
            self.write_checksums(github, gitee, entries)
            with self.assertRaisesRegex(ValueError, "unpublished APK"):
                self.verify_set(self.TAG, github, gitee, names)
            duplicate = (github / release.CHECKSUMS).read_text().splitlines()[0]
            for base in (github, gitee):
                with (base / release.CHECKSUMS).open("a") as manifest:
                    manifest.write(duplicate + "\n")
            with self.assertRaisesRegex(ValueError, "ambiguous"):
                self.verify_set(self.TAG, github, gitee, names)

    def test_tampered_mirror_and_manifest(self):
        with tempfile.TemporaryDirectory() as directory:
            github, gitee, names, entries = self.setup_files(directory)
            _, helper, sbom = release.release_names(self.TAG)
            (gitee / helper).write_bytes(b"tampered")
            with self.assertRaisesRegex(ValueError, "hashes differ"):
                self.verify_set(self.TAG, github, gitee, names)
            (gitee / helper).write_bytes((github / helper).read_bytes())
            (gitee / sbom).write_bytes(b"tampered")
            with self.assertRaisesRegex(ValueError, "hashes differ"):
                self.verify_set(self.TAG, github, gitee, names)
            (gitee / release.CHECKSUMS).write_text("ignored")
            with self.assertRaisesRegex(ValueError, "manifests differ"):
                self.verify_set(self.TAG, github, gitee, names)

    def test_legacy_sbom_digest_not_a_missing_hash_wildcard(self):
        tag = "v58.27.0101"
        with tempfile.TemporaryDirectory() as directory:
            github, gitee, names, entries = self.setup_files(directory, tag)
            _, _, sbom = release.release_names(tag)
            digest = entries.pop(sbom)
            self.write_checksums(github, gitee, entries)
            with self.assertRaisesRegex(ValueError, "SHA-256 does not match"):
                self.verify_set(tag, github, gitee, names)
            with patch.dict(release.LEGACY_SBOM_HASHES, {tag: digest}):
                self.verify_set(tag, github, gitee, names)
            # Even a changed digest in a rewritten historical manifest is not accepted.
            entries[sbom] = digest
            self.write_checksums(github, gitee, entries)
            with self.assertRaisesRegex(ValueError, "Historical SBOM digest changed"):
                self.verify_set(tag, github, gitee, names)

    def test_sbom_metadata_and_component_validation(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "test.cdx.json"
            for change, pattern in (
                (lambda s: s["metadata"]["component"].update(version="wrong"), "product/version"),
                (lambda s: s["metadata"]["properties"][0].update(value="other"), "source commit"),
                (lambda s: s.update(components=[]), "empty SBOM"),
                (lambda s: s["components"].append(s["components"][0]), "Duplicate"),
                (lambda s: s.update(bomFormat="other"), "CycloneDX"),
            ):
                document = self.sbom()
                change(document)
                path.write_text(json.dumps(document))
                with self.assertRaisesRegex(ValueError, pattern):
                    release.verify_sbom(path, self.TAG, self.COMMIT)

    def test_helper_signer_and_package_version_checks(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "helper.apk"
            with zipfile.ZipFile(path, "w") as archive:
                archive.writestr("test", b"dummy")
            signer = f"Signer #1 certificate SHA-256 digest: {release.CERT}\n"
            badging = (f"package: name='{release.HELPER_PACKAGE}' "
                       f"versionCode='59270101' versionName='{self.TAG[1:]}'")
            with patch.object(release, "run_tool", side_effect=[signer, badging]):
                self.assertEqual(release.verify_apk_identity(path, Path("/tools"),
                                 release.HELPER_PACKAGE, self.TAG[1:]), "59270101")
            with patch.object(release, "run_tool", return_value=signer.replace(release.CERT, "a"*64)):
                with self.assertRaisesRegex(ValueError, "certificate"):
                    release.verify_apk_identity(path, Path("/tools"), release.HELPER_PACKAGE, self.TAG[1:])
            for invalid in (badging.replace(release.HELPER_PACKAGE, "wrong.package"),
                            badging.replace(self.TAG[1:], "wrong")):
                with patch.object(release, "run_tool", side_effect=[signer, invalid]):
                    with self.assertRaisesRegex(ValueError, "package/version"):
                        release.verify_apk_identity(path, Path("/tools"), release.HELPER_PACKAGE, self.TAG[1:])

    def test_helper_version_code_matches_main(self):
        with tempfile.TemporaryDirectory() as directory:
            github, gitee, names, _ = self.setup_files(directory)
            with patch.object(release, "verify", return_value="59270101"), \
                    patch.object(release, "verify_apk_identity", return_value="59270102"):
                with self.assertRaisesRegex(ValueError, "versionCode"):
                    release.verify_release(self.TAG, *self.inventories(self.TAG, names),
                                           github, gitee, Path("/tools"), self.COMMIT)


if __name__ == "__main__":
    unittest.main()
