# 启动与系统工具测试候选 / Startup and system tools preview

以下为 58.27.0101 的功能与边界说明，正式发行以仓库发行页为准。功能参考 [Shizuku-Next](https://github.com/rushiranpise/Shizuku-Next) 和 [Shizuku+](https://github.com/thejaustin/ShizukuPlus) 的公开功能设计；保留 MonetSU 自有实现、授权机制、界面和许可证

## 功能及边界

- Root 不可用时回退无线 ADB：默认关闭，仅明确的早期 Root 拒绝且存在已配对、已启用、可验证为 Shell UID 2000 的 TLS 连接；不新增配对、不重新开启调试、不替换已运行服务。普通自动化调用和不确定启动失败不回退
- 智能自动重连：默认开启，保留已明确关闭的设置，仅在打开应用、上次为 ADB 服务、已有授权端口且没有手动停止/调试暂停时尝试。保留启动互斥与有限的重试，不启用新的 TCP 监听
- 配对：应用内配对继续严格校验 6 位系统配对码和配对端口。自动发现本机 TLS 配对端口，10 秒未发现则提示手动输入；不覆盖手动修改的端口，发现失效时删除自动填写的值。数字键盘默认启用，优先应用内配对可独立选择，配对页可直接控制配对后自动启动，默认关闭
- 后台保护：读取 MonetSU 与已安装 Termux 配套应用的电池豁免状态，并逐个打开系统设置；不静默改变其他应用的限制。ADB 授权时限与幻影进程限制提供 Android 开发者选项入口（厂商和版本支持不一致），不改写全局安全/资源策略
- 启动器命令：复制已安装应用中的可信原生启动器命令，不自动将可执行文件复制到共享临时目录
- 旧版 rish 兼容：默认关闭的可见通知保活；区分 Binder 获取、实际客户端附着和人工授权等待。更新后重新导出 rish 及 dex，固定依赖原版 Shizuku 包名/布局的老客户端仍需分别验证。参见 [旧版 rish 说明](legacy-rish-compatibility.md)
- 系统信息：在首页冻结应用下方，读取本地系统、内核、机型、构建指纹、SELinux 和当前应用进程 Seccomp，未知或权限受限的结果明确标记；手动刷新和复制，不上传
- 电源工具：常规重启、Recovery、Fastboot/bootloader、关机与系统熄屏，先检查已连接服务实际权限与身份，再由用户确认。没有自动执行或重试，设备实际行为取决于系统和厂商
- 禁用检测更新：关闭自动与手动检测，清除待显示更新结果；已在进行的网络读取可能短暂结束，不再开始新的检测。显式恢复后可重新检查
- 开发者接入指南：从帮助页和设置页访问实际 MonetSU 原生接口、Gradle 源码模块、Manifest 与可复制的授权示例，明确区分 Shell、Root、Shizuku 兼容层和撤销行为，不虚构 Maven 发布坐标

## Behavior and safeguards

- Root-to-wireless fallback and foreground reconnect are separate settings (foreground reconnect on by default, root fallback off by default), use existing authorized local connections, and never enable debugging or establish a new listener. A failed or uncertain startup is not permission to repeat the starter.
- Manual pairing discovers the local TLS pairing port, waits up to ten seconds, and never overwrites a user-edited port. Lost or expired automatic results are cleared. The system numeric keyboard and in-app pairing preference are configurable; startup after pairing remains an explicit choice and requires a successful fresh pairing.
- Battery protection and Termux companion entries show status and open Android's own settings. ADB authorization duration and phantom-process limits stay under system control; the app does not weaken global policy. The launcher command uses the installed app's native binary, not a shared temporary executable.
- Legacy rish compatibility improves visible manager reachability and separates the binder and attachment timeouts from the human authorization prompt. It does not grant new application permissions.
- The read-only System information page displays build/kernel/model/security information, clearly identifying app-process Seccomp. Copy is manual and no diagnostic data is sent.
- Power actions are explicit and gated by current service permissions and confirmation. No commands are automatically retried; vendor support varies.
- The update-detection master switch suppresses both automatic and manual checks without changing release sources or publishing.
- The developer API guide is reachable from Help and Settings. It explains the real source-module dependencies, Provider/Manifest integration, permission and Binder lifecycle with copyable code, and the distinction between native MonetSU, Shell/Root and the Shizuku compatibility layer. It does not execute sample code or claim unverified Maven publication.

- Cache clearing fades the usage label and animates the clear-action collapse; both MonetSU and Dhizuku permission windows use the existing iOS-style card motion and synchronized dim, without altering permission decisions or obscured-touch checks.

- The bundled Shizuku and Dhizuku compatibility plugins both use version 2027.01.01 (versionCode 20270101); package names and signing identity are unchanged.

- vivo/iQOO 正常模式采用 Kesu 1.3.4 源码中的胶囊折射、明暗 PlaybackGlass 材质和抬升控制透镜，适配 MonetSU 已有的采样层与交互。底栏文字和图标保持独立绘制，兼容模式及其他品牌原有路径不变。Android 12/12L 无 RuntimeShader 时使用安全的模糊和颜色回退；新着色器在 vivo X300（API 37）上通过 RuntimeShader/RenderEffect 创建测试，真实屏幕显示仍需验收

- The source-based renderer remains available on all supported devices. The MIT-licensed Android LumaGlass AAR pair is bundled with pinned hashes; actual use is restricted to Android 13+ vivo/iQOO normal mode.

- 凯撒模式（Caesar Mode）：默认关闭。从首页启动选项或设置进入，优先检查已有离线助手和已授权本机 TCP；本机候选必须通过真实握手，不会创建监听或绕过 Android 首次授权。引导已 Root 的设备使用原 Root 管理器授权，其他设备可经电脑或 USB OTG 主机确认系统 ADB 授权后执行启动命令，也可连接另一台手机提供的无互联网 Wi-Fi 热点，系统允许时正常无线配对。已启用离线启动时 USB 命令可准备当前开机周期的助手，重启或助手被终止后不保证继续可用。智能重连现在识别离线助手并允许已授权本机路线优先于等待 Wi-Fi 的开机任务，仍尊重手动停止、调试暂停、启动锁及原有授权边界

- Caesar Mode is opt-in. It guides explicit authorized USB/OTG, existing Root, existing local TCP, and user-approved wireless pairing over an available local Wi-Fi connection. It does not confer Shell/Root rights, create a listener, or guarantee first authorization on unsupported devices. Offline startup remains strictly local and does not silently enable debugging.

- Vivo/iQOO normal mode: the MIT LumaGlass UIKit controls and modified Clock tab material match the local reference build. Preserve original ADB/Root and service state semantics; isolate the API-33 implementation so Android 12/12L and other device modes do not load it. See [LumaGlass license and build notes](../third_party/lumaglass/README.md)

- 等待 Wi-Fi 与原有异常恢复、进程守护和本机授权连接互斥；不会覆盖手动停止

- 旁路供电为厂商指引，充电上限保护打开 Android 自有设置，设备实际功能取决于厂商支持

- 首页冻结应用下方新增 NFC 读写工具，使用前台官方 NFC/NDEF 接口，不需要 ADB 或 Root。仅适用于用户自己控制的普通标签，支持读取标准文本和 HTTP(S) 网址；写入需明确预览确认、重新扫描目标 ID 和未变化的 NDEF 指纹，检查容量和可写状态并回读校验。无 NFC 硬件或功能关闭有提示，不格式化或破解受保护标签，不上传或保存读取内容

## Tests

- JVM policy tests: fallback eligibility, reconnect eligibility and cooldown, rish visibility, system information parsing, power permission matrix, update check master switch and reset settings scope
- Android 12 and 17: check all startup modes, Root denial, temporary disconnection, ADB authorization revocation, manual stop, debug pause, lock/unlock, Wi-Fi and already-open local TCP; verify no new permission prompts during automatic recovery
- Confirm pairing discovery/manual fallback, notification permission denied, keyboard, pairing cancellation and optional successful pair startup
- Confirm old rish clients separately, including actual UID and denied/revoked permissions, and re-export current launcher files
- Check 12 supported languages, dark/light/compatibility UI, long build fingerprints and dialog clipping
- Power page: confirm button states and cancellation with test doubles only. Actual device reboot/shutdown/screen-off requires deliberate user confirmation on an authorized test device.

## Candidate validation / 测试候选验证

- Android Debug 构建、126 项 JVM 单元测试及 12 种语言完整性检查通过
- Android 12/API 31 模拟器验证统一 APK 的首次冷启动、首页和设置页，无新增崩溃；不代表所有 Android 12 设备均通过
- 同功能开发测试版此前在 vivo V2509A 和小米 M610BB / Android 17 原签名覆盖安装验证，LumaGlass 仅在支持的 vivo/iQOO 正常模式调用；各设备实际功能及最终正式版仍需持续真机反馈
- 无 NFC 真实标签读写、电源及 Root 等实际操作结果的全机型保证
