# MonetSU 兼容性测试记录 / Compatibility testing record

[测试指南 / Testing guide](../TESTING.md) · [更新记录 / Release history](../CHANGELOG.md) · [提交反馈 / Report](../SUPPORT.md)

支持范围：Android 12（API 31）及以上。支持范围不等同于所有系统版本、厂商 ROM、权限身份和功能均已通过测试；以下只记录能追溯到版本与公开记录的结论

| 版本 / Version | 环境 / Environment | 验证内容 / Coverage | 结果 / Status |
| --- | --- | --- | --- |
| 58.27.0101 候选 | Android 12/API 31 模拟器 | 首次冷启动、首页、设置页，Android 13+ 库未调用 | 通过，未检测到新增崩溃；真实机型仍待持续反馈 |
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

## 提交测试记录 / Submit evidence

记录测试日期、版本和提交、设备品牌与型号、Android/API、ROM 版本、真机或模拟器、服务身份（Shell/Root/降权）、具体操作、预期和实测、结果、复现频率及未覆盖项。仅在授权设备和可恢复测试环境进行。日志须脱敏，疑似漏洞[私密报告](https://github.com/monetcarlos2026/MonetSU/security/advisories/new)

Android 12+ is the supported range, not proof of tested coverage on every OS, OEM or privilege mode. This table distinguishes the published Android 17 emulator result from pending device and security validation. Historical fixes do not certify the newest APK on all devices. Record actual versions, dates, device/OS/ROM, privilege mode, steps and outcome; redact logs and report suspected vulnerabilities privately.
