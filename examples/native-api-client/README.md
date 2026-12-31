# MonetSU 原生 API 接入示例 / Native MonetSU API client sample

这是独立的、可构建的 Android Java 客户端示例，不是 MonetSU 管理器，也不是官方发行 APK。它默认使用仓库内的 MonetSU API 源码，也可通过 [原生 SDK Maven 指引](../../sdk/native-api/README.md) 接入已验证的 SDK 发行版本，并通过用户主动操作申请授权。只读取授权服务的 API 版本和运行 UID，不执行终端命令、不启动 ADB/Root、不修改系统设置、不提供背景服务

This is an independent, buildable Android Java client sample, not the MonetSU manager or an official release APK. It uses the repository's native MonetSU API source by default. It can also consume a verified SDK release via the [native SDK Maven guide](../../sdk/native-api/README.md) and requests authorization only on user action. It reads the authorized service's API version and UID; it never executes commands, starts ADB/Root, modifies device settings or runs a background service.

## 构建 / Build

要求 JDK 21、Android SDK Platform 36、Android Build Tools 36.0.0。最低支持 Android 12（API 31）。本示例与仓库主工程构建隔离，不需要 NDK、CMake、管理器签名凭据或其他 APK，默认不使用远程 Maven 坐标

Requires JDK 21, Android SDK Platform 36 and Android Build Tools 36.0.0. Minimum Android 12 (API 31). The sample has a separate Gradle project; it needs no NDK, CMake, manager build/signing credentials, other APKs or remote Maven coordinates in the default source mode.

