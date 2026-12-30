# Charging tools / 充电工具

MonetSU provides two entries at the bottom of Settings → System tools:
bypass charging guidance and native charging-limit protection settings.

Android's public BatteryManager API reports battery/charging properties; it
does not provide a portable hardware bypass or charge-limit setter. Manufacturer
and brand determine which instructions to show, not whether a particular phone
actually supports the feature. The manufacturer's firmware and charger determine
what is available.

MonetSU does not write charge-control sysfs nodes, change vendor-private settings,
simulate battery unplugging, alter thermal protection, or claim that a reported
battery current proves direct power delivery. It opens only public system
settings intents for charging-limit configuration. No Root or ADB permission
is needed for these entries.

中文版：设置 → 系统工具底部提供旁路供电指引与原生充电上限保护入口，根据厂商显示操作指引，不判定具体机型已支持，不使用模拟拔电、私有参数写入或关闭温控，不需要 Root 或 ADB 权限

Official references:
- [Android BatteryManager](https://developer.android.com/reference/android/os/BatteryManager)
- [vivo game assistant/direct power supply](https://live.vivo.com/qna/before-live-setting)
- [Samsung Pause USB PD charging when gaming](https://www.samsung.com/uk/support/apps-services/pause-usb-pd-power-delivery-charging-when-gaming-feature-on-your-galaxy-device/)
- [Samsung battery protection](https://www.samsung.com/ca/support/mobile-devices/set-a-maximum-charge-level-on-your-samsung-galaxy/)
- [Google Pixel charging optimization](https://support.google.com/pixelphone/answer/17412942)
