# 终端、命令与 Termux / Terminal, saved commands and Termux

[English](#english) · [项目主页](../README.md) · [启动与恢复](startup-recovery.md) · [安全提示](security-recommendations.md)

适用于 MonetSU 57.27.0101 及包含这些功能的后续版本。只在自己拥有或已经合法授权的设备上执行可信命令

## 终端与执行身份

在首页底栏进入「终端」，选择 Shell 或 ADB，再选择执行身份。两项选择含义不同：Shell / ADB 决定命令格式，ADB / Root 决定实际运行身份

| 方式 | 前提及用途 |
| --- | --- |
| Shell · ADB（UID 2000） | 已授权的 Shell 服务，或应用已有的有效 ADB 连接；例如输入 `id` 查看身份 |
| ADB · ADB（UID 2000） | 已配对且可用的本机 ADB 连接，支持 `adb devices`、`adb get-state` 和带明确命令的 `adb shell` |
| Shell · Root（UID 0） | MonetSU 正以已授权 Root 身份运行；Shell 模式下输入相应 Shell 命令 |
| ADB · Root（UID 0） | 同样需要真实 Root 服务，仅支持 `adb shell <命令>` 形式，不模拟 ADB 连接或设备列表 |

Root 不是所有 ADB 功能的替代。需要仅限 Shell 身份的功能时，按需启用降权启动，再通过现有 Root 权限启动为 UID 2000；普通无线 ADB 模式也为 UID 2000。服务或连接不可用时会提示失败，不会静默切换到更高权限

预设快捷命令点击后填入输入框，超出一行自动换行。输出区域可展开为全屏，保留输入、输出、执行身份与任务状态，可继续输入并复制输出

## 已保存命令与独立 ADB 服务

1. 在终端选择 Shell 或 ADB，进入「已保存命令」或点击「添加命令」
2. 填写名称与内容，保存后可编辑、删除或主动执行，最多 50 条，Shell 与 ADB 分类保存
3. 执行前核对完整命令与实际身份，仅在确认后运行。自定义命令仅保存在本机，不会在开机时或服务启动时自动执行，也不纳入设置备份

Scene 和黑阈的受支持签名版本需要独立 ADB 服务，而不是普通 Shizuku 或 MonetSU API 授权。在 MonetSU 以 Shell UID 2000 启动后，进入「设置 → ADB 命令激活」选择目标应用；按需开启受支持应用的自动激活，下一次 MonetSU 服务启动时尝试执行。此功能与自定义命令无关，不支持任意包名或将任意已保存命令设为开机任务

## 外部 Termux

MonetSU 不包含完整内嵌 Termux 环境，提供与已安装官方 Termux（0.109 或更新版本）的命令集成

1. 安装并打开 Termux，在 Termux 自身的 `~/.termux/termux.properties` 中设置 `allow-external-apps=true`，按 Termux 指引重新加载设置
2. 在 Android 设置中为 MonetSU 授予 Termux 的执行命令权限；在 MonetSU 终端打开 Termux 入口，选择「外部 Termux」
3. 主动输入并执行可信的非交互式命令；支持查看标准输出、错误输出及退出状态。外部模式在 Termux 自身环境运行，不获得 Root 或 ADB 身份
4. 如需 rish UID 2000 模式，通过终端工具导出当前版本未修改的 `rish` 与 `rish_monetsu.dex`，将两份文件复制到 Termux 私有主目录。保留导出文件的 PKG 设置，先以 Shell UID 2000 启动 MonetSU，并按提示授权 Termux
5. 选择 rish 模式后，MonetSU 检查导出文件和实际 UID，执行 Android Shell 而非 Termux 软件包。可在设置启用新会话默认选择 rish（默认关闭），仍须主动点执行，且不能将 Root 服务当作 Shell 使用

离开页面或停止等待结果不等于终止外部命令；如需停止，请到 Termux 中处理。MonetSU 在内存中展示响应，不持久保存此次外部命令输出；Termux 及所执行命令可能独立保存数据或联网。不再使用集成时撤销上述两项授权

## 相关设置与安全

- 模块访问模式默认安全模式，保留原先的明确选择。仅对可信模块切换为其他访问模式
- 首次使用帮助卡片可关闭；设置页面仍提供帮助入口
- 设置页底部附近提供「恢复默认设置」，确认后只恢复列入清单的外观、导航、语言及常规偏好，包括默认 wireless 启动选项；不会清空 ADB 密钥、应用授权、图形兼容保护、安全配置、插件、日志、已保存命令或正在运行的服务
- 不要保存含有私钥、密码或令牌的命令，不要运行来源不明的脚本。终端输出可能包含个人数据，分享前请脱敏

---

## English

Applicable to MonetSU 57.27.0101 and later versions containing these features. Run trusted commands only on devices you own or are authorized to manage.

### Terminal modes and execution identity

Open Terminal and select Shell or ADB for command syntax, then ADB/Shell (UID 2000) or Root (UID 0) for execution identity. Shell under UID 2000 requires a live authorized Shell service or valid local ADB connection. ADB mode with UID 2000 requires a real authorized ADB connection and supports commands such as `adb devices`, `adb get-state` and `adb shell <command>`. Root requires a live UID 0 MonetSU service; Root with ADB syntax supports only `adb shell <command>` and never fabricates device-list or connection results. No silent escalation occurs. If a function needs UID 2000, use an authorized wireless ADB start or Root startup with privilege reduction.

Preset commands fill the input without executing and wrap onto new lines. Expand output for full-screen viewing or continued input, retaining the current command, result and identity.

### Saved commands and independent ADB services

Choose Shell or ADB, then add a named command under Saved commands. Save, edit, delete, or explicitly run commands (up to 50, categorized by mode). They remain on this device, are excluded from the settings backup, and never execute automatically at boot or service startup.

Supported signature-verified versions of Scene and Brevent need their own independent ADB service. Start MonetSU as Shell UID 2000, choose the supported app under Settings → ADB command activation, and optionally enable supported auto-activation for the next service start. This is separate from saved commands and does not enable arbitrary boot scripts.

### External Termux integration

MonetSU does not include a full embedded Termux runtime. Install official Termux 0.109 or newer. In Termux, set `allow-external-apps=true` in `~/.termux/termux.properties` and reload the configuration according to Termux instructions. Grant MonetSU the Android permission to run Termux commands. Open the Termux terminal option, choose External Termux, and explicitly run noninteractive commands in the installed Termux environment. This mode is not ADB or Root.

For optional rish mode, export the current unmodified `rish` and `rish_monetsu.dex`, copy both into Termux private home without changing PKG, start MonetSU as Shell UID 2000 and grant Termux authorization when prompted. The integration checks exported files and actual UID. It runs Android Shell, not Termux packages, and refuses a Root service. Default-to-rish is off unless selected; a command still needs a manual Run action.

Stopping the wait or leaving the page does not stop an external command; stop it in Termux if needed. MonetSU displays returned stdout, stderr and status in memory, and does not persist this output. Termux and the actual command can independently log or use the network. Revoke both integration grants when no longer needed.

### Settings and safety

Module access defaults to Safe mode; prior explicit selections are preserved. First-use help is dismissible and remains available in Settings. Restore defaults, near the bottom of Settings, requires confirmation and resets only allowed general preferences; pairing data, authorizations, graphics compatibility, security settings, modules, logs, saved commands and the running service are kept. Avoid storing secrets in commands; inspect and redact any output before sharing.
