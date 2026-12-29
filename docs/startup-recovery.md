# 启动恢复与传统 TCP 兼容 / Startup recovery and legacy TCP compatibility

## 启动恢复

系统软重启可能使旧进程的系统 Binder 失效。MonetSU 服务及离线启动助手监听系统服务死亡，主动退出自身进程，旧文件锁由系统释放。手动启动在确认没有可用 Binder 且启动器明确标识同一安装实例后，可限一次安全恢复；身份不符或平台不支持安全 PID 描述符时停止，不无条件清理进程或锁文件

正常硬重启后不保留原进程。已授权无线调试复用原有加密保存的 ADB 密钥，重新发现可用端口；临时 Keystore 或网络错误不应清除配对记录。自启动遵循原有用户设置、系统解锁及授权条件。系统撤销授权时，用户应重新发起配对，不绕过系统授权

## 华为 / 荣耀传统 TCP

适用于仍支持 Android 应用及 ADB 的设备。当开发者选项缺少原生无线调试入口时：

1. 在可信网络环境，通过系统提供的入口或已确认 USB 调试授权的电脑，先开启传统 ADB TCP 监听（常见端口为 5555）
2. 打开 MonetSU 的启动方式 / 华为兼容启动 / 传统 TCP 启动，输入现有端口并选择接入
3. 首次授权时解锁设备，在 Android 系统 RSA 调试确认框选择允许；拒绝或系统未显示授权框时无法继续
4. 验证授权连接后手动启动服务；如希望重启后重连，可按需选择「已授权 TCP 自启」。仅重连系统仍保留的已授权端口，不自动开启新监听

传统 ADB TCP 不是 TLS 无线调试，也不会授予 Root；系统监听可能对局域网开放，不能在不可信网络使用。MonetSU 的客户端仅连接本机地址并要求有效 RSA 认证和 Shell UID，不接入免认证服务。部分 ROM 禁止传统 TCP 或不显示授权框，需使用已授权电脑 ADB 或合法 Root 启动方式。纯血鸿蒙不支持 Android ADB 的设备不适用

## English

The server and offline helper retire themselves if critical framework Binder services die. After a manual start times out, recovery is limited to a verified same-installation process and an exact PID descriptor. It fails closed on identity mismatch or missing kernel support. No lock files are blindly deleted. A hard reboot requires a new service process; configured automatic startup reuses the existing encrypted ADB identity and rediscovers the current endpoint. Temporary errors do not replace saved keys.

For Huawei/HONOR devices without a wireless debugging settings page, select the separate legacy TCP startup path for an already enabled local listener (usually port 5555). If inactive, use the system's own supported setting or authorized USB ADB. First-time enrollment requires explicit Android RSA consent while unlocked; then a fresh authenticated connection verifies the saved key. Optionally select authenticated TCP startup on boot to reconnect only when the system keeps the listener available. Non-TLS ADB can be visible to the local network; use a trusted network and never enable an unauthenticated listener. This is not a Root escalation, and devices without Android ADB cannot use this path.

## 可选无障碍辅助配对 / Optional accessibility pairing assistance

默认关闭。已主动授予 MonetSU 无障碍权限的用户，可在无障碍模式设置中开启辅助配对，然后在无线调试配对教程内明确发起辅助配对，手动打开 Android 系统配对码弹窗。仅在 60 秒有效窗口内匹配系统签名、指定控件及本机配对端口后使用配对码，不自动点击系统授权，不保存或上传配对码；无法识别的界面继续支持手动输入。该能力涉及访问系统设置窗口内容，须按实际平台政策审核，不代表应用已获得分发平台批准

Off by default. Users who have enabled MonetSU accessibility may opt in under Accessibility mode and explicitly initiate help in the pairing tutorial, then manually open the Android pairing-code dialog. A one-shot, 60-second session checks the trusted Settings identity, expected fields, and matching local pairing port; it does not automatically approve system permissions or retain/upload the code. Unsupported OEM dialogs use the manual path. This accessibility capability requires accurate distribution-platform disclosure and review.

## 57.27.0101 起：无线启动、恢复和 TCP 设置

