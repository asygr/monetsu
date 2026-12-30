# MonetSU 安全审计记录 · Security Audit Record

[审计入口 / Audit initiative](../SECURITY_AUDIT.md) · [安全政策 / Security policy](../SECURITY.md) · [已公开安全公告 / Published advisories](https://github.com/monetcarlos2026/MonetSU/security/advisories)

此记录区分计划、自动化扫描、人工审阅、修复与真实设备验证，只有可核验的结果才被标记为完成。尚无公开记录不能解释为没有漏洞

This record distinguishes planned checks, automated scans, manual reviews, remediation and device verification. Only evidenced results are marked complete. A lack of published findings is not proof of absence of vulnerabilities.

| 日期 / Date | 版本与范围 / Version & scope | 方法 / Method | 状态 / Status |
| --- | --- | --- | --- |
| 2026-12-29 | [54.27.0101](https://github.com/monetcarlos2026/MonetSU/releases/tag/v54.27.0101) 与当前公开源码 / current public source | 社区基线审计计划 / Community baseline review | 待完整人工审计及设备验证 / Full manual review and device validation pending |
| 2026-12-29 | [c922b88](https://github.com/monetcarlos2026/MonetSU/commit/c922b88821349620581984a519947b3104ccb98f) | [CodeQL Java/Kotlin + C/C++](https://github.com/monetcarlos2026/MonetSU/actions/runs/52472643492) | 两项扫描执行成功，告警需人工评估 / Both analyses completed successfully; findings require review |
| 2026-12-29 | [6aaa29c](https://github.com/monetcarlos2026/MonetSU/commit/6aaa29c32ce2a1745670e855ea5eaa444f37115a) | [供应链验证与 SBOM](https://github.com/monetcarlos2026/MonetSU/actions/runs/52474369541) | 203 个 Maven 组件已解析；依赖告警待私下评估。密钥扫描 1 个文档误报已复核 / 203 resolved components; dependency alerts pending private triage; one documentation false positive reviewed |
| 2026-12-29 | 54.27.0101 正式发行版 / stable release | [APK 双仓自动验证](https://github.com/monetcarlos2026/MonetSU/actions/runs/52474369527) | 包名、版本、原签名、校验和兼容存根均通过 / Identity, signer, checksums and stubs verified |
| 2026-12-30 | [58.27.0101](https://github.com/monetcarlos2026/MonetSU/releases/tag/v58.27.0101)（[6064259](https://github.com/monetcarlos2026/MonetSU/tree/606425934ce84ff8781bacc9fd5a43f4a560acee)） | [CodeQL Java/Kotlin + C/C++](https://github.com/monetcarlos2026/MonetSU/actions/runs/52724632797) · [供应链检查](https://github.com/monetcarlos2026/MonetSU/actions/runs/52724632714) | 自动化检查执行通过；扫描告警仍需人工核实 / Automated jobs passed; findings still require manual review |
| 2026-12-30 | 58.27.0101 正式主 APK / stable main APK | [GitHub/Gitee 双仓发行验证](https://github.com/monetcarlos2026/MonetSU/actions/runs/52724634207) | 主 APK 重新下载、包名、版本、官方签名、校验和、内置兼容存根通过；非所有发行附件或真机验证 / Main APK verified within workflow scope, not every asset or device behavior |


### 自动化结果 / Automated checks

- [GitHub Actions 安全扫描记录 / Security scan runs](https://github.com/monetcarlos2026/MonetSU/actions/workflows/security-codeql.yml)
- [Code scanning alerts（维护者可查看 / maintainer access）](https://github.com/monetcarlos2026/MonetSU/security/code-scanning)

### 后续记录规范 / Future record template

- 日期、正式版本、标签及实际审阅提交 / Date, stable version, tag and reviewed commit
- 审计类型、工具版本、覆盖范围、限制与未完成项 / Method, tool version, coverage, limitations and pending items
- 已修复且可公开的问题、修复提交/版本与复验结果 / Disclosed patched findings, fix commit/version and verification
- 经同意的贡献者署名 / Consenting contributor credit

避免记录未修复漏洞细节、密钥、用户资料或未经同意的研究员身份

Do not include unpatched vulnerability details, secrets, user data or reviewer identities without consent.
