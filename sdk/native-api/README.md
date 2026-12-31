# MonetSU 原生 Android SDK / MonetSU Native Android SDK

MonetSU 由 MonetCarlos 开发与维护。此 SDK 是用于第三方 Android 客户端接入 MonetSU 原生授权、接收 Binder 和处理授权状态的四个 Android Library 模块，不包含管理器 APK、服务端实现、启动器、离线启动内部接口、兼容插件或液态玻璃控件，也不会自动授予任何权限

MonetSU is developed and maintained by MonetCarlos. This SDK contains four Android client libraries for MonetSU-native authorization, Binder lifecycle and user permission handling. It does not include the manager APK, server implementation, starter, internal offline-start interface, compatibility plugins, or Liquid Glass UI, and cannot grant permissions automatically.

SDK 版本与对应的官方应用发行标签一致（例如 `60.27.0101` / `v60.27.0101`），不是 Binder 协议版本。请核对 [官方发行记录](https://github.com/monetcarlos2026/MonetSU/releases) 和 [仓库 Packages](https://github.com/monetcarlos2026/MonetSU/packages)。本指南给出经本地 Maven 构建和独立客户端验证的坐标，只有对应版本完成官方手动发布并通过下载核验后才应从远程仓库引用

The SDK version matches the official application release tag (for example, `60.27.0101` / `v60.27.0101`); it is not the Binder wire-protocol version. Consult the [official releases](https://github.com/monetcarlos2026/MonetSU/releases) and [repository Packages](https://github.com/monetcarlos2026/MonetSU/packages). The coordinates below are validated through a local Maven repository and an independent client build. Use them remotely only after that version is officially published and its downloads verified.

| Artifact | Contents |
| --- | --- |
| `com.monetcarlos.monetsu:api:60.27.0101` | MonetSU client API and Binder lifecycle |
| `com.monetcarlos.monetsu:provider:60.27.0101` | MonetSU client ContentProvider |
| `com.monetcarlos.monetsu:aidl:60.27.0101` | Typed client Binder wire interfaces (transitive dependency) |
| `com.monetcarlos.monetsu:shared:60.27.0101` | Shared client constants and utilities (transitive dependency) |

## 1. Gradle 接入 / Integrate via Gradle

要求 / Requirements: `minSdk 31` (Android 12+), `compileSdk 36` or newer. The SDK is compiled for Java 11. GitHub Packages 的 Maven 仓库即使关联公开仓库，下载仍需认证。普通开发者使用自己拥有 `read:packages` 权限的 GitHub classic PAT；GitHub Actions 可使用获准访问该包的 `GITHUB_TOKEN`。不得把令牌写入 Git、Gradle 配置文件、日志或 APK

Even for a public repository, GitHub's Maven registry requires authentication. Developers can use their own classic PAT with `read:packages`; GitHub Actions can use a `GITHUB_TOKEN` granted access to the packages. Supply credentials through the environment or a protected secret store. Never commit tokens or package them in the client. See [GitHub Packages Gradle registry documentation](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-gradle-registry).

在自己的 Groovy `settings.gradle` 中保留现有仓库，并添加专属 Maven 仓库。Add this to your existing `dependencyResolutionManagement.repositories` (do not replace other repositories):

```groovy
exclusiveContent {
    forRepository {
        maven {
            url = uri('https://maven.pkg.github.com/monetcarlos2026/monetsu')
            credentials {
                username = providers.environmentVariable('GITHUB_ACTOR').orNull
                password = providers.environmentVariable('GITHUB_PACKAGES_TOKEN')
                        .orElse(providers.environmentVariable('GITHUB_TOKEN')).orNull
            }
        }
    }
    filter { includeGroup('com.monetcarlos.monetsu') }
}
```

在客户端的 `build.gradle` 中添加（替换为已公开并验证的具体版本）。Add to the app's `build.gradle`, using an exact verified, published version:

```groovy
dependencies {
    implementation 'com.monetcarlos.monetsu:api:60.27.0101'
    implementation 'com.monetcarlos.monetsu:provider:60.27.0101'
    implementation 'androidx.annotation:annotation:1.3.0'
}
```

无需单独声明传递依赖的 `aidl` 与 `shared`，不要同时导入同名源码模块与 Maven SDK，以免生成重复类。The AIDL and shared modules are resolved transitively. Do not combine the same client source modules with these Maven artifacts in one app.

## 2. 客户端授权 / Client authorization

参照 [Java 客户端示例](../../examples/native-api-client/README.md) 与 [开发者接入说明](../../README.md#monetsu-api-guide)，在客户端 Manifest 声明独立 Provider authority `${applicationId}.monetsu`，保留 `android.permission.INTERACT_ACROSS_USERS_FULL` 保护。仅接入 MonetSU 时，在应用静态初始化块中调用 `MonetSUProvider.disableAutomaticSuiInitialization()`，且必须在 Android 创建 Provider 前执行

Native-only integration calls `MonetSUProvider.disableAutomaticSuiInitialization()` in the application's static initializer, before Android creates the Provider, as shown in the [reference client](../../examples/native-api-client/app/src/main/java/com/example/monetsuclient/SampleApplication.java).

SDK 保留上游兼容的 AIDL 协议名称与原客户端中使用的旧 Sui 互操作类，但不会安装 Shizuku 或 Sui。协议权限标记或接收 Binder 不等于获得授权，必须由用户明确同意，处理拒绝、撤销、服务断开和身份变化，且仅在合法授权的设备上执行已获许可的操作

The SDK preserves upstream-compatible AIDL names and the legacy Sui interoperability class where used by the existing client library. It does not install Shizuku or Sui. Native authorization is through MonetSU; the protocol permission marker alone does not authorize a client. Receiving a Binder is not permission: explicitly request user consent, honor denial, revocation, disconnect and service identity, and perform only permitted operations on authorized devices. SDK builds do not prove on-device authorization behavior.

## 3. 本地构建与验证 / Build and verify locally

在完整官方仓库检出目录的根目录中，通过 JDK 21、Android SDK Platform 36、Build Tools 36.0.0 和仓库自带的 Gradle Wrapper 从源码构建。无需管理器签名、NDK 或 CMake

From a full checkout, using JDK 21, Android SDK Platform 36 and Build Tools 36.0.0, build the SDK into its isolated local Maven repository without publishing anything remotely:

```sh
./gradlew -p sdk/native-api verifySdkArtifacts
./gradlew -p examples/native-api-client :app:assembleDebug \
  -PmonetsuSdkVersion=60.27.0101 \
  "-PmonetsuSdkRepositoryDir=$PWD/sdk/native-api/build/repository"
```

Output repository: `sdk/native-api/build/repository`. This build consumes Maven packages for the four modules instead of including the source projects in the example. Source-only integration remains supported by omitting the two SDK options.

`verifySdkArtifacts` checks all four AARs, source JARs, POMs and Gradle module metadata, the approved client class and AIDL lists, min/compile SDK requirements, dependencies and license/notice contents. It rejects internal offline-starter IPC and fails on unexpected artifacts.

## 4. 仅由维护者手动发布 / Maintainer-only manual publication

发布 SDK 是与主 APK 发行独立的显式操作。保留原官方发布标签；不得覆盖已有包版本，不自动推送源码、不修改 APK、Release 或签名。先审阅并合并 SDK 发布配置，再由维护者手动授权发布

SDK publication is separate from app release publication. Review and merge the SDK publishing configuration before use. The workflow does not run on push, tag, pull request, release events or schedules and does not modify repository content, APKs, signing materials, or GitHub Releases. It does not overwrite or delete SDK packages.

In GitHub Actions, the [Publish native SDK (manual)](../../.github/workflows/publish-native-sdk.yml) workflow is available after review and merge. Manually run it from `main`:

1. Supply the already published official application `release_tag` (e.g., `v60.27.0101`) and its exact tagged source commit (40 hexadecimal characters, not a newer docs commit).
2. Select `confirm_publish`. The workflow verifies the current version and the official Git tag, confirms the existing non-draft/non-prerelease GitHub release, compares the four SDK source modules and licenses with the tagged commit, builds and verifies all local artifacts, then builds the independent client.
3. Publication uses the workflow's short-lived `GITHUB_TOKEN` with only `contents: read` and `packages: write` in the publication job. It checks that no target SDK version files already exist before uploading anything, then reads the published artifacts and compares their bytes and builds the client using GitHub Packages.
4. Verify the successful workflow and the repository's Packages section. Maven package access follows GitHub's repository-scoped registry rules; public package visibility does not remove the download authentication requirement.

Alternatively, the maintainer can manually publish from a trusted local checkout. Fetch and verify the existing official app tag, perform the local build and consumer checks in Section 3 first, and use `GITHUB_ACTOR` plus a classic PAT with `write:packages` as `GITHUB_PACKAGES_TOKEN` in the environment. Avoid printing or storing the token in the repository.

```sh
./gradlew -p sdk/native-api verifyOfficialSdkSources verifySdkArtifacts
./gradlew -p examples/native-api-client :app:assembleDebug \
  -PmonetsuSdkVersion=60.27.0101 \
  "-PmonetsuSdkRepositoryDir=$PWD/sdk/native-api/build/repository"
./gradlew -p sdk/native-api -PmonetsuPublishGitHub=true publishSdkToGitHubPackages
python3 sdk/native-api/verify_sdk.py 60.27.0101 --remote matching
```

If a network failure leaves a partially published version, stop and inspect the packages; the preflight deliberately refuses to overwrite or delete any existing version files. Do not report the SDK as fully published until all four modules and their downloadable files are verified.

Refer to [GitHub's Gradle publication documentation](https://docs.github.com/en/actions/tutorials/publish-packages/publish-java-packages-with-gradle) for the registry authentication model.

## 5. 来源与许可 / Source and license

四个客户端模块采用 [API MIT 许可](../../api/LICENSE)，保留原作者 RikkaW、MonetCarlos/MonetSU 的维护与修改署名及 [NOTICE](../../NOTICE)。独立的客户端 SDK 不会改变主项目 [Apache-2.0](../../LICENSE) 许可。每份 AAR 的 `classes.jar` 和每份源代码 JAR 都保留 API 许可、项目许可和 NOTICE；仓库 NOTICE 也列出主项目其他组件，但这些组件不属于本 SDK

These four client libraries retain the [API MIT license](../../api/LICENSE), original RikkaW copyright, MonetCarlos/MonetSU maintainership and modifications, and the [NOTICE](../../NOTICE). This does not change the main project's [Apache-2.0](../../LICENSE) license. Each AAR's `classes.jar` and each sources JAR contains the API license, project license and notice. The broader repository notice also lists components that are not bundled in this SDK.
