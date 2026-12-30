# 旧版 rish 兼容 / Legacy rish compatibility

## 中文

- 默认关闭。在设置中开启「旧版 rish 兼容」并允许通知后，打开 MonetSU 且现有 Root/ADB 服务已连接时，可保持管理端进程在后台可连接，减少系统冻结管理端导致的短时 Binder 请求超时
- 此功能显示低优先级通知，服务断开或关闭选项后停止；不主动启用无线调试、不自动启动特权服务、不授予应用 Root/ADB 权限
- MonetSU 导出的新版 rish 文件区分 Binder 请求与客户端连接阶段的超时。收到 Binder 后取消请求计时，完成客户端连接后取消连接计时；人工授权等待不计入这两个时限。更新后请重新导出当前版本的 rish 与 rish_monetsu.dex
- 仍然需要真实的客户端身份、有效 Binder 及已获授权或人工确认，未授权/撤销授权的应用不能通过此功能取得特权
- 对固定寻找原版 Shizuku APK 包名、类名或特定 APK 内部原生库布局的旧客户端，不承诺完全兼容。本功能并不更改 MonetSU 包名，不修改第三方客户端，也不提供旧版客户端的额外授权别名
- 若仍超时，请反馈设备型号、Android/系统版本、客户端版本、服务启动方式、开启选项前后的复现步骤及脱敏连接/崩溃日志，不要公开配对码、ADB 密钥或完整设备日志

参考：[Shizuku+ 的旧版 rish 兼容说明](https://github.com/thejaustin/ShizukuPlus/blob/7dc2289581b7df12dd49e8603b7445ac3d217d08/docs/MT_COMPAT.md) 中的管理端进程保活思路（Apache-2.0）；MonetSU 采用独立的显式前台入口和生命周期策略，不复制其授权路径、旧包名兼容层或 APK 重打包实现

## English

Legacy rish compatibility is off by default. Enable it in Settings and permit notifications; once an authorized service is connected and MonetSU is in the foreground, a visible, low-priority foreground notification keeps the manager process reachable for short-lived Binder requests. The helper stops when disabled or disconnected. It cannot start or grant a privileged service, enable debugging, or bypass existing caller checks.

The updated MonetSU rish export separates its Binder-request and client-attachment deadlines from the user's authorization decision. Re-export both files after updating. Clients hardcoded to the stock Shizuku package, class names or native-library layout are a separate compatibility problem and are not guaranteed to work with MonetSU. No third-party app is modified.

Reference: [Shizuku+'s legacy rish compatibility documentation](https://github.com/thejaustin/ShizukuPlus/blob/7dc2289581b7df12dd49e8603b7445ac3d217d08/docs/MT_COMPAT.md) (Apache-2.0). The manager-reachability concept informed this original implementation; its permission path, legacy stock-package aliasing and APK repackaging implementation were not copied.

## Test plan / 测试计划

1. New/updated install with default off: start a service, leave MonetSU foreground, verify no legacy-compatibility foreground notification or service is started.
2. Enable with notifications denied, while no Binder is connected, and while the device is locked: no keep-alive service; UI remains usable.
3. Enable with an active, authorized Root or Shell service and notifications allowed: verify visible notification. Leave the manager and request the existing Binder from an authorized legacy client. Compare timeout behavior, not just manager process visibility.
4. Verify denied, never-granted and revoked clients cannot create a privileged rish host with the helper enabled; exercise both Root and Shell identities.
5. Disable option, stop privileged service, or block the notification channel: helper stops. Force-stop manager: helper must not restart itself.
6. Export the current rish to an authorized terminal; initiate a permission prompt and wait beyond the five-second connection deadline before approving or denying. Approval must still follow ordinary caller checks; denial must not create a host. If the manager does not respond or the client does not attach, a bounded timeout must still occur.
7. Validate on Android 12 and later, including affected OEM devices. Unit tests and build checks alone cannot establish full legacy client interoperability.
