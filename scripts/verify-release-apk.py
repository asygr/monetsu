#!/usr/bin/env python3
"""Verify official APK identity and published release assets, not source reproducibility."""
import argparse
import hashlib
import json
import re
import subprocess
import sys
import zipfile
from pathlib import Path

PACKAGE = "com.monetcarlos.monetsu"
CERT = "7a6ff8504d1a98e4aa6e1494b423cdb8ee8b78cca015b2f428c56834bf2f8584"
HELPER_PACKAGE = PACKAGE + ".lsposed"
CHECKSUMS = "SHA256SUMS.txt"

# Historical exceptions are pinned to the exact already-published bytes, fetched
# independently from both GitHub and Gitee. These releases had no SBOM entry in
# SHA256SUMS.txt; never interpret a missing entry in a future release as valid.
LEGACY_SBOM_HASHES = {
    "v56.27.0102": "afec5d6188f7db2a1b50b69f5d286a490dceda8476f67334974cecbd3057690b",
    "v57.27.0101": "4b9742fcc05143c69ee0c5ea57d4920ae9b33b10c6afe575919950ef27dbe32e",
    "v58.27.0101": "db12a454f73b9672f031917087ff0039f2d6e86edcf73828aba71dedc3b6bfad",
}
KNOWN_SBOMS = frozenset(LEGACY_SBOM_HASHES) | {"v54.27.0102"}
KNOWN_HELPERS = {"v58.27.0101", "v60.27.0101"}


def release_version(tag):
    if not re.fullmatch(r"v[0-9]+\.[0-9]+\.[0-9]+", tag):
        raise ValueError("Expected an official version tag")
    return tag[1:]


def release_names(tag):
    version = release_version(tag)
    return (f"MonetSU-{version}.apk", f"MonetSU-LSPosed-Helper-{version}.apk",
            f"MonetSU-{version}.cdx.json")


def plan_assets(tag, github, gitee):
    """Use both actual release inventories, but download only fixed literal names."""
    main, helper, sbom = release_names(tag)
    if (github.get("tagName") != tag or gitee.get("tag_name") != tag
            or github.get("isDraft") is not False
            or github.get("isPrerelease") is not False
            or gitee.get("prerelease") is not False):
        raise ValueError("Release metadata tag/state mismatch")

    def relevant_names(release):
        assets = release.get("assets")
        if not isinstance(assets, list):
            raise ValueError("Missing release asset inventory")
        result = set()
        for asset in assets:
            name = asset.get("name") if isinstance(asset, dict) else None
            if not isinstance(name, str):
                raise ValueError("Malformed release asset metadata")
            if name == CHECKSUMS or name.lower().endswith((".apk", ".cdx.json")):
                if name not in (main, helper, sbom, CHECKSUMS):
                    raise ValueError("Unexpected APK or CycloneDX release asset")
                if name in result:
                    raise ValueError("Duplicate release asset")
                result.add(name)
        return result

    github_names = relevant_names(github)
    gitee_names = relevant_names(gitee)
    if github_names != gitee_names:
        raise ValueError("GitHub/Gitee APK, SBOM or checksum asset inventories differ")
    required = {main, CHECKSUMS}
    if tag in KNOWN_SBOMS or tuple(map(int, release_version(tag).split("."))) >= (58, 27, 101):
        required.add(sbom)
    if tag in KNOWN_HELPERS:
        required.add(helper)
    if not required.issubset(github_names):
        raise ValueError("Required release APK, SBOM or checksum asset is missing")
    return [name for name in (CHECKSUMS, main, helper, sbom) if name in github_names]


def checksum_entries(path):
    entries = {}
    for row in path.read_text(encoding="utf-8").splitlines():
        if not row.strip():
            continue
        match = re.fullmatch(r"([a-fA-F0-9]{64})\s+\*?(.+)", row.strip())
        if match is None or match.group(2) in entries:
            raise ValueError("Malformed or ambiguous SHA-256 manifest entry")
        entries[match.group(2)] = match.group(1).lower()
    return entries



def expected_sha256(path, name):
    values = []
    for row in path.read_text(encoding="utf-8").splitlines():
        match = re.fullmatch(r"([a-fA-F0-9]{64})\s+\*?(.+)", row.strip())
        if match and match.group(2) == name:
            values.append(match.group(1).lower())
    if len(values) != 1:
        raise ValueError("Missing or ambiguous APK SHA-256 entry")
    return values[0]


def sha256(path):
    with path.open("rb") as file:
        return hashlib.file_digest(file, "sha256").hexdigest()


def run_tool(exe, *args):
    result = subprocess.run([str(exe), *map(str, args)], capture_output=True,
                            text=True, check=True, timeout=180)
    return result.stdout


