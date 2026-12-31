# 启动与系统工具 / Startup and system tools

以下为 60.27.0101 的功能与边界说明，正式发行以仓库发行页为准。功能参考 [Shizuku-Next](https://github.com/rushiranpise/Shizuku-Next) 和 [Shizuku+](https://github.com/thejaustin/ShizukuPlus) 的公开功能设计；保留 MonetSU 自有实现、授权机制、界面和许可证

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
- 「开发者接入」中的源码标签、显示和复制的 git clone 命令、接入指南和安全建议链接随当前构建版本更新。示例工具链及兼容协议版本独立维护。示例仅显示或复制，客户端仍需用户授权
- 底栏切页保留列表和顶栏，应用授权页右上角刷新会重新构建列表。首页服务卡片显示运行中时，首页标题显示 MonetSU Pro
- 修正同一应用旧页面的延迟停止事件可能让临时关闭调试设置提前结束的问题。两项监控分别显示是否确认过系统开关关闭。相关反馈为 #30（user828919），仍待反馈设备验证

## Behavior and safeguards

- Root-to-wireless fallback and foreground reconnect are separate settings (foreground reconnect on by default, root fallback off by default), use existing authorized local connections, and never enable debugging or establish a new listener. A failed or uncertain startup is not permission to repeat the starter.
- Manual pairing discovers the local TLS pairing port, waits up to ten seconds, and never overwrites a user-edited port. Lost or expired automatic results are cleared. The system numeric keyboard and in-app pairing preference are configurable; startup after pairing remains an explicit choice and requires a successful fresh pairing.
- Battery protection and Termux companion entries show status and open Android's own settings. ADB authorization duration and phantom-process limits stay under system control; the app does not weaken global policy. The launcher command uses the installed app's native binary, not a shared temporary executable.
- Legacy rish compatibility improves visible manager reachability and separates the binder and attachment timeouts from the human authorization prompt. It does not grant new application permissions.
- The read-only System information page displays build/kernel/model/security information, clearly identifying app-process Seccomp. Copy is manual and no diagnostic data is sent.
- Power actions are explicit and gated by current service permissions and confirmation. No commands are automatically retried; vendor support varies.
- The update-detection master switch suppresses both automatic and manual checks without changing release sources or publishing.
- The developer API guide is reachable from Help and Settings. It explains the real source-module dependencies, Provider/Manifest integration, permission and Binder lifecycle with copyable code, and the distinction between native MonetSU, Shell/Root and the Shizuku compatibility layer. It does not execute sample code or claim unverified Maven publication. The source tag, displayed and copied checkout command and both documentation links track the build version independently of the sample toolchain.
- Switching tabs retains the list and header. The Apps toolbar refresh action rebuilds the list. The home title reads MonetSU Pro when the service card reports it is running.
- A late stop from a previous activity in the same app could restore debug settings prematurely. Each mode now distinguishes monitoring from having observed the setting off. Related report #30 by user828919 still needs verification on the affected device.

- Cache clearing fades the usage label and animates the clear-action collapse; both MonetSU and Dhizuku permission windows use the existing iOS-style card motion and synchronized dim, without altering permission decisions or obscured-touch checks.

- The bundled Shizuku and Dhizuku compatibility plugins both use version 2027.01.01 (versionCode 20270101); package names and signing identity are unchanged.

- 正常模式统一使用 Glasmio 0.1.8。vivo 和 iQOO 的白色转换修正独立生效。管理器已移除 LumaGlass AAR 依赖，手动兼容模式继续保留。

- Normal mode uses Glasmio 0.1.8 with a white conversion correction on vivo and iQOO. The manager no longer packages the LumaGlass AARs. Manual compatibility mode remains available.

- 凯撒模式（Caesar Mode）：默认关闭。从首页启动选项或设置进入，优先检查已有离线助手和已授权本机 TCP；本机候选必须通过真实握手，不会创建监听或绕过 Android 首次授权。引导已 Root 的设备使用原 Root 管理器授权，其他设备可经电脑或 USB OTG 主机确认系统 ADB 授权后执行启动命令，也可连接另一台手机提供的无互联网 Wi-Fi 热点，系统允许时正常无线配对。已启用离线启动时 USB 命令可准备当前开机周期的助手，重启或助手被终止后不保证继续可用。智能重连现在识别离线助手并允许已授权本机路线优先于等待 Wi-Fi 的开机任务，仍尊重手动停止、调试暂停、启动锁及原有授权边界

- Caesar Mode is opt-in. It guides explicit authorized USB/OTG, existing Root, existing local TCP, and user-approved wireless pairing over an available local Wi-Fi connection. It does not confer Shell/Root rights, create a listener, or guarantee first authorization on unsupported devices. Offline startup remains strictly local and does not silently enable debugging.

- Settings → Appearance includes normal and classic headers, the iOS27 back animation, and separate accent, slider and switch colors.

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

## 60.27.0101 测试范围 / Validation scope

- 148 项 JVM 测试、18 项脚本测试、Android Lint 和独立客户端示例构建通过。已检查 12 种支持语言的资源覆盖和格式参数。
- Android 17 / API 37 模拟器验证正式签名包升级安装、设置、开发者接入、首次使用帮助、搜索和长标题。
- vivo V2509A 与小米 M610BB 的 Android 17 实机使用过同一开发周期的测试包。该记录不代表最终正式包已在两台设备复测。
- 无 NFC 真实标签读写、电源及 Root 等实际操作结果的全机型保证
