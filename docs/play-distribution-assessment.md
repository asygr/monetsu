# Google Play 渠道可行性评估 / Play distribution feasibility

目前 MonetSU 官方渠道为 GitHub 和 Gitee，尚未建立 Google Play 专用发行变体，也未承诺上架。由于核心功能涉及用户授权的 ADB、Shell 与 Root 权限，应以实际代码行为及提交时有效的 [Google Play Developer Program Policies](https://play.google.com/about/developer-content-policy/) 为准

进入 Play 渠道前应核查：

- 高权限服务、命令执行、插件和第三方应用授权是否符合政策，哪些功能需要限制、移除或独立发行
- 目标 API、运行时权限、后台服务行为、实际隐私说明及 Data safety 填报是否符合要求
- 包名、版本号、Play App Signing 与原有独立发布签名的关系，跨渠道覆盖安装与数据迁移行为
- Play 渠道不得依赖不符合政策的自行 APK 更新逻辑；明确官方 GitHub/Gitee 原签发布的独立支持方式
- 提交前完成真实功能演示、政策复核及测试；不把拆分构建、编译通过或提交审核当成上架成功

此文是待验证的评估清单，不构成合规结论、法律意见或上架保证

MonetSU is currently distributed officially via GitHub and Gitee. No Play-specific build or listing has been established. Review the policies effective at submission, actual high-privilege behavior, Android target level and permission declarations, data safety, signing/package migration and channel-specific updates before designing or submitting a Play variant. No policy compliance or listing approval is implied.