def verify(apk, checksums, build_tools, tag, mirror=None):
    version = release_version(tag)
    expected_name = f"MonetSU-{version}.apk"
    if apk.name != expected_name:
        raise ValueError("Unexpected APK filename")
    expected = expected_sha256(checksums, expected_name)
    if sha256(apk) != expected:
        raise ValueError("APK SHA-256 does not match official checksum")
    if mirror is not None and sha256(mirror) != expected:
        raise ValueError("GitHub/Gitee APKs differ")
    version_code = verify_apk_identity(apk, build_tools, PACKAGE, version)
    # Verify the two bundled signed compatibility stubs too, when present.
    # A current official release is expected to bundle both.
    import tempfile
    plugins = {
        "assets/monetsu-shizuku-compat.apk": "moe.shizuku.privileged.api",
        "assets/monetsu-dhizuku-compat.apk": "com.rosan.dhizuku",
    }
    with zipfile.ZipFile(apk) as archive, tempfile.TemporaryDirectory() as temp:
        for name, package in plugins.items():
            if name not in archive.namelist():
                raise ValueError(f"Missing signed compatibility stub: {name}")
            candidate = Path(temp) / Path(name).name
            candidate.write_bytes(archive.read(name))
            certs = run_tool(build_tools / "apksigner", "verify", "--print-certs", candidate)
            signers = re.findall(r"Signer #\d+ certificate SHA-256 digest:\s*([a-fA-F0-9]{64})", certs)
            if [digest.lower() for digest in signers] != [CERT]:
                raise ValueError(f"Unexpected compatibility stub signature: {name}")
            info = run_tool(build_tools / "aapt", "dump", "badging", candidate)
            if not re.search(r"^package: name='" + re.escape(package) + r"'", info, re.M):
                raise ValueError(f"Unexpected compatibility stub package: {name}")
    print(f"{PACKAGE} {version} ({version_code}) SHA-256 and official certificate verified.")
    print("Both signed compatibility stubs verified. This does not establish source-to-binary reproducibility.")
    return version_code


def verify_apk_identity(apk, build_tools, package, version):
    certs = run_tool(build_tools / "apksigner", "verify", "--verbose", "--print-certs", apk)
    signers = re.findall(r"Signer #\d+ certificate SHA-256 digest:\s*([a-fA-F0-9]{64})", certs)
    if [digest.lower() for digest in signers] != [CERT]:
        raise ValueError("Unexpected signing certificate or signer count")
    metadata = run_tool(build_tools / "aapt", "dump", "badging", apk)
    match = re.search(r"^package: name='([^']+)' versionCode='([^']+)' versionName='([^']+)'", metadata, re.M)
    if not match or match.group(1) != package or match.group(3) != version or not match.group(2).isdigit():
        raise ValueError("APK package/version mismatch")
    with zipfile.ZipFile(apk) as archive:
        if archive.testzip() is not None:
            raise ValueError("Corrupted ZIP entry")
    return match.group(2)


def verify_asset_hash(name, github_dir, gitee_dir, expected):
    github = github_dir / name
    gitee = gitee_dir / name
    if sha256(github) != expected:
        raise ValueError(f"{name}: SHA-256 does not match the expected digest")
    if sha256(gitee) != expected:
        raise ValueError(f"{name}: GitHub/Gitee hashes differ")
    return github


def verify_sbom(path, tag, source_commit):
    document = json.loads(path.read_text(encoding="utf-8"))
    if (not isinstance(document, dict) or document.get("bomFormat") != "CycloneDX"
            or not isinstance(document.get("specVersion"), str)
            or not re.fullmatch(r"1\.[0-9]+", document["specVersion"])):
        raise ValueError("Expected a CycloneDX SBOM")
    metadata = document.get("metadata")
    if not isinstance(metadata, dict):
        raise ValueError("Missing SBOM metadata")
    component = metadata.get("component")
    if (not isinstance(component, dict) or component.get("name") != "MonetSU"
            or component.get("version") != release_version(tag)
            or component.get("type") != "application"):
        raise ValueError("SBOM product/version mismatch")
    properties = metadata.get("properties")
    if not isinstance(properties, list):
        raise ValueError("Missing SBOM source metadata")
    commits = [row.get("value") for row in properties if isinstance(row, dict)
               and row.get("name") == "monetsu:sourceCommit"]
    # Exact legacy v56 inventory was generated locally without a commit marker;
    # its published bytes are additionally pinned in LEGACY_SBOM_HASHES.
    # Warn explicitly rather than claiming source binding.
    if commits == ["local-unrecorded"] and tag == "v56.27.0102":
        print("Historical v56 SBOM lacks a recorded source commit; source binding not verified.")
    elif commits != [source_commit]:
        raise ValueError("SBOM source commit does not match the official tag")
    components = document.get("components")
    if not isinstance(components, list) or not components:
        raise ValueError("Missing or empty SBOM component inventory")
    refs = set()
    for component in components:
        if not isinstance(component, dict) or any(
                not isinstance(component.get(key), str) or not component[key].strip()
                for key in ("name", "version", "bom-ref", "purl")):
            raise ValueError("Malformed SBOM component")
        ref = component["bom-ref"]
        if ref in refs:
            raise ValueError("Duplicate SBOM component reference")
        refs.add(ref)
    print(f"CycloneDX SBOM verified for {tag}: {len(components)} declared components; not a binary inventory.")


