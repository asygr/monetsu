"""Verify local Maven SDK artifacts and (optionally) their GitHub Packages bytes."""
import argparse
import base64
import hashlib
import io
import json
import os
import re
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path
from xml.etree import ElementTree as ET
from zipfile import ZipFile

GROUP = "com.monetcarlos.monetsu"
REPOSITORY = "https://maven.pkg.github.com/monetcarlos2026/monetsu"
ROOT = Path(__file__).resolve().parents[2]
MAVEN_NS = {"m": "http://maven.apache.org/POM/4.0.0"}
ANDROID_NS = "{http://schemas.android.com/apk/res/android}"
ANNOTATION = ("androidx.annotation", "annotation", "1.3.0", "runtime")

# The SDK exposes only the currently reviewed four client libraries.
# Any new top-level classes or AIDL must be reviewed before changing this allowlist.
CLASS_NAMES = {
    "aidl": {
        "moe/shizuku/server/" + name for name in (
            "IRemoteProcess", "IShizukuApplication", "IShizukuService",
            "IShizukuServiceConnection",
        )
    },
    "shared": {
        "com/monetcarlos/monetsu/MonetSUApiConstants",
        "com/monetcarlos/monetsu/RuntimeLog",
    },
    "api": {
        "com/monetcarlos/monetsu/" + name for name in (
            "MonetSU", "MonetSUBinderWrapper", "MonetSURemoteProcess",
            "MonetSUServiceConnection", "MonetSUServiceConnections",
            "MonetSUSystemProperties", "SystemServiceHelper",
        )
    } | {"rikka/sui/Sui"},
    "provider": {
        "com/monetcarlos/monetsu/MonetSUProvider",
        "moe/shizuku/api/BinderContainer",
    },
}


def check(condition, message):
    if not condition:
        raise SystemExit(f"SDK verification failed: {message}")


def sha256(data):
    return hashlib.sha256(data).hexdigest()


def notice_entries(module):
    return {f"META-INF/monetsu-sdk/{module}/{name}"
            for name in ("API-LICENSE", "PROJECT-LICENSE", "NOTICE")}


def verify_notices(archive, module):
    notices = {
        "API-LICENSE": ROOT / "api/LICENSE",
        "PROJECT-LICENSE": ROOT / "LICENSE",
        "NOTICE": ROOT / "NOTICE",
    }
    for name, path in notices.items():
        entry = f"META-INF/monetsu-sdk/{module}/{name}"
        check(entry in archive.namelist(), f"{module}: missing {name}")
        check(archive.read(entry) == path.read_bytes(), f"{module}: modified {name}")


