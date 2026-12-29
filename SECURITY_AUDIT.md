# MonetSU Open Security Initiative · MonetSU 开源安全计划

[English](#english) · [安全政策](SECURITY.md) · [安全建议](docs/security-recommendations.md) · [审计记录](docs/security-audit-log.md)

> 本计划是公开、自愿的安全研究与持续改进机制，不是商业漏洞赏金计划，也不代表项目已通过独立安全认证

## 如何参与免费社区安全审计

MonetSU 是免费发布、非营利的开源项目，欢迎 Android 安全研究员、学生、开发者及其他社区贡献者自愿审阅公开源码与官方发行版。参与者可自行选择审计范围、投入时间与参与方式；不要求任何人无偿劳动，不承诺奖金或其他报酬

- [公开源码](https://github.com/monetcarlos2026/MonetSU) · [Gitee 镜像](https://gitee.com/monetcarlos/monetsu)
- [最新正式发行版](https://github.com/monetcarlos2026/MonetSU/releases/latest)（记录实际版本、标签与提交）
- **[私密提交安全问题](https://github.com/monetcarlos2026/MonetSU/security/advisories/new)**：可能涉及漏洞的材料请走此入口
- [公开贡献 PR](https://github.com/monetcarlos2026/MonetSU/pulls) · [公开 Issues](https://github.com/monetcarlos2026/MonetSU/issues)：仅用于不泄露未修补漏洞的审计建议、文档和一般安全改进
- [协调披露与安全公告](https://github.com/monetcarlos2026/MonetSU/security/advisories)

## 建议审计范围

| 领域 | 重点审查 |
| --- | --- |
| ADB / Shell / Root | 不同运行身份的最小权限、授权与撤销、降权、调用者身份和权限边界 |
| 服务与 Binder / API | 未授权调用防护、跨用户隔离、客户端身份验证、安全状态与错误处理 |
| 无线调试和启动 | 配对、连接授权、密钥保护、后台启动与服务恢复 |
| 终端、插件与独立 ADB | 命令输入、参数校验、来源与签名验证、操作确认、权限隔离 |
| Android 组件 | Manifest 导出组件、Intent、Provider、Receiver、Service 和权限配置 |
| 隐私与敏感数据 | 日志、配置、存储、错误报告、敏感凭据与用户数据处理 |
| 更新及供应链 | 下载来源、APK 签名、SHA-256、构建依赖、CI 权限与发布流程 |
| 平台兼容性 | Android 12 及以上设备在拒绝、撤销、异常与服务重启时的安全行为 |

## 零预算安全检查计划

1. 以最新正式发行版和对应源码提交为基线，进行源码审阅、版本与权限边界检查
2. 使用 [GitHub CodeQL](https://docs.github.com/en/code-security/concepts/code-scanning/codeql/codeql-code-scanning) 和公开仓库的标准 GitHub Actions 运行器进行自动化静态分析；优先扫描构建覆盖的 Java、Kotlin 与 C/C++，记录未覆盖代码与失败情况
3. 使用 GitHub 免费公开仓库适用的 [Dependabot alerts](https://docs.github.com/en/code-security/concepts/supply-chain-security/dependabot-alerts) 和 [secret scanning](https://docs.github.com/en/code-security/how-tos/secure-your-secrets/detect-secret-leaks/enable-secret-scanning)（实际启用状态以仓库设置为准），人工复核新告警，绝不自动发布 APK
4. 以 [OWASP MASVS](https://mas.owasp.org/MASVS/) 和 [OWASP MASTG](https://mas.owasp.org/MASTG/) 为公开、免费的检查参考，对涉及高权限的功能补充人工测试和回归验证；不把适用的参考条目等同于认证
5. 对正式发行版重复检查，并在 [审计记录](docs/security-audit-log.md) 记录版本、方法、覆盖、限制和已协调公开的修复链接；未完成项保留待验证状态

## 报告与安全边界

仅在本人拥有或明确取得授权的隔离测试设备、模拟器和数据上开展研究；禁止影响真实用户、第三方服务或未经授权的设备，不得收集、外传真实凭据和个人数据。发现安全问题后停止超出必要范围的测试，通过私密入口提交最小、可复现且脱敏的证据，按 [SECURITY.md](SECURITY.md) 协调处理

维护者将尽力核验、分级和修复有效问题；处理时间取决于可复现性、严重程度和维护资源，不承诺固定响应或修复时限。经双方同意，可公开审计贡献者署名、审阅范围、已修复问题和验证记录；未修复漏洞细节、研究员身份及私人报告未经同意不得公开

自动扫描结果只是线索，不能证明不存在漏洞；社区代码审阅也不能替代独立专业审计、渗透测试或认证

---

## English

[Security policy](SECURITY.md#english) · [Security recommendations](docs/security-recommendations.md#english) · [Audit record](docs/security-audit-log.md)

MonetSU is a free, non-profit open-source project. This **voluntary community security initiative** welcomes Android security researchers, students and developers to review the public source and official releases. Participation is optional; no unpaid labor is required, and no bounty, compensation, independent audit certification or guaranteed remediation timeline is promised.

### Participate

- [Source on GitHub](https://github.com/monetcarlos2026/MonetSU) · [Gitee mirror](https://gitee.com/monetcarlos/monetsu)
- [Latest stable release](https://github.com/monetcarlos2026/MonetSU/releases/latest); identify the actual version, tag and commit reviewed.
- **[Report a potential vulnerability privately](https://github.com/monetcarlos2026/MonetSU/security/advisories/new)**, following the security policy.
- [Pull requests](https://github.com/monetcarlos2026/MonetSU/pulls) and [issues](https://github.com/monetcarlos2026/MonetSU/issues) are for non-sensitive improvements only.
- [Coordinated security advisories](https://github.com/monetcarlos2026/MonetSU/security/advisories)

### Suggested scope

Review privilege boundaries and least privilege for ADB, Shell and Root; authorization, revocation, caller identity and cross-user isolation for Binder and APIs; wireless pairing and key handling; service startup and recovery; command inputs, plugin provenance and signature checks, and independent ADB activation; exported Android components and IPC; privacy, logs and credentials; APK signing, checksums, build dependencies, CI permissions and update integrity; and safe behavior under errors on supported Android versions.

### Zero-budget review plan

- Establish a baseline for the latest stable release and reviewed source revision.
- Run [CodeQL](https://docs.github.com/en/code-security/concepts/code-scanning/codeql/codeql-code-scanning) on free standard public-repository runners; Java, Kotlin and C/C++ compiled by the selected build are the initial focus. Record gaps and failures.
- Use [Dependabot alerts](https://docs.github.com/en/code-security/concepts/supply-chain-security/dependabot-alerts) and [secret scanning](https://docs.github.com/en/code-security/how-tos/secure-your-secrets/detect-secret-leaks/enable-secret-scanning) where enabled and available free of charge. Review alerts manually; no automated publication of APKs.
- Supplement static analysis with applicable [OWASP MASVS](https://mas.owasp.org/MASVS/) and [MASTG](https://mas.owasp.org/MASTG/) checks and controlled regression testing.
- Repeat checks for stable releases and record reviewed versions, methods, scope, limitations and disclosed fixes in the [audit record](docs/security-audit-log.md).

### Responsible research and disclosure

Test only on isolated devices, emulators and data you own or have explicit authorization to use. Do not affect real users or unauthorized systems, collect private user data or disclose credentials. Privately report minimal reproducible, redacted evidence via the security advisory form. Follow [SECURITY.md](SECURITY.md#english) for triage and coordinated disclosure.

Maintainers aim to investigate and address confirmed issues according to evidence, risk and available resources. Reviewers may be credited and reviewed scope, patched findings and validation records shared only with appropriate consent. Do not publicly disclose unpatched vulnerabilities, private report contents or reviewer identities without agreement. Static scans and community reviews are not proof of security or substitutes for independent professional audits or certification.