def verify_release(tag, github, gitee, github_dir, gitee_dir, build_tools, source_commit):
    if not re.fullmatch(r"[a-f0-9]{40}", source_commit or ""):
        raise ValueError("Expected the actual official tag commit SHA")
    names = plan_assets(tag, github, gitee)
    main, helper, sbom = release_names(tag)
    if (github_dir / CHECKSUMS).read_bytes() != (gitee_dir / CHECKSUMS).read_bytes():
        raise ValueError("GitHub/Gitee SHA-256 manifests differ")
    checksums = checksum_entries(github_dir / CHECKSUMS)
    for name in checksums:
        if name.lower().endswith((".apk", ".cdx.json")) and name not in names:
            raise ValueError("SHA-256 manifest references unpublished APK or SBOM")
    version_code = verify(github_dir / main, github_dir / CHECKSUMS, build_tools,
                          tag, gitee_dir / main)
    if helper in names:
        if helper not in checksums:
            raise ValueError("Missing LSPosed helper SHA-256 entry")
        helper_path = verify_asset_hash(helper, github_dir, gitee_dir, checksums[helper])
        helper_version_code = verify_apk_identity(helper_path, build_tools,
                                                  HELPER_PACKAGE, release_version(tag))
        if helper_version_code != version_code:
            raise ValueError("LSPosed helper versionCode does not match main APK")
        print("LSPosed helper SHA-256, both mirrors, official signer, package and versions verified.")
    else:
        print("No LSPosed helper in these release inventories.")
    if sbom in names:
        expected = checksums.get(sbom)
        if tag in LEGACY_SBOM_HASHES:
            legacy = LEGACY_SBOM_HASHES[tag]
            if expected is not None and expected != legacy:
                raise ValueError("Historical SBOM digest changed")
            if expected is None:
                expected = legacy
                print("Historical SBOM has no published SHA-256 entry; verifying pinned mirror digest.")
        if expected is None:
            raise ValueError("Missing published SBOM SHA-256 entry")
        verify_sbom(verify_asset_hash(sbom, github_dir, gitee_dir, expected), tag, source_commit)
    else:
        print("No SBOM in these historical release inventories; SBOM verification not applicable.")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--apk", type=Path)
    parser.add_argument("--checksums", type=Path)
    parser.add_argument("--build-tools", type=Path)
    parser.add_argument("--tag", required=True)
    parser.add_argument("--mirror-apk", type=Path)
    parser.add_argument("--github-release-json", type=Path)
    parser.add_argument("--gitee-release-json", type=Path)
    parser.add_argument("--github-dir", type=Path)
    parser.add_argument("--gitee-dir", type=Path)
    parser.add_argument("--source-commit")
    parser.add_argument("--list-assets", action="store_true",
                        help="Print one verified literal asset filename per line")
    args = parser.parse_args()
    try:
        if args.list_assets or args.github_dir is not None or args.gitee_dir is not None:
            if not args.github_release_json or not args.gitee_release_json:
                raise ValueError("Both release metadata JSON files are required")
            github = json.loads(args.github_release_json.read_text(encoding="utf-8"))
            gitee = json.loads(args.gitee_release_json.read_text(encoding="utf-8"))
            if not isinstance(github, dict) or not isinstance(gitee, dict):
                raise ValueError("Malformed release metadata")
            if args.list_assets:
                print("\n".join(plan_assets(args.tag, github, gitee)))
            else:
                if not args.github_dir or not args.gitee_dir or not args.build_tools:
                    raise ValueError("Both asset directories and Android build tools are required")
                verify_release(args.tag, github, gitee, args.github_dir, args.gitee_dir,
                               args.build_tools, args.source_commit)
        else:
            if not args.apk or not args.checksums or not args.build_tools:
                raise ValueError("Main APK, checksum manifest and Android build tools are required")
            verify(args.apk, args.checksums, args.build_tools, args.tag, args.mirror_apk)
            print("Main-APK-only verification; supplemental assets not checked.")
    except (ValueError, OSError, subprocess.SubprocessError, zipfile.BadZipFile) as error:
        print(f"Release verification failed: {error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
