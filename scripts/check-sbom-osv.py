#!/usr/bin/env python3
"""Query public OSV data for resolved Maven dependencies; print counts only in CI."""
import argparse
import json
import sys
import urllib.error
import urllib.request
from pathlib import Path

ENDPOINT = "https://api.osv.dev/v1/querybatch"


def dependencies(path):
    document = json.loads(path.read_text(encoding="utf-8"))
    if document.get("bomFormat") != "CycloneDX":
        raise ValueError("Not a CycloneDX SBOM")
    rows = set()
    for item in document.get("components", []):
        if not item.get("purl", "").startswith("pkg:maven/"):
            continue
        if not all(isinstance(item.get(k), str) and item[k] for k in ("group", "name", "version")):
            raise ValueError("Incomplete Maven component")
        rows.add((item["group"] + ":" + item["name"], item["version"]))
    if not rows:
        raise ValueError("No Maven components")
    return sorted(rows)


def query(rows):
    findings = 0
    packages = 0
    for offset in range(0, len(rows), 100):
        batch = rows[offset:offset + 100]
        data = {"queries": [{"package": {"ecosystem": "Maven", "name": name}, "version": version}
                            for name, version in batch]}
        req = urllib.request.Request(ENDPOINT, data=json.dumps(data).encode(),
                                     headers={"Content-Type": "application/json", "User-Agent": "MonetSU-SBOM-Check"})
        with urllib.request.urlopen(req, timeout=45) as response:
            result = json.load(response)
        matches = result.get("results")
        if not isinstance(matches, list) or len(matches) != len(batch):
            raise ValueError("OSV returned incomplete results")
        for match in matches:
            if not isinstance(match, dict):
                raise ValueError("Malformed OSV response")
            vulns = match.get("vulns", [])
            if not isinstance(vulns, list):
                raise ValueError("Malformed OSV result")
            if vulns:
                packages += 1
                findings += len(vulns)
    return packages, findings


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("sbom", type=Path)
    args = parser.parse_args()
    try:
        rows = dependencies(args.sbom)
        packages, findings = query(rows)
    except (OSError, ValueError, urllib.error.URLError) as error:
        print(f"OSV scan could not complete: {type(error).__name__}", file=sys.stderr)
        return 2
    print(f"OSV checked {len(rows)} Maven package versions; {packages} matched package versions; {findings} advisory matches.")
    print("An advisory match requires manual relevance and remediation review; no match is not proof of safety.")
    return 1 if findings else 0


if __name__ == "__main__":
    raise SystemExit(main())