def verify_files(repo, version):
    group_dir = repo / GROUP.replace(".", "/")
    expected_modules = set(CLASS_NAMES)
    check({p.name for p in group_dir.iterdir() if p.is_dir()} == expected_modules,
          "unexpected SDK modules")
    artifacts = {}
    for module, expected_classes in CLASS_NAMES.items():
        module_dir = group_dir / module / version
        stem = f"{module}-{version}"
        expected_files = {stem + ext for ext in (".aar", ".pom", ".module", "-sources.jar")}
        files = {p.name for p in module_dir.iterdir() if p.is_file() and
                 not p.name.endswith((".md5", ".sha1", ".sha256", ".sha512"))}
        check(files == expected_files, f"{module}: unexpected publication files {files}")
        data = {}
        for name in sorted(expected_files):
            file = module_dir / name
            data[name] = file.read_bytes()
            digest = sha256(data[name])
            check(file.with_name(name + ".sha256").read_text().strip() == digest,
                  f"{module}: wrong checksum for {name}")
            artifacts[f"{GROUP.replace('.', '/')}/{module}/{version}/{name}"] = data[name]
            print(f"{module}: {name} {len(data[name])} B SHA-256 {digest}")

        expected_deps = {
            "aidl": set(),
            "shared": {(GROUP, "aidl", version, "runtime"), ANNOTATION},
            "api": {(GROUP, "aidl", version, "compile"),
                    (GROUP, "shared", version, "compile"), ANNOTATION},
            "provider": {(GROUP, "api", version, "runtime"), ANNOTATION},
        }[module]

        pom = ET.fromstring(data[stem + ".pom"])
        value = lambda path: pom.findtext(path, namespaces=MAVEN_NS)
        check((value("m:groupId"), value("m:artifactId"), value("m:version"), value("m:packaging"))
              == (GROUP, module, version, "aar"), f"{module}: invalid POM coordinates")
        check(value("m:licenses/m:license/m:name") == "MIT License", f"{module}: missing MIT")
        check(value("m:scm/m:tag") == f"v{version}", f"{module}: wrong source tag")
        check(value("m:developers/m:developer/m:name") == "MonetCarlos", f"{module}: missing author")
        check(value("m:url") == "https://github.com/monetcarlos2026/MonetSU",
              f"{module}: wrong source URL")
        deps = {
            tuple(dep.findtext(f"m:{key}", namespaces=MAVEN_NS)
                  for key in ("groupId", "artifactId", "version", "scope"))
            for dep in pom.findall("m:dependencies/m:dependency", MAVEN_NS)
        }
        check(deps == expected_deps, f"{module}: unexpected POM dependency set {deps}")

        metadata = json.loads(data[stem + ".module"])
        component = metadata["component"]
        check((component["group"], component["module"], component["version"])
              == (GROUP, module, version), f"{module}: invalid Gradle coordinates")
        uses = set()
        for variant in metadata["variants"]:
            usage = variant["attributes"]["org.gradle.usage"]
            doc = variant["attributes"]["org.gradle.category"] == "documentation"
            uses.add("sources" if doc else usage)
            actual_dependencies = {
                (d["group"], d["module"], d["version"]["requires"])
                for d in variant.get("dependencies", [])
            }
            expected_dependencies = {
                (g, a, v) for g, a, v, scope in expected_deps
                if not doc and (usage == "java-runtime" or scope == "compile")
            }
            check(actual_dependencies == expected_dependencies,
                  f"{module}: {usage} Gradle variant dependency mismatch")
            expected_name = stem + ("-sources.jar" if doc else ".aar")
            check(len(variant["files"]) == 1, f"{module}: unexpected variant file count")
            artifact = variant["files"][0]
            check(artifact["name"] == expected_name and artifact["url"] == expected_name
                  and artifact["sha256"] == sha256(data[expected_name])
                  and artifact["size"] == len(data[expected_name]),
                  f"{module}: invalid Gradle variant artifact")
        check(uses == {"java-api", "java-runtime", "sources"}, f"{module}: missing variant")

        with ZipFile(io.BytesIO(data[stem + ".aar"])) as aar:
            check(aar.testzip() is None, f"{module}: bad AAR ZIP")
            manifest = ET.fromstring(aar.read("AndroidManifest.xml"))
            check(manifest.attrib["package"] == f"{GROUP}.{module}", f"{module}: wrong namespace")
            check(manifest.find("uses-sdk").attrib[ANDROID_NS + "minSdkVersion"] == "31",
                  f"{module}: changed minSdk")
            check(manifest.find("application") is None and
                  manifest.find("uses-permission") is None,
                  f"{module}: SDK must not silently install components or request permission")
            expected_entries = {
                "R.txt", "AndroidManifest.xml", "classes.jar",
                "META-INF/com/android/build/gradle/aar-metadata.properties",
            }
            if module == "provider":
                expected_entries.add("proguard.txt")
                check(aar.read("proguard.txt") == (ROOT / "api/provider/consumer-rules.pro").read_bytes(),
                      "provider: consumer ProGuard rules changed")
            check(set(aar.namelist()) == expected_entries, f"{module}: unexpected AAR content")
            check("minCompileSdk=36\n" in aar.read(
                "META-INF/com/android/build/gradle/aar-metadata.properties").decode(),
                f"{module}: incorrect compile SDK requirement")
            with ZipFile(io.BytesIO(aar.read("classes.jar"))) as classes:
                check(classes.testzip() is None, f"{module}: bad classes JAR")
                verify_notices(classes, module)
                actual_classes = {name[:-6].split("$")[0] for name in classes.namelist()
                                  if name.endswith(".class")}
                check(actual_classes == expected_classes,
                      f"{module}: unexpected client class set {actual_classes}")
                check(all(name.endswith(("/", ".class")) or name in notice_entries(module)
                          for name in classes.namelist()),
                      f"{module}: unexpected resources in classes.jar")
        with ZipFile(io.BytesIO(data[stem + "-sources.jar"])) as source:
            check(source.testzip() is None, f"{module}: bad source JAR")
            verify_notices(source, module)
            actual_sources = {name[:-5] for name in source.namelist() if name.endswith(".java")}
            check(actual_sources == expected_classes, f"{module}: unexpected source set {actual_sources}")
            source_aidl = {name for name in source.namelist() if name.endswith(".aidl")}
            expected_aidl = {f"aidl/{name}.aidl" for name in expected_classes} if module == "aidl" else set()
            check(source_aidl == expected_aidl, f"{module}: changed client AIDL files")
            allowed_sources = {name + ".java" for name in expected_classes}
            allowed_sources |= expected_aidl | notice_entries(module) | {"META-INF/MANIFEST.MF"}
            check(all(name.endswith("/") or name in allowed_sources for name in source.namelist()),
                  f"{module}: unexpected source archive entry")
            for name in sorted(expected_classes):
                if module == "aidl":
                    check(source.read(f"aidl/{name}.aidl") ==
                          (ROOT / "api/aidl/src/main/aidl" / (name + ".aidl")).read_bytes(),
                          f"{module}: source AIDL differs from checkout")
                else:
                    check(source.read(f"{name}.java") ==
                          (ROOT / f"api/{module}/src/main/java" / (name + ".java")).read_bytes(),
                          f"{module}: source Java differs from checkout")
    return artifacts


class SafeRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        redirected = super().redirect_request(req, fp, code, msg, headers, newurl)
        if redirected is None:
            return None
        old, new = urllib.parse.urlsplit(req.full_url), urllib.parse.urlsplit(newurl)
        check(new.scheme == "https", "insecure registry redirect")
        if (old.scheme, old.netloc) != (new.scheme, new.netloc):
            # Never forward the GitHub token to a different download host.
            redirected.remove_header("Authorization")
        return redirected


def verify_remote(artifacts, mode):
    user = os.environ.get("GITHUB_ACTOR")
    token = os.environ.get("GITHUB_PACKAGES_TOKEN") or os.environ.get("GITHUB_TOKEN")
    check(user and token, "registry verification requires GitHub Packages credential environment")
    auth = base64.b64encode(f"{user}:{token}".encode()).decode()
    opener = urllib.request.build_opener(SafeRedirect())
    for path, expected in artifacts.items():
        url = REPOSITORY + "/" + path
        request = urllib.request.Request(url, headers={"Authorization": "Basic " + auth})
        try:
            with opener.open(request, timeout=60) as response:
                check(mode != "absent", f"{path}: version already exists, refusing overwrite")
                actual = response.read()
                check(actual == expected, f"{path}: published bytes differ from verified local artifact")
                print(f"Registry verified: {path}")
        except urllib.error.HTTPError as exc:
            if mode == "absent" and exc.code == 404:
                continue
            raise SystemExit(f"SDK registry verification failed: {path}: HTTP {exc.code}") from None
    if mode == "absent":
        print("All four versions are absent at the registry; no overwrite requested.")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("version")
    parser.add_argument("--repository", type=Path, default=Path(__file__).parent / "build/repository")
    parser.add_argument("--remote", choices=("absent", "matching"))
    args = parser.parse_args()
    check(re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+", args.version), "invalid version")
    artifacts = verify_files(args.repository, args.version)
    if args.remote:
        verify_remote(artifacts, args.remote)
    print(f"Verified {len(artifacts)} SDK artifact files across {len(CLASS_NAMES)} modules.")


if __name__ == "__main__":
    main()
