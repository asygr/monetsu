# MonetSU 开发路线图 / Roadmap

[English](#english) · [更新记录](CHANGELOG.md) · [构建与测试](TESTING.md) · [开源安全审计](SECURITY_AUDIT.md)

MonetSU 面向 2027 年度持续开发，项目免费发布。优先保障授权边界、稳定性、来源可核验与社区协作，不以功能规模、商业收入或宣传性认证为目标。本路线图不是交付日期或安全保证

| 阶段 | 目标与当前状态 |
| --- | --- |
| P0 权限安全与质量 | 已有 Android CI、社区审计与 CodeQL；增加客户端授权回归、Lint、依赖及密钥检查；实际设备上的 Binder、Root、撤销、并发及跨用户隔离仍需验证 |
| P1 发行可信度 | 已有 Git 标签、签名、SHA-256、发布说明；增加运行时依赖 SBOM 和双平台发行验证；继续评估依赖锁定、原生与构建工具清单、可复现构建和安全的正式签名流程 |
| P1 兼容性 | 维护 [实际测试记录](docs/compatibility-matrix.md)，优先覆盖 Android 12–17、主流 OEM、授权及调试状态；不得将模拟器结果视作真机覆盖 |
| P2 隐私及文档 | 随功能变化更新 [隐私说明](PRIVACY.md)、开发者指南、FAQ、测试与已知限制；欢迎社区贡献 |
| P3 渠道扩展 | 先评估 Google Play 政策和相关高权限能力、API 与披露要求，明确签名、更新、包名及跨渠道迁移方案；尚未决定实施双渠道或承诺上架 |
| 持续维护 | 自愿社区审阅、私密漏洞报告、协调披露与代码贡献；不承诺固定修复日期、奖金或独立认证 |

项目治理、贡献和安全规则参见 [CONTRIBUTING.md](CONTRIBUTING.md)、[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)、[SECURITY.md](SECURITY.md) 与 [SUPPORT.md](SUPPORT.md)

---

## English

MonetSU is a free project under active development for 2027. Priorities are permission boundaries, stability, verifiable provenance and community collaboration. This is not a delivery-date or security guarantee.

| Priority | Goal and status |
| --- | --- |
| P0 | Maintain Android CI and CodeQL; add client authorization regression tests, Lint, dependency and secret checks. Device-level Binder, Root, revocation, concurrency and user isolation still need validation. |
| P1 | Maintain tags, signatures, SHA-256 and release notes; add resolved dependency SBOMs and mirror verification. Evaluate dependency locking, native/build-tool inventory, reproducibility and secure release signing. |
| P1 | Maintain an [evidence-based compatibility matrix](docs/compatibility-matrix.md) across Android versions and device families. |
| P2 | Keep the privacy notice, developer guide, FAQ, testing and known limitations current. |
| P3 | Assess Google Play feasibility, policies, high-privilege behavior, disclosures, package/signing/update boundaries and migration before designing a separate channel. No Play approval or implementation is promised. |
| Ongoing | Voluntary community security review, coordinated disclosure and contributions. |

See [testing](TESTING.md), [release verification](docs/release-verification.md), [security audit](SECURITY_AUDIT.md), and [contribution guide](CONTRIBUTING.md).