- **首次配对**：无线调试启动时，按 Android 系统提示授予本地网络访问权限（Android 17 及以上）。开启开发者选项和无线调试，在系统中选择使用配对码配对设备；若 MonetSU 的通知可用，可通过通知提交系统配对码。若无通知、自动发现异常，可选择 MonetSU 配对教程中的「手动配对」，输入系统显示的六位码及实际配对端口。不要把页面上常驻的无线连接端口误当配对端口
- **已配对的开机恢复**：未明确选择过开机模式时，默认无线调试自启，并默认启用恢复无线调试。原有明确选择保持不变。仅在具备已有配对、修改安全设置权限、开发者选项开启、主用户已解锁、可信 Wi-Fi 等必要条件，且未主动停止或受系统限制时尝试恢复。若开机任务遗漏，在首次打开应用且启动稳定后可按相同约束补偿一次，不会反复强制开启或自动授权
- **离线启动不同于跨重启保活**：准备好的离线启动器可以在本次开机内断开 Wi-Fi 后重新启动服务。硬重启会结束旧进程，但已保存配对身份在系统仍认可时可用于重新连接；无需承诺每次重启均免授权或无需网络
- **传统 TCP 接入与发现**：在设置的 ADB TCP 模式中选择发现已授权本机 TCP 端口，或输入系统当前已开放的端口（常见为 5555）并主动接入。发现仅检测已知本机候选并验证现有密钥，不扫描局域网；系统中的 TLS 无线调试端口不等于传统 TCP 监听。首次 RSA 授权仍需系统真实确认。若设备没有可用 Android ADB，需要系统支持的电脑启动或已有 Root 路径；纯血鸿蒙/HDC 及卓易通兼容环境不保证成功
- **无线调试以 Root 身份运行**（默认关闭）：手动无线 ADB 启动时，可在设备本身已有 Root 且真实授权后使用 Root，明确未获授权时回退 Shell；Root 降权优先，不改变开机、恢复及离线启动路径
- **无线启动后启用 TCP**（默认关闭）：仅在用户主动手动 TLS 启动成功后尝试设置中配置的固定或随机 TCP 端口并验证授权。非 TLS 监听可能对局域网开放，关闭开关仅阻止未来自动启用，已开启的监听需主动关闭。Root 持久 TCP 仍是另一项可选设置，不保证普通设备重启后保留监听

小米 18 Pro 上此前曾由用户确认重启后手动离线启动无需再次配对；这不等于所有机型开机自动恢复、华为/荣耀/卓易通及 Root/TCP 已完成真机验证。反馈请附版本、机型、系统、复现步骤和脱敏日志，详见 [兼容性测试记录](compatibility-matrix.md)

## Since 57.27.0101: Wireless recovery and TCP settings

- **Manual TLS pairing:** Grant local network access when required (Android 17+), enable developer options and wireless debugging, and open Android's pairing-code dialog. Use the MonetSU notification if available, or enter the displayed six-digit pairing code and actual pairing port in its manual pairing screen. Do not use the ordinary wireless connection port as the pairing port.
- **Boot recovery:** Wireless boot startup and wireless restoration are implicit defaults where there is no explicit choice. Existing choices are preserved. Recovery requires existing pairing, appropriate secure-settings permission, enabled developer options, an unlocked primary user and trusted Wi-Fi when applicable; it honors manual stops and system restrictions. A missed boot task may be compensated once when opening the app after startup settles, under the same safeguards. It does not repeatedly force the setting or automatically grant permissions.
- **Offline use:** An authorized prepared helper can restart the service without Wi-Fi within the same boot session. Hard reboot ends the old process; saved pairing can be reused only while the OS accepts it. Do not expect every device to start without network access or fresh consent after revocation.
- **Legacy TCP:** Discover authorized local TCP ports or explicitly connect to an existing listener (commonly 5555). Detection checks known local candidates using the existing key; it does not scan the LAN. TLS connection ports and non-TLS TCP listeners are distinct. New keys need the Android RSA prompt. Devices lacking Android ADB, native HarmonyOS/HDC and Zhuoyitong compatibility environments may not support this method.
- **Wireless Root opt-in:** Off by default; a manual authenticated wireless start can try existing authorized su, fall back to Shell on definite denial/unavailability, and honors Root privilege reduction first. Boot, recovery and offline paths are unchanged.
- **TCP after wireless startup opt-in:** Off by default; after a successful manual TLS start, try and verify the configured fixed/random listener. A non-TLS listener may be reachable on the LAN. Turning off the preference only prevents future automatic activation; close an active listener explicitly. Root persistent TCP is a separate optional feature.

Earlier manual offline startup without re-pairing was reported by the Xiaomi 18 Pro user; unattended boot, Huawei/HONOR/Zhuoyitong and Root/TCP still require device-specific verification. See the [compatibility record](compatibility-matrix.md).
