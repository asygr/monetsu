<p align="center">
  <img src="manager/src/main/res/drawable-nodpi/ic_launcher.png" alt="MonetSU app icon" width="120" height="120">
</p>

<h1 align="center">MonetSU</h1>

<p align="center">
  <a href="README.md">简体中文</a> | <a href="README.zh-TW.md">繁體中文</a> | <strong>English</strong> | <a href="README.bo.md">བོད་སྐད།</a> | <a href="README.tr.md">Türkçe</a> | <a href="README.ar.md">العربية</a><br>
  <a href="README.id.md">Bahasa Indonesia</a> | <a href="README.ru.md">Русский</a> | <a href="README.ja.md">日本語</a> | <a href="README.ko.md">한국어</a> | <a href="README.ug.md">ئۇيغۇرچە</a> | <a href="README.hi.md">हिन्दी</a><br>
  <a href="README.pt.md">Português</a> | <a href="README.es.md">Español</a>
</p>

<p align="center">
  <strong>MonetSU is an Android development, debugging and authorization project with its own native API<br>
  A completely free and open-source Android utility, recommended for Android 17 and later, with wireless debugging, computer ADB and Root startup, automatic authorization service startup and offline restart, app authorization, ADB plugins, app freezing, NFC reading and writing, charging controls, custom permissions, Caesar Mode, an app firewall, automation Intents, accessibility authorization management, device safe mode, advanced external tools, automation integration, and terminal commands and Termux utilities, featuring an iOS-inspired real-time Liquid Glass UX design</strong>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU"><img src="https://img.shields.io/static/v1?label=GitHub&amp;message=monetcarlos2026%2FMonetSU&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="GitHub · monetcarlos2026/MonetSU"></a>
  <a href="LICENSE"><img src="https://img.shields.io/static/v1?label=License&amp;message=Apache-2.0&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="License · Apache-2.0"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/releases"><img src="https://badgen.net/github/assets-dl/monetcarlos2026/MonetSU/total?label=GitHub%20Downloads&amp;color=1855a5&amp;labelColor=343e50&amp;cache=300" alt="Total GitHub release asset downloads"></a>
  <img src="https://img.shields.io/static/v1?label=Design%20Style&amp;message=Liquid%20Glass&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="Design Style · Liquid Glass">
</p>

<p align="center">
  <a href="#compatibility"><img src="docs/badges/platform.svg" alt="Platform · Android"></a>
  <a href="#compatibility"><img src="docs/badges/android.svg" alt="Minimum supported Android version: Android 12 (API 31)"></a>
  <a href="#compatibility"><img src="docs/badges/api-level.svg" alt="Android API level 31 and later"></a>
  <a href="#compatibility"><img src="docs/badges/shizuku-api.svg" alt="Shizuku API 13.6 compatible"></a>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU/actions/workflows/android-ci.yml"><img src="https://github.com/monetcarlos2026/MonetSU/actions/workflows/android-ci.yml/badge.svg?branch=main&amp;event=push" alt="Android CI"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/actions/workflows/security-codeql.yml"><img src="https://github.com/monetcarlos2026/MonetSU/actions/workflows/security-codeql.yml/badge.svg?branch=main&amp;event=push" alt="Security CodeQL"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/actions/workflows/quality-supply-chain.yml"><img src="https://github.com/monetcarlos2026/MonetSU/actions/workflows/quality-supply-chain.yml/badge.svg?branch=main&amp;event=push" alt="Android quality and supply chain"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/actions/workflows/release-verification.yml"><img src="https://github.com/monetcarlos2026/MonetSU/actions/workflows/release-verification.yml/badge.svg?event=release" alt="Verify official release APK"></a>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU/releases"><img src="docs/badges/download-github.svg" height="26" alt="GitHub Releases"></a>
  <a href="https://gitee.com/monetcarlos/monetsu/releases"><img src="docs/badges/download-gitee.svg" height="26" alt="Gitee Releases"></a>
  <br><a href="https://github.com/monetcarlos2026/MonetSU/releases/tag/v60.27.0101"><strong>MonetSU 60.27.0101</strong></a> · <a href="CHANGELOG.md">CHANGELOG</a>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU/releases/latest">Download</a> · <a href="#monetsu-preview">Preview</a> · <a href="#monetsu-comparison">Feature comparison</a> · <a href="#monetsu-startup-guide">Startup guide</a> · <a href="#monetsu-api-guide">Developer API</a>
</p>

