# 参与贡献 / Contributing to MonetSU

[English](#english) · [行为准则](CODE_OF_CONDUCT.md) · [测试指南](TESTING.md) · [安全政策](SECURITY.md)

感谢你关注 MonetSU！欢迎提交功能、修复、界面与设备适配、测试、翻译和文档改进。请先阅读 [AGENTS.md](AGENTS.md)、[LICENSE](LICENSE)、[NOTICE](NOTICE) 和 [API 许可](api/LICENSE)

## 开始贡献

1. 查看 [Issues](https://github.com/monetcarlos2026/MonetSU/issues) 和已有 PR，避免重复工作；较大的功能或接口变更，建议先在 Issue 或 Discussion 说明用途和设计
2. Fork [官方仓库](https://github.com/monetcarlos2026/MonetSU/fork)，克隆自己的 Fork，基于最新的官方 `main` 创建独立分支
3. 按 [构建说明](README.md#构建) 配置 Android SDK、JDK 和 Gradle；只修改与目标相关的代码并保留原有用户数据、授权、安全边界和设备兼容性
4. 按 [TESTING.md](TESTING.md) 执行对应验证；使用调试签名，不要提交正式签名密钥、个人配置、访问令牌、构建产物或脱敏前的日志
5. 对新增界面文案同步 12 种语言；对行为变化同步用户文档，保留上游署名和许可
6. 在 GitHub 向官方 `main` 提交 PR，使用清晰的提交标题，说明目标、改动、复现/测试步骤、实际结果、设备和 Android 版本、兼容性或安全影响

维护者会根据项目方向、安全性、兼容性和验证结果评估 PR，不承诺合并、固定响应时间或维护第三方修改版。只有维护者可以决定官方版本、标签、签名、发行包与发布时机

外部 PR 仅作为修改提案，自动构建与检查不等于合并批准。所有文件的代码所有者为官方维护者 `@monetcarlos2026`；未经维护者审查不得合并。CI 使用 GitHub 托管 Runner，代码仓库权限只读，不自动合并、签名或发布；CodeQL 仅额外写入安全扫描结果。正式发行须经维护者审核并使用原签名独立发布

## 问题反馈

- 使用 [Bug 报告或功能建议模板](https://github.com/monetcarlos2026/MonetSU/issues/new/choose)，同一问题只提交一次
- 安全漏洞请通过 [私密漏洞报告](https://github.com/monetcarlos2026/MonetSU/security/advisories/new) 提交，不要公开未修复漏洞的利用细节
- 不需要提交真实配对码、私钥、令牌、设备标识或用户数据；提取最小必要的脱敏日志
- 使用问题请参阅 [SUPPORT.md](SUPPORT.md)

贡献遵循各文件适用的开源许可证；对第三方代码、图标、字体等资源不得擅自更改权利归属。贡献者应确保其提交具有相应授权。项目不另行要求转让贡献者的版权

---

## English

Thank you for contributing to MonetSU. Feature development, bug fixes, device adaptations, tests, localization and documentation are welcome. Read [AGENTS.md](AGENTS.md), [LICENSE](LICENSE), [NOTICE](NOTICE), the [API license](api/LICENSE) and our [Code of Conduct](CODE_OF_CONDUCT.md).

1. Search existing [issues](https://github.com/monetcarlos2026/MonetSU/issues) and pull requests; discuss major features or interface changes before implementing them.
2. [Fork](https://github.com/monetcarlos2026/MonetSU/fork) the official repository, clone your fork and create a focused branch from current upstream `main`.
3. Follow the [build instructions](README.en.md), preserve authorization and compatibility boundaries, and test using debug signing and the [testing guide](TESTING.md). Do not commit build outputs, credentials, private device data or unredacted logs.
4. Update all 12 locales for changed UI strings; update affected documentation. Preserve upstream and third-party attribution and licensing notices.
5. Open a pull request against official `main` describing the change, rationale, test steps and real results, tested Android/device versions, compatibility and security impact.

Maintainers review contributions based on project needs, security and compatibility. Merge, response times and support for third-party builds are not guaranteed. Official versioning, signing and release publication require maintainer authorization.

External pull requests are proposals; automated checks are not merge approval. The code owner for all files is the official maintainer `@monetcarlos2026`, and changes must be reviewed by the maintainer before merge. CI runs on GitHub-hosted runners with read-only repository content permissions; CodeQL has the additional permission needed to submit security scan results. CI does not merge code, sign official APKs, or publish releases. Official releases are reviewed, signed and published separately by the maintainer.

Use the [issue templates](https://github.com/monetcarlos2026/MonetSU/issues/new/choose) for normal bugs and features, the [private vulnerability reporting form](https://github.com/monetcarlos2026/MonetSU/security/advisories/new) for vulnerabilities, and [SUPPORT.md](SUPPORT.md) for help. Contributions follow their applicable open-source licenses. Submit only material that you have permission to contribute; no copyright assignment is required by this guide.