在完整的 [MonetSU 官方仓库](https://github.com/monetcarlos2026/MonetSU) 检出目录中，从仓库根目录执行。设置 `JAVA_HOME` 为 JDK 21 的路径、`ANDROID_HOME` 为本机 Android SDK 路径；也可在本示例目录（而非仓库根目录）配置 `local.properties` 的 `sdk.dir`

From the root of a full checkout of the [official MonetSU repository](https://github.com/monetcarlos2026/MonetSU), set `JAVA_HOME` to JDK 21 and `ANDROID_HOME` to your Android SDK path. Alternatively, set `sdk.dir` in this sample's own `local.properties`.

```sh
./gradlew -p examples/native-api-client :app:assembleDebug
```

Windows:

```bat
gradlew.bat -p examples/native-api-client :app:assembleDebug
```

首次构建需要访问 Gradle、Google Maven 和 Maven Central。输出文件 / Output:

```text
examples/native-api-client/app/build/outputs/apk/debug/app-debug.apk
```

该 APK 使用普通调试签名，包名为 `com.example.monetsuclient`。仅在有权测试的设备上安装该调试 APK，可通过 Android Studio 或系统安装程序手动安装。若已有同名测试应用，请先检查包名和签名是否兼容，避免覆盖别人的应用

This APK uses ordinary debug signing and the package name `com.example.monetsuclient`. Install the debug APK only on an authorized test device using Android Studio or the system package installer. If another test app uses this package name, check its identity and signing certificate rather than replacing an unrelated app.

## Maven SDK 验证模式 / Maven SDK verification mode

使用已生成的本地 Maven 仓库构建同一客户端（不包括源码模块）/ Build the same client from locally emitted Maven artifacts without including any API source projects:

```sh
./gradlew -p sdk/native-api verifySdkArtifacts
./gradlew -p examples/native-api-client :app:assembleDebug \
  -PmonetsuSdkVersion=60.27.0101 \
  "-PmonetsuSdkRepositoryDir=$PWD/sdk/native-api/build/repository"
```

只有官方发布并核验后，才省略 `monetsuSdkRepositoryDir` 使用 GitHub Packages；配置及认证方式见 [SDK 指引](../../sdk/native-api/README.md)。Omit `monetsuSdkRepositoryDir` only after the matching official package release has been published and verified; this uses GitHub Packages with the credentials described in the SDK guide.

## 接入模式 / Integration

- 默认源码模式的 `settings.gradle` 直接引用主仓库的 `api/aidl`、`api/shared`、`api/api`、`api/provider` 模块，不需要先构建管理器。/ Source mode directly includes the four official local source modules without building the manager.
- Manifest 使用独立的 `${applicationId}.monetsu` Provider authority，保留 `android.permission.INTERACT_ACROSS_USERS_FULL` 保护，限定单进程；客户端协议标记 `moe.shizuku.manager.permission.API_V23` 不是授权本身。/ Uses the protected native Provider authority in a single process. The compatibility protocol marker alone grants no access.
- `SampleApplication` 在 Provider 创建前关闭自动 Sui 初始化，示例不会自动接入其他管理器。/ Disables automatic Sui initialization before Provider creation.
- `MainActivity` 由 MonetSU Binder 生命周期监听器和用户点击触发授权请求；只在授权服务确认允许后读取信息，Binder 断开、拒绝、授权撤销和异常时禁用操作。/ Uses native MonetSU Binder lifecycle listeners and the user-initiated permission request. It disables operations on disconnect, denial, revocation or exceptions.
- 当前 client SDK 的 `MonetSU.checkSelfPermission()` 可能缓存已允许结果，`getUid()`、`getVersion()` 也可能缓存初次连接数据。此示例在已由 MonetSU Provider 交付的 Binder 上使用仓库提供的类型化 AIDL 接口重新检查授权并读取信息，服务仍验证调用者身份；AIDL 保留上游协议名称，不代表安装了原版 Shizuku，也不使用任意事务。/ The current client SDK may cache a prior positive grant and initial service metadata. The sample uses the shipped typed AIDL interface on the Binder delivered by the MonetSU Provider for fresh authorization and metadata reads. Server-side caller authorization still applies. The upstream wire-compatible AIDL names do not imply an installed Shizuku manager, and no arbitrary transactions are used.

## 手动验证 / Manual verification

仅使用自己拥有或明确获准的设备。Use only devices you own or are expressly authorized to test.

1. 未启动 MonetSU 服务时打开示例，应显示未连接，授权和读取按钮不可用 / Open the sample with MonetSU stopped: the disconnected state disables request/read actions.
2. 在 MonetSU 手动授权启动服务，再打开示例，收到 Binder 后点击「申请授权」，核对应用名称及包名，选择拒绝，应保持不可读取 / Manually start the authorized service, reopen the sample, request permission and deny it; reads remain disabled.
3. 在 MonetSU 授权记录中处理之前拒绝的请求，再次由用户决定是否允许；只有允许后点击「读取服务信息」，才会显示当前的 API 版本和 UID（例如 Shell 为 2000，Root 为 0） / Review a previous denial in MonetSU; after explicitly allowing, tap read to view the actual version and UID (for example, Shell 2000 or Root 0).
4. 撤销授权，MonetSU 可停止客户端进程；重新打开示例或点击刷新，旧授权信息不应继续允许读取 / Revoke permission. MonetSU may stop the app process; reopen or refresh it and ensure the old authorized state does not permit reads.
5. 停止服务、重启服务、旋转或重新进入示例，检查失效状态清理、监听器注销与重新注册；示例不自动重复弹出授权对话框 / Stop or restart the service, rotate or reopen the sample, and verify stale UI state is cleared, listeners are maintained, and permission dialogs are never automatically repeated.

以上是建议的真机验证步骤，构建成功并不证明所有设备上的授权或服务行为均通过

These are manual test steps, not claims of universal successful on-device behavior.

## 来源与许可 / Source and license

MonetSU 由 MonetCarlos 开发与维护，原始仓库为 [monetcarlos2026/MonetSU](https://github.com/monetcarlos2026/MonetSU)。示例项目采用 [Apache-2.0](../../LICENSE)，引用的 API 模块按 [API MIT 许可](../../api/LICENSE)，保留原作者和 [NOTICE](../../NOTICE) 署名。调试 APK 打包时包含相关许可证和 NOTICE 文件。请阅读 [主仓库开发者接入说明](../../README.md#monetsu-api-guide)

MonetSU is developed and maintained by MonetCarlos. The source repository is [monetcarlos2026/MonetSU](https://github.com/monetcarlos2026/MonetSU). This sample uses [Apache-2.0](../../LICENSE); the included API modules retain their [MIT license](../../api/LICENSE) and upstream authorship/attribution in [NOTICE](../../NOTICE). The build includes the license and notice files in the debug APK. See the [main developer integration guide](../../README.en.md#monetsu-api-guide).
