# 正式发行与供应链验证 / Release and supply-chain verification

[测试指南](../TESTING.md) · [审计计划](../SECURITY_AUDIT.md) · [路线图](../ROADMAP.md)

## 正式版本检查

1. 使用真实源码提交和版本标签记录版本号、versionCode、构建环境（JDK、Gradle、Android SDK、NDK、CMake）及构建输入
2. 在可信本地环境用维护者原签名完成主 APK 与 Shizuku / Dhizuku 兼容存根签名，签名材料不进入公开仓库或公共 CI
3. 生成 SHA-256 校验文件，核对 APK 包名、版本、官方签名证书及两份内置兼容存根的包名、签名；同时保留必要的更新说明和已知问题
4. GitHub 与 Gitee 使用完全一致的 APK 与校验文件；链接到对应源码提交，不应为制造可复现假象而修改已发布标签或重新签名
5. 发布后运行 [发行校验工作流](https://github.com/monetcarlos2026/MonetSU/actions/workflows/release-verification.yml)。也可以在 GitHub Actions 手动选择正式发行标签。若 Gitee 发布延迟，完成同步后重新执行

本地验证（使用 Android SDK Build Tools 36.0.0、Python 3.11+）：

```sh
python3 scripts/verify-release-apk.py \
  --tag v54.27.0101 \
  --apk MonetSU-54.27.0101.apk \
  --checksums SHA256SUMS.txt \
  --build-tools "$ANDROID_HOME/build-tools/36.0.0"
```

附加 `--mirror-apk <Gitee APK>` 可验证双平台完全相同的 APK。此脚本适用于包含两份官方兼容存根的现行发行包。校验失败时不能宣称发行包已验证

## SBOM 与依赖检查

```sh
./gradlew --no-daemon generateReleaseSbom
python3 scripts/check-sbom-osv.py build/reports/sbom/monetsu-release.cdx.json
```

CycloneDX SBOM 记录本次解析出的 releaseRuntimeClasspath Maven 直接及传递组件版本，覆盖 manager、shell 与两份兼容插件工程。CI 将 SBOM 保存为可下载的构建记录，使用公共 OSV 数据库检查已知依赖告警；告警需要维护者复核，查询失败与无匹配必须区分。SBOM 不等同于 APK 完整二进制物料、原生源码或全部构建工具清单。下载 [CI SBOM](https://github.com/monetcarlos2026/MonetSU/actions/workflows/quality-supply-chain.yml) 时注意对应源码提交

Gradle 构建和插件版本已有固定声明。CI 使用 `./gradlew -PmonetsuGenerateLockCandidate generateReleaseSbom --write-locks` 生成四个应用工程的运行时依赖锁候选文件；需审阅与实际构建验证后再启用锁定。第一份 [已解析的 SBOM](sbom/54.27.0101-source-6aaa29c.cdx.json) 包含 203 个 Maven 组件，来自提交 `6aaa29c32ce2a1745670e855ea5eaa444f37115a` 的 CI 解析，不代表对现有签名 APK 的逆向二进制物料审计。禁止为了通过检查随意删除依赖、跳过校验或改动运行时行为

## 可复现构建的评估

目前不能宣称字节级可复现。评估应使用同一源码标签、完整解析依赖、固定 JDK/SDK/NDK/CMake、相同签名前输入，在两个隔离环境构建；先比较未签名产物及嵌入存根内容，再分别比较同一签名策略下的产物。记录 ZIP 元数据、R8、生成资源和原生库差异；只在真实构建结果一致后公布范围。公共 CI 不获取维护者签名，也不自动发布 APK

---

## English

Use pinned toolchain and dependency versions, record the actual source commit, tag, build inputs and results, keep signing credentials off public CI, and distribute identical original-signed packages and hashes on GitHub and Gitee. The release verification workflow validates official APK package/version, SHA-256, original signer and signed bundled compatibility stubs; it never signs or publishes an APK. Run manually after both mirrors have published if necessary.

The CycloneDX task records resolved release runtime Maven modules in the principal app, shell app and two compatibility stub projects. A public OSV query screens the resulting dependency list against known advisories; matching advisories require review, and incomplete queries are errors. The SBOM is not a complete binary/native/build-tool inventory. Full dependency locking and independent reproducibility assessment remain pending. A valid signature and identical mirror bytes do not prove that an APK can be independently reproduced from its source. Build twice in isolated, pinned environments and compare unsigned inputs, embedded stubs, generated assets, native outputs and signing effects before making reproducibility claims.
