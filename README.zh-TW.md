<p align="center">
  <img src="manager/src/main/res/drawable-nodpi/ic_launcher.png" alt="MonetSU 應用程式圖示" width="120" height="120">
</p>

<h1 align="center">MonetSU</h1>

<p align="center">
  <a href="README.md">简体中文</a> | <strong>繁體中文</strong> | <a href="README.en.md">English</a> | <a href="README.bo.md">བོད་སྐད།</a> | <a href="README.tr.md">Türkçe</a> | <a href="README.ar.md">العربية</a><br>
  <a href="README.id.md">Bahasa Indonesia</a> | <a href="README.ru.md">Русский</a> | <a href="README.ja.md">日本語</a> | <a href="README.ko.md">한국어</a> | <a href="README.ug.md">ئۇيغۇرچە</a> | <a href="README.hi.md">हिन्दी</a><br>
  <a href="README.pt.md">Português</a> | <a href="README.es.md">Español</a>
</p>

<p align="center">
  <strong>MonetSU 是擁有獨立原生授權 API 的 Android 開發除錯與授權管理專案<br>
  一款建議在 Android 17 及以上版本使用的完全免費開源工具專案，支援無線偵錯、電腦 ADB 和 Root 啟動、授權服務自動啟動與離線重啟，提供應用程式授權、ADB 外掛、應用程式凍結、NFC 讀寫、充電控制、權限自訂、凱撒模式、應用程式防火牆、自動化 Intent、無障礙授權管理、裝置安全模式、超級外部工具、自動化整合與終端機命令 Termux 工具，採用 iOS 即時液態玻璃（Liquid Glass）UX 設計</strong>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU"><img src="https://img.shields.io/static/v1?label=GitHub&amp;message=monetcarlos2026%2FMonetSU&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="GitHub · monetcarlos2026/MonetSU"></a>
  <a href="LICENSE"><img src="https://img.shields.io/static/v1?label=License&amp;message=Apache-2.0&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="License · Apache-2.0"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/releases"><img src="https://badgen.net/github/assets-dl/monetcarlos2026/MonetSU/total?label=GitHub%20Downloads&amp;color=1855a5&amp;labelColor=343e50&amp;cache=300" alt="GitHub 累計發行附件下載次數"></a>
  <img src="https://img.shields.io/static/v1?label=Design%20Style&amp;message=Liquid%20Glass&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="Design Style · Liquid Glass">
</p>

<p align="center">
  <a href="#相容性"><img src="docs/badges/platform.svg" alt="Platform · Android"></a>
  <a href="#相容性"><img src="docs/badges/android.svg" alt="最低支援 Android 12（API 31）"></a>
  <a href="#相容性"><img src="docs/badges/api-level.svg" alt="Android API Level 31 及以上"></a>
  <a href="#相容性"><img src="docs/badges/shizuku-api.svg" alt="相容 Shizuku API 13.6"></a>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU/actions/workflows/android-ci.yml"><img src="https://github.com/monetcarlos2026/MonetSU/actions/workflows/android-ci.yml/badge.svg?branch=main&amp;event=push" alt="Android CI"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/actions/workflows/security-codeql.yml"><img src="https://github.com/monetcarlos2026/MonetSU/actions/workflows/security-codeql.yml/badge.svg?branch=main&amp;event=push" alt="Security CodeQL"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/actions/workflows/quality-supply-chain.yml"><img src="https://github.com/monetcarlos2026/MonetSU/actions/workflows/quality-supply-chain.yml/badge.svg?branch=main&amp;event=push" alt="Android quality and supply chain"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/actions/workflows/release-verification.yml"><img src="https://github.com/monetcarlos2026/MonetSU/actions/workflows/release-verification.yml/badge.svg?event=release" alt="Verify official release APK"></a>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU/releases"><img src="docs/badges/download-github.svg" height="26" alt="GitHub Releases"></a>
  <a href="https://gitee.com/monetcarlos/monetsu/releases"><img src="docs/badges/download-gitee.svg" height="26" alt="Gitee Releases"></a>
  <br><a href="https://github.com/monetcarlos2026/MonetSU/releases/tag/v60.27.0101"><strong>MonetSU 60.27.0101</strong></a> · <a href="CHANGELOG.md">CHANGELOG</a> · <a href="https://github.com/NEORUAA/Glasmio/tree/ee1e02054de7e70339ee43f25a3efb5885c18350">Glasmio 0.1.8</a>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU/releases/latest">下載</a> · <a href="#monetsu-preview">介面預覽</a> · <a href="#monetsu-comparison">功能比較</a> · <a href="#monetsu-startup-guide">啟動指南</a> · <a href="#monetsu-api-guide">開發者 API</a>
</p>

