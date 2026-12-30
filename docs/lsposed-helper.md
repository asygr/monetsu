# Optional LSPosed startup helper

The separate helper APK is **not** bundled with MonetSU and is disabled by default. It is an optional convenience entry, not a new source of elevated privileges.

Requirements:

- A compatible LSPosed installation providing Modern Xposed API 102 or newer; older legacy-only installations can still use the ordinary Root startup.
- The matching helper APK and MonetSU APK, signed by the same certificate and carrying the same version code.
- Enable the module explicitly in LSPosed, select only MonetSU, restart MonetSU, open the LSPosed setup page and enable the optional entry.
- Root must already be available through the normal authorized su flow. LSPosed itself does not supply Root. The existing drop-to-Shell option remains effective.

The helper performs no hooks, does not launch any process, and reports its presence only inside MonetSU's primary process. The marker is diagnostic, not proof of Root authority. MonetSU also checks the module's installed package, signing certificate and version, primary unlocked user and debugging restrictions before allowing the explicit startup entry. Startup uses the existing Root authorization path and does not fall back to ADB in this mode. Disabling the module or changing scope requires restarting MonetSU to unload it. The helper has no permissions, exported Android components or network access.

Build from the project root:

```sh
./gradlew -PincludeLsposedHelper=true :lsposed-helper:assembleRelease
```

This produces an unsigned, separate release candidate; distribution requires matching signing and version checks by the maintainer. Without this opt-in Gradle property, the module is not part of the normal multiplatform build.

Modern API is a compile-only dependency from Maven Central: `io.github.libxposed:api:102.0.0` (Apache-2.0), [official source](https://github.com/libxposed/api), [LSPosed module development documentation](https://github.com/LSPosed/LSPosed/wiki/Develop-Xposed-Modules-Using-Modern-Xposed-API). No LSPosed framework implementation is bundled.
