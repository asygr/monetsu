# 正式发行与供应链验证 / Release and supply-chain verification

[测试指南](../TESTING.md) · [审计计划](../SECURITY_AUDIT.md) · [路线图](../ROADMAP.md)

## CI 与正式发行权限边界

- 外部 PR 仅运行检查，不能自动合并、修改官方源码或创建正式发行。以维护者审查、分支保护及实际校验结果为准
- 使用 GitHub 托管 Runner；所有现行工作流的 `contents` 权限为 `read`，CodeQL 仅额外写入扫描结果。不使用 `pull_request_target` 或自托管 Runner。第三方 Actions 固定完整提交 SHA
- 未签名候选包仅从官方 `main` 构建，供维护者复核，不能作为已签名正式发行。正式签名私钥、Gitee 发布令牌不提供给公共 CI
- README 下载量采用只读动态徽章，已淘汰原 `badge-data` 自动提交工作流，保留历史分支及现有版本徽章

## 正式版本检查

1. 使用真实源码提交和版本标签记录版本号、versionCode、构建环境（JDK、Gradle、Android SDK、NDK、CMake）及构建输入
2. 在可信本地环境用维护者原签名完成主 APK 与 Shizuku / Dhizuku 兼容存根签名，签名材料不进入公开仓库或公共 CI
3. 生成覆盖主 APK、已发行 LSPosed 辅助 APK（如有）及 CycloneDX SBOM 的 SHA-256 校验文件；核对主程序与辅助 APK 包名、版本、官方签名证书及两份内置兼容存根的包名、签名；同时保留必要的更新说明和已知问题
4. GitHub 与 Gitee 使用完全一致的 APK、SBOM 与校验文件；SBOM 的 `monetsu:sourceCommit` 须记录发行标签实际指向的提交。链接到对应源码提交，不应为制造可复现假象而修改已发布标签或重新签名
5. 发布后运行 [发行校验工作流](https://github.com/monetcarlos2026/MonetSU/actions/workflows/release-verification.yml)。也可以在 GitHub Actions 手动选择正式发行标签。若 Gitee 发布延迟，完成同步后重新执行

工作流从双方的正式发行记录核对主 APK、辅助 APK、CycloneDX SBOM 和 `SHA256SUMS.txt` 文件清单，再重新下载并核对 SHA-256；两端同名清单、字节不一致或缺失必要文件均失败。主 APK 保留原有双兼容存根校验。若发行清单中包含 LSPosed 辅助 APK，则验证其包名 `com.monetcarlos.monetsu.lsposed`、原签名、版本名与 versionCode（须与主 APK 一致）。辅助 APK 是可选独立附件，而 v58.27.0101 已实际发布该附件，因此该版本必须存在

v54.27.0102、v56.27.0102、v57.27.0101、v58.27.0101 已存在公开 SBOM；v58.27.0101 起后续正式发行必须包含 SBOM，并在 SHA-256 清单涵盖它。既有 v56.27.0102、v57.27.0101、v58.27.0101 的原始清单未列 SBOM 哈希，脚本保留两端独立重新下载核对一致的精确历史 SHA-256 作为有限例外，不改历史资产；v54.27.0102 已在原始清单列出 SBOM。v56.27.0102 SBOM 为 `local-unrecorded`，仅验证既有字节与结构、不能证明对应源码提交。其他版本须核对 SBOM 元数据中产品版本与实际标签提交、非空组件清单，后续版本没有清单条目不能通过。未发布辅助 APK 的旧版本明确不适用该检查

该验证范围不含 MD5 清单、独立发行说明及平台自动生成的源码压缩包；也不等同于 SBOM 的完整性审计、CycloneDX 全模式验证、设备实测或源码可复现证明

本地主 APK 单项验证（使用 Android SDK Build Tools 36.0.0、Python 3.11+）：

```sh
python3 scripts/verify-release-apk.py \
  --tag v54.27.0101 \
  --apk MonetSU-54.27.0101.apk \
  --checksums SHA256SUMS.txt \
  --build-tools "$ANDROID_HOME/build-tools/36.0.0"
```

附加 `--mirror-apk <Gitee APK>` 可验证双平台完全相同的主 APK；单项命令不验证额外附件。此脚本适用于包含两份官方兼容存根的现行发行包。校验失败时不能宣称发行包已验证

本地完整附件校验可用下列命令（双方的正式发行记录 JSON 及附件目录均应实际获取；文件清单可先用 `--list-assets` 和两个 JSON 参数生成）：

```sh
python3 scripts/verify-release-apk.py \
  --tag v58.27.0101 \
  --source-commit "$(git rev-parse 'v58.27.0101^{commit}')" \
  --github-release-json github-release.json \
  --gitee-release-json gitee-release.json \
  --github-dir github-release --gitee-dir gitee-release \
  --build-tools "$ANDROID_HOME/build-tools/36.0.0"
```

## SBOM 与依赖检查

```sh
./gradlew --no-daemon generateReleaseSbom
python3 scripts/check-sbom-osv.py build/reports/sbom/monetsu-release.cdx.json
```

CycloneDX SBOM 记录本次解析出的 releaseRuntimeClasspath Maven 直接及传递组件版本，覆盖 manager、shell 与两份兼容插件工程。CI 将 SBOM 保存为可下载的构建记录，使用公共 OSV 数据库检查已知依赖告警；告警需要维护者复核，查询失败与无匹配必须区分。SBOM 不等同于 APK 完整二进制物料、原生源码或全部构建工具清单。下载 [CI SBOM](https://github.com/monetcarlos2026/MonetSU/actions/workflows/quality-supply-chain.yml) 时注意对应源码提交

Gradle Wrapper 使用官方 [8.14.2 SHA-256](https://services.gradle.org/distributions/gradle-8.14.2-bin.zip.sha256) 校验下载，下载超时设置为 60 秒。四个应用工程的 `releaseRuntimeClasspath` 使用已审核的严格依赖锁；锁文件来自 [CI 52784753558](https://github.com/monetcarlos2026/MonetSU/actions/runs/52784753558)，与 [CI 52783931190](https://github.com/monetcarlos2026/MonetSU/actions/runs/52783931190) 的候选文件完全一致，且逐模块 Maven 坐标与解析的 SBOM 一致。常规 CI 不重新生成锁文件；确需更新依赖时，使用 `./gradlew -PmonetsuGenerateLockCandidate generateReleaseSbom --write-locks`，审查锁文件与新 SBOM 差异，复核依赖安全性后提交。锁定范围不包括全部构建插件、原生工具链或可选辅助模块。第一份 [已解析的 SBOM](sbom/54.27.0101-source-6aaa29c.cdx.json) 包含 203 个 Maven 组件，来自提交 `6aaa29c32ce2a1745670e855ea5eaa444f37115a` 的 CI 解析，不代表对现有签名 APK 的逆向二进制物料审计。禁止为了通过检查随意删除依赖、跳过校验或改动运行时行为

## 可复现构建的评估

目前不能宣称字节级可复现。评估应使用同一源码标签、完整解析依赖、固定 JDK/SDK/NDK/CMake、相同签名前输入，在两个隔离环境构建；先比较未签名产物及嵌入存根内容，再分别比较同一签名策略下的产物。记录 ZIP 元数据、R8、生成资源和原生库差异；只在真实构建结果一致后公布范围。公共 CI 不获取维护者签名，也不自动发布 APK

---

## English

External pull requests run checks only; they do not grant merge or release approval. All current workflows use GitHub-hosted runners and read-only repository content permissions. CodeQL may additionally write scan results. Third-party actions are pinned to full commit SHAs. The unsigned candidate is built only from the official `main` branch and is not an official release. Signing keys and Gitee publishing tokens remain outside public CI. README download counts use a read-only dynamic badge; the obsolete badge-data commit workflow has been removed.

Use pinned toolchain and dependency versions, record the actual source commit, tag, build inputs and results, keep signing credentials off public CI, and distribute identical original-signed packages and hashes on GitHub and Gitee. The release verification workflow compares the actual public asset inventories and re-downloads the APKs, CycloneDX SBOM and SHA-256 manifest from each platform. It validates the main APK package/version, SHA-256, original signer and both bundled compatibility stubs. If a separate LSPosed helper was published, its hash, official signing certificate, package and version name/code must match the release (v58.27.0101 expressly requires the published helper). It validates the SBOM mirror digest, product version, official tag commit and nonempty declared inventory. Future releases from v58.27.0101 onward must supply a published SBOM and its hash in SHA256SUMS.txt.

Historical v54.27.0102 includes a published SBOM digest; the exact previously published SBOM bytes independently downloaded from both mirrors are pinned for v56.27.0102, v57.27.0101 and v58.27.0101, whose original manifests lacked SBOM entries. Only v56.27.0102 has a historical unrecorded source marker, which is reported as unverified source binding. Missing required attachments, unknown APK/SBOM assets, differing inventories, changed hashes or malformed metadata fail; a legacy absence is reported rather than silently interpreted as verified. The checks do not cover MD5 manifests, standalone release notes or platform-generated source archives and are not a full SBOM schema/binary completeness or device audit. The workflow never signs or publishes an APK; run manually after both mirrors have published if necessary.

The CycloneDX task records resolved release runtime Maven modules in the principal app, shell app and two compatibility stub projects. A public OSV query screens the resulting dependency list against known advisories; matching advisories require review, and incomplete queries are errors. The SBOM is not a complete binary/native/build-tool inventory. The Gradle Wrapper pins the official [8.14.2 SHA-256](https://services.gradle.org/distributions/gradle-8.14.2-bin.zip.sha256) checksum and uses a 60-second network timeout. Strict dependency locking covers the four release runtime configurations, using reviewed locks that match the resolved CI SBOM and are byte-identical across [CI run 52784753558](https://github.com/monetcarlos2026/MonetSU/actions/runs/52784753558) and [CI run 52783931190](https://github.com/monetcarlos2026/MonetSU/actions/runs/52783931190). Routine CI does not regenerate them. For an intentional dependency update, run `./gradlew -PmonetsuGenerateLockCandidate generateReleaseSbom --write-locks`, review the lock and SBOM changes, and reassess dependency advisories before committing. Build-tool, native and optional helper dependencies are not fully locked by these files; independent reproducibility assessment remains pending. A valid signature and identical mirror bytes do not prove that an APK can be independently reproduced from its source. Build twice in isolated, pinned environments and compare unsigned inputs, embedded stubs, generated assets, native outputs and signing effects before making reproducibility claims.
