# 项目结构与工作原理 / Architecture

[English](#english) · [README](README.md) · [安全政策](SECURITY.md) · [测试指南](TESTING.md)

MonetSU 基于 Shizuku 进行独立维护与扩展，采用 Android 客户端、服务端和公开 API 分模块结构。服务不是 Root 获取工具；ADB 模式以 Android Shell 身份运行，Root 模式依赖设备已有并经用户确认的 Root 权限

## 模块职责

| 模块 | 职责 |
| --- | --- |
| [manager](manager/) | 应用界面、授权管理、启动与恢复、ADB 配对、应用管理、模块和诊断；Liquid Glass 兼容渲染逻辑位于此处 |
| [server](server/) | 特权服务、调用者身份与授权验证、按当前身份执行受支持的操作，例如冻结与恢复 |
| [starter](starter/) | 服务启动器及启动阶段的身份与环境准备 |
| [shell](shell/) | 构建终端 Shell 启动支持，与 [rish](api/rish/) 配合 |
| [common](common/) | 管理端、服务端共享的基础代码 |
| [api/aidl](api/aidl/)、[api/shared](api/shared/) | Binder 协议、共享数据与常量 |
| [api/api](api/api/)、[api/provider](api/provider/) | 客户端 MonetSU API、Binder 接收与连接管理 |
| [api/server-shared](api/server-shared/) | 服务端共享的客户端记录、UserService 等管理基础 |
| [shizuku-compat](shizuku-compat/)、[dhizuku-compat](dhizuku-compat/) | 可选的兼容包及协议接入辅助，具体能力取决于系统、服务状态和已有授权 |

## 服务与授权流程

```text
用户选择启动方式并确认系统授权
    ↓
manager / starter → server（ADB Shell UID 2000 或已有 Root UID 0）
    ↓
向兼容客户端 Provider 交付 Binder
    ↓
客户端发起授权请求 → MonetSU 校验身份并由用户决定
    ↓
服务继续校验授权及实际运行身份 → 执行受支持的调用
```

收到 Binder、声明兼容权限名称或安装兼容插件不等于获得授权。服务断开或用户撤销授权后，客户端必须停止或重新检查对应操作。Root 降权启动会将服务切换至 Shell 身份，仍受到系统安全策略限制。Dhizuku 兼容仅实现部分能力，依赖有效的设备或资料所有者状态及用户授权

## 终端与恢复边界

- 启动恢复按已保存 ADB 身份和明确用户设置尝试，开机任务及首次前台补偿均受系统权限、实际解锁、手动停止和网络条件限制，详见 [启动恢复](docs/startup-recovery.md)
- Shell/ADB 终端按实际身份路由；自定义命令只存储、编辑和主动执行，不是自动化任务。Termux 通过已安装应用的 RUN_COMMAND 接口及明确授权接收非交互式命令，rish 只接入真实 UID 2000，详见 [终端指南](docs/terminal-guide.md)
- 恢复默认设置只移除明确的偏好键，保留配对密钥、应用授权、模块、日志和已保存命令

## 兼容与安全边界

- 无线调试依赖系统配对及已有授权；传统 TCP 模式可能暴露在网络中，不应默认开放新端口。启动重试与进程守护必须尊重手动停止及系统后台限制
- Android API 和厂商系统限制可能导致操作失败；不应通过绕过权限检查解决兼容问题
- 应用与模块的特权行为由当前服务身份、用户授权和系统策略共同决定，不应视作普通应用得到完整 Root 权限
- 玻璃渲染采用项目共享控件及 [Glasmio 构建集成](manager/glasmio.gradle)，保留正常与兼容渲染路径；不得为追求视觉效果而删除兼容回退
- 授权与隐私说明见 [PRIVACY.md](PRIVACY.md)、[安全建议](docs/security-recommendations.md)，开发者接入示例见 [MonetSUAuthorizationActivity.java](docs/developer/MonetSUAuthorizationActivity.java)

---

## English

MonetSU is an independently maintained Shizuku derivative with separate manager, server, starter, shell and client API modules. It does not obtain Root for a device; ADB starts a Shell-identity service, while Root startup requires existing user-authorized Root.

- [manager](manager/) owns UI, pairing, service control, authorization management, device tools, and Glass compatibility rendering.
- [server](server/) implements the privileged service, validates caller identity and authorization, and executes supported operations within its actual identity.
- [starter](starter/) prepares service startup; [shell](shell/) and [rish](api/rish/) provide terminal-related support.
- [common](common/) and [api/server-shared](api/server-shared/) contain shared code. [AIDL](api/aidl/) and [shared](api/shared/) define Binder contracts and shared data; [api/api](api/api/) and [api/provider](api/provider/) supply client APIs and Binder delivery/connection management.
- [shizuku-compat](shizuku-compat/) and [dhizuku-compat](dhizuku-compat/) are optional compatibility packages, subject to platform restrictions and the documented authorization scope.

The user initiates startup; the service runs under Shell UID 2000 or authorized Root UID 0. A compatible provider receives a Binder, but the app must separately request user authorization. The server checks authorization and caller identity; all operations remain restricted by the service identity and Android policies. Reduced-privilege Root startup operates as Shell; Dhizuku compatibility is partial and requires the applicable owner state and authorization.

Wireless debugging is based on existing pairing. Traditional TCP may expose a network listener. Recovery must honor manual stop and OS restrictions. Manufacturer and Android differences can prevent operations; do not bypass authorization checks. Glass UI changes should preserve shared controls and fallback rendering, with the integration in [manager/glasmio.gradle](manager/glasmio.gradle).

Guarded boot recovery can reuse the existing identity and retry once after a missed boot task, respecting permissions and manual stop. Terminal routes use actual service identities. Saved commands do not run automatically. External Termux integration uses the installed app’s authorized RUN_COMMAND interface, with rish restricted to UID 2000. Restore defaults removes only allowlisted preferences. See [startup recovery](docs/startup-recovery.md) and [terminal guide](docs/terminal-guide.md).

Read the [security policy](SECURITY.md), [privacy notice](PRIVACY.md), [security recommendations](docs/security-recommendations.md) and [client integration example](docs/developer/MonetSUAuthorizationActivity.java).