> **Important safety notice**
>
> **Intended use and project position** — MonetSU is designed and recommended solely for developers conducting software development, debugging and testing on lawfully authorized devices and in authorized environments. The project neither endorses nor encourages uses unrelated to these purposes and does not provide endorsement or dedicated support for them. This statement describes the project’s intended purpose and maintenance position; it does not modify the applicable open-source licenses.
>
> Use MonetSU only on devices and in environments that you own or have lawful authorization to operate, and comply with applicable law. ADB / Root privileges, third-party apps, and plugins carry security risks; grant access carefully and back up important data. The project does not endorse unlawful use. Third-party developers and actual actors are independently responsible under applicable law for operations performed by their software after MonetSU authorization. The software is provided under its applicable open-source licenses. Liability that cannot lawfully be excluded is unaffected. See the [Disclaimer and Safety Notice](DISCLAIMER.en.md) · [简体中文](DISCLAIMER.md).
>
> [Security Policy](SECURITY.md) · [Security Recommendations](docs/security-recommendations.md) · [Privacy Notice](PRIVACY.md) · [Open Security Audit](SECURITY_AUDIT.md) · [Roadmap](ROADMAP.md) · [Release verification](docs/release-verification.md) · [Compatibility test record](docs/compatibility-matrix.md)
>
> **Global compliance and review requirements**: MonetSU serves users worldwide and continually strives to accommodate applicable laws and regulations, privacy and data-protection requirements, and app distribution platforms’ review and security policies across different countries and regions. Requirements may vary and change over time; the project does not claim to have received approval in every jurisdiction or on every platform. If anything is missing or could be improved, please contribute relevant local requirements and references through [Issues](https://github.com/monetcarlos2026/MonetSU/issues) or a [Pull Request](https://github.com/monetcarlos2026/MonetSU/pulls) to help improve the project.

## Overview

This project was developed for **2027**, with ongoing development and maintenance. The first official release, [MonetSU 27.0.0](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.0.0), was published on **December 21, 2026**. We recommend using the [latest release](https://github.com/monetcarlos2026/MonetSU/releases/latest).

MonetSU is an independently maintained and independently running Android authorization manager built around its [native MonetSU authorization API](#monetsu-api-guide), with its own service, package identity (`com.monetcarlos.monetsu`) and authorization system. Shizuku API 13.6 is a compatibility interface for existing clients, not a prerequisite for native MonetSU integration or operation. Partial Dhizuku compatibility is also provided. The complete source is maintained in a separate GitHub repository.

Once the MonetSU service is started through wireless debugging, computer ADB, or an existing Root environment, authorized third-party apps can use system APIs available to the service's execution identity without obtaining Root themselves. MonetSU supports Android 12 (API 31) and later. Android 17 or later is recommended.

<a name="monetsu-preview"></a>

## Interface Preview

![MonetSU 58.27.0101 · English-localized interface preview (translated text overlay)](docs/screenshots/monetsu-preview-58-en.png)

[58.27.0101 compatibility tests and Android 12 emulator settings screenshot](docs/compatibility-matrix.md)

**60.27.0101** · Normal mode uses Glasmio 0.1.8 and corrects black glass on vivo and iQOO. Manual compatibility mode remains available. Choose a top bar and back animation, set accent, slider and switch colors independently, and check diagnostics after a startup failure.

[60.27.0101](docs/startup-enhancements-preview.md) · [LumaGlass MIT](third_party/lumaglass/README.md) · [LSPosed](docs/lsposed-helper.md) · [Charging](docs/charging-tools.md)

## Project identity

MonetSU is an independently maintained Android development, debugging and authorization project, not merely a renamed or reskinned Shizuku fork. It has its own package identity, service, authorization records, [native MonetSU API](api/api/src/main/java/com/monetcarlos/monetsu/MonetSU.java) and developer integration. Shizuku and Dhizuku are compatibility layers, not prerequisite installations. Its GitHub repository is maintained outside the fork network; it derives from Shizuku open-source code and retains the applicable licenses and [NOTICE](NOTICE) attribution rather than claiming a from-scratch implementation.

<a name="monetsu-system-requirements"></a>

## System requirements

| Component | Requirement |
| --- | --- |
| **Android** | Android 12 (API 31) minimum; Android 17 (API 37) or later recommended, subject to actual compatibility |
| **CPU architectures** | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| **Service startup** | User-authorized wireless debugging, PC USB ADB or existing Root; no separate Shizuku installation required |
| **Permissions** | Privileged tools need a running MonetSU service and appropriate user authorization; ordinary NFC needs neither ADB nor Root |
| **Storage** | Official APK about 8.6 MB (60.27.0101); installed size varies by device, cache and plugins |
| **Optional** | Accessibility-assisted pairing requires opt-in permission; HDR, NFC and charging depend on hardware and OS |

<a name="monetsu-comparison"></a>

## Authorization managers and advanced tools

Selected capabilities of MonetSU 58.27.0101 and the other projects' public documentation as of 2026-12-30, focused on native APIs, compatibility, recovery, safety and device tools. Not an exhaustive list, performance ranking or cross-device benchmark.

This table helps users choose tools for their needs; it is not a ranking of projects, technical ability, security or developers. Projects have different goals, implementations and maintenance stages. We respect every developer's contributions and discourage disparagement, hostility or malicious comparisons. ✅ means support was verified in the reviewed materials; ◐ means related or conditional support; ✕ means the corresponding built-in implementation was not found in the reviewed public source and documentation or does not apply, not that it can never be supported. ★ highlights MonetSU's own implementation or integration, not exclusive ownership or a restriction on lawful similar implementations. Please submit an Issue with verifiable evidence if anything is missing, outdated or measured differently.

Offline restart means restarting the authorization service without Wi-Fi within the current boot session while prior authorization and the prepared helper remain valid, not bypassing authorization after a device reboot. Automatic recovery depends on user settings, the system and device, and respects manual stop.

The Liquid Glass style labels describe visual references used in this comparison, not Apple certification, iOS compatibility or rendering-performance rankings. No matching specific style found does not mean there are no glass effects. The license row lists the main repository LICENSE first, followed by verified separate API/component licenses; it is not an exhaustive dependency inventory. Consult each project’s actual licenses and NOTICE.

| Feature | [**MonetSU**](https://github.com/monetcarlos2026/MonetSU) | Shizuku | Shi\*\*ku N\*\*t | Xhi\*\*ku | Shi\*\*ku P\*\*s | St\*\*ar | Om\*\*Shi\*\*ku | Nig\*\*zuku | She\*\*ry | Shi\*\*kuX |
| --- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| Liquid Glass style (visual reference) | **iOS 27.4** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | **iOS 26** |
| Co-installation and independent use with stock Shizuku (see note) | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| [Native MonetSU authorization API](#monetsu-api-guide) (`com.monetcarlos.monetsu`) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Super Monet external plugin (official tool integration entry) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Real-time Liquid Glass manager UI | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✅ |
| HDR highlights and option backgrounds (supported devices) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Fully localized interface languages | <img src="docs/badges/languages-monetsu.svg" alt="12" height="24"> | <img src="docs/badges/languages-shizuku.svg" alt="21" height="24"> | **7** | **1** | **1** | **2** | **1** | **5** | **1** | **1** |
| Wireless debugging / USB ADB / Root | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Shizuku API compatibility | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Project-specific authorization API beyond stock | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✅ | ✕ | ✅ | ✕ | ✅ |
| Separate Shizuku package compatibility plugin | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✅ |
| Dhizuku API / device owner | **◐** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ |
| Boot startup / watchdog | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ◐ | ✅ | ✅ | ✅ |
| Authorized local TCP / offline startup | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Offline restart of authorization service (same boot, prior authorization) | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ |
| In-app manual pairing + mDNS | **✅** | ✅ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| Opt-in accessibility pairing | **✅** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ✅ | ✕ | ✅ |
| Root-to-Shell downgrade | **✅** | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ | ◐ |
| Legacy rish compatibility mode | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ◐ |
| ADB ZIP modules | **✅** | ✕ | ✅ | ✅ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| App freeze / restore | **✅** | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✕ | ◐ | ✅ |
| Android app permission management | **✅** | ✕ | ✅ | ◐ | ✅ | ◐ | ✅ | ✕ | ✅ | ✅ |
| Per-app firewall | **✅** | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| Built-in terminal | **✅** | ✕ | ✅ | ✅ | ✅ | ✅ | ✅ | ✕ | ✅ | ✅ |
| System logs / diagnostics | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Automation intents | **✅** | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| Biometric authorization protection | **✅ ★** | ✕ | ✅ | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ◐ |
| Caesar Mode: authorized offline routes | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Official NFC/NDEF read and write | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Charging-limit settings / bypass guidance | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ✕ | ✅ | ✕ | ✕ | ✕ |
| LSPosed (LSP) assisted startup mode (existing Root authorization required) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Scene / Brevent independent ADB activation | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ |
| Termux integration + rish UID 2000 | **✅ ★** | ◐ | ✕ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Restore defaults while retaining authorizations | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Launcher long-press shortcuts | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ◐ | ◐ | ✕ | ◐ | ✕ |
| Launcher icon themes / custom photo shortcut | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ |
| Separate custom Shell / ADB command presets | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| Full-screen terminal output with session retained | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ◐ |
| Local system info (kernel / SELinux / Seccomp) | **✅** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Power controls (reboot / Recovery / Fastboot / shutdown / screen off) | **✅ ★** | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ | ✕ | ◐ |
| Wi-Fi / hotspot concurrency check and settings guidance | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✕ |
| Accessibility service management / authorized recovery | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ✅ | ◐ |
| Master switch for automatic and manual update checks | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| ADB module safe / custom / full-access modes | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Live logs / local snapshots / separate crash logs | **✅ ★** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Root startup fallback to authorized wireless ADB | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Optional fixed / random TCP port after authorization | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ | ◐ | ◐ |
| In-app MonetSU API integration tutorial | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Android CI | **✅** | ⚠ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ⚠ |
| Security CodeQL | **✅** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Android quality and supply chain | **✅** | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Verify official release APK | **✅** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Open-source licenses (main project / separate components) | **Apache-2.0**<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT<br>LGPL-3.0 | MPL-2.0 | GPL-3.0<br>MIT<br>Apache-2.0 | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT |

CI comparison uses each project’s latest completed relevant public GitHub Actions runs on its default branch and workflow configuration, checked 2026-12-30 (Los Angeles, California, USA time, PST, UTC−8); commits and environments differ. ✅ records a relevant passing check; ◐ means partial coverage, configuration without a confirmed equivalent pass, or skipped steps; ⚠ means the latest relevant completed public run failed; ✕ means no equivalent public workflow was found, not a judgment of quality or safety. Full quality/supply-chain coverage means Android Lint, resolved SBOM and secret-leak checks. Full official APK verification means re-downloading the published APK and checking signature, package and SHA-256, not merely building, signing or prerelease smoke-testing.


Coexistence: native MonetSU and stock Shizuku maintain separate authorization records; Super Monet 2.2.23+ can connect to both. Do not install the stock app and a same-package compatibility stub together. ◐ indicates documented co-installation, isolated packages or a workaround, but independent stable dual-service use is not verified. All projects remain subject to client and device constraints.

Counts reflect 100% coverage of translatable default Android resources in the main manager module (including the default language; separate Chinese scripts; regional variants counted once; excluding brand names, non-translatable items and internal configuration values). Partial translations and README languages are excluded; resource coverage does not certify translation quality or on-device UI testing.

Source snapshots (table column order): `v58.27.0101` · `b844bc4` · `32e79c1` · `6ee720e` · `7dc2289` · `bf1e06b` · `8eebdd2` · `10b2a46` · `b828865` · `b17f8c1` · 2026-12-30

✅ Verified support · ◐ Verified related or partial implementation · ✕ No built-in implementation found in the reviewed public source and documentation, or explicitly absent/inapplicable (not a claim about future versions).

★ MonetSU-specific implementation or integration (not a claim that no other project has similar functionality; existing open-source licenses remain unchanged)

MonetSU combines a native API, dual compatibility plugins, Caesar Mode, optional legacy rish, NFC, charging settings, independent ADB activation, Termux, an optional LSPosed helper and Liquid Glass GPU fallbacks. Charging is guidance/native settings only; Caesar Mode and LSPosed confer no new privileges or bypass Android authorization. See [feature boundaries](docs/startup-enhancements-preview.md), [charging tools](docs/charging-tools.md) and [LSPosed](docs/lsposed-helper.md).

<a name="monetsu-startup-guide"></a>

## Advanced startup, authorization and terminal guide

- **Boot startup mode** — Wireless boot startup and wireless restoration are defaults only where no explicit choices exist. If boot startup was missed, opening the app can make one guarded recovery attempt once existing authorization, unlock and network requirements are met. Automatic startup is not guaranteed on every device. When enabled, restore previously enabled, paired wireless debugging after Wi-Fi reconnects while MonetSU is running, or when you manually start wireless ADB. Requires device settings permission; Android pairing and network approvals still apply.
- **Manual pairing** — If the notification is unavailable, use manual pairing inside MonetSU. Enter the six-digit pairing code and pairing port shown by Android. This port is not the wireless connection port.
- **Assisted wireless pairing** — Off by default. Only after you tap the assisted pairing button, accessibility reads the visible six-digit ADB pairing code and matching port from Android Settings once. The code is not saved or shared
- **Legacy TCP startup (Huawei / HONOR)** — For devices without wireless debugging. Connect to an already enabled local TCP port (usually 5555). If it is closed, enable it using authorized USB ADB or the device settings first. Non-TLS ADB may be exposed to the network; use a trusted network. No port is opened automatically. Find only an already listening, authorized local non-TLS TCP port. A configured port is not proof of a listener. Native Android wireless debugging uses TLS; some native HarmonyOS systems use HDC instead of ADB. Do not open a TCP port on an untrusted network.
- **Detect authorized local TCP ports** — Check only known ports on this device with the existing ADB key. No LAN scan, new listener or pairing bypass
- **Start wireless ADB as Root** — Off by default. On a manual authenticated wireless start, try authorized su, otherwise use Shell. Boot, recovery and offline starts are unchanged. Root privilege drop takes priority.
- **Enable TCP after wireless startup** — Off by default. After a successful manual wireless ADB startup, enable the configured fixed or random TCP port. Turning this off only prevents future activation; use the existing close action to close the listener.
- **Execution identity** — Commands run as ADB Shell (UID 2000). Root commands run as UID 0. Use only trusted commands. Start MonetSU with Root before running commands as Root. Root mode supports adb shell commands only. Use ADB mode for adb devices and adb get-state.
- **Saved commands** — Up to 50 commands can be saved. Saved on this device, never run automatically Module access defaults to Safe mode; choose another mode only for trusted modules. Saved terminal commands stay on this device and run only after explicit confirmation; they do not run at boot. Scene and Brevent need their own independent ADB service on supported signed versions. Start MonetSU with Shell UID 2000, open ADB command activation in Settings and choose the supported app. Auto-activation applies on the next MonetSU service start.
- **Termux** — External commands run in the installed Termux app, not in MonetSU or Root. Run only trusted commands. MonetSU does not save output; Termux may keep its own logs. Requires official Termux 0.109 or newer. In Termux, set allow-external-apps=true in ~/.termux/termux.properties and grant MonetSU permission to run commands in Termux in Android settings. Revoke both when no longer needed. Export the current unmodified rish and rish_monetsu.dex and copy both into Termux private home. Leave PKG unchanged for this integration. Start MonetSU as Shell UID 2000 and authorize Termux when prompted. This runs Android Shell, not Termux packages.
- **Default to Termux rish (UID 2000)** — Off · Select the authorized rish Shell in new Termux command sessions. Commands still require an explicit Run action, an active UID 2000 service and granted Termux permission. Normal Termux mode remains available.
- **First-use help** — Preset commands wrap, and expanded output supports continued input. First-use help is dismissible and available in Settings; Restore defaults is near the bottom of Settings and requires confirmation.
- **Restore defaults** — Restore appearance, navigation, language, updates and general defaults, including the default wireless boot and reconnect options subject to existing permissions and safeguards. Launcher icon, graphics compatibility, security settings, ADB pairing, app authorizations, modules, logs, saved commands and the running service are kept
- **Dhizuku** — This app can hide, suspend and restore eligible apps through MonetSU’s Android owner role. Always allow remembers access for this installed app until revoked
- **Gender personalization** — Male, female or not set (not set is not a gender option).

[Startup / ADB](docs/startup-recovery.md) · [Terminal / Termux](docs/terminal-guide.md) · [Changelog](CHANGELOG.md) · [Support](SUPPORT.md)

Releases are generally infrequent and driven by user-reported issues, reasonable suggestions or necessary security maintenance. Include app/OS versions, device model, reproduction conditions and steps, screenshots, recordings or redacted logs. Public issue numbers and reporters correspond to changelog entries.

## Guides for Special App Requirements

### Apps that recognize only Shizuku

Some third-party apps check only the original Shizuku package name, `moe.shizuku.privileged.api`, and may report Shizuku as missing or unavailable even while MonetSU is running.

1. Open MonetSU → Settings → Compatibility plugins → Shizuku compatibility plugin. Install the plugin using the Android installation prompt.
2. Confirm the plugin is marked as installed; the compatibility stub is then active without starting a separate Shizuku service.
3. Start MonetSU, reopen the target app, request authorization, and approve it in MonetSU.

The stub provides package-name recognition only; MonetSU manages permissions independently. Resolve any conflict with the original Shizuku app or another stub using the same package name first. Native MonetSU clients do not need the stub.

### Apps requiring an independent ADB service

Some apps must start their own ADB service rather than rely solely on MonetSU / Shizuku API authorization. Supported builds of Scene (`com.omarea.vtools`) and Brevent (`me.piebridge.brevent`) are currently integrated.

1. Install the target app. Start MonetSU using wireless debugging or computer ADB; verify ADB mode and UID 2000 on the home screen.
2. Go to Settings → ADB command activation, enter the full package name, and tap Start.
3. Wait for the independent ADB service running message and open the target app to verify its service status.
4. To stop it, select the app in App authorization, open its management menu, and choose to stop the independent ADB service.

Only integrated, signature-verified builds in the primary Android user are supported. Arbitrary packages and direct activation in Root mode are not supported. If activation is unsupported, follow the target app's official instructions. Reactivation may be necessary after a device reboot or service shutdown.

## Core Features and Improvements

### App Authorization and Developer Interfaces

- **Per-app authorization.** Choose Always allow, Allow this time only, or Deny for each request. Filter apps, inspect their authorization status, revoke multiple authorizations, and view recent connections and permission requests in the authorization diagnostics.
- **Client integration.** Apps can use the MonetSU API to check and request permissions, listen for authorization results, and bind user services. Once the service is running, it can deliver a Binder to clients that declare a compatible provider; the clients can then use the service after receiving authorization.
- **Shizuku compatibility plugin.** An optional bundled plugin supports some clients that depend on Shizuku's package name. Install or uninstall it from Settings, with warnings about conflicts with the original Shizuku app.
- **Dhizuku compatibility plugin.** An optional bundled plugin supports some clients that depend on Dhizuku interfaces, with installation, uninstallation, and conflict warnings.
- **Identity verification.** Protect sensitive operations such as app authorization and service controls using fingerprints, supported face authentication, or the device's screen-lock credentials. Screen-lock credentials can be preferred; normal access to the app remains available.

### Service Startup, Recovery and Privilege Reduction

- **Multiple startup methods.** Start through computer ADB, wireless debugging, Root, or an already authorized local TCP connection. Wireless debugging supports automatic port discovery, manual connection-port entry, and automatic startup after the Android pairing code is confirmed.
- **Offline startup without Wi-Fi.** After a successful authorized wireless-debugging startup, prepare offline startup for the current boot session so the service can be stopped and restarted after Wi-Fi is disconnected.
- **ADB TCP mode.** Supports fixed and randomly selected ports, discovery of already authorized local ports, and optional persistent TCP configuration using Root. Existing ADB authorization is required, and this mode is disabled by default. Non-TLS listeners may be accessible over the local network; use them only on trusted networks.
- **Startup after reboot.** Choose from boot broadcasts, Root, wireless debugging, offline-startup preparation, or an authorized TCP connection that remains available. Supported methods depend on the device's system and existing authorization.
- **Automatic recovery and process monitoring.** Perform a limited number of recovery attempts after unexpected service failures or stalls, with service-stop notifications, persistent status notifications, and status refresh on resume. Manual stops and system restrictions are respected.
- **Startup and background settings.** Optionally enable USB debugging at startup when the necessary permission has been granted, request exemption from battery optimization, follow manufacturer-specific autostart guidance, and keep the screen on during startup. Several major device brands are recognized, with manual guidance when the manufacturer's settings entry is unavailable.
- **Huawei compatibility startup.** Intended primarily for Huawei devices that still support Android apps and ADB (not native-only HarmonyOS). It connects only to local ADB services already authorized for MonetSU and does not bypass system security restrictions.
- **Root privilege reduction.** Enable privilege reduction to run the service under the Shell identity after starting it with existing Root access.

### App Management and Extended Tools

- **App firewall.** Provides additional controls for secure device management.
- **App permission manager.** Manage individual or multiple app permissions.
- **Freeze and restore without Root.** With the ADB service running, filter user apps, system apps, and frozen apps, then freeze or restore them individually or in batches. Freezing requires additional confirmation.
- **Independent ADB activation.** Start the independent ADB services of supported apps by package name from MonetSU, and inspect their status or stop them from the authorization screen.
- **Terminal and system logs.** Built-in Shell tools, rish and runtime-file export, live logs, startup diagnostics, keyword search, source and severity filters, recordings, snapshots, export, sharing, and crash logs.
- **ADB plugin management.** Import ZIP packages, inspect scripts and their output, start or stop plugins, and uninstall them. Choose Safe, Custom, or Full access for module permissions, configure Action confirmations, and optionally let manually started modules continue briefly in the background. No WebUI Shell bridge or automatic tasks are provided.
- **Wi-Fi hotspot sharing.** Check Wi-Fi and hotspot concurrency support, Wi-Fi connectivity, and hotspot status, and open Android's hotspot settings. The actual upstream network is selected by Android.
- **Super tools.** Open the installed Super Monet app from the home screen.
- **Automation intents.** Control the MonetSU service through Tasker, MacroDroid, or ADB.
- **Accessibility manager.** Search accessibility services and inspect their status. Enable or disable them through authorized ADB or Root when allowed by system policy, and configure monitoring and recovery after reboot for already authorized services.
- **Device owner management.** Check device owner status and follow removal guidance, with support for the Dhizuku compatibility plugin.

### Interface and Project Structure

- **Liquid Glass interactions.** Uses Super Monet's liquid glass components with redesigned startup guidance and authorization screens. Supports HDR glass highlights and HDR option backgrounds on Android 14 or later with an HDR-capable display.
- **Personalization.** Customize bottom navigation items, choose light mode, dark mode, or the system theme, and optionally hide MonetSU from recent apps.
- **Settings search and consistent interactions.** Find settings by name or description. Search fields and list press feedback follow a consistent visual style. Dialog titles and bottom action buttons remain fixed while the content scrolls independently.
- **Multilingual interface.** Supports 12 interface languages, with automatic system-language selection or manual switching, and right-to-left layouts for Arabic and Uyghur.
- **Modular architecture.** The manager, server and client API are organized into separate modules. The project is primarily written in Kotlin and Java, with C++, C, AIDL, CMake and Shell components. Startup includes connection retries, recovery strategies, and diagnostic records.

## How it works and troubleshooting

### Root startup and privilege reduction

- **Enable:** On a rooted device, open Settings, search for “Drop Root privileges”, enable it (off by default), then stop the service and select Root startup. Approve the request in your Root manager
- **How it works:** The authorized Root starter launches `libmonetsu.so`. Before launching the server, it switches its UID and GID to 2000 (Shell), drops supplementary groups, prevents privilege escalation and checks that no Linux capabilities remain. If the checks fail, startup stops rather than silently running as Root
- **Important:** Normal Root mode uses UID 0; ADB mode already uses UID 2000. Privilege reduction only affects Root startup, does not root your device, and removes Root-only capabilities. SELinux and Android restrictions still apply. If an operation needs Root, Shell mode cannot provide it

### Shizuku and Dhizuku compatibility

- **How it works:** Once the service starts, it delivers an Android Binder to a compatible client Provider (`.monetsu` or `.shizuku`). It checks the calling app's identity; the user authorizes the client in MonetSU before privileged calls are accepted. Authorization is separate from Shizuku
- **Enable and use:** Many Shizuku API clients work through the built-in protocol compatibility. If a client checks for the original package name, install the optional Shizuku compatibility plugin in Settings → Compatibility plugins. Start MonetSU and reopen the client to request authorization. The plugin only supplies package recognition; it is not a second Shizuku server. The original app and its same-package plugin cannot coexist
- **Dhizuku:** Available from 44.26.1224. The optional plugin provides package recognition, but the compatibility service requires MonetSU to already be an Android device/profile owner, the active administrator, and the compatibility service to be enabled. Explicitly authorized clients can hide, suspend or restore eligible apps only. It is not full Dhizuku API support, does not grant ownership by itself, and does not replace Root or ADB. Read the device-owner removal guidance before configuring ownership; the original Dhizuku and its plugin cannot coexist

### Supported core APIs

The native `MonetSU` API and Shizuku-compatible Binder protocol expose the following capabilities (server API 13, patch 6). See [native API source](api/api/src/main/java/com/monetcarlos/monetsu/MonetSU.java) and the developer integration guide below

| API | Purpose |
| --- | --- |
| `pingBinder()`, `getVersion()`, `getServerPatchVersion()`, `getUid()` | Connection, version and service identity |
| `addBinderReceivedListenerSticky()`, `addBinderDeadListener()` | Connection and disconnection callbacks |
| `checkSelfPermission()`, `requestPermission()`, `shouldShowRequestPermissionRationale()`, `addRequestPermissionResultListener()` | User authorization and result handling |
| `bindUserService()`, `peekUserService()`, `unbindUserService()` | Manage a client UserService |
| `transactRemote()`, `MonetSUBinderWrapper`, `checkRemotePermission()` | Authorized system Binder calls and service permission checks |

The old `newProcess()` endpoint remains for legacy protocol compatibility, but the method is private in the native SDK. Use the public UserService interfaces for new integrations. Receiving a Binder is not permission; check authorization and handle denial, expiry and disconnects. Device policy, service identity and Android version determine which system calls actually work

### Offline startup, boot and recovery

- Offline startup prepares an authorized local helper after successful wireless startup. It can restart the service without Wi-Fi in the same boot session while the helper remains available. It does not bypass initial ADB pairing, and restarting the device or upgrading the app may invalidate it
- Boot startup with wireless debugging or warm-up needs first unlock, Wi-Fi and existing pairing. Root mode needs an existing Root grant. Authenticated TCP boot reconnects only to a previously authorized local listener retained by Android; it does not open a new listener. Traditional non-TLS TCP is optional and may expose an ADB port to the network
- Automatic recovery and process monitoring retry unexpected service failures up to three times. Manual stops pause recovery. Manufacturer background restrictions and system force-stop can prevent recovery

### Common problems

- **Client says service not running:** Check MonetSU's home status, reopen the client and request authorization; install the appropriate compatibility plugin only if needed. Check whether another manager is competing for the same client and whether the client uses a different API
- **Wireless/Root startup fails:** Check Android wireless debugging, pairing, local network access (Android 17+), or the Root manager's approval. If offline startup is unavailable, start once again through authorized wireless debugging; if using a computer, copy the current startup command from MonetSU
- **Authorization dialog absent or operation fails:** Check the app's authorization status, manual-authorization-only mode and service identity. Do not disable system security to force a grant. For recurring failures, use System Logs → startup and recovery diagnostics, and include MonetSU version, Android version, device brand, startup mode and relevant errors when reporting an issue

<a name="monetsu-api-guide"></a>

## Developer Guide: MonetSU Authorization

[Buildable native API client sample (Java)](examples/native-api-client/README.md)

If you are developing an ADB utility, app manager, or other Android app, you can integrate MonetSU's independent authorization API. **The user first starts the ADB or Root service in MonetSU, then explicitly approves your app's authorization request.** Your app may then use the appropriate APIs within the service's permitted privileges, without launching a separate ADB service.

### 1. Import the API source modules

The client API is in [api/](api) and requires four Android Library modules: `aidl`, `shared`, `api`, and `provider`. The Maven coordinates have been verified through local builds and an independent client. Use them remotely only once the corresponding official SDK version is published and its downloads verified; see the [native SDK guide](sdk/native-api/README.md). For source integration, we recommend pinning a release tag for reproducible builds and retaining the [API license](api/LICENSE) and [NOTICE](NOTICE) attribution.

For example, run this from the root of your own Android project to use version 60.27.0101:

```sh
git clone --depth 1 --branch v60.27.0101 https://github.com/monetcarlos2026/MonetSU.git vendor/MonetSU
```

Add the following to your project's Groovy `settings.gradle`, preserving its existing configuration:

```groovy
def monetApi = file('vendor/MonetSU/api')
['aidl', 'shared', 'api', 'provider'].each { name ->
    include(":$name")
    project(":$name").projectDir = new File(monetApi, name)
}
```

In the root `build.gradle`, make sure the Android Library plugin is registered and configure the SDK for these source modules. This example uses `examples/native-api-client`'s AGP 8.11.1, JDK 21, and Android SDK 36:

```groovy
plugins {
    id 'com.android.library' version '8.11.1' apply false
}

subprojects {
    plugins.withId('com.android.library') {
        if (project.name in ['aidl', 'shared', 'api', 'provider']) {
            android {
                compileSdk 36
                defaultConfig { minSdk 31 }
            }
        }
    }
}
```

If your project already declares the Android Library plugin, use the AGP version consistent with your app module rather than declaring it twice. Make sure the dependency repositories include `google()` and `mavenCentral()` and that your app module supports Android 12 (API 31) or later. The four module names must match the upstream source dependencies such as `project(':api')`; consistently adjust references if your project already has modules with those names.

In your app module's `build.gradle`, add:

```groovy
dependencies {
    implementation project(':api')
    implementation project(':provider')
}
```

### 2. Declare the permission and dedicated Provider

Merge the following into your app's `AndroidManifest.xml`. This uses MonetSU's dedicated `.monetsu` Provider authority for a single-process client. Do not copy another app's package name or remove Provider access protection.

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="moe.shizuku.manager.permission.API_V23" />

    <queries>
        <package android:name="com.monetcarlos.monetsu" />
    </queries>

    <application>
        <provider
            android:name="com.monetcarlos.monetsu.MonetSUProvider"
            android:authorities="${applicationId}.monetsu"
            android:exported="true"
            android:multiprocess="false"
            android:permission="android.permission.INTERACT_ACROSS_USERS_FULL" />

        <activity
            android:name=".MonetSUAuthorizationActivity"
            android:exported="false" />
    </application>
</manifest>
```

- `moe.shizuku.manager.permission.API_V23` is a client identification marker for the current compatible protocol. Declaring it does not grant ADB or Root privileges; the user still authorizes your app in MonetSU.
- `android.permission.INTERACT_ACROSS_USERS_FULL` protects the Provider. Do not remove it or replace it with a permission available to ordinary apps. Keep `exported="true"` and `multiprocess="false"` so the authorized service can deliver its Binder.
- The `queries` entry is only for detecting whether MonetSU is installed on Android 11 or later. Broad package visibility is unnecessary.
- If you want MonetSU only, without automatic Sui initialization, call `MonetSUProvider.disableAutomaticSuiInitialization()` in the static initialization of your existing `Application` class, before the Provider is created.
- The current built-in cross-process Binder-request helper still uses the `.shizuku` authority, so this native integration example is single-process. Existing Shizuku API clients may keep their protected `.shizuku` Provider for compatibility; do not assume authorization is shared between the two managers.

### 3. Request authorization and handle the result (Java)

Import `com.monetcarlos.monetsu.MonetSU` and register `addBinderReceivedListenerSticky`, `addBinderDeadListener`, and `addRequestPermissionResultListener` for the screen's lifecycle. Wait for the Binder-received callback before enabling the user's Request authorization button. The core logic for a button press is:

```java
// Only on a user-initiated action, after the Binder-received callback.
if (MonetSU.pingBinder()) {
    if (MonetSU.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
        // Authorized: you may use the appropriate API within its permissions.
    } else if (!MonetSU.shouldShowRequestPermissionRationale()) {
        MonetSU.requestPermission(1001);
    }
}
```

The registered `OnRequestPermissionResultListener` receives the result. Match the same `requestCode` and continue authorized functionality only when the result is `PackageManager.PERMISSION_GRANTED`. Handle denial, one-time authorization expiring, and Binder disconnects without automatically repeating requests.

The complete [MonetSUAuthorizationActivity.java](docs/developer/MonetSUAuthorizationActivity.java) example includes a request button, Binder listeners, an authorization callback, status display, exception handling, and listener removal during lifecycle cleanup. Copy the example into your own app source, update its Java package and the Activity name in the manifest to match your project, and open that Activity from your app's UI. For debugging, the example reads the service UID only after authorization; it does not execute Shell commands.

### 4. Verify your integration

1. On Android 12 (API 31) or later, install the latest MonetSU and start its service using user-authorized ADB or Root.
2. Install and open your integrated app, wait for the Binder connection, and tap Request authorization. Verify the app name and package in MonetSU's authorization dialog.
3. After granting authorization, the example displays the service UID: typically 2000 for ADB/Shell and 0 for Root. Root startup with privilege reduction may also run as Shell.
4. Test denial, service shutdown, revocation, and service restart. Stop related operations as soon as authorization is unavailable, and do not treat merely receiving a Binder as authorization.
5. When using an authorized API, evaluate availability based on the service identity, system permissions, device policy, and API version. Do not bypass MonetSU's authorization flow or expose high-privilege operations through unprotected public interfaces.

Existing Shizuku clients may use MonetSU's compatibility support. Some clients that depend on Shizuku's original package name may also need the optional Shizuku compatibility plugin. For a new native MonetSU client, use the independent API integration above.

## Usage

1. Install and open MonetSU, then choose a startup method. For computer startup, copy the current device's command from the computer startup screen, enable USB debugging, and run the command on an authorized computer. The installation path may change after an update, so copy the command again after upgrading.
2. Recommended without Root. Turn on developer options and wireless debugging, pair once through the system, then start MonetSU. For boot startup, select Wireless debugging auto-start and grant the indicated secure settings permission if needed. First unlock and trusted Wi-Fi are still required. Allow local network access to discover the Android wireless debugging service; Root and computer startup do not require this If the notification is unavailable, use manual pairing inside MonetSU. Enter the six-digit pairing code and pairing port shown by Android. This port is not the wireless connection port.

   When offline startup is enabled, one successful wireless-debugging startup prepares offline startup for the current boot session. After stopping the service and disconnecting Wi-Fi, tap Offline startup on the home screen to restart it. A reboot or MonetSU update may invalidate the preparation; repeat an authorized startup as required by your device. An already authorized TCP connection is an optional alternative.
3. Request access from an app that needs the service, then verify its name and package name before granting authorization. Authorization allows the app to use the service's ADB or Root privileges. Revoking authorization stops the affected app and its remote services, so save your work first.
4. Configure startup after reboot, automatic recovery, and process monitoring in Settings. Wireless preparation requires existing pairing and Wi-Fi after the first unlock. Root and authorized TCP startup require the corresponding authorization or an available connection. Automatic recovery and process monitoring are enabled by default. Manually stopping the service pauses automatic recovery for the current boot session; starting it manually allows recovery again. Use the battery optimization exemption and manufacturer's autostart guidance to manage background restrictions.
5. Super tools opens the installed Super Monet app. If it is not installed, MonetSU requests to open the [Gitee releases page](https://gitee.com/monetcarlos/super-monet-catalog/releases) in the browser so you can choose a version to download.
6. Terminal tools exports `rish` and `rish_monetsu.dex` to a selected folder without overwriting existing files of the same name.
7. Wi-Fi hotspot sharing checks device concurrency support and opens Android's hotspot settings. Android chooses the upstream network. To avoid mobile data charges, turn off mobile data for all SIM cards before enabling the hotspot, and turn off the hotspot if Wi-Fi disconnects.

## Logs

System Logs provides Live, Record, and Saved views. It displays only MonetSU application logs, service logs, and startup and recovery diagnostics. Search by keyword, filter by source or severity (information, warning, or error), refresh, save snapshots, export, share, or clear logs. Choose a retention period of 1, 3, or 7 days. Recording runs only while the page is visible and stops after at most 5 minutes or when the capacity limit is reached. Local snapshots are stored in the app's private directory. Previously recorded logs remain available even when the service is disconnected. The live runtime logs setting can disable the associated recording, while Crash logs lets you view, export, share, or clear the latest app crash report.

## Compatibility

MonetSU preserves the Binder interfaces, serialized types, parameter keys, and client provider conventions needed by Shizuku clients, while maintaining its own authorization records and management tools. Original permission names declared in client manifests are used to identify clients, but accessing the service still requires authorization in MonetSU.

Dhizuku compatibility was added in **MonetSU 44.26.1224** and later versions. The optional Dhizuku compatibility plugin in Settings supports some clients that depend on Dhizuku interfaces.

Super Monet 2.2.23 and later, together with MonetSU 27.0.2 or later, can connect to MonetSU and Shizuku simultaneously and request authorization from each separately. For other clients that only expose a Shizuku interface, running just one service is recommended. Clients may continue to display the original service name. Clients that enforce upstream signature checks or system runtime permissions may still be restricted.

The home screen shows the Android version, the service's execution identity, and the compatible Shizuku API version. Available interface languages are Simplified Chinese, Traditional Chinese, Tibetan (བོད་སྐད།), English, Turkish (Türkçe), Arabic (العربية), Indonesian (Bahasa Indonesia), Russian (Русский), Japanese (日本語), Korean (한국어), Uyghur (ئۇيغۇرچە), and Hindi (हिन्दी). The app can also follow the system language.

## Build

Use JDK 21, Android SDK 36 and 37, Build Tools 36.0.0, NDK 29.0.14206865, and CMake 3.31.6. Set `ANDROID_HOME` or the local `sdk.dir`, then run the following command from the repository root.

```sh
./gradlew :manager:assembleRelease
```

The unsigned APK is located in `manager/build/outputs/apk/release/`. Sign it locally with the Android SDK's apksigner. For a debug build, run `./gradlew :manager:assembleDebug` separately. Both build types share the rish generation path, so build them separately.

To bundle the Shizuku compatibility plugin in a release, provide the environment variables `MONETSU_SIGNING_STORE`, `MONETSU_SIGNING_PASSWORD`, and `MONETSU_SIGNING_ALIAS` (default: `monetcarlos`) before building. The app and plugins must use the same signing certificate.

## Contributing

Everyone is welcome to [fork the project](https://github.com/monetcarlos2026/MonetSU/fork) and add features, refine existing functionality, fix bugs, improve device compatibility, or contribute documentation and translations in their own branch. After making and testing your changes, please [submit a pull request (PR)](https://github.com/monetcarlos2026/MonetSU/pulls) to the official repository and describe the changes and test results. Let’s make MonetSU better together.

### Acknowledgements and references

Thanks to the following authors, projects, and communities for source code, components, feature ideas, and interaction design inspiration. This list is non-exhaustive and in no particular order.

- **Documented source, component, and API references**: [Shizuku](https://github.com/RikkaApps/Shizuku) · [Shizuku-API](https://github.com/RikkaApps/Shizuku-API) (RikkaApps / RikkaW) · [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) (Kyant) · [Glasmio](https://github.com/NEORUAA/Glasmio) (NEORUAA) · Super Monet · Kesu (Xavier-nai) · [LumaGlass](third_party/lumaglass/README.md) · [libxposed API](https://github.com/libxposed/api) / LSPosed
- **Feature and design inspiration and author acknowledgements**: Dhizuku · MT管理器 (MT Manager) · Xavierrr · PatrickAlex2019 · Weishu · [Shizuku Next](https://github.com/rushiranpise/Shizuku-Next) · [Shizuku Plus](https://github.com/thejaustin/ShizukuPlus) · Stellar · Shevery · [Nightzuku](https://github.com/kerneldroid/Nightzuku) · KernelSU · 冰箱 (Ice Box) · NFC模拟器 (NFC Emulator) · Dirty2ADB

This list is an acknowledgement and reference, not a claim that all listed projects’ code is reused, that their authors contributed to MonetSU, or that they authorize or endorse MonetSU. For actual code and dependencies, their applicable licenses, and attribution, see [NOTICE](NOTICE), [LICENSE](LICENSE), and the corresponding third-party license files.

## Sources and Licensing

MonetSU is independently developed and maintained by MonetCarlos, with its own native authorization API, service and authorization management system. It originated from the open-source code of [RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku/tree/b844bc491f1790c72328e1a8e5b2349f8978f0ea) and continues to evolve independently, incorporating an adapted [Shizuku-API](https://github.com/RikkaApps/Shizuku-API/tree/a27f6e4151ba7b39965ca47edb2bf0aeed7102e5) for compatibility with existing clients while retaining upstream attribution.

The Liquid Glass interface integrates relevant open-source components from Super Monet 2.2.22, [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass), [Glasmio](https://github.com/NEORUAA/Glasmio), [Kesu (Xavier-nai)](https://github.com/Xavier-nai/MonetSU/tree/409f9a4) and [LumaGlass](third_party/lumaglass/README.md), alongside MonetSU's own custom implementations. The main project uses [Apache-2.0](LICENSE), the API uses [MIT](api/LICENSE), and the two LumaGlass libraries and their library modifications use [MIT](third_party/lumaglass/LICENSE-MIT.txt). Other third-party components retain their applicable licenses; see [NOTICE](NOTICE) for sources, versions and licensing.

[official MonetSU GitHub repository](https://github.com/monetcarlos2026/MonetSU) · When redistributing source code or APKs, retain the attribution and source information in [NOTICE](NOTICE) relevant to the distributed material, in accordance with the applicable licenses.

### Use of the MonetSU Name

Under [Section 6 of the Apache-2.0 license](LICENSE), using the MonetSU project name as a third-party app brand requires separate permission from MonetCarlos.

- Without permission, third-party apps and derivative versions must not use `MonetSU`, `MonetSU+`, `MonetSU Plus`, `MonetSU Pro`, or other confusingly similar names as their branding, package names, application IDs, or parts of custom permission names.
- Reasonable references to MonetSU are permitted to identify the source, retain [NOTICE](NOTICE) attribution, or describe compatibility (for example, "Based on MonetSU" or "Compatible with MonetSU"). Clients may reference permissions defined by MonetSU in accordance with its published interface conventions.

### Derivative Versions and Original Author Attribution

- Forks, modified versions, merged versions, and repackaged builds must retain the original author name **MonetCarlos** and the [original MonetSU repository](https://github.com/monetcarlos2026/MonetSU). Retain both in the project's README and applicable distribution credits, together with the relevant [NOTICE](NOTICE) contents. Downstream projects may also credit their own maintainers and repositories.
- As a build and contribution convention of this repository, the first numeric segment of a derivative version is checked against the official major-version ceiling. For `60.27.0101`, the current ceiling is **60**: `60.x.x` conforms, whereas `61.x.x` exceeds it. The [build-time version check](gradle/version-policy.gradle) enforces this convention. It does not amend Apache-2.0, MIT or other applicable open-source licenses, or narrow the rights they grant.

When contributing to this repository or using AI tools to merge, modify, or package the project, follow [AGENTS.md](AGENTS.md). See [LICENSE](LICENSE) and the [API license](api/LICENSE) for the source code licensing terms.

## Academic citation

When referencing MonetSU in a paper, course report, thesis or other research, use the software citation metadata in [CITATION.cff](CITATION.cff). MonetCarlos authored the project, whose first official release was published on 21 December 2026. Record the exact version or commit used, the corresponding [official release](https://github.com/monetcarlos2026/MonetSU/releases), and the date accessed where required. GitHub’s Cite this repository provides BibTeX and APA formats.

## Development and community documentation

[CONTRIBUTING](CONTRIBUTING.md) · [CODE_OF_CONDUCT](CODE_OF_CONDUCT.md) · [SUPPORT](SUPPORT.md) · [CHANGELOG](CHANGELOG.md) · [ARCHITECTURE](ARCHITECTURE.md) · [TESTING](TESTING.md)

## ⭐ Star History

<a href="https://www.star-history.com/#monetcarlos2026/MonetSU&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date&amp;theme=dark">
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
    <img alt="MonetSU GitHub Star History" src="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
  </picture>
</a>
