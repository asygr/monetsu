#!/usr/bin/env python3
"""Verify official APK identity plus published SHA-256, not source reproducibility."""
import argparse
import hashlib
import re
import subprocess
import sys
import zipfile
from pathlib import Path

PACKAGE = "com.monetcarlos.monetsu"
CERT = "7a6ff8504d1a98e4aa6e1494b423cdb8ee8b78cca015b2f428c56834bf2f8584"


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
    if not re.fullmatch(r"v[0-9]+\.[0-9]+\.[0-9]+", tag):
        raise ValueError("Expected an official version tag")
    version = tag[1:]
    expected_name = f"MonetSU-{version}.apk"
    if apk.name != expected_name:
        raise ValueError("Unexpected APK filename")
    expected = expected_sha256(checksums, expected_name)
    if sha256(apk) != expected:
        raise ValueError("APK SHA-256 does not match official checksum")
    if mirror is not None and sha256(mirror) != expected:
        raise ValueError("GitHub/Gitee APKs differ")
    certs = run_tool(build_tools / "apksigner", "verify", "--verbose", "--print-certs", apk)
    signers = re.findall(r"Signer #\d+ certificate SHA-256 digest:\s*([a-fA-F0-9]{64})", certs)
    if [digest.lower() for digest in signers] != [CERT]:
        raise ValueError("Unexpected signing certificate or signer count")
    metadata = run_tool(build_tools / "aapt", "dump", "badging", apk)
    match = re.search(r"^package: name='([^']+)' versionCode='([^']+)' versionName='([^']+)'", metadata, re.M)
    if not match or match.group(1) != PACKAGE or match.group(3) != version or not match.group(2).isdigit():
        raise ValueError("APK package/version mismatch")
    with zipfile.ZipFile(apk) as archive:
        if archive.testzip() is not None:
            raise ValueError("Corrupted ZIP entry")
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
    print(f"{PACKAGE} {version} ({match.group(2)}) SHA-256 and official certificate verified.")
    print("Both signed compatibility stubs verified. This does not establish source-to-binary reproducibility.")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--apk", type=Path, required=True)
    parser.add_argument("--checksums", type=Path, required=True)
    parser.add_argument("--build-tools", type=Path, required=True)
    parser.add_argument("--tag", required=True)
    parser.add_argument("--mirror-apk", type=Path)
    args = parser.parse_args()
    try:
        verify(args.apk, args.checksums, args.build_tools, args.tag, args.mirror_apk)
    except (ValueError, OSError, subprocess.SubprocessError, zipfile.BadZipFile) as error:
        print(f"Release verification failed: {error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
