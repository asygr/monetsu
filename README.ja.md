<p align="center">
  <img src="manager/src/main/res/drawable-nodpi/ic_launcher.png" alt="MonetSU アプリアイコン" width="120" height="120">
</p>

<h1 align="center">MonetSU</h1>

<p align="center">
  <a href="README.md">简体中文</a> | <a href="README.zh-TW.md">繁體中文</a> | <a href="README.en.md">English</a> | <a href="README.bo.md">བོད་སྐད།</a> | <a href="README.tr.md">Türkçe</a> | <a href="README.ar.md">العربية</a><br>
  <a href="README.id.md">Bahasa Indonesia</a> | <a href="README.ru.md">Русский</a> | <strong>日本語</strong> | <a href="README.ko.md">한국어</a> | <a href="README.ug.md">ئۇيغۇرچە</a> | <a href="README.hi.md">हिन्दी</a><br>
  <a href="README.pt.md">Português</a> | <a href="README.es.md">Español</a>
</p>

<p align="center">
  <strong>MonetSU は独自の権限 API を備えた Android 開発・デバッグ・権限管理プロジェクトです<br>
  Android 17 以降での利用を推奨する、完全無料のオープンソース Android ツール。ワイヤレスデバッグ、PC の ADB、Root による起動、権限サービスの自動起動とオフライン再起動、アプリの権限付与、ADB プラグイン、アプリの凍結、NFC の読み書き、充電制御、権限のカスタマイズ、カエサルモード（Caesar Mode）、アプリのファイアウォール、Intent による自動化、ユーザー補助機能の権限管理、デバイスのセーフモード、高度な外部ツール、自動化連携、ターミナルコマンドと Termux ツールをサポートし、iOS スタイルのリアルタイム Liquid Glass UX デザインを採用</strong>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU"><img src="https://img.shields.io/static/v1?label=GitHub&amp;message=monetcarlos2026%2FMonetSU&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="GitHub · monetcarlos2026/MonetSU"></a>
  <a href="LICENSE"><img src="https://img.shields.io/static/v1?label=License&amp;message=Apache-2.0&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="License · Apache-2.0"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/releases"><img src="https://badgen.net/github/assets-dl/monetcarlos2026/MonetSU/total?label=GitHub%20Downloads&amp;color=1855a5&amp;labelColor=343e50&amp;cache=300" alt="Total GitHub release asset downloads"></a>
  <img src="https://img.shields.io/static/v1?label=Design%20Style&amp;message=Liquid%20Glass&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="Design Style · Liquid Glass">
</p>

<p align="center">
  <a href="#compatibility"><img src="docs/badges/platform.svg" alt="Platform · Android"></a>
  <a href="#compatibility"><img src="docs/badges/android.svg" alt="Minimum supported Android version: Android 12 (API 31)"></a>
  <a href="#compatibility"><img src="docs/badges/api-level.svg" alt="Android API level 31 and later"></a>
  <a href="#compatibility"><img src="docs/badges/shizuku-api.svg" alt="Shizuku API 13.6 compatible"></a>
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
  <a href="https://github.com/monetcarlos2026/MonetSU/releases/latest">ダウンロード</a> · <a href="#monetsu-preview">画面プレビュー</a> · <a href="#monetsu-comparison">機能比較</a> · <a href="#monetsu-startup-guide">起動ガイド</a> · <a href="#monetsu-api-guide">開発者 API</a>
</p>