> **重要安全提示**
>
> **專案用途與立場** — MonetSU 僅以開發者在合法授權的裝置與環境中進行軟體開發、偵錯和測試為設計與推薦用途。專案不贊同、不鼓勵將其用於與上述目的無關的用途，也不為此類用途提供背書或專門支援。本聲明僅說明專案定位與維護立場，不修改適用的開源授權條款
>
> 請僅在本人擁有或已取得合法授權的裝置與環境中使用 MonetSU，遵守適用法律。ADB / Root 權限、第三方應用程式及外掛具有安全風險，請謹慎授權並先備份重要資料。專案不支持違法用途，第三方透過 MonetSU 取得授權後自行執行的操作由相應主體依法負責，軟體依適用的開放原始碼授權條款提供，依法不得免除的責任不受本說明影響。詳見[免責聲明與安全使用說明](DISCLAIMER.md) · [English](DISCLAIMER.en.md)
>
> [安全政策](SECURITY.md) · [安全建議](docs/security-recommendations.md) · [隱私說明](PRIVACY.md) · [開源安全審計](SECURITY_AUDIT.md)
>
> **全球合規與審核適配**：MonetSU 面向全球使用者，持續努力遵循不同國家和地區適用的法律法規、隱私與資料保護要求，以及應用程式分發平台的審核與安全政策。各地與各平台的要求可能不同並持續變動，本專案不聲稱已通過所有地區或平台的審核；如有遺漏或可改進之處，歡迎透過 [Issues](https://github.com/monetcarlos2026/MonetSU/issues) 或 [Pull Request](https://github.com/monetcarlos2026/MonetSU/pulls) 補充當地要求及參考依據，共同完善專案

## 專案簡介

本專案面向 **2027 年度** 進行開發與持續維護，首個正式發行版本 [MonetSU 27.0.0](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.0.0) 於 **2026 年 12 月 21 日** 發布，推薦使用 [最新版本](https://github.com/monetcarlos2026/MonetSU/releases/latest)

MonetSU 是獨立執行、獨立維護的 Android 授權管理器，核心採用 [MonetSU 原生授權 API](#monetsu-api-guide)，擁有獨立服務、授權體系與套件名稱 `com.monetcarlos.monetsu`。Shizuku API 13.6 僅作為相容介面支援既有用戶端，原生 MonetSU 接入及執行無須安裝原版 Shizuku；並提供部分 Dhizuku 相容能力。完整原始碼由獨立 GitHub 儲存庫維護

透過無線偵錯、電腦 ADB 或現有的 Root 環境啟動 MonetSU 服務後，獲得使用者授權的第三方應用程式，可透過服務呼叫其執行身分允許的系統 API，無須應用程式本身取得 Root 權限。MonetSU 支援 Android 12（API 31）及以上版本，建議在 Android 17 或更新版本上使用

<a name="monetsu-preview"></a>

## 介面預覽

![MonetSU 58.27.0101 · English-localized interface preview (translated text overlay)](docs/screenshots/monetsu-preview-58-en.png)

[58.27.0101 相容性測試與 Android 12 模擬器設定頁截圖](docs/compatibility-matrix.md)

**60.27.0101** · 正常模式採用 Glasmio 0.1.8，修正 vivo 和 iQOO 的玻璃變黑問題，保留手動相容模式。可在外觀設定切換頂欄樣式和返回動畫，分別調整強調色、滑桿和開關顏色。啟動失敗時可查看診斷建議

[60.27.0101](docs/startup-enhancements-preview.md) · [LumaGlass MIT](third_party/lumaglass/README.md) · [LSPosed](docs/lsposed-helper.md) · [Charging](docs/charging-tools.md)

## 專案定位

MonetSU 是獨立維護的 Android 開發除錯與授權管理專案，不只是改名或改介面的 Shizuku 分支。具備獨立套件名稱、服務、授權紀錄、[MonetSU 原生 API](api/api/src/main/java/com/monetcarlos/monetsu/MonetSU.java) 與開發者整合體系；Shizuku API、Dhizuku 為相容層，不需預先安裝原版。GitHub 儲存庫獨立於 Fork 網路維護，源自 Shizuku 開源程式碼並保留適用授權與 [NOTICE](NOTICE) 署名，並非從零實作

<a name="monetsu-system-requirements"></a>

## 系統需求

| 項目 | 需求 |
| --- | --- |
| **Android 版本** | 最低 Android 12（API 31），建議 Android 17（API 37）以上，較新系統以實際相容性為準 |
| **CPU 架構** | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| **服務啟動** | 已授權的無線除錯、電腦 USB ADB 或現有 Root，無需安裝 Shizuku |
| **權限需求** | 特權功能需啟動 MonetSU 並取得使用者授權；一般 NFC 無需 ADB/Root |
| **儲存空間** | 正式 APK 約 8.6 MB（60.27.0101）；安裝後因裝置、快取和外掛而異 |
| **選用條件** | 無障礙輔助配對需主動授權；HDR、NFC、旁路供電受系統與硬體限制 |

<a name="monetsu-comparison"></a>

## 授權管理器與進階工具功能比較

參考 MonetSU 58.27.0101 與其他專案截至 2026-12-30 的公開文件，聚焦獨立 API、相容性、啟動恢復與裝置工具，非完整功能、效能排名或全機型實測

本表僅供使用者依需求選擇工具，並非專案優劣、技術水準、安全性或開發者能力排名。各專案定位、實作及維護階段不同，我們尊重所有開發者的貢獻，不鼓勵貶低、引戰或惡意比較。✅ 表示本次資料核對支援，◐ 表示相關或有條件支援，✕ 僅表示本次公開原始碼與文件未檢出相應內建實作或明確不適用，不代表永久不支援。★ 表示 MonetSU 自身特色實作或整合，不代表獨占功能或限制其他專案依法實作類似能力。如有遺漏、版本變更或統計差異，歡迎透過 Issue 提供可核實資料，我們會修正

離線重啟指本次開機週期內、已有授權且離線輔助程式仍有效時，無 Wi-Fi 重新啟動授權服務，並非手機重啟後免授權。自動恢復受使用者設定、系統與裝置限制，尊重手動停止

液態玻璃樣式是本表對視覺風格的區分，並非 Apple 官方認證、iOS 系統相容性或渲染效能排名；其他專案未檢出同類明確樣式，不代表沒有任何玻璃效果。授權條款依各儲存庫主 LICENSE 及可核實的獨立 API、元件授權列示，主專案授權在前，並非完整第三方依賴清單；以各專案實際授權及 NOTICE 為準

| 功能 | [**MonetSU**](https://github.com/monetcarlos2026/MonetSU) | Shizuku | Shi\*\*ku N\*\*t | Xhi\*\*ku | Shi\*\*ku P\*\*s | St\*\*ar | Om\*\*Shi\*\*ku | Nig\*\*zuku | She\*\*ry | Shi\*\*kuX |
| --- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| 液態玻璃樣式（視覺風格參考） | **iOS 27.4** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | **iOS 26** |
| 與原版 Shizuku 同時安裝、獨立使用（見說明） | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| [MonetSU 原生授權 API](#monetsu-api-guide) (`com.monetcarlos.monetsu`) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| 超級莫奈外置外掛（官方工具整合入口） | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| 管理器即時液態玻璃（Liquid Glass） | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✅ |
| HDR 高光與選項背景（支援裝置） | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| 完整適配的介面語言數量 | <img src="docs/badges/languages-monetsu.svg" alt="12" height="24"> | <img src="docs/badges/languages-shizuku.svg" alt="21" height="24"> | **7** | **1** | **1** | **2** | **1** | **5** | **1** | **1** |
| 無線除錯 / USB ADB / Root | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Shizuku API 相容 | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| 獨立品牌授權 API（非原版介面） | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✅ | ✕ | ✅ | ✕ | ✅ |
| 獨立 Shizuku 套件相容外掛 | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✅ |
| Dhizuku API / 裝置擁有者 | **◐** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ |
| 開機啟動 / 守護 | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ◐ | ✅ | ✅ | ✅ |
| 已授權本機 TCP / 離線啟動 | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| 離線重啟授權服務（本次開機、已有授權） | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ |
| 應用程式內手動配對 + mDNS | **✅** | ✅ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| 選用無障礙輔助配對 | **✅** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ✅ | ✕ | ✅ |
| Root 降權至 Shell | **✅** | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ | ◐ |
| 舊版 rish 相容模式 | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ◐ |
| ADB ZIP 模組 | **✅** | ✕ | ✅ | ✅ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| 應用程式凍結 / 恢復 | **✅** | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✕ | ◐ | ✅ |
| Android 應用程式權限管理 | **✅** | ✕ | ✅ | ◐ | ✅ | ◐ | ✅ | ✕ | ✅ | ✅ |
| 應用程式防火牆 | **✅** | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| 內建終端 | **✅** | ✕ | ✅ | ✅ | ✅ | ✅ | ✅ | ✕ | ✅ | ✅ |
| 系統日誌 / 診斷 | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| 自動化 Intent | **✅** | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| 生物辨識授權保護 | **✅ ★** | ✕ | ✅ | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ◐ |
| 凱撒模式：已授權離線途徑 | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| 官方 NFC/NDEF 讀寫 | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ |
| 充電上限設定 / 旁路供電指引 | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ✕ | ✅ | ✕ | ✕ | ✕ |
| LSPosed（LSP）輔助啟動模式（需現有 Root 授權） | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Scene / 黑閾獨立 ADB 啟用 | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ |
| Termux 整合 + rish UID 2000 | **✅ ★** | ◐ | ✕ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| 恢復預設並保留授權 | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| 桌面長按 Shortcut 快速入口 | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ◐ | ◐ | ✕ | ◐ | ✕ |
| 桌面圖示樣式 / 相簿自訂捷徑 | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ |
| Shell / ADB 獨立自訂快捷指令 | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| 全螢幕終端輸出並保留工作階段 | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ◐ |
| 本機系統資訊（核心 / SELinux / Seccomp） | **✅** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| 電源管理（重新啟動 / Recovery / Fastboot / 關機 / 熄屏） | **✅ ★** | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ | ✕ | ◐ |
| Wi-Fi / 熱點並行偵測與設定指引 | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✕ |
| 無障礙服務管理 / 已授權恢復 | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ✅ | ◐ |
| 停用自動與手動更新偵測總開關 | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| ADB 模組安全 / 自訂 / 完全存取三檔 | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| 即時日誌 / 本機快照 / 獨立崩潰日誌 | **✅ ★** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Root 啟動失敗後退回已授權無線 ADB | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| 授權後可選固定 / 隨機 TCP 連接埠 | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ | ◐ | ◐ |
| 應用程式內 MonetSU API 開發者整合教學 | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Android CI | **✅** | ⚠ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ⚠ |
| Security CodeQL | **✅** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Android quality and supply chain | **✅** | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Verify official release APK | **✅** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| 使用的開放原始碼授權條款（主專案 / 獨立元件） | **Apache-2.0**<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT<br>LGPL-3.0 | MPL-2.0 | GPL-3.0<br>MIT<br>Apache-2.0 | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT |

CI 比較依據 2026-12-30（臺北時間，UTC+8）各專案公開 GitHub Actions 預設分支最近已結束的相關執行與工作流程設定，可能對應不同提交，非同一環境橫評。✅ 表示相關檢查成功，◐ 表示僅部分涵蓋、已設定但未確認等效檢查通過或步驟被略過，⚠ 表示最近相關公開執行失敗，✕ 表示未檢出等效公開流程，不代表品質或安全性不合格。完整品質與供應鏈項指 Android Lint、已解析 SBOM 和密鑰洩漏檢查；正式 APK 驗證指重新下載已發佈 APK 並校驗簽章、套件資訊及 SHA-256，而非僅建置、簽章或預發行冒煙測試


並存說明：MonetSU 原生介面與原版 Shizuku 授權紀錄獨立，超級莫奈 2.2.23+ 可同時連接兩者；不得同時安裝原版與同套件名稱相容存根。◐ 表示公開資料支援同機安裝、獨立套件或需處理衝突，但未確認雙服務獨立穩定使用；皆受用戶端與裝置限制

語言數按管理端主模組預設可翻譯資源 100% 覆蓋統計（含預設語言；簡繁分計、地區變體不重複、排除品牌名、不可翻譯項及內部設定值）。不計部分翻譯；資源覆蓋不等於全裝置或翻譯品質實測，未計入 README 語種

`v58.27.0101` · `b844bc4` · `32e79c1` · `6ee720e` · `7dc2289` · `bf1e06b` · `8eebdd2` · `10b2a46` · `b828865` · `b17f8c1` · 2026-12-30

✅ 已核對支援　◐ 已核對相關或部分實作　✕ 本次公開原始碼與文件未發現此內建功能，或明確不適用／移除（不代表未來不支援）

★ MonetSU 專屬特色實作 / 整合方案（不代表其他專案無類似能力，不改變開源授權）

特色組合：原生 API 與雙相容外掛、凱撒模式、舊版 rish、NFC、充電系統入口、獨立 ADB 啟用、Termux、選用 LSPosed 助手及液態玻璃。充電僅提供廠商指引與系統入口；凱撒模式及 LSPosed 不繞過 Android 授權。見 [功能與限制](docs/startup-enhancements-preview.md)、[充電工具](docs/charging-tools.md)、[LSPosed](docs/lsposed-helper.md)

<a name="monetsu-startup-guide"></a>

## 進階使用指南：啟動、授權與終端

- **開機啟動模式** — 預設無線偵錯自啟與恢復無線偵錯，保留現有明確選擇。開機任務未完成時，首次開啟應用程式可在符合授權、解鎖及網路條件後補償一次，不保證所有裝置均可自啟。啟用後，在 MonetSU 執行期間 Wi-Fi 重新連線時，或手動啟動無線 ADB 時，恢復先前已啟用且已配對的無線偵錯。需要修改裝置設定的權限，Android 的配對和網路授權要求仍然適用
- **手動配對** — 通知無法使用時，可在 MonetSU 內手動配對。輸入 Android 顯示的六位配對碼與配對連接埠，該連接埠不同於無線連線連接埠
- **無障礙輔助無線配對** — 預設關閉。僅在你主動點擊輔助配對按鈕後，透過無障礙讀取 Android 系統設定中可見的六位 ADB 配對碼與對應連接埠一次，不儲存或分享配對碼
- **傳統 TCP 啟動（華為 / 榮耀）** — 適用於沒有無線偵錯入口的裝置，連接本機已開啟的 TCP 連接埠（通常為 5555）。若尚未開啟，請先透過已授權的電腦 USB ADB 或系統設定開啟。傳統 ADB 未加密，監聽可能對網路開放，請僅在可信網路使用，不會自動開啟連接埠。傳統 TCP 僅連線至已監聽且已授權的本機非 TLS 連接埠，輸入的設定值不表示已開啟。一般 Android 無線偵錯使用 TLS；部分原生鴻蒙使用 HDC 而非 ADB。不要在不可信網路開放 TCP 連接埠
- **發現已授權本機 TCP 連接埠** — 僅使用現有 ADB 金鑰檢查本機已知連接埠，不掃描區域網路其他裝置、不開放連接埠或跳過配對授權
- **無線偵錯以 Root 身分執行** — 預設關閉，手動無線啟動並完成 ADB 授權後嘗試 su；未獲授權時使用 Shell。開機、復原和離線啟動不受影響，降權啟動優先
- **無線啟動後啟用 TCP** — 預設關閉，手動無線 ADB 啟動成功後啟用已設定的固定或隨機 TCP 連接埠；關閉此開關僅阻止後續自動啟用，已開啟的監聽請透過現有關閉操作關閉
- **執行身分** — 指令以 ADB Shell（UID 2000）身分執行。Root 指令以 UID 0 執行，請僅執行可信指令。請先以 Root 模式啟動 MonetSU，再執行 Root 指令。Root 模式僅支援 adb shell 指令，adb devices 與 adb get-state 請使用 ADB 模式
- **已儲存指令** — 最多儲存 50 條指令。僅儲存在本機，不會自動執行。模組存取預設安全模式，僅對可信模組切換其他模式。終端自訂指令僅儲存在本機，經確認才執行，不會隨開機自動運行。Scene 和黑閾的受支援版本需要獨立 ADB 服務。先以 Shell UID 2000 啟動 MonetSU，在設定開啟 ADB 指令啟用並選擇應用；自動啟用會在下次 MonetSU 服務啟動時嘗試
- **Termux** — 外部指令在已安裝的 Termux 應用程式環境中執行，並非 MonetSU 或 Root；僅執行可信指令，MonetSU 不儲存輸出，Termux 可能保留自身記錄。需要官方 Termux 0.109 或更新版本。在 Termux 的 ~/.termux/termux.properties 中設定 allow-external-apps=true，並在 Android 設定中授予 MonetSU 在 Termux 中執行指令的權限。不再使用時可撤銷兩項授權。匯出目前未修改的 rish 與 rish_monetsu.dex，將兩份檔案複製到 Termux 私有主目錄，此整合無需修改 PKG。將 MonetSU 啟動為 Shell UID 2000，依提示授權 Termux。此處執行 Android Shell，而非 Termux 套件
- **Termux 預設使用 UID 2000** — 關閉 · 新建 Termux 指令工作階段時預設選擇已授權的 rish Shell，仍需手動執行指令、連接 UID 2000 服務及授權 Termux。仍可切換至一般 Termux 模式
- **首次使用說明** — 預設指令自動換行，輸出可全螢幕展開並繼續輸入；首次說明卡可關閉且可從設定再次查看，恢復預設設定位於設定下方附近，須確認
- **恢復預設設定** — 恢復外觀、導覽、語言、更新及一般預設設定，包括預設無線開機啟動和恢復無線偵錯選項，仍須符合現有權限及安全限制。保留桌面圖示、圖形相容模式、安全設定、ADB 配對、應用程式授權、外掛程式、日誌、已儲存指令和正在執行的服務
- **Dhizuku** — 授權後，此程式可透過 MonetSU 的 Android 擁有者身分隱藏、暫停或還原符合條件的程式。一律允許僅保留目前安裝的授權，可在裝置擁有者中撤銷
- **性別個人化** — 男性、女性或不設定（不設定並非性別選項）

[啟動與配對](docs/startup-recovery.md) · [終端與 Termux](docs/terminal-guide.md) · [更新記錄](CHANGELOG.md) · [使用說明](SUPPORT.md)

原則上不頻繁更新，僅因使用者回報問題、合理建議或必要安全維護更新。回報請附應用程式及系統版本、裝置型號、重現條件與步驟、截圖、錄影或去識別化日誌；公開 Issue 編號及回報者與更新項目對應

## 特殊應用程式的使用教學

### 僅辨識 Shizuku 的應用程式

部分第三方應用程式只檢查原版 Shizuku 套件名稱 `moe.shizuku.privileged.api`，即使 MonetSU 已啟動，也可能顯示未安裝 Shizuku 或服務無法使用

1. 開啟 MonetSU → 設定 → 相容外掛 → Shizuku 相容外掛，選擇安裝外掛並依系統提示完成安裝
2. 確認外掛顯示「已安裝」，相容存根即已啟用，無須另外啟動 Shizuku 服務
3. 啟動 MonetSU 服務，重新開啟目標應用程式並要求授權，在 MonetSU 中確認授權

相容存根僅供套件名稱辨識，實際權限仍由 MonetSU 獨立管理。原版 Shizuku 或其他同套件名稱的存根須先處理安裝衝突；原生支援 MonetSU 的應用程式無須安裝此外掛

### 需要獨立 ADB 服務的應用程式

部分應用程式需要啟動自己的 ADB 服務，不能只依賴 MonetSU / Shizuku API 授權。目前支援 Scene（`com.omarea.vtools`）與 Brevent（`me.piebridge.brevent`）的相容版本

1. 安裝目標應用程式，透過無線偵錯或電腦 ADB 啟動 MonetSU，確認首頁顯示 ADB 模式、UID 2000
2. 前往「設定 → ADB 指令啟用」，輸入完整套件名稱並點選啟動
3. 等待獨立 ADB 服務執行中的提示，開啟目標應用程式確認服務狀態
4. 如需停止，在應用程式授權頁選擇對應應用程式，從管理選單關閉獨立 ADB 服務

此功能只支援已適配且通過簽章驗證的應用程式版本（主要使用者空間），不支援任意套件名稱或直接在 Root 模式執行。不支援時請遵循該應用程式的官方啟用指引；裝置重新啟動或服務停止後可能需要重新啟用

## 核心功能與改進

### 應用程式授權與開發介面

- **個別應用程式授權**。依請求選擇「一律允許」「僅允許本次」或「拒絕」。授權頁面支援應用程式篩選、狀態查看與多選撤銷；授權診斷可查看最近的連線與授權請求
- **用戶端整合**。應用程式可使用 MonetSU API 檢查及申請權限、監聽授權結果、繫結使用者服務。服務啟動後可向已宣告相容 Provider 的用戶端提供 Binder，用戶端獲得相應授權後即可使用服務
- **Shizuku 相容外掛**。提供可選安裝的內建外掛，支援部分依賴 Shizuku 套件名稱的用戶端。設定頁面可安裝、解除安裝外掛，並提示與原版 Shizuku 的安裝衝突
- **Dhizuku 相容外掛**。提供可選安裝的內建外掛，支援部分依賴 Dhizuku 介面的用戶端，支援安裝、解除安裝及安裝衝突提示
- **身分驗證**。可使用指紋、支援的臉部辨識或螢幕鎖定密碼保護應用程式授權、服務控制等敏感操作，並可優先使用螢幕鎖定密碼，不限制正常開啟應用程式

### 服務啟動、復原與降權

- **多種啟動方式**。支援電腦 ADB、無線偵錯、Root 和已授權的本機 TCP 連線。無線偵錯支援自動探索連接埠、手動輸入連線埠，並在確認系統配對碼後自動啟動
- **離線啟動與無 Wi-Fi 啟用**。透過已授權的無線偵錯成功啟動後，可為本次開機準備離線啟動，在中斷 Wi-Fi 後停止並重新啟動服務
- **ADB TCP 模式**。支援固定連接埠、隨機連接埠及探索已授權的本機連接埠，並提供可選的 Root 持久 TCP 設定。需要現有 ADB 授權，預設關閉；非 TLS 監聽可能被區域網路存取，請僅在可信任的網路使用
- **開機啟動**。支援開機廣播、Root、無線偵錯、離線預先準備以及系統仍保留的已授權 TCP 連線等模式，實際可用方式取決於裝置系統與既有授權
- **斷線自動復原與程序監控**。服務意外停止或停滯時有限次數重試，支援服務停止通知、常駐服務狀態及返回應用程式時重新整理狀態；尊重手動停止與系統限制
- **啟動與背景維持設定**。提供啟動時自動開啟 USB 偵錯（須已授予相應權限）、電池最佳化豁免、廠商自動啟動引導以及啟動時保持螢幕恆亮選項。支援辨識多個主流品牌，並在廠商設定入口不可用時提供手動設定引導
- **華為相容啟動**。主要供仍支援 Android 應用程式及 ADB 的華為裝置（非原生鴻蒙專用系統）嘗試使用，僅連線至本應用程式已獲授權的本機 ADB 服務，不繞過系統安全限制
- **Root 降權啟動**。可開啟「降權啟動」，在使用現有 Root 權限啟動後，讓服務以 Shell 身分執行

### 應用程式管理與擴充工具

- **應用程式防火牆**。提供更安全的裝置管理控制
- **應用程式權限管理器**。可自訂管理應用程式的單一或多項權限
- **免 Root 凍結與復原**。ADB 服務執行時，可依使用者應用程式、系統應用程式及凍結狀態篩選，單選或批次凍結、復原應用程式。凍結前須再次確認
- **獨立 ADB 啟用**。可在 MonetSU 內依套件名稱啟動已支援應用程式的獨立 ADB 服務，並在授權頁面查看狀態或停止服務
- **終端機與系統記錄**。內建 Shell 命令工具，支援匯出 rish 與執行檔，並提供即時記錄、啟動診斷、關鍵字搜尋、來源與層級篩選、錄製、快照、匯出、分享及當機記錄
- **ADB 外掛管理**。支援 ZIP 匯入、查看程式碼與執行輸出、啟動、停止及解除安裝。提供安全、自訂、完整存取三種模組存取模式，可設定 Action 確認及已手動啟動模組的短時間背景繼續執行，不提供 WebUI Shell 橋接或自動任務
- **Wi-Fi 熱點分享**。偵測裝置的 Wi-Fi 與熱點同時運作能力、Wi-Fi 連線及熱點狀態，並提供系統熱點設定入口。實際網路分享由 Android 系統決定
- **超級工具**。首頁可開啟已安裝的超級莫奈
- **自動化 Intent**。支援透過 Tasker、MacroDroid 或 ADB 控制 MonetSU 服務
- **無障礙管理器**。支援搜尋與查看服務狀態，在系統允許且已獲授權時透過 ADB 或 Root 啟停無障礙服務，並提供已授權服務的監控及開機復原選項
- **裝置擁有者管理**。提供裝置擁有者狀態檢查與解除引導，相容 Dhizuku 功能外掛

### 介面與專案結構

- **Liquid Glass 互動**。介面沿用超級莫奈的液態玻璃元件，重新設計啟動引導與授權管理介面。支援 HDR 玻璃高光和 HDR 選項背景；HDR 效果需要 Android 14 或更新版本以及支援 HDR 的螢幕
- **個人化設定**。可自訂底部導覽列顯示的功能，選擇淺色、深色或跟隨系統，亦可將 MonetSU 從最近使用的應用程式中隱藏
- **設定搜尋與統一互動**。支援依設定名稱與說明快速查找選項，搜尋欄與清單按壓回饋風格一致；對話框標題與底部操作按鈕固定，中間內容獨立捲動
- **多語言支援**。提供 12 種介面語言，可跟隨系統或手動切換，支援阿拉伯語、維吾爾語等由右至左的介面配置
- **模組化維護**。管理端、服務端與用戶端 API 分模組組織。專案以 Kotlin 和 Java 為主，另包含 C++、C、AIDL、CMake 及 Shell 元件。啟動流程包含連線重試、復原策略與可查看的診斷記錄

## 運作原理與使用指南

### Root 啟動與降權啟動

- **啟用方式**：已 Root 的裝置可在設定搜尋「降權啟動」，開啟開關（預設關閉），停止目前服務後選擇 Root 啟動，並在裝置的 Root 管理器確認授權
- **運作原理**：取得 Root 授權後呼叫 `libmonetsu.so` 啟動器，在啟動服務前將程序 UID 與 GID 切換為 2000（Shell），清除附加群組、禁止再次提升權限，並檢查是否已移除 Linux capabilities。降權檢查失敗時會中止啟動，不會暗中改為 Root 執行
- **注意事項**：一般 Root 模式為 UID 0，ADB 模式本身為 UID 2000。降權僅影響 Root 啟動，不會為裝置取得 Root，且不再具備 Root 專屬能力，仍受 SELinux 與 Android 系統限制。需要 Root 的操作無法在 Shell 模式下完成

### Shizuku 與 Dhizuku 相容性

- **運作原理**：服務啟動後，透過相容的用戶端 Provider（`.monetsu` 或 `.shizuku`）交付 Android Binder。服務會驗證呼叫應用程式的身分，經使用者在 MonetSU 內授權後才允許特權呼叫，與 Shizuku 的授權記錄彼此獨立
- **啟用方式**：內建協定相容支援許多 Shizuku API 用戶端。若用戶端必須辨識原版套件名稱，可在「設定 → 相容外掛」安裝選用的 Shizuku 相容外掛，啟動 MonetSU 後重新開啟用戶端申請授權。外掛用於套件名稱辨識，並非第二個 Shizuku 服務；原版與相同套件名稱的外掛無法同時安裝
- **Dhizuku**：自 44.26.1224 起支援部分相容功能。選用外掛提供套件名稱辨識，但相容服務要求 MonetSU 已成為 Android 裝置或設定檔擁有者、管理員處於有效狀態且相容服務已啟用。取得授權的用戶端僅可隱藏、暫停或復原符合條件的應用程式，並非完整 Dhizuku API，也不會自動取得擁有者身分或取代 Root/ADB。設定前請先閱讀裝置擁有者解除引導；原版 Dhizuku 與其外掛無法共存

### 支援的核心 API

`MonetSU` 獨立 API 與 Shizuku 相容 Binder 協定提供下列功能（服務端 API 13，修補版本 6），詳見 [API 原始碼](api/api/src/main/java/com/monetcarlos/monetsu/MonetSU.java) 及下方開發者接入指南

| API | 用途 |
| --- | --- |
| `pingBinder()`、`getVersion()`、`getServerPatchVersion()`、`getUid()` | 查詢連線、版本與服務執行身分 |
| `addBinderReceivedListenerSticky()`、`addBinderDeadListener()` | 連線與斷線回呼 |
| `checkSelfPermission()`、`requestPermission()`、`shouldShowRequestPermissionRationale()`、`addRequestPermissionResultListener()` | 使用者授權與結果處理 |
| `bindUserService()`、`peekUserService()`、`unbindUserService()` | 管理用戶端 UserService |
| `transactRemote()`、`MonetSUBinderWrapper`、`checkRemotePermission()` | 已獲授權的系統 Binder 呼叫與服務權限檢查 |

舊版 `newProcess()` 服務端介面保留用於舊協定相容，但原生 SDK 中該方法為私有，新接入建議使用公開的 UserService 介面。收到 Binder 不等於取得權限，必須檢查授權並處理拒絕、到期及斷線。實際可使用的系統呼叫取決於服務執行身分、裝置政策及 Android 版本

### 離線啟動、開機自動啟動與復原

- 無線偵錯成功啟動後可準備已獲授權的本機離線啟動器。本次開機內，只要啟動器仍可使用，就能在中斷 Wi-Fi 後重新啟動服務。首次需要正常 ADB 配對，重新啟動裝置或更新應用程式可能使準備狀態失效
- 無線偵錯自動啟動或預先準備需要首次解鎖、Wi-Fi 及既有配對。Root 自動啟動需要既有的 Root 授權。已授權 TCP 自動啟動僅重新連線至系統仍保留的已授權本機連接埠，不主動開放新連接埠；傳統非 TLS TCP 為選用功能，可能將 ADB 連接埠暴露於區域網路
- 斷線自動復原與程序監控在服務意外停止時最多重試三次。手動停止會暫停自動復原，廠商背景限制及系統強制停止仍可能阻止復原

### 常見問題

- **用戶端顯示服務未執行**：先檢查 MonetSU 首頁服務狀態，再開啟用戶端申請授權；僅在需要時安裝對應相容外掛。檢查是否同時執行其他授權管理器造成用戶端連線衝突，以及用戶端是否使用其他 API
- **無線或 Root 啟動失敗**：檢查無線偵錯、配對、本機網路存取權限（Android 17 及以上）或 Root 管理器授權。離線啟動不可使用時重新透過已獲授權的無線偵錯啟動一次；使用電腦啟動時從 MonetSU 重新複製目前的啟動命令
- **沒有授權對話框或操作失敗**：檢查應用程式授權狀態、是否啟用僅允許手動授權及服務執行身分，不要為強行授權而關閉系統安全保護。反覆失敗時，在「系統記錄」查看啟動與復原診斷，回報 MonetSU 版本、Android 版本、裝置品牌、啟動方式及相關錯誤

<a name="monetsu-api-guide"></a>

## 開發者接入 MonetSU 授權

[可直接建置的原生 API 用戶端範例（Java）](examples/native-api-client/README.md)

若你正在開發 ADB 工具、應用程式管理器等 Android 應用程式，可透過 MonetSU 的獨立 API 整合授權。**使用者先在 MonetSU 中啟動 ADB 或 Root 服務，再主動允許你的應用程式授權請求**，應用程式即可在服務允許的權限範圍內使用相應 API，無須自行啟動另一個 ADB 服務

### 1. 匯入 API 原始碼

MonetSU 用戶端 API 原始碼位於 [api/](api)，包含 `aidl`、`shared`、`api` 和 `provider` 四個必要的 Android Library 模組。目前此儲存庫未提供經驗證的公開 Maven 依賴座標，建議使用指定發行標籤的原始碼作為依賴，以利重現建置並保留 [API 授權條款](api/LICENSE) 與 [NOTICE](NOTICE) 的署名資訊

以下以 60.27.0101 為例，在自己的 Android 專案根目錄執行：

```sh
git clone --depth 1 --branch v60.27.0101 https://github.com/monetcarlos2026/MonetSU.git vendor/MonetSU
```

在專案的 Groovy `settings.gradle` 中加入以下內容（保留現有設定）：

```groovy
def monetApi = file('vendor/MonetSU/api')
['aidl', 'shared', 'api', 'provider'].each { name ->
    include(":$name")
    project(":$name").projectDir = new File(monetApi, name)
}
```

在根目錄 `build.gradle` 中確認已註冊 Android Library 外掛，並為這些獨立原始碼模組設定 SDK。以下使用 `examples/native-api-client` 的 AGP 8.11.1、JDK 21 與 Android SDK 36：

```groovy
plugins {
    id 'com.android.library' version '8.11.1' apply false
}

subprojects {
    plugins.withId('com.android.library') {
        if (project.name in ['aidl', 'shared', 'api', 'provider']) {
            android {
                compileSdk 36
                defaultConfig { minSdk 31 }
            }
        }
    }
}
```

若專案已宣告 Android Library 外掛版本，應沿用與應用程式模組一致的 AGP 版本，不必重複宣告。確認依賴儲存庫包含 `google()` 與 `mavenCentral()`，應用程式模組亦採用支援 Android 12（API 31）或更新版本的設定。四個模組名稱必須與上游原始碼的 `project(':api')` 等依賴一致；如現有專案有同名模組，須統一調整參照

在應用程式模組的 `build.gradle` 中加入：

```groovy
dependencies {
    implementation project(':api')
    implementation project(':provider')
}
```

### 2. 宣告權限與獨立 Provider

在應用程式的 `AndroidManifest.xml` 中合併以下內容。此處使用 MonetSU 獨立的 `.monetsu` Provider authority，適合單一程序用戶端；請勿複製其他應用程式套件名稱或移除 Provider 的存取保護

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="moe.shizuku.manager.permission.API_V23" />

    <queries>
        <package android:name="com.monetcarlos.monetsu" />
    </queries>

    <application>
        <provider
            android:name="com.monetcarlos.monetsu.MonetSUProvider"
            android:authorities="${applicationId}.monetsu"
            android:exported="true"
            android:multiprocess="false"
            android:permission="android.permission.INTERACT_ACROSS_USERS_FULL" />

        <activity
            android:name=".MonetSUAuthorizationActivity"
            android:exported="false" />
    </application>
</manifest>
```

- `moe.shizuku.manager.permission.API_V23` 是目前相容協議的用戶端辨識標記，宣告本身不會授予 ADB 或 Root 權限；授權仍須由使用者在 MonetSU 確認
- `android.permission.INTERACT_ACROSS_USERS_FULL` 用於保護 Provider，不應改成一般應用程式可取得的權限或刪除；請保留 `exported="true"` 與 `multiprocess="false"`，由已授權啟動的服務傳遞 Binder
- `queries` 僅用於 Android 11 及以上版本偵測 MonetSU 是否安裝，不需要宣告查詢所有應用程式的權限
- 如果只需要接入 MonetSU 而非自動連線至 Sui，可在既有 `Application` 類別的靜態初始化階段、Provider 建立前呼叫 `MonetSUProvider.disableAutomaticSuiInitialization()`
- 目前上游 Provider 的內建跨程序 Binder 請求輔助方法仍使用 `.shizuku` authority，因此本原生接入範例限定單一程序；既有 Shizuku API 用戶端可保留受保護的 `.shizuku` Provider，依相容方式適配，不能視為兩個管理器的授權互通

### 3. 請求授權並處理結果（Java）

匯入 `com.monetcarlos.monetsu.MonetSU`，在介面生命週期內註冊 `addBinderReceivedListenerSticky`、`addBinderDeadListener` 及 `addRequestPermissionResultListener`。等待收到 Binder 回呼後，才允許使用者點選「申請授權」。以下為點選按鈕時的核心邏輯：

```java
// Only on a user-initiated action, after the Binder-received callback.
if (MonetSU.pingBinder()) {
    if (MonetSU.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
        // Authorized: you may use the appropriate API within its permissions.
    } else if (!MonetSU.shouldShowRequestPermissionRationale()) {
        MonetSU.requestPermission(1001);
    }
}
```

申請結果經由已註冊的 `OnRequestPermissionResultListener` 回傳，使用相同的 `requestCode` 比對請求，只有結果為 `PackageManager.PERMISSION_GRANTED` 才能繼續使用授權後的功能；須處理拒絕、一次性授權失效或 Binder 中斷，不應自動重複申請

完整的 [MonetSUAuthorizationActivity.java](docs/developer/MonetSUAuthorizationActivity.java) 範例包含申請授權按鈕、Binder 監聽、授權回呼、狀態顯示、例外處理與生命週期內移除監聽器。請將範例放入自己的應用程式原始碼，依專案修改 Java 套件名稱及 Manifest 中的 Activity 名稱，再由應用程式介面開啟該 Activity。範例僅在使用者已授權時讀取服務 UID 供偵錯，不執行 Shell 命令

### 4. 接入驗證與注意事項

1. 在 Android 12（API 31）或更新版本安裝最新 MonetSU，並透過使用者授權的 ADB 或 Root 啟動服務
2. 安裝並開啟接入後的應用程式，等待 Binder 連線，再點選申請授權；確認 MonetSU 彈出視窗的應用程式名稱與套件名稱是否正確
3. 允許授權後，範例顯示服務 UID，通常 ADB/Shell 模式為 2000、Root 模式為 0；Root 降權啟動後亦可能以 Shell 身分執行
4. 分別驗證使用者拒絕、服務停止、撤銷授權以及重新啟動服務後的行為；授權失效時立即停止相關操作，不可將收到 Binder 視為已授權
5. 使用獲得授權的個別 API 時，仍須依服務執行身分、系統權限、裝置政策與 API 版本判斷功能是否可用。請勿讓第三方應用程式繞過 MonetSU 授權流程，亦勿將高權限操作暴露為未受保護的外部介面

既有 Shizuku 用戶端可使用 MonetSU 的相容支援，部分依賴 Shizuku 原始套件名稱的用戶端還可能需要安裝可選 Shizuku 相容外掛。新開發的 MonetSU 原生用戶端建議採用上述獨立 API 整合方式

## 使用說明

1. 安裝後開啟 MonetSU，選擇一種啟動方式。使用電腦時，在「電腦啟動」中複製目前裝置的命令，開啟 USB 偵錯並在已授權的電腦上執行。安裝路徑可能隨更新變更，每次更新後應重新複製命令
2. 無 Root 使用者建議使用無線偵錯。啟用開發人員選項及無線偵錯，首次完成系統配對後啟動 MonetSU。需要開機自動啟動時，在設定選擇無線偵錯自啟，依提示授予修改安全設定的權限；仍需首次解鎖並連線至可信 Wi-Fi。需要允許本機網路存取才能找到 Android 無線偵錯服務，Root 和電腦啟動不需要此權限。通知無法使用時，可在 MonetSU 內手動配對。輸入 Android 顯示的六位配對碼與配對連接埠，該連接埠不同於無線連線連接埠

   開啟「離線啟動」後，透過無線偵錯成功啟動一次即可為本次開機準備離線啟動。停止服務並中斷 Wi-Fi 後，可在首頁點選「離線啟動」重新啟動服務。裝置重新開機或更新 MonetSU 後，原本的離線啟動準備可能失效，須依裝置實際狀態重新授權啟動。已授權的 TCP 連線可作為可選啟動方式
3. 在需要使用服務的應用程式中提出請求，核對應用程式名稱及套件名稱後再授權。授權會允許應用程式使用服務的 ADB 或 Root 權限。撤銷授權會停止相關應用程式及其遠端服務，請先儲存工作
4. 在「設定」中可調整開機啟動模式、斷線自動復原及程序監控。無線預先準備須已有配對並在首次解鎖後連上 Wi-Fi；Root 與已授權 TCP 自動啟動須有相應權限或連線仍可用。斷線自動復原及程序監控預設開啟。手動停止會暫停本次開機期間的自動復原，手動啟動服務後可復原。可透過電池最佳化豁免與廠商自動啟動引導管理背景限制
5. 「超級工具」會開啟已安裝的超級莫奈。未安裝時會請求瀏覽器開啟 [Gitee 發行頁面](https://gitee.com/monetcarlos/super-monet-catalog/releases)，由使用者自行選擇版本下載
6. 「終端機工具」將 `rish` 和 `rish_monetsu.dex` 寫入選定的資料夾，不覆寫同名檔案
7. 「Wi-Fi 熱點分享」可檢查裝置的並行運作能力並開啟系統熱點設定。上游網路由 Android 選擇；如需避免行動數據費用，請先關閉所有 SIM 卡的行動數據，Wi-Fi 中斷後關閉熱點

## 記錄

「系統記錄」提供即時、錄製及已儲存三個頁面，僅顯示 MonetSU 應用程式、服務以及啟動與復原診斷記錄。支援關鍵字搜尋、來源及資訊／警告／錯誤層級篩選、重新整理、儲存快照、匯出、分享與清除。記錄保留期限可選擇 1 天、3 天或 7 天；錄製僅在頁面可見時進行，最長 5 分鐘或達到容量上限後停止。本機快照儲存在應用程式私人目錄。服務尚未連線時仍可查看既有記錄。設定中的「即時執行記錄」可關閉相關記錄，「當機記錄」可查看、匯出、分享或清除最近一次當機報告

## 相容性

MonetSU 保留 Shizuku 用戶端所需的 Binder 介面、序列化類型、參數鍵與用戶端 Provider 約定，並在此基礎上提供獨立授權記錄與管理工具。用戶端資訊清單中的原有權限名稱用於辨識用戶端，存取服務仍須在 MonetSU 中獲得授權

自 **MonetSU 44.26.1224** 起新增 Dhizuku 相容支援，可透過設定中的可選 Dhizuku 相容外掛支援部分依賴 Dhizuku 介面的用戶端

超級莫奈 2.2.23 起，搭配 MonetSU 27.0.2 或更新版本，可同時連線至 MonetSU 和 Shizuku，並分別申請授權。僅提供 Shizuku 介面的其他用戶端建議只執行一個服務。用戶端可繼續顯示原有服務名稱。強制檢查上游簽名或系統執行階段權限的用戶端仍可能受到限制

首頁狀態卡顯示 Android 版本、服務執行身分與相容的 Shizuku API 版本。介面支援簡體中文、繁體中文、བོད་སྐད།（藏語）、English、Türkçe、العربية、Bahasa Indonesia、Русский、日本語、한국어、ئۇيغۇرچە（維吾爾語）及 हिन्दी（印地語），亦可跟隨系統語言

## 建置

使用 JDK 21、Android SDK 36 和 37、Build Tools 36.0.0、NDK 29.0.14206865 及 CMake 3.31.6。設定 `ANDROID_HOME` 或本機 `sdk.dir` 後，在儲存庫根目錄執行以下命令

```sh
./gradlew :manager:assembleRelease
```

未簽名的 APK 位於 `manager/build/outputs/apk/release/`，使用 Android SDK 的 apksigner 在本機簽名。偵錯可單獨執行 `./gradlew :manager:assembleDebug`。兩種建置共用 rish 的產生路徑，請分別建置

如需在發行套件內附帶 Shizuku 相容外掛，建置前透過環境變數提供 `MONETSU_SIGNING_STORE`、`MONETSU_SIGNING_PASSWORD` 和 `MONETSU_SIGNING_ALIAS`（預設 `monetcarlos`）。主程式與外掛必須使用同一張簽名憑證

## 參與貢獻

歡迎大家 [Fork 本專案](https://github.com/monetcarlos2026/MonetSU/fork)，在自己的分支中新增功能、完善現有功能、修正問題、適配裝置或改進文件與翻譯。完成修改並進行測試後，歡迎向官方儲存庫 [提交 Pull Request（PR）](https://github.com/monetcarlos2026/MonetSU/pulls)，說明變更內容與測試結果，一起讓 MonetSU 變得更好

### 致謝與參考

感謝以下作者、專案與社群在原始碼、元件、功能構想與互動設計方面帶來的參考和啟發，排名不分先後，名單包括但不限於以下內容

- **已記錄的原始碼、元件及介面來源**：[Shizuku](https://github.com/RikkaApps/Shizuku) · [Shizuku-API](https://github.com/RikkaApps/Shizuku-API)（RikkaApps / RikkaW） · [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)（Kyant） · [Glasmio](https://github.com/NEORUAA/Glasmio)（NEORUAA） · Super Monet · Kesu（Xavier-nai） · [LumaGlass](third_party/lumaglass/README.md) · [libxposed API](https://github.com/libxposed/api) / LSPosed
- **功能構想、設計參考及作者致謝**：Dhizuku · MT管理器（MT Manager） · Xavierrr · PatrickAlex2019 · Weishu · [Shizuku Next](https://github.com/rushiranpise/Shizuku-Next) · [Shizuku Plus](https://github.com/thejaustin/ShizukuPlus) · Stellar · Shevery · [Nightzuku](https://github.com/kerneldroid/Nightzuku) · KernelSU · 冰箱（Ice Box） · NFC模拟器（NFC Emulator） · Dirty2ADB

本清單僅用於致謝與說明參考來源，不代表所有專案的原始碼均被使用、相關作者參與 MonetSU 開發或對 MonetSU 給予授權或背書。實際使用、改編的原始碼與相依項目及其授權條款、署名資訊以 [NOTICE](NOTICE)、[LICENSE](LICENSE) 和對應第三方授權檔案為準

## 來源與授權條款

MonetSU 由 MonetCarlos 獨立開發與維護，擁有原生授權 API、獨立服務及授權管理體系。專案源自 [RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku/tree/b844bc491f1790c72328e1a8e5b2349f8978f0ea) 的開源程式碼並持續獨立擴充，內含 [Shizuku-API](https://github.com/RikkaApps/Shizuku-API/tree/a27f6e4151ba7b39965ca47edb2bf0aeed7102e5) 的適配版本，為既有用戶端提供相容能力，同時保留上游作者署名

液態玻璃介面融合超級莫奈 2.2.22、[AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)、[Glasmio](https://github.com/NEORUAA/Glasmio)、[Kesu (Xavier-nai)](https://github.com/Xavier-nai/MonetSU/tree/409f9a4) 與 [LumaGlass](third_party/lumaglass/README.md) 的相關開源元件，以及 MonetSU 自身的客製化實作。主專案採用 [Apache-2.0](LICENSE)，API 採用 [MIT](api/LICENSE)，兩個 LumaGlass 函式庫及其修改部分採用 [MIT](third_party/lumaglass/LICENSE-MIT.txt)；其他第三方元件保留各自適用的授權條款，詳細來源、版本與授權請參閱 [NOTICE](NOTICE)

[MonetSU 官方 GitHub 儲存庫](https://github.com/monetcarlos2026/MonetSU) · 重新分發原始碼或 APK 時，請依適用授權條款保留 [NOTICE](NOTICE) 中與分發內容相關的署名及來源資訊

### MonetSU 名稱使用

依據 [Apache-2.0 第 6 條](LICENSE)，使用 MonetSU 專案名稱作為第三方應用程式品牌須另行取得 MonetCarlos 的許可

- 未經許可，第三方應用程式與衍生版本不得以 `MonetSU` 或 `MonetSU+`、`MonetSU Plus`、`MonetSU Pro` 等易混淆的變體命名，也不得將這些名稱用作套件名稱、應用程式 ID 或自訂權限名稱的組成部分
- 可以合理引用 MonetSU 名稱以註明原始碼來源、保留 [NOTICE](NOTICE) 署名或說明相容性，例如「基於 MonetSU」或「相容 MonetSU」。用戶端可依公開介面約定引用 MonetSU 已定義的權限名稱

### 衍生版本與原作者署名

- Fork、修改版、合併版及重新封裝的版本須保留原作者名稱 **MonetCarlos** 與 [MonetSU 原始儲存庫網址](https://github.com/monetcarlos2026/MonetSU)。請在衍生專案的 README 與適用的分發署名中保留這兩項，並隨分發保留相關 [NOTICE](NOTICE) 內容。衍生專案可另列自己的維護者及儲存庫
- 本儲存庫的建置與貢獻約定要求衍生版版本號的第一段不超過官方公布的主版本上限。以 `60.27.0101` 為例，目前上限為 **60**，`60.x.x` 符合約定，`61.x.x` 超過上限，由 [版本檢查](gradle/version-policy.gradle) 執行。此約定不修改 Apache-2.0、MIT 等適用開源授權條款，也不縮減其中已授予的權利

提交至本儲存庫或使用 AI 工具合併、修改及封裝時，請遵循 [AGENTS.md](AGENTS.md)。原始碼的授權條款見 [LICENSE](LICENSE) 和 [API 授權條款](api/LICENSE)

## 學術引用

在論文、課程報告、畢業專題或研究中引用 MonetSU 時，請使用 [CITATION.cff](CITATION.cff) 中的標準軟體引用資訊。作者為 MonetCarlos，專案首次正式發布於 2026 年 12 月 21 日；請註明實際使用的版本或提交識別碼、對應的 [官方發行頁面](https://github.com/monetcarlos2026/MonetSU/releases) 和引用日期。GitHub 儲存庫的 Cite this repository 可提供 BibTeX 和 APA 格式

## 開發與社群文件

[CONTRIBUTING](CONTRIBUTING.md) · [CODE_OF_CONDUCT](CODE_OF_CONDUCT.md) · [SUPPORT](SUPPORT.md) · [CHANGELOG](CHANGELOG.md) · [ARCHITECTURE](ARCHITECTURE.md) · [TESTING](TESTING.md)

## ⭐ Star 歷史

<a href="https://www.star-history.com/#monetcarlos2026/MonetSU&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date&amp;theme=dark">
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
    <img alt="MonetSU GitHub Star History" src="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
  </picture>
</a>
