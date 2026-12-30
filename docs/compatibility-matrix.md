# MonetSU 兼容性测试记录 / Compatibility testing record

[测试指南 / Testing guide](../TESTING.md) · [更新记录 / Release history](../CHANGELOG.md) · [提交反馈 / Report](../SUPPORT.md)

支持范围：Android 12（API 31）及以上。支持范围不等同于所有系统版本、厂商 ROM、权限身份和功能均已通过测试；以下只记录能追溯到版本与公开记录的结论

| 版本 / Version | 环境 / Environment | 验证内容 / Coverage | 结果 / Status |
| --- | --- | --- | --- |
| [58.27.0101 正式版 / stable release](https://github.com/monetcarlos2026/MonetSU/releases/tag/v58.27.0101) | Android 12 / API 31 模拟器 / emulator | 正式原签名 APK 冷启动、首页及设置页 / signed release cold launch, Home and Settings | 通过（2026-12-30 [发行说明](https://github.com/monetcarlos2026/MonetSU/releases/tag/v58.27.0101) 与留存 QA 截图）；仅上述场景，不代表 Android 12 真机或全部授权功能通过 |
| 58.27.0101 | Android 工程 / local build + CI（[6064259](https://github.com/monetcarlos2026/MonetSU/tree/606425934ce84ff8781bacc9fd5a43f4a560acee)） | 126 项工程单测 + 2 项辅助模块单测、Release、Lint（现有基线）、[Android CI](https://github.com/monetcarlos2026/MonetSU/actions/runs/52722577675)、[CodeQL](https://github.com/monetcarlos2026/MonetSU/actions/runs/52724632797)、[密钥扫描及供应链检查 / secret scanning and supply chain](https://github.com/monetcarlos2026/MonetSU/actions/runs/52724632714) | 通过 / Passed，来源为正式发行说明、留存测试报告及对应 CI 运行；自动化检查通过不等于无漏洞或真机功能通过 |
| 58.27.0101 | GitHub / Gitee 正式主 APK / published main APK | [双仓发行验证](https://github.com/monetcarlos2026/MonetSU/actions/runs/52724634207)：重新下载、SHA-256、签名、版本、包名及内置兼容插件 | 通过 / Passed，限该工作流的检查范围；不代表其他发行附件均经此工作流验证或设备功能通过 |
| 58.27.0101 | Android 12–16 / API 31–36 真机 / physical devices | 启动、配对、授权、兼容渲染及回归 / startup, pairing, authorization, fallback rendering | 待正式版真机专项验证 / Pending physical-device tests |
| 58.27.0101 | Xiaomi 18 Pro / HyperOS 4（Android 17） | 原签名覆盖更新、正常及兼容模式、重启后恢复原有授权 / update, rendering, authorization recovery | 待正式版专项复测 / Pending；57.x 的测试记录不自动适用于 58.x |
| 58.27.0101 | vivo / iQOO（含 V2509A / OriginOS 7，Android 17） | Android 13+ 正常模式新渲染、清透档、开关、三档触觉反馈；手动兼容模式独立 / normal and fallback rendering, switches, haptics | 待正式版真机专项验证 / Pending；同版本号本地预览 APK 与正式 APK 内容不同，不将预览版结果计作正式版通过 |
| 58.27.0101 | Redmi Note 10 Pro / Redmi Note、Nubia | 针对历史启动闪退、渲染问题做回归 / previous startup and rendering regressions | 待受影响型号真机复测 / Pending；不能由 API 31 模拟器结果推断受影响真机已修复 |
| 58.27.0101 | OPPO / ColorOS、Honor、Huawei / HarmonyOS、其他 OEM | 系统授权、启动、重连、额外系统限制 / authorization, startup, recovery, platform limits | 待对应真机验证 / Pending；原生 HarmonyOS 不保证提供 Android ADB |
| 58.27.0101 | 已合法授权的 Root、多用户、LSPosed 或 NFC 设备 / authorized Root, multi-user, LSPosed or NFC devices | 授权拒绝、撤销、隔离、可选辅助模块启动、真实 NDEF 标签读写 / denial, revocation, isolation, optional helper, actual tag I/O | 待专项真机验证 / Pending；辅助模块 2 项单测通过不等于真机 Root/LSPosed 成功 |
| 57.27.0101 | Android Debug / Release 工程 | 75 项 JVM 单测、12 语言完整性、Lint、构建 | 通过，据[发行说明](https://github.com/monetcarlos2026/MonetSU/releases/tag/v57.27.0101)；不是全部真机功能通过 |
| 57.27.0101 发行前测试包 | Xiaomi 18 Pro / Android 17 | 原签名覆盖安装；此前用户反馈重启后可手动离线启动，无需重新配对 | 安装和用户反馈已记录；无人干预开机恢复及完整视觉仍待实际验证 |
| 57.27.0101 | Huawei / HONOR / 原生 HarmonyOS 与卓易通、Root/TCP、其他 OEM | 手动配对、真实 RSA 认证、开机恢复、终端执行身份、视觉兼容 | 设备专项复测待补齐；不保证原生 HarmonyOS 提供 Android ADB |
| 54.27.0101 | Android 17 / API 37 模拟器 | 撤销通知权限后三次冷启动、独立日志入口 | 通过，据[发行说明](https://github.com/monetcarlos2026/MonetSU/releases/tag/v54.27.0101)；受影响真机仍需复测 |
| 54.27.0101 | Android 12–16（API 31+） | 授权、调试服务、不同系统限制、回归 | 待版本专项验证 / Pending |
| 54.27.0101 | Xiaomi / HyperOS | 玻璃正常模式、兼容模式、授权回归 | 待版本真机结果 / Pending |
| 54.27.0101 | vivo / iQOO、Nubia、Redmi Note | 玻璃渲染和启动稳定性 | 52.x 有[历史问题反馈](https://github.com/monetcarlos2026/MonetSU/releases/tag/v52.26.1229)，54.x 有针对性改进；新版实际机型验证仍待补齐 |
| 54.27.0101 | OPPO / ColorOS、Honor、其他 OEM | 调试、授权、玻璃、系统限制 | 待版本真机结果 / Pending |
| 54.27.0101 | 已合法授权的 Root 真机及多用户环境 | 拒绝、撤销、进程重启、跨用户权限隔离 | 待专项验证 / Pending |

历史版本中的测试不自动继承为新版通过，无法复现的报告不得标记已解决。请优先使用[最新正式版](https://github.com/monetcarlos2026/MonetSU/releases/latest)

### 58.27.0101 验证依据 / Evidence

正式 APK 与本地维护者留存发行文件的 SHA-256 一致（版本号 58.27.0101、versionCode 58270101），SHA-256 为 `12e46fbde79ef4277ade8d18195ae1f2bfe1ecdb360a72586671dac76ec42611`，与[正式发行说明](https://github.com/monetcarlos2026/MonetSU/releases/tag/v58.27.0101) 相符。维护者留存的测试报告（源提交 6064259）记录 128 项单测通过、0 项失败及 0 项跳过，其中包括独立辅助模块的 2 项测试。APK 签名与 SHA-256 校验、单元测试以及工作流通过均仅说明其各自验证范围；不代表外部设备或完整授权生命周期均已验证；2026-12-31（UTC+08:00）复核时无连接设备可重复测试

The archived release APK matches the SHA-256 recorded in the published release notes; archived unit-test reports for source commit 6064259 record 128 passing tests, including 2 for the separate helper. The Android 12 emulator smoke test is documented in those release notes. As of the 2026-12-31 review (UTC+08:00), no physical-device session was connected to repeat the checks. Archived results from earlier versions or different preview APKs are not treated as verification of the official 58.27.0101 release.

<details>
<summary>Android 12 / API 31 设置页 QA 存档 / Settings QA screenshot</summary>

<img src="screenshots/monetsu-58-api31-settings-qa.png" alt="Android 12 emulator Settings QA archived during MonetSU 58.27.0101 release preparation" width="320">

维护者留存的 Android 12 模拟器设置页截图，配合正式发行说明记录该轮测试的页面展示。截图仅证明所示界面，不单独证明 APK 签名、版本号、授权生命周期、vivo/iQOO 新渲染路径或真机测试结果

Archived Android 12 emulator Settings screenshot from the release-preparation QA. It shows the displayed UI only, not the APK certificate/version, authorization lifecycle, vivo/iQOO rendering, or physical-device behavior.

</details>

## 提交测试记录 / Submit evidence

记录测试日期、版本和提交、设备品牌与型号、Android/API、ROM 版本、真机或模拟器、服务身份（Shell/Root/降权）、具体操作、预期和实测、结果、复现频率及未覆盖项。仅在授权设备和可恢复测试环境进行。日志须脱敏，疑似漏洞[私密报告](https://github.com/monetcarlos2026/MonetSU/security/advisories/new)

Android 12+ is the supported range, not proof of tested coverage on every OS, OEM or privilege mode. This table distinguishes published Android 12 and Android 17 emulator results and scoped automated checks from pending device and security validation. Historical fixes do not certify the newest APK on all devices. Record actual versions, dates, device/OS/ROM, privilege mode, steps and outcome; redact logs and report suspected vulnerabilities privately.