> **重要な安全上の注意**
>
> **想定用途とプロジェクトの立場** — MonetSU は、開発者が正当に許可された端末と環境でソフトウェアの開発、デバッグ、テストを行うためだけに設計され、その用途のみを推奨します。プロジェクトはこれらの目的と無関係な用途を支持・奨励せず、そのような用途への個別の支援やお墨付きも提供しません。この声明はプロジェクトの目的と保守方針を示すものであり、適用されるオープンソースライセンスを変更するものではありません。
>
> MonetSU は、ご自身が所有するか正当な操作権限を得た端末・環境でのみ、適用法令を遵守して使用してください。ADB / Root 権限、サードパーティ製アプリやプラグインにはセキュリティ上のリスクがあります。権限付与は慎重に行い、重要なデータをバックアップしてください。本プロジェクトは違法な利用を支持せず、ソフトウェアは適用されるオープンソースライセンスに従って提供されます。法令により免除できない責任には影響しません。詳しくは [免責事項と安全上の注意（English）](DISCLAIMER.en.md) · [简体中文](DISCLAIMER.md)
>
> [セキュリティポリシー](SECURITY.md) · [安全上の推奨事項](docs/security-recommendations.md) · [プライバシーに関するお知らせ](PRIVACY.md) · [オープンセキュリティ監査](SECURITY_AUDIT.md)
>
> **世界各地の法令遵守と審査要件への対応**：MonetSU は世界中のユーザーを対象とし、各国・地域で適用される法令、プライバシー・データ保護の要件、アプリ配信プラットフォームの審査およびセキュリティポリシーへの対応に継続的に努めています。要件は地域やプラットフォームによって異なり、変更される場合があります。本プロジェクトは、すべての地域やプラットフォームで審査に合格したことを表明するものではありません。不足や改善点がございましたら、[Issues](https://github.com/monetcarlos2026/MonetSU/issues) または [Pull Request](https://github.com/monetcarlos2026/MonetSU/pulls) を通じて、地域ごとの要件と参考資料をお寄せください。

## プロジェクト概要

本プロジェクトは **2027 年** に向けて開発され、継続的に開発・保守を行っています。初の正式リリースである [MonetSU 27.0.0](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.0.0) は **2026 年 12 月 21 日** に公開されました。[最新版](https://github.com/monetcarlos2026/MonetSU/releases/latest) の利用をおすすめします

MonetSU は独立して動作・保守される Android の権限管理ツールで、[MonetSU 独自の権限 API](#monetsu-api-guide) を中心に、独自のサービス、パッケージ名（`com.monetcarlos.monetsu`）、権限管理体系を備えています。Shizuku API 13.6 は既存クライアント向けの互換インターフェースであり、MonetSU 独自 API の導入や動作にオリジナルの Shizuku は不要です。Dhizuku にも部分的に対応し、完全なソースコードは独立した GitHub リポジトリで管理しています

ワイヤレスデバッグ、PC の ADB、または既存の Root 環境を使用して MonetSU サービスを起動すると、許可されたサードパーティアプリは、自身で Root 権限を取得することなく、サービスの実行ユーザーが利用できるシステム API を使用できます。MonetSU は Android 12（API 31）以降に対応しています。Android 17 以降での利用を推奨します

<a name="monetsu-preview"></a>

## 画面プレビュー

![MonetSU 58.27.0101 · English-localized interface preview (translated text overlay)](docs/screenshots/monetsu-preview-58-en.png)

[58.27.0101 の互換性テストと Android 12 エミュレーターの設定画面](docs/compatibility-matrix.md)

**60.27.0101** · 通常モードに Glasmio 0.1.8 を採用し、vivo と iQOO でガラスが黒くなる問題を修正しました。互換モードは手動で選べます。上部バーと戻るアニメーションを選択でき、アクセント、スライダー、スイッチの色を個別に設定できます。起動に失敗した場合は診断を確認できます。

[60.27.0101](docs/startup-enhancements-preview.md) · [LumaGlass MIT](third_party/lumaglass/README.md) · [LSPosed](docs/lsposed-helper.md) · [Charging](docs/charging-tools.md)

## プロジェクトの独自性

MonetSU は独自に保守される Android 開発・デバッグ・権限管理プロジェクトです。単なる Shizuku の改名や外観変更ではなく、独自パッケージ、サービス、権限記録、[MonetSU API](api/api/src/main/java/com/monetcarlos/monetsu/MonetSU.java) を備えます。Shizuku/Dhizuku は互換レイヤーであり、別途インストールは不要です。GitHub の Fork ネットワーク外で管理し、Shizuku 由来のコードとライセンス・[NOTICE](NOTICE) を明記します。

<a name="monetsu-system-requirements"></a>

## システム要件

| 項目 | 要件 |
| --- | --- |
| **Android** | Android 12 (API 31) 以上、Android 17 (API 37) 以上を推奨（実際の互換性による） |
| **CPU アーキテクチャ** | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| **サービス起動** | 許可済み無線デバッグ、PC USB ADB、既存 Root（Shizuku の別途導入不要） |
| **権限** | 特権機能は MonetSU の起動とユーザー許可が必要、通常の NFC は ADB/Root 不要 |
| **容量** | 正式 APK 約 8.6 MB (60.27.0101)、インストール後は端末・キャッシュ・プラグインによる |
| **任意** | 補助ペアリングは明示的許可が必要、HDR/NFC/給電は端末依存 |

<a name="monetsu-comparison"></a>

## 権限管理と高度な機能の比較

MonetSU 58.27.0101 と 2026-12-30 時点の公開資料に基づく抜粋であり、全機能一覧、性能順位、実機ベンチマークではありません。

本表は用途に合うツール選びの参考であり、プロジェクトの優劣、技術力、安全性、開発者のランキングではありません。各プロジェクトの目的や実装、保守段階は異なります。すべての開発者の貢献を尊重し、中傷や対立を助長しません。✅ は資料で確認できた対応、◐ は関連・条件付き対応、✕ は今回確認した公開ソースと文書で該当の内蔵実装が見つからない、または対象外であることを示し、将来の対応を否定しません。★ は MonetSU の独自実装・統合を示すもので、独占権や合法的な類似実装の制限を意味しません。誤りや不足があれば、検証可能な資料を添えて Issue でお知らせください。

オフライン再起動は同一ブート中、承認済みで補助プロセスが有効な場合に Wi-Fi なしで権限サービスを再起動する機能です。端末再起動後の承認回避ではありません。自動復旧は設定・システム・端末に依存し、手動停止を尊重します。

Liquid Glass のスタイルは視覚的な参考であり、Apple の公式認証、iOS 対応、描画性能の順位ではありません。同様の特定スタイルが確認できないことは、ガラス効果が一切ないことを意味しません。ライセンスはリポジトリ本体を先頭に、確認できた独立 API・コンポーネントを併記しています。全依存関係の一覧ではなく、各プロジェクトのライセンスと NOTICE を参照してください。

| 機能 | [**MonetSU**](https://github.com/monetcarlos2026/MonetSU) | Shizuku | Shi\*\*ku N\*\*t | Xhi\*\*ku | Shi\*\*ku P\*\*s | St\*\*ar | Om\*\*Shi\*\*ku | Nig\*\*zuku | She\*\*ry | Shi\*\*kuX |
| --- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| Liquid Glass スタイル（視覚的な参考） | **iOS 27.4** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | **iOS 26** |
| 原版 Shizuku との同時インストール・独立利用（注記参照） | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| [MonetSU 独自の権限 API](#monetsu-api-guide) (`com.monetcarlos.monetsu`) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Super Monet 外部プラグイン（公式ツール連携） | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| 管理画面のリアルタイム Liquid Glass | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✅ |
| HDR ハイライトと設定背景（対応端末） | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| 完全対応の UI 言語数 | <img src="docs/badges/languages-monetsu.svg" alt="12" height="24"> | <img src="docs/badges/languages-shizuku.svg" alt="21" height="24"> | **7** | **1** | **1** | **2** | **1** | **5** | **1** | **1** |
| 無線デバッグ / USB ADB / Root | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Shizuku API 互換 | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| 独自ブランドの権限 API | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✅ | ✕ | ✅ | ✕ | ✅ |
| Shizuku パッケージ互換プラグイン | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✅ |
| Dhizuku API / デバイス所有者 | **◐** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ |
| 起動時開始 / 監視 | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ◐ | ✅ | ✅ | ✅ |
| 許可済みローカル TCP / オフライン起動 | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| 権限サービスのオフライン再起動（同一ブート中、承認済み） | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ |
| アプリ内ペアリング + mDNS | **✅** | ✅ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| 任意の補助ペアリング | **✅** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ✅ | ✕ | ✅ |
| Root → Shell 降権 | **✅** | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ | ◐ |
| 旧 rish 互換モード | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ◐ |
| ADB ZIP モジュール | **✅** | ✕ | ✅ | ✅ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| アプリ凍結 / 復元 | **✅** | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✕ | ◐ | ✅ |
| アプリ権限管理 | **✅** | ✕ | ✅ | ◐ | ✅ | ◐ | ✅ | ✕ | ✅ | ✅ |
| アプリ別ファイアウォール | **✅** | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| 内蔵端末 | **✅** | ✕ | ✅ | ✅ | ✅ | ✅ | ✅ | ✕ | ✅ | ✅ |
| システムログ / 診断 | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| 自動化 Intent | **✅** | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| 生体認証による保護 | **✅ ★** | ✕ | ✅ | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ◐ |
| Caesar Mode：許可済みオフライン経路 | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| 公式 NFC/NDEF 読み書き | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ |
| 充電上限設定 / 給電案内 | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ✕ | ✅ | ✕ | ✕ | ✕ |
| LSPosed (LSP) 起動補助モード（既存 Root 許可が必要） | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Scene / Brevent 独立 ADB 起動 | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ |
| Termux + rish UID 2000 | **✅ ★** | ◐ | ✕ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| 権限を保持して設定を初期化 | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| ホーム長押し Shortcut | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ◐ | ◐ | ✕ | ◐ | ✕ |
| アイコンテーマ / 写真のカスタムショートカット | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ |
| Shell / ADB 個別コマンドプリセット | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| セッション保持の全画面端末出力 | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ◐ |
| ローカルシステム情報（kernel / SELinux / Seccomp） | **✅** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| 電源操作（再起動 / Recovery / Fastboot / 電源オフ / 消灯） | **✅ ★** | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ | ✕ | ◐ |
| Wi-Fi / ホットスポット同時利用の確認と案内 | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✕ |
| ユーザー許可済みアクセシビリティ管理・復元 | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ✅ | ◐ |
| 自動・手動更新確認の一括無効化 | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| ADB モジュール 安全 / カスタム / 全アクセス | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| リアルタイムログ / スナップショット / クラッシュログ | **✅ ★** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Root 失敗時に許可済み無線 ADB へ復帰 | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| 許可後の固定 / ランダム TCP ポート | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ | ◐ | ◐ |
| アプリ内 MonetSU API 開発者ガイド | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Android CI | **✅** | ⚠ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ⚠ |
| Security CodeQL | **✅** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Android quality and supply chain | **✅** | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Verify official release APK | **✅** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| オープンソースライセンス（主プロジェクト / 独立コンポーネント） | **Apache-2.0**<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT<br>LGPL-3.0 | MPL-2.0 | GPL-3.0<br>MIT<br>Apache-2.0 | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT |

CI 比較は 2026-12-31（東京時間、JST、UTC+9）時点の各プロジェクトのデフォルトブランチにおける直近の完了済み公開 GitHub Actions 実行と設定に基づき、コミットや環境は異なります。✅ 関連チェック成功、◐ 部分対応・設定済みだが同等の成功未確認・ステップ省略、⚠ 直近の関連公開実行失敗、✕ 同等の公開ワークフロー未確認であり、品質や安全性の評価ではありません。品質・サプライチェーンの完全項目は Android Lint、解決済み SBOM、シークレット漏洩チェック。公式 APK 検証は公開済み APK の再ダウンロードと署名・パッケージ・SHA-256 検証であり、ビルドや署名、公開前テストのみではありません。


共存：MonetSU の権限記録は原版 Shizuku と独立し、Super Monet 2.2.23+ は両方に接続できます。同一パッケージの互換スタブと原版は同時インストール不可。◐ は同時インストールや独立パッケージ、回避策が確認されても、両サービスの安定した独立利用は未確認です。端末・クライアントの制限があります。

管理アプリ主モジュールの翻訳対象リソース 100% を収録する言語のみ（既定言語含む、簡体・繁体別、地域変種の重複なし、ブランド名と非翻訳項目・内部設定値を除く）。README 言語や一部翻訳は除外。翻訳品質や全端末の実機検証を保証しません。

`v58.27.0101` · `b844bc4` · `32e79c1` · `6ee720e` · `7dc2289` · `bf1e06b` · `8eebdd2` · `10b2a46` · `b828865` · `b17f8c1` · 2026-12-30

✅ 対応確認　◐ 関連・部分実装確認　✕ 確認した公開ソース・文書に内蔵機能なし、または非該当・削除（将来の対応を否定しない）

★ MonetSU 独自の実装・統合（他のプロジェクトに類似機能がないという意味ではなく、ライセンスは変更しません）

独自 API、2 種の互換プラグイン、Caesar Mode、旧 rish、NFC、充電設定、ADB 起動、Termux、LSPosed 補助、Liquid Glass を統合。充電は案内とシステム設定のみ。Caesar/LSPosed は権限を追加しません。[詳細](docs/startup-enhancements-preview.md)

<a name="monetsu-startup-guide"></a>

## 起動・権限・端末の詳細ガイド

- **端末起動時の開始モード** — 未設定の場合はワイヤレスデバッグの自動起動と復元が既定で有効です。既存の明示的設定は維持します。起動時の処理を逃した場合、権限・ロック解除・ネットワーク条件を満たすとアプリを開いた際に一度だけ復旧を試みます。全端末での自動起動は保証しません。 有効にすると、MonetSU の実行中に Wi-Fi が再接続されたとき、または手動でワイヤレス ADB を起動したときに、以前有効でペア設定済みのワイヤレスデバッグを復元します。端末設定の変更権限が必要です。Android のペア設定とネットワーク承認は引き続き必要です
- **手動ペアリング** — 通知が利用できない場合は MonetSU 内で手動ペアリングを行えます。 Android に表示される6桁のコードとペアリング用ポートを入力してください。無線接続用ポートとは異なります。
- **ユーザー補助によるワイヤレスペアリング** — 初期設定では無効です。補助ペアリングボタンを押した場合のみ、Android 設定に表示された6桁の ADB ペアリングコードと対応するポートを一度読み取ります。コードは保存・共有しません
- **従来型 TCP 起動（Huawei / HONOR）** — ワイヤレスデバッグ設定がない端末向けです。端末内の有効な TCP ポート（通常 5555）に接続します。閉じている場合は、承認済みの USB ADB またはシステム設定で有効にしてください。非 TLS ADB はネットワークに公開される場合があります。信頼できるネットワークでのみ使用してください。ポートを自動で開きません 従来の TCP は認証済みで待受中のローカル非 TLS ポートだけを使います。設定したポート番号だけでは待受開始を意味しません。通常の Android は TLS、一部のネイティブ HarmonyOS は ADB ではなく HDC を使います。信頼できないネットワークで TCP ポートを開かないでください
- **許可済みローカル TCP ポートを検出** — 既存の ADB キーでこの端末の既知のポートのみを確認します。LAN スキャン、新規リスナーの作成、ペア設定の回避は行いません
- **無線 ADB を Root で起動** — 既定はオフ。手動で認証した無線起動時に su を試し、許可されなければ Shell を使用します。起動時自動実行、復旧、オフライン起動は変わりません。権限降格が優先です。
- **ワイヤレス起動後に TCP を有効化** — 既定では無効です。手動のワイヤレス ADB 起動が成功すると、設定済みの固定またはランダム TCP ポートを有効にします。このスイッチをオフにしても既存の待受は閉じません。既存の終了操作を使用してください。
- **実行ユーザー** — ADB Shell（UID 2000）でコマンドを実行します。 Root コマンドは UID 0 で実行します。信頼できるコマンドのみ使用してください。 Root コマンドの実行前に MonetSU を Root モードで起動してください。 Root モードは adb shell のみ対応します。adb devices と adb get-state は ADB モードを使用してください。
- **保存済みコマンド** — 最大 50 件のコマンドを保存できます 端末内に保存され、自動実行されません モジュールアクセスは既定で安全モードです。信頼できるモジュールのみ別のモードを選択してください。保存済みコマンドは端末内に保存され、確認後に実行されます。起動時に自動実行されません 対応する署名済み Scene と Brevent は独立 ADB サービスが必要です。Shell UID 2000 で MonetSU を起動し、設定の ADB コマンド有効化から選択します。自動有効化は次回の MonetSU サービス起動時に試行します
- **Termux** — 外部コマンドはインストール済み Termux の環境で実行され、MonetSU や Root ではありません。信頼できるコマンドのみ実行してください。MonetSU は出力を保存しませんが、Termux は独自のログを保持する場合があります。 公式 Termux 0.109 以上が必要です。Termux の ~/.termux/termux.properties で allow-external-apps=true を設定し、Android 設定で MonetSU に Termux のコマンド実行権限を付与してください。不要になったら両方を無効にできます。 現在の未変更の rish と rish_monetsu.dex をエクスポートし、Termux のプライベートホームにコピーしてください。この連携では PKG は変更不要です。MonetSU を Shell UID 2000 で起動し、表示されたら Termux を許可します。Termux パッケージではなく Android Shell を実行します。
- **Termux の既定を rish（UID 2000）にする** — オフ · 新しい Termux コマンドセッションで認可済み rish Shell を選択します。実行操作、UID 2000 サービス、Termux の許可が必要です。通常モードにも切り替えられます。
- **初回利用ガイド** — プリセットは折り返し、出力を全画面にして入力を続けられます。初回ヘルプは閉じても設定から確認でき、設定下部の既定値への復元には確認が必要です。
- **初期設定に戻す** — 外観、ナビゲーション、言語、更新および一般設定を既定値に戻します。ワイヤレス起動とワイヤレスデバッグ復元の既定設定にも既存の権限と安全制約が適用されます。ランチャーアイコン、描画互換性、セキュリティ設定、ADB ペアリング、アプリの認証、プラグイン、ログ、保存済みコマンドおよび実行中のサービスは保持します
- **Dhizuku** — このアプリは MonetSU の Android オーナー権限により、対象アプリの非表示化、一時停止、復元を実行できます。常に許可すると、取り消すまで現在のインストールに対する許可が保持されます
- **性別のパーソナライズ** — 男性、女性、未設定（性別の選択ではない）。

[Startup / ADB](docs/startup-recovery.md) · [Terminal / Termux](docs/terminal-guide.md) · [Changelog](CHANGELOG.md) · [Support](SUPPORT.md)

更新は頻繁には行わず、問題報告、妥当な提案、必要なセキュリティ保守に応じて行います。アプリ・OS のバージョン、機種、再現条件と手順、画像、録画、機密情報を除いたログを添えてください。公開 Issue の番号と報告者は変更履歴の該当項目に記載します。

## 特別な要件があるアプリの利用ガイド

### Shizuku のみを認識するアプリ

一部のアプリは Shizuku の元のパッケージ名 `moe.shizuku.privileged.api` だけを確認するため、MonetSU が起動中でも Shizuku が未インストールと表示される場合があります

1. MonetSU → 設定 → 互換プラグイン → Shizuku 互換プラグインを開き、Android の指示に従ってインストールします
2. インストール済みであることを確認します。互換スタブは有効になり、別途 Shizuku サービスを起動する必要はありません
3. MonetSU サービスを起動し、対象アプリを開き直して権限を要求し、MonetSU で許可します

スタブはパッケージ認識専用で、権限は MonetSU が個別に管理します。同じパッケージ名の Shizuku 本体や他のスタブとの競合は先に解消してください。MonetSU にネイティブ対応するアプリには不要です

### 独立した ADB サービスが必要なアプリ

一部のアプリは独自の ADB サービスが必要です。現在は Scene（`com.omarea.vtools`）と Brevent（`me.piebridge.brevent`）の対応ビルドをサポートしています

1. 対象アプリをインストールし、ワイヤレスデバッグまたは PC ADB で MonetSU を起動します。ADB モードと UID 2000 を確認します
2. 設定 → ADB コマンドによる有効化で完全なパッケージ名を入力し、起動を選択します
3. 独立 ADB サービスの実行中メッセージを待ち、対象アプリで状態を確認します
4. 停止するにはアプリ権限管理画面で対象アプリを選び、独立 ADB サービスを停止します

主ユーザー領域にある署名検証済みの対応ビルドのみ利用できます。任意のパッケージや Root モードでの直接起動には対応しません。未対応の場合は対象アプリの公式手順に従ってください。端末の再起動やサービス停止後は再度有効化が必要な場合があります

## 主な機能と改善点

### アプリの権限管理と開発者向けインターフェース

- **アプリごとの権限付与。** 各リクエストについて「常に許可」「今回のみ許可」「拒否」を選択できます。アプリの絞り込み、権限状態の確認、一括取り消し、権限診断での最近の接続や権限リクエストの確認に対応します
- **クライアント連携。** MonetSU API を利用して、権限の確認・リクエスト、権限付与結果の受信、ユーザーサービスへのバインドができます。サービス起動後、互換性のある Provider を宣言したクライアントに Binder を配信でき、権限付与を受けたクライアントがサービスを利用できます
- **Shizuku 互換プラグイン。** Shizuku のパッケージ名に依存する一部クライアントをサポートする任意の同梱プラグインです。設定からインストール・アンインストールでき、元の Shizuku アプリと競合する場合は警告します
- **Dhizuku 互換プラグイン。** Dhizuku のインターフェースに依存する一部クライアントに対応する任意の同梱プラグインです。インストール・アンインストールと競合警告に対応します
- **本人確認。** 指紋、対応する顔認証、端末の画面ロック認証情報を使用して、アプリの権限付与やサービス制御などの機密操作を保護します。画面ロック認証を優先でき、通常のアプリへのアクセスは可能です

### サービスの起動、復旧、権限縮小

- **複数の起動方法。** PC の ADB、ワイヤレスデバッグ、Root、または認証済みのローカル TCP 接続から起動できます。ワイヤレスデバッグではポートの自動検出、接続ポートの手動入力、Android のペアリングコード確認後の自動起動に対応します
- **Wi-Fi なしでのオフライン起動。** 認証済みワイヤレスデバッグによる起動が成功すると、現在の起動セッションでオフライン起動を準備し、Wi-Fi 切断後にもサービスの停止と再起動ができます
- **ADB TCP モード。** 固定ポートとランダムポート、認証済みローカルポートの検出、Root による任意の TCP 永続化設定をサポートします。既存の ADB 認証が必要で、初期状態では無効です。TLS を使用しない待受ポートはローカルネットワーク経由でアクセス可能な場合があるため、信頼できるネットワークでのみ使用してください
- **端末再起動後の起動。** 起動ブロードキャスト、Root、ワイヤレスデバッグ、オフライン起動の準備、または引き続き利用可能な認証済み TCP 接続から選択します。利用可能な方法は端末のシステムと既存の認証状態によって異なります
- **自動復旧とプロセス監視。** サービスの予期しない停止や応答停止後に、限られた回数の復旧を試行します。サービス停止通知、常駐状態通知、画面復帰時の状態更新をサポートします。手動停止とシステムの制限は尊重します
- **起動・バックグラウンド設定。** 必要な権限が付与されている場合の起動時 USB デバッグ有効化、バッテリー最適化の除外申請、メーカー別自動起動の案内、起動中の画面点灯維持をオプションで利用できます。主要メーカーの端末に対応し、メーカー固有の設定を開けない場合は手動設定を案内します
- **Huawei 互換起動。** 主に Android アプリと ADB をサポートする Huawei 端末（ネイティブ専用 HarmonyOS 以外）向けです。MonetSU で認証済みのローカル ADB サービスにのみ接続し、システムのセキュリティ制限は回避しません
- **Root 権限の縮小。** 既存の Root 権限で起動した後に、権限縮小を有効にしてサービスを Shell ユーザーとして実行できます

### アプリ管理と拡張ツール

- **アプリファイアウォール。** 端末の安全な管理のための追加制御機能を提供します
- **アプリ権限管理。** 個別または複数アプリの権限を管理できます
- **Root 不要の凍結・復元。** ADB サービスの起動中にユーザーアプリ、システムアプリ、凍結済みアプリを絞り込み、個別または一括で凍結・復元できます。凍結には追加確認が必要です
- **独立 ADB の起動。** MonetSU からパッケージ名に基づき対応アプリの独立した ADB サービスを起動し、権限付与画面で状態確認や停止ができます
- **ターミナルとシステムログ。** 組み込み Shell ツール、rish と実行ファイルのエクスポート、リアルタイムログ、起動診断、キーワード検索、ログ元・重要度のフィルター、記録、スナップショット、エクスポート、共有、クラッシュログに対応します
- **ADB プラグイン管理。** ZIP パッケージのインポート、スクリプトとその出力の確認、プラグインの起動・停止・アンインストールに対応します。モジュール権限を「安全」「カスタム」「完全アクセス」から選択し、Action の確認を設定できます。手動起動したモジュールを短時間バックグラウンドで実行し続けることも可能です。WebUI Shell ブリッジや自動タスクは提供しません
- **Wi-Fi ホットスポット共有。** Wi-Fi とホットスポットの同時利用可否、Wi-Fi の接続状態、ホットスポットの状態を確認し、Android のホットスポット設定を開きます。実際の上流ネットワークは Android が選択します
- **拡張ツール。** ホーム画面からインストール済みの Super Monet アプリを開きます
- **自動化 Intent。** Tasker、MacroDroid、ADB から MonetSU サービスを制御できます
- **ユーザー補助サービス管理。** ユーザー補助サービスを検索し、状態を確認できます。システムポリシーが許可する場合は認証済み ADB または Root で有効化・無効化し、許可済みサービスの監視と再起動後の復旧を設定できます
- **デバイスオーナー管理。** デバイスオーナーの状態確認と解除の案内を提供し、Dhizuku 互換プラグインにも対応します

### インターフェースとプロジェクト構成

- **Liquid Glass の操作体験。** Super Monet の液体ガラスコンポーネントを採用し、起動案内画面と権限付与画面を再設計しています。HDR 対応ディスプレイを搭載した Android 14 以降の端末で、HDR ガラスのハイライトと HDR 選択肢の背景に対応します
- **パーソナライズ。** 下部ナビゲーション項目をカスタマイズし、ライトモード、ダークモード、システムテーマから選択できます。最近使ったアプリの一覧から MonetSU を非表示にすることも可能です
- **設定検索と統一された操作。** 設定の名称や説明から項目を検索できます。検索欄とリストを押したときの反応に一貫したデザインを適用しています。ダイアログのタイトルと下部の操作ボタンは固定され、内容のみ独立してスクロールします
- **多言語インターフェース。** 12 言語に対応し、システム言語の自動選択と手動切り替え、アラビア語・ウイグル語の右から左へのレイアウトに対応します
- **モジュール構成。** 管理アプリ、サーバー、クライアント API を独立したモジュールに分割しています。主に Kotlin と Java で記述され、C++、C、AIDL、CMake、Shell のコンポーネントを含みます。起動時の接続再試行、復旧戦略、診断記録を実装しています

## 動作の仕組みとトラブルシューティング

### Root 起動と権限縮小

- **有効にする方法：** Root 化済みの端末で設定を開き、「Root 権限を放棄」を検索して有効にします（既定では無効）。サービスを停止した後、「Root で起動」を選択し、Root マネージャーで要求を許可してください
- **動作の仕組み：** Root 権限を付与された起動処理は `libmonetsu.so` を起動します。サーバーを起動する前に UID と GID を 2000（Shell）に切り替え、補助グループを破棄し、権限の昇格を防ぎ、Linux capabilities が残っていないことを確認します。確認に失敗した場合は、黙って Root として動作するのではなく、起動を中止します
- **注意事項：** 通常の Root モードでは UID 0、ADB モードでは初めから UID 2000 を使用します。権限縮小は Root 起動時のみ有効で、端末を Root 化する機能ではなく、Root 固有の権限も失われます。SELinux と Android の制限は引き続き適用されます。Root 権限が必要な操作は Shell モードでは実行できません

### Shizuku と Dhizuku の互換性

- **動作の仕組み：** サービスの起動後、互換クライアントの Provider（`.monetsu` または `.shizuku`）に Android Binder を渡します。呼び出し元アプリの身元を検証し、ユーザーが MonetSU でクライアントを承認した後に、特権を必要とする呼び出しが許可されます。承認は Shizuku とは独立しています
- **有効にする方法と使い方：** 多くの Shizuku API クライアントは、内蔵のプロトコル互換機能で動作します。クライアントが元のパッケージ名を確認する場合は、「設定 → 互換プラグイン」から任意の Shizuku 互換プラグインをインストールしてください。MonetSU を起動してクライアントを開き直し、権限をリクエストします。プラグインはパッケージを認識させるためのものであり、第2の Shizuku サーバーではありません。元のアプリと同じパッケージ名のプラグインを同時にインストールすることはできません
- **Dhizuku：** 44.26.1224 以降で利用できます。任意のプラグインはパッケージの認識に使用されますが、互換サービスを利用するには、Android のデバイスまたはプロファイルのオーナーに MonetSU がすでに設定され、デバイス管理者が有効であり、互換サービスが有効になっている必要があります。明示的に承認されたクライアントが実行できるのは、対象となるアプリの非表示化、一時停止、復元のみです。Dhizuku API のすべてに対応するわけではなく、オーナー権限を自動取得したり、Root や ADB の代わりになったりするものでもありません。オーナー設定前にデバイスオーナーの解除手順を確認してください。元の Dhizuku とその互換プラグインは共存できません

### 対応する主要 API

ネイティブの `MonetSU` API と Shizuku 互換の Binder プロトコルは、以下の機能を提供します（サーバー API 13、パッチバージョン 6）。[ネイティブ API ソース](api/api/src/main/java/com/monetcarlos/monetsu/MonetSU.java) と下記の開発者向け連携ガイドも参照してください

| API | 用途 |
| --- | --- |
| `pingBinder()`, `getVersion()`, `getServerPatchVersion()`, `getUid()` | 接続状態、バージョン、サービスの実行ユーザーの確認 |
| `addBinderReceivedListenerSticky()`, `addBinderDeadListener()` | 接続と切断のコールバック |
| `checkSelfPermission()`, `requestPermission()`, `shouldShowRequestPermissionRationale()`, `addRequestPermissionResultListener()` | ユーザーの承認と結果の処理 |
| `bindUserService()`, `peekUserService()`, `unbindUserService()` | クライアントの UserService の管理 |
| `transactRemote()`, `MonetSUBinderWrapper`, `checkRemotePermission()` | 承認済みのシステム Binder 呼び出しとサービス権限の確認 |

旧バージョンの `newProcess()` エンドポイントは旧プロトコルとの互換性のために残っていますが、ネイティブ SDK のメソッドは非公開です。新規連携には公開されている UserService インターフェースを使用してください。Binder の受信は権限の付与を意味しません。承認状態を確認し、拒否、期限切れ、切断を処理してください。実際に利用できるシステム呼び出しは端末のポリシー、サービスの実行ユーザー、Android バージョンによって決まります

### オフライン起動、端末起動時の開始、復旧

- オフライン起動では、ワイヤレス起動が成功した後に承認済みのローカルヘルパーを準備します。ヘルパーが利用可能であれば、端末を再起動するまで Wi-Fi がなくてもサービスを再起動できます。最初の ADB ペアリングを省略するものではなく、端末の再起動やアプリの更新で利用できなくなる場合があります
- 端末起動時にワイヤレスデバッグまたは事前準備を使用する場合は、初回のロック解除、Wi-Fi、既存のペアリングが必要です。Root モードでは事前の Root 権限の付与が必要です。起動時に認証済み TCP を使用する機能では、Android が維持している許可済みのローカルリスナーにのみ再接続し、新規リスナーは開きません。従来の非 TLS TCP は任意の機能で、ADB ポートがネットワークに公開される可能性があります
- 自動復旧とプロセス監視では、予期しないサービス停止時に最大3回再試行します。手動で停止した場合は復旧が一時停止します。メーカーによるバックグラウンド制限やシステムによる強制停止が復旧を妨げる場合があります

### よくある問題

- **クライアントにサービスが動作していないと表示される：** MonetSU のホーム画面で状態を確認し、クライアントを開き直して権限をリクエストしてください。必要な場合のみ適切な互換プラグインをインストールします。別の管理アプリが同じクライアントと競合していないか、クライアントが別の API を使用していないか確認してください
- **ワイヤレスまたは Root 起動に失敗する：** Android のワイヤレスデバッグ、ペアリング、ローカルネットワークへのアクセス（Android 17 以降）、または Root マネージャーでの承認を確認してください。オフライン起動が利用できない場合は、承認済みのワイヤレスデバッグで再度起動してください。PC を使う場合は MonetSU から現在の起動コマンドをコピーします
- **承認ダイアログが表示されない、または処理に失敗する：** アプリの承認状態、「手動承認のみ」の設定、サービスの実行ユーザーを確認してください。権限付与を強制するためにシステムのセキュリティを無効にしないでください。問題が繰り返し発生する場合は、「システムログ → 起動と復旧の診断」を利用し、問題報告に MonetSU のバージョン、Android バージョン、端末メーカー、起動モード、関連するエラーを添付してください

<a name="monetsu-api-guide"></a>

## 開発者ガイド：MonetSU の権限付与

[ビルド可能なネイティブ API クライアントサンプル（Java）](examples/native-api-client/README.md)

ADB ユーティリティ、アプリ管理ツール、その他の Android アプリを開発する場合、MonetSU 独自の権限付与 API を組み込めます。**ユーザーはまず MonetSU で ADB または Root サービスを起動し、次にあなたのアプリからの権限リクエストを明示的に許可します。** これにより、アプリは独自の ADB サービスを起動することなく、サービスの許可された権限の範囲内で対応する API を使用できます

### 1. API ソースモジュールをインポートする

クライアント API は [api/](api) にあり、`aidl`、`shared`、`api`、`provider` の 4 つの Android Library モジュールが必要です。現時点でこのリポジトリでは、検証済みの公開 Maven 依存関係の座標を提供していません。ビルドの再現性を確保するため、ソースモジュールのリリースタグを固定し、[API ライセンス](api/LICENSE) と [NOTICE](NOTICE) の帰属表示を保持することを推奨します

たとえば、バージョン 60.27.0101 を使用する場合、自分の Android プロジェクトのルートで次を実行します

```sh
git clone --depth 1 --branch v60.27.0101 https://github.com/monetcarlos2026/MonetSU.git vendor/MonetSU
```

プロジェクトの Groovy 形式の `settings.gradle` に既存の設定を保持したまま以下を追加します

```groovy
def monetApi = file('vendor/MonetSU/api')
['aidl', 'shared', 'api', 'provider'].each { name ->
    include(":$name")
    project(":$name").projectDir = new File(monetApi, name)
}
```

ルートの `build.gradle` で Android Library プラグインが登録されていることを確認し、ソースモジュールの SDK を設定します。この例では `examples/native-api-client` の AGP 8.11.1、JDK 21、Android SDK 36 を使用します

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

既に Android Library プラグインを宣言している場合は、二重に宣言せず、アプリモジュールと整合する AGP バージョンを使用してください。依存関係のリポジトリに `google()` と `mavenCentral()` が含まれていること、アプリモジュールが Android 12（API 31）以降に対応していることを確認してください。4 つのモジュール名は `project(':api')` などの上流ソースの依存関係と一致する必要があります。既に同名のモジュールがある場合は、参照先を一貫して調整してください

アプリモジュールの `build.gradle` に以下を追加します

```groovy
dependencies {
    implementation project(':api')
    implementation project(':provider')
}
```

### 2. 権限と専用 Provider を宣言する

以下をアプリの `AndroidManifest.xml` に統合します。単一プロセスのクライアントで MonetSU 専用の `.monetsu` Provider authority を使用します。他のアプリのパッケージ名をコピーしたり、Provider のアクセス保護を削除したりしないでください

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

- `moe.shizuku.manager.permission.API_V23` は現在の互換プロトコルにおけるクライアント識別用のマーカーです。宣言するだけで ADB や Root 権限が付与されるわけではなく、ユーザーによる MonetSU での権限付与が引き続き必要です
- `android.permission.INTERACT_ACROSS_USERS_FULL` は Provider を保護するためのものです。削除または一般アプリが利用できる権限への置き換えは行わないでください。認証済みサービスから Binder を配信できるように `exported="true"` と `multiprocess="false"` を維持してください
- `queries` は Android 11 以降で MonetSU がインストールされているか検出するためだけに使用します。広範なパッケージの可視性は不要です
- Sui の自動初期化を行わず MonetSU のみを使用したい場合は、Provider が作成される前に、既存の `Application` クラスの静的初期化処理で `MonetSUProvider.disableAutomaticSuiInitialization()` を呼び出してください
- 現在の組み込みプロセス間 Binder リクエストヘルパーは引き続き `.shizuku` authority を使用するため、このネイティブ連携例は単一プロセス用です。既存の Shizuku API クライアントでは互換性維持のために保護された `.shizuku` Provider をそのまま使用できますが、2 つの管理ツールで権限付与が共有されるとはみなさないでください

### 3. 権限をリクエストして結果を処理する（Java）

`com.monetcarlos.monetsu.MonetSU` をインポートし、画面のライフサイクルに合わせて `addBinderReceivedListenerSticky`、`addBinderDeadListener`、`addRequestPermissionResultListener` を登録します。Binder 受信コールバックを待ってからユーザー向けの権限リクエストボタンを有効にしてください。ボタン押下時の基本的な処理は次のとおりです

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

登録した `OnRequestPermissionResultListener` で結果を受信します。同一の `requestCode` を照合し、結果が `PackageManager.PERMISSION_GRANTED` の場合にのみ権限が必要な処理を続行してください。拒否、今回のみの許可の失効、Binder の切断を処理し、自動的な再リクエストは行わないでください

完全な [MonetSUAuthorizationActivity.java](docs/developer/MonetSUAuthorizationActivity.java) の例には、権限リクエストボタン、Binder リスナー、権限付与コールバック、状態表示、例外処理、ライフサイクル終了時のリスナー削除が含まれています。自分のアプリのソースに例をコピーし、Java のパッケージ名とマニフェスト内の Activity 名を自分のプロジェクトに合わせ、アプリの UI からその Activity を開いてください。デバッグ用に権限付与後のみサービス UID を取得しますが、Shell コマンドは実行しません

### 4. 連携を検証する

1. Android 12（API 31）以降で最新版の MonetSU をインストールし、ユーザーが許可した ADB または Root でサービスを起動します
2. 連携したアプリをインストールして開き、Binder 接続を待って権限リクエストボタンを押します。MonetSU の権限付与ダイアログに表示されるアプリ名とパッケージ名を確認します
3. 権限付与後、例ではサービス UID が表示されます。通常、ADB/Shell は 2000、Root は 0 です。Root 起動時に権限縮小を有効にした場合も Shell として動作することがあります
4. 権限の拒否、サービス停止、権限取り消し、サービス再起動をテストしてください。権限が利用できなくなった場合は関連操作を直ちに停止し、Binder の受信だけを権限付与とみなさないでください
5. 許可された API を使用する際には、サービスの実行ユーザー、システム権限、端末ポリシー、API バージョンに基づいて利用可否を評価してください。MonetSU の権限付与フローを回避したり、保護されていない公開インターフェース経由で高権限の操作を公開したりしないでください

既存の Shizuku クライアントは MonetSU の互換機能を利用できる場合があります。Shizuku の元のパッケージ名に依存する一部のクライアントでは、任意の Shizuku 互換プラグインも必要になります。新規の MonetSU ネイティブクライアントでは、上記の独自 API による連携を使用してください

## 使用方法

1. MonetSU をインストールして開き、起動方法を選択します。PC から起動する場合、PC 起動画面に表示される現在の端末用のコマンドをコピーし、USB デバッグを有効にして認証済みの PC で実行します。アップデート後にインストールパスが変わる可能性があるため、アップグレード後はコマンドを再度コピーしてください
2. Root なしではワイヤレスデバッグを推奨します。開発者向けオプションとワイヤレスデバッグを有効にし、初回にシステムでペア設定して MonetSU を起動します。起動時の自動起動には設定でワイヤレス自動起動を選び、必要な安全設定の権限を許可してください。初回ロック解除と信頼済み Wi-Fi が必要です Android のワイヤレスデバッグサービスを検出するにはローカルネットワークへのアクセスを許可します。Root またはコンピュータでの起動には不要です 通知が利用できない場合は MonetSU 内で手動ペアリングを行えます。 Android に表示される6桁のコードとペアリング用ポートを入力してください。無線接続用ポートとは異なります。

   オフライン起動を有効にした場合、ワイヤレスデバッグによる一度の起動成功で現在の端末起動セッションにおけるオフライン起動が準備されます。サービス停止と Wi-Fi 切断後はホーム画面のオフライン起動を押すと再起動できます。端末の再起動や MonetSU のアップデートで準備が無効になる場合があるため、端末に応じて認証済みの起動をもう一度行ってください。認証済み TCP 接続も任意の代替手段です
3. サービスを必要とするアプリから権限をリクエストし、許可する前にアプリ名とパッケージ名を確認します。権限付与を行うことでアプリはサービスの ADB または Root 権限を利用できます。権限取り消しによって対象アプリとそのリモートサービスが停止するため、作業内容を先に保存してください
4. 設定で端末再起動後の起動、自動復旧、プロセス監視を設定します。ワイヤレス起動の準備には既存のペアリングと最初の画面ロック解除後の Wi-Fi が必要です。Root または認証済み TCP による起動には、それぞれの認証または利用可能な接続が必要です。自動復旧とプロセス監視は初期状態で有効です。サービスの手動停止により現在の端末起動セッションでの自動復旧が一時停止し、手動起動で再び復旧が可能になります。バックグラウンド制限の管理にはバッテリー最適化の除外とメーカー別の自動起動案内を利用してください
5. 拡張ツールからインストール済みの Super Monet アプリを開きます。インストールされていない場合、MonetSU はブラウザーで [Gitee リリースページ](https://gitee.com/monetcarlos/super-monet-catalog/releases) を開く確認を行い、ダウンロードするバージョンを選択できます
6. ターミナルツールは、選択したフォルダーに `rish` と `rish_monetsu.dex` をエクスポートします。同名の既存ファイルは上書きしません
7. Wi-Fi ホットスポット共有では端末の同時利用可否を確認し、Android のホットスポット設定を開きます。上流ネットワークは Android が選択します。モバイルデータ通信料金を避けたい場合は、ホットスポット有効化前にすべての SIM のモバイルデータ通信を無効にし、Wi-Fi が切断されたらホットスポットも無効にしてください

## ログ

システムログには「リアルタイム」「記録」「保存済み」の表示があります。MonetSU のアプリログ、サービスログ、起動・復旧診断のみ表示します。キーワード検索、ログ元や重要度（情報、警告、エラー）の絞り込み、更新、スナップショット保存、エクスポート、共有、ログ消去に対応します。保存期間は 1、3、7 日から設定できます。記録はページを表示している間のみ実行され、最大 5 分が経過するか容量制限に達した時点で終了します。ローカルスナップショットはアプリのプライベートディレクトリに保存されます。サービス切断中も過去に記録したログを確認できます。リアルタイム実行ログの設定で対応する記録を無効にでき、クラッシュログでは最新のアプリクラッシュレポートの表示、エクスポート、共有、消去が可能です

<a name="compatibility"></a>

## 互換性

MonetSU は Shizuku クライアントに必要な Binder インターフェース、シリアル化された型、パラメーターキー、クライアント Provider の規約を維持しつつ、独自の権限付与記録と管理機能を使用します。クライアントのマニフェストに宣言された従来の権限名はクライアント識別に利用しますが、サービスの利用には MonetSU での権限付与が必要です

**MonetSU 44.26.1224** 以降で Dhizuku との互換性が追加されました。設定の任意の Dhizuku 互換プラグインを利用すると、Dhizuku のインターフェースに依存する一部のクライアントに対応できます

Super Monet 2.2.23 以降と MonetSU 27.0.2 以降を併用する場合、MonetSU と Shizuku に同時に接続し、それぞれ個別に権限をリクエストできます。Shizuku のインターフェースのみを公開する他のクライアントでは、いずれか一方のサービスのみを起動することを推奨します。クライアント側に元のサービス名が表示される場合があります。上流の署名チェックやシステム実行時権限を厳格に適用するクライアントでは、引き続き制限を受ける可能性があります

ホーム画面には Android バージョン、サービスの実行ユーザー、互換性のある Shizuku API バージョンが表示されます。対応するインターフェース言語は、簡体字中国語、繁体字中国語、チベット語（བོད་སྐད།）、英語、トルコ語（Türkçe）、アラビア語（العربية）、インドネシア語（Bahasa Indonesia）、ロシア語（Русский）、日本語（日本語）、韓国語（한국어）、ウイグル語（ئۇيغۇرچە）、ヒンディー語（हिन्दी）です。システム言語に従うこともできます

## ビルド

JDK 21、Android SDK 36 および 37、Build Tools 36.0.0、NDK 29.0.14206865、CMake 3.31.6 を使用します。`ANDROID_HOME` またはローカルの `sdk.dir` を設定し、リポジトリのルートで以下を実行してください

```sh
./gradlew :manager:assembleRelease
```

未署名の APK は `manager/build/outputs/apk/release/` に生成されます。Android SDK の apksigner でローカル署名してください。デバッグビルドには `./gradlew :manager:assembleDebug` を個別に実行します。両ビルドタイプが rish の生成パスを共有するため、個別にビルドしてください

リリースに Shizuku 互換プラグインを同梱するには、ビルド前に環境変数 `MONETSU_SIGNING_STORE`、`MONETSU_SIGNING_PASSWORD`、`MONETSU_SIGNING_ALIAS`（既定値：`monetcarlos`）を指定します。アプリとプラグインには同じ署名証明書を使用する必要があります

## コントリビューション

ぜひ [本プロジェクトを Fork](https://github.com/monetcarlos2026/MonetSU/fork) し、ご自身のブランチで新機能の追加、既存機能の改善、不具合の修正、端末への対応、ドキュメントや翻訳の改善にご協力ください。変更とテストが完了したら、変更内容とテスト結果を添えて公式リポジトリに [Pull Request（PR）を送信](https://github.com/monetcarlos2026/MonetSU/pulls) してください。一緒に MonetSU をより良いものにしていきましょう

### 謝辞と参考資料

ソースコード、コンポーネント、機能のアイデア、インタラクションデザインの参考や着想を与えてくださった以下の作者、プロジェクト、コミュニティに感謝します。順不同であり、この一覧に限られません。

- **文書化されているソースコード・コンポーネント・API の出典**：[Shizuku](https://github.com/RikkaApps/Shizuku) · [Shizuku-API](https://github.com/RikkaApps/Shizuku-API)（RikkaApps / RikkaW） · [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)（Kyant） · [Glasmio](https://github.com/NEORUAA/Glasmio)（NEORUAA） · Super Monet · Kesu（Xavier-nai） · [LumaGlass](third_party/lumaglass/README.md) · [libxposed API](https://github.com/libxposed/api) / LSPosed
- **機能・デザインの参考と作者への謝辞**：Dhizuku · MT管理器（MT Manager） · Xavierrr · PatrickAlex2019 · Weishu · [Shizuku Next](https://github.com/rushiranpise/Shizuku-Next) · [Shizuku Plus](https://github.com/thejaustin/ShizukuPlus) · Stellar · Shevery · [Nightzuku](https://github.com/kerneldroid/Nightzuku) · KernelSU · 冰箱（Ice Box） · NFC模拟器（NFC Emulator） · Dirty2ADB

この一覧は謝辞と参考元を示すものであり、すべてのプロジェクトのコードを使用していること、作者が MonetSU の開発に参加したこと、または MonetSU を許可・推奨していることを意味しません。実際に使用・改変したコードと依存関係、適用されるライセンスおよび帰属表示については、[NOTICE](NOTICE)、[LICENSE](LICENSE)、該当する第三者ライセンスファイルをご覧ください。

## ソースとライセンス

MonetSU は MonetCarlos が独立して開発・保守しており、独自の権限 API、サービス、権限管理体系を備えています。[RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku/tree/b844bc491f1790c72328e1a8e5b2349f8978f0ea) のオープンソースコードを起源として独自に発展し、既存クライアントとの互換性のために [Shizuku-API](https://github.com/RikkaApps/Shizuku-API/tree/a27f6e4151ba7b39965ca47edb2bf0aeed7102e5) の対応版を組み込んでいます。上流の作者表記は保持しています

Liquid Glass インターフェースは Super Monet 2.2.22、[AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)、[Glasmio](https://github.com/NEORUAA/Glasmio)、[Kesu (Xavier-nai)](https://github.com/Xavier-nai/MonetSU/tree/409f9a4)、[LumaGlass](third_party/lumaglass/README.md) の関連オープンソースコンポーネントと MonetSU 独自のカスタマイズを組み合わせています。本体は [Apache-2.0](LICENSE)、API は [MIT](api/LICENSE)、2 つの LumaGlass ライブラリとそれらの変更部分は [MIT](third_party/lumaglass/LICENSE-MIT.txt) です。その他のサードパーティコンポーネントにはそれぞれのライセンスが適用されます。出典・バージョン・ライセンスの詳細は [NOTICE](NOTICE) を参照してください

[MonetSU 公式 GitHub リポジトリ](https://github.com/monetcarlos2026/MonetSU) · で公開されています。ソースコードや APK を再配布する際には適用されるライセンスに従い、配布物に関連する [NOTICE](NOTICE) 内の帰属表示と出典情報を保持してください

### MonetSU の名称の使用

[Apache-2.0 ライセンス第 6 条](LICENSE) に基づき、MonetSU のプロジェクト名をサードパーティアプリのブランドとして使用する場合、MonetCarlos から別途許可を得る必要があります

- 許可がない場合、サードパーティアプリや派生版は、`MonetSU`、`MonetSU+`、`MonetSU Plus`、`MonetSU Pro` など、混同を招く類似の名称をブランド名、パッケージ名、アプリケーション ID、カスタム権限名の一部として使用してはなりません
- ソースの明示、[NOTICE](NOTICE) の帰属表示の保持、互換性の説明（「MonetSU ベース」「MonetSU 互換」など）のために MonetSU を適切に言及することは許可されています。クライアントは、公開されたインターフェースの規約に従って MonetSU が定義する権限を参照できます

### 派生版と原作者の帰属表示

- フォーク、改変版、マージ版、再パッケージ版では、原作者名 **MonetCarlos** と [MonetSU のオリジナルリポジトリ](https://github.com/monetcarlos2026/MonetSU) を保持する必要があります。プロジェクトの README と関連する配布クレジットに両方を記載し、関連する [NOTICE](NOTICE) の内容を保持してください。派生プロジェクト独自の保守者やリポジトリも記載できます
- 本リポジトリのビルド・コントリビューション規約として、派生版の最初の数値要素は公式に公開するメジャーバージョンの上限を超えないものとします。例として `60.27.0101` の現在の上限は **60** で、`60.x.x` は規約に適合し、`61.x.x` は上限を超えます。[ビルド時のバージョンチェック](gradle/version-policy.gradle) で確認されます。この規約は Apache-2.0、MIT などの適用されるオープンソースライセンスを変更せず、付与された権利を制限するものでもありません

本リポジトリへの貢献、AI ツールによるマージ、改変、パッケージ化の際には [AGENTS.md](AGENTS.md) に従ってください。ソースコードのライセンス条項については [LICENSE](LICENSE) と [API ライセンス](api/LICENSE) を参照してください

## 学術的な引用

論文、授業レポート、卒業研究などで MonetSU を引用する場合は、[CITATION.cff](CITATION.cff) のソフトウェア引用情報を使用してください。作者は MonetCarlos、最初の正式リリースは 2026 年 12 月 21 日です。実際に使用したバージョンまたはコミット、該当する [公式リリース](https://github.com/monetcarlos2026/MonetSU/releases)、必要に応じて参照日を明記してください。GitHub の Cite this repository から BibTeX と APA 形式を取得できます

## 開発・コミュニティ文書

[CONTRIBUTING](CONTRIBUTING.md) · [CODE_OF_CONDUCT](CODE_OF_CONDUCT.md) · [SUPPORT](SUPPORT.md) · [CHANGELOG](CHANGELOG.md) · [ARCHITECTURE](ARCHITECTURE.md) · [TESTING](TESTING.md)

## ⭐ Star 履歴

<a href="https://www.star-history.com/#monetcarlos2026/MonetSU&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date&amp;theme=dark">
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
    <img alt="MonetSU GitHub Star History" src="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
  </picture>
</a>
