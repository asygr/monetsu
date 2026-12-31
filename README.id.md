<p align="center">
  <img src="manager/src/main/res/drawable-nodpi/ic_launcher.png" alt="MonetSU app icon" width="120" height="120">
</p>

<h1 align="center">MonetSU</h1>

<p align="center">
  <a href="README.md">简体中文</a> | <a href="README.zh-TW.md">繁體中文</a> | <a href="README.en.md">English</a> | <a href="README.bo.md">བོད་སྐད།</a> | <a href="README.tr.md">Türkçe</a> | <a href="README.ar.md">العربية</a><br>
  <strong>Bahasa Indonesia</strong> | <a href="README.ru.md">Русский</a> | <a href="README.ja.md">日本語</a> | <a href="README.ko.md">한국어</a> | <a href="README.ug.md">ئۇيغۇرچە</a> | <a href="README.hi.md">हिन्दी</a><br>
  <a href="README.pt.md">Português</a> | <a href="README.es.md">Español</a>
</p>

<p align="center">
  <strong>MonetSU adalah proyek pengembangan, debugging, dan otorisasi Android dengan API native sendiri<br>
  Proyek utilitas Android yang sepenuhnya gratis dan bersumber terbuka, direkomendasikan untuk Android 17 ke atas, dengan dukungan mulai melalui debugging nirkabel, ADB komputer, dan Root, mulai otomatis layanan otorisasi dan restart offline, otorisasi aplikasi, plugin ADB, pembekuan aplikasi, baca dan tulis NFC, kontrol pengisian daya, izin kustom, Mode Caesar, firewall aplikasi, Intent otomatisasi, manajemen izin aksesibilitas, mode aman perangkat, alat eksternal tingkat lanjut, integrasi otomatisasi, serta perintah terminal dan alat Termux, dengan desain UX Liquid Glass real-time bergaya iOS</strong>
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
  <br><a href="https://github.com/monetcarlos2026/MonetSU/releases/tag/v60.27.0101"><strong>MonetSU 60.27.0101</strong></a> · <a href="CHANGELOG.md">CHANGELOG</a>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU/releases/latest">Unduh</a> · <a href="#monetsu-preview">Pratinjau</a> · <a href="#monetsu-comparison">Perbandingan</a> · <a href="#monetsu-startup-guide">Panduan startup</a> · <a href="#monetsu-api-guide">API pengembang</a>
</p>

> **Pemberitahuan keamanan penting**
>
> **Tujuan penggunaan dan sikap proyek** — MonetSU dirancang dan direkomendasikan semata-mata bagi pengembang untuk pengembangan perangkat lunak, debugging, dan pengujian pada perangkat dan lingkungan yang diotorisasi secara sah. Proyek tidak mendukung atau menganjurkan penggunaan di luar tujuan tersebut dan tidak memberikan dukungan khusus untuknya. Pernyataan ini menjelaskan tujuan dan sikap pemeliharaan proyek, tanpa mengubah lisensi sumber terbuka yang berlaku.
>
> Gunakan MonetSU hanya pada perangkat dan lingkungan yang Anda miliki atau yang telah diizinkan secara sah, serta patuhi hukum yang berlaku. Hak akses ADB / Root, aplikasi pihak ketiga, dan plugin memiliki risiko keamanan; berikan izin secara hati-hati dan cadangkan data penting. Proyek tidak mendukung penggunaan ilegal; perangkat lunak disediakan berdasarkan lisensi sumber terbuka yang berlaku. Tanggung jawab yang tidak dapat dikecualikan secara hukum tetap berlaku. [Penafian dan Pemberitahuan Keselamatan (English)](DISCLAIMER.en.md) · [简体中文](DISCLAIMER.md).
>
> [Kebijakan Keamanan](SECURITY.md) · [Rekomendasi Keamanan](docs/security-recommendations.md) · [Pemberitahuan Privasi](PRIVACY.md) · [Audit Keamanan Terbuka](SECURITY_AUDIT.md)
>
> **Kepatuhan global dan persyaratan peninjauan**: MonetSU ditujukan bagi pengguna di seluruh dunia dan terus berupaya menyesuaikan diri dengan hukum dan peraturan yang berlaku, persyaratan privasi serta perlindungan data, dan kebijakan peninjauan serta keamanan platform distribusi aplikasi di berbagai negara dan wilayah. Persyaratan dapat berbeda dan berubah seiring waktu; proyek ini tidak mengklaim telah memperoleh persetujuan di semua wilayah hukum atau platform. Jika ada hal yang terlewat atau dapat diperbaiki, silakan tambahkan persyaratan setempat beserta rujukan terkait melalui [Issues](https://github.com/monetcarlos2026/MonetSU/issues) atau [Pull Request](https://github.com/monetcarlos2026/MonetSU/pulls) untuk membantu menyempurnakan proyek.

## Gambaran Umum

Proyek ini dikembangkan untuk **tahun 2027** dan terus dikembangkan serta dipelihara. Rilis resmi pertama, [MonetSU 27.0.0](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.0.0), diterbitkan pada **21 Desember 2026**. Kami menyarankan penggunaan [rilis terbaru](https://github.com/monetcarlos2026/MonetSU/releases/latest).

MonetSU adalah pengelola otorisasi Android yang beroperasi dan dipelihara secara independen, dengan [API otorisasi native MonetSU](#monetsu-api-guide), layanan, nama paket (`com.monetcarlos.monetsu`), dan sistem otorisasinya sendiri. Shizuku API 13.6 adalah antarmuka kompatibilitas bagi klien yang sudah ada; integrasi dan pengoperasian native MonetSU tidak memerlukan pemasangan Shizuku asli. Kompatibilitas sebagian dengan Dhizuku juga tersedia. Kode sumber lengkap dipelihara dalam repositori GitHub tersendiri.

Setelah layanan MonetSU dimulai melalui debugging nirkabel, ADB komputer, atau lingkungan Root yang sudah ada, aplikasi pihak ketiga yang telah diberi otorisasi dapat menggunakan API sistem yang tersedia bagi identitas eksekusi layanan tanpa harus memperoleh Root sendiri. MonetSU mendukung Android 12 (API 31) dan versi yang lebih baru. Android 17 atau versi yang lebih baru disarankan.

<a name="monetsu-preview"></a>

## Pratinjau Antarmuka

![MonetSU 58.27.0101 · English-localized interface preview (translated text overlay)](docs/screenshots/monetsu-preview-58-en.png)

[Tes kompatibilitas 58.27.0101 dan tangkapan layar pengaturan emulator Android 12](docs/compatibility-matrix.md)

**60.27.0101** · Mode normal menggunakan Glasmio 0.1.8 dan memperbaiki efek kaca yang menghitam di vivo dan iQOO. Mode kompatibilitas tetap dapat dipilih secara manual. Atur bilah atas dan animasi kembali, sesuaikan warna aksen, penggeser dan sakelar secara terpisah, serta periksa diagnosis jika layanan gagal dimulai.

[60.27.0101](docs/startup-enhancements-preview.md) · [LumaGlass MIT](third_party/lumaglass/README.md) · [LSPosed](docs/lsposed-helper.md) · [Charging](docs/charging-tools.md)

## Identitas proyek

MonetSU adalah proyek pengembangan, debugging dan otorisasi Android yang dipelihara secara independen, bukan sekadar Shizuku yang diganti nama atau tampilannya. MonetSU memiliki paket, layanan, catatan otorisasi, serta [API MonetSU](api/api/src/main/java/com/monetcarlos/monetsu/MonetSU.java) sendiri. Shizuku/Dhizuku merupakan lapisan kompatibilitas, bukan instalasi prasyarat. Repositori GitHub dikelola di luar jaringan fork dengan tetap mencantumkan sumber Shizuku, lisensi, dan [NOTICE](NOTICE).

<a name="monetsu-system-requirements"></a>

## Persyaratan sistem

| Komponen | Persyaratan |
| --- | --- |
| **Android** | Minimal Android 12 (API 31), disarankan Android 17 (API 37) atau lebih baru sesuai kompatibilitas |
| **Arsitektur CPU** | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| **Memulai layanan** | Debugging nirkabel yang telah diizinkan, USB ADB lewat PC atau Root yang tersedia; tidak perlu Shizuku terpisah |
| **Izin** | Fungsi istimewa memerlukan layanan MonetSU dan otorisasi pengguna; NFC biasa tidak memerlukan ADB/Root |
| **Penyimpanan** | APK resmi sekitar 8.6 MB (60.27.0101); ukuran terpasang bervariasi |
| **Opsional** | Pemasangan pasangan aksesibilitas perlu izin eksplisit; HDR, NFC dan pengisian daya bergantung perangkat |

<a name="monetsu-comparison"></a>

## Perbandingan pengelola otorisasi dan alat lanjutan

Perbandingan fitur pilihan MonetSU 58.27.0101 dan dokumentasi publik per 2026-12-30; bukan daftar lengkap, peringkat kinerja atau uji lintas perangkat.

Tabel ini membantu memilih alat sesuai kebutuhan, bukan peringkat proyek, kemampuan teknis, keamanan, atau pengembang. Kami menghormati kontribusi semua pengembang dan tidak mendorong penghinaan atau perbandingan beritikad buruk. ✅ berarti dukungan terverifikasi; ◐ dukungan terkait atau bersyarat; ✕ berarti implementasi bawaan tidak ditemukan dalam kode dan dokumen publik yang ditinjau atau tidak berlaku, bukan tidak akan pernah didukung. ★ menyoroti implementasi atau integrasi MonetSU sendiri, bukan hak eksklusif atau pembatasan implementasi serupa yang sah. Laporkan kesalahan atau kekurangan melalui Issue dengan bukti yang dapat diverifikasi.

Restart offline berarti memulai ulang layanan otorisasi tanpa Wi-Fi dalam sesi boot yang sama selama otorisasi dan proses pembantu masih berlaku; bukan melewati otorisasi setelah perangkat direboot. Pemulihan otomatis bergantung pada pengaturan, sistem dan perangkat serta menghormati penghentian manual.

Gaya Liquid Glass merupakan referensi visual, bukan sertifikasi Apple, kompatibilitas iOS atau peringkat kinerja. Tidak ditemukan gaya tertentu yang setara bukan berarti tidak ada efek kaca. Lisensi repositori utama dicantumkan terlebih dahulu, diikuti lisensi API/komponen terpisah yang terverifikasi; bukan daftar lengkap dependensi. Lihat lisensi dan NOTICE tiap proyek.

| Fitur | [**MonetSU**](https://github.com/monetcarlos2026/MonetSU) | Shizuku | Shi\*\*ku N\*\*t | Xhi\*\*ku | Shi\*\*ku P\*\*s | St\*\*ar | Om\*\*Shi\*\*ku | Nig\*\*zuku | She\*\*ry | Shi\*\*kuX |
| --- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| Gaya Liquid Glass (referensi visual) | **iOS 27.4** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | **iOS 26** |
| Pemasangan bersama dan penggunaan mandiri dengan Shizuku asli (lihat catatan) | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| [API otorisasi asli MonetSU](#monetsu-api-guide) (`com.monetcarlos.monetsu`) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Plugin eksternal Super Monet (integrasi alat resmi) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| UI pengelola Liquid Glass waktu nyata | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✅ |
| Sorotan HDR dan latar opsi (perangkat didukung) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Jumlah bahasa antarmuka lengkap | <img src="docs/badges/languages-monetsu.svg" alt="12" height="24"> | <img src="docs/badges/languages-shizuku.svg" alt="21" height="24"> | **7** | **1** | **1** | **2** | **1** | **5** | **1** | **1** |
| Debugging nirkabel / USB ADB / Root | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Kompatibilitas Shizuku API | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| API otorisasi khusus proyek | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✅ | ✕ | ✅ | ✕ | ✅ |
| Plugin kompatibilitas paket Shizuku terpisah | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✅ |
| Dhizuku API / pemilik perangkat | **◐** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ |
| Mulai saat boot / watchdog | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ◐ | ✅ | ✅ | ✅ |
| TCP lokal terotorisasi / mulai offline | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Restart offline layanan otorisasi (sesi boot yang sama, otorisasi sebelumnya) | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ |
| Pairing dalam aplikasi + mDNS | **✅** | ✅ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| Pairing aksesibilitas opsional | **✅** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ✅ | ✕ | ✅ |
| Root → Shell | **✅** | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ | ◐ |
| Kompatibilitas rish lama | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ◐ |
| Modul ZIP ADB | **✅** | ✕ | ✅ | ✅ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| Bekukan / pulihkan aplikasi | **✅** | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✕ | ◐ | ✅ |
| Pengelolaan izin aplikasi | **✅** | ✕ | ✅ | ◐ | ✅ | ◐ | ✅ | ✕ | ✅ | ✅ |
| Firewall per aplikasi | **✅** | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| Terminal bawaan | **✅** | ✕ | ✅ | ✅ | ✅ | ✅ | ✅ | ✕ | ✅ | ✅ |
| Log sistem / diagnostik | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Intent otomatisasi | **✅** | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| Perlindungan biometrik | **✅ ★** | ✕ | ✅ | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ◐ |
| Caesar Mode: jalur offline terotorisasi | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Baca/tulis NFC/NDEF resmi | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Batas pengisian / panduan bypass | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Mode mulai bantuan LSPosed (LSP) (Root terotorisasi diperlukan) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Aktivasi ADB mandiri Scene / Brevent | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ |
| Termux + rish UID 2000 | **✅ ★** | ◐ | ✕ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Pulihkan default tanpa hapus otorisasi | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Pintasan tekan lama peluncur | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ◐ | ◐ | ✕ | ◐ | ✕ |
| Tema ikon / pintasan foto khusus | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ |
| Preset perintah Shell / ADB terpisah | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| Output terminal layar penuh dengan sesi tetap | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ◐ |
| Informasi sistem lokal (kernel / SELinux / Seccomp) | **✅** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Daya (mulai ulang / Recovery / Fastboot / mati / layar mati) | **✅ ★** | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ | ✕ | ◐ |
| Pemeriksaan Wi-Fi/hotspot bersamaan dan panduan | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✕ |
| Manajemen aksesibilitas / pemulihan terotorisasi | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ✅ | ◐ |
| Sakelar utama pemeriksaan pembaruan | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| Modul ADB aman / khusus / akses penuh | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Log langsung / snapshot lokal / log crash terpisah | **✅ ★** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Fallback Root ke ADB nirkabel terotorisasi | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Port TCP tetap / acak opsional setelah izin | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ | ◐ | ◐ |
| Panduan integrasi MonetSU API dalam aplikasi | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Android CI | **✅** | ⚠ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ⚠ |
| Security CodeQL | **✅** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Android quality and supply chain | **✅** | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Verify official release APK | **✅** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Lisensi sumber terbuka (proyek utama / komponen terpisah) | **Apache-2.0**<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT<br>LGPL-3.0 | MPL-2.0 | GPL-3.0<br>MIT<br>Apache-2.0 | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT |

Perbandingan CI menggunakan proses publik GitHub Actions yang relevan dan terakhir selesai pada cabang default serta konfigurasi proyek per 2026-12-30 (waktu Jakarta, WIB, UTC+7); commit dan lingkungan berbeda. ✅ pemeriksaan lulus; ◐ cakupan sebagian, dikonfigurasi tanpa kelulusan setara yang terkonfirmasi atau langkah dilewati; ⚠ proses publik relevan terakhir gagal; ✕ alur publik setara tidak ditemukan, bukan penilaian kualitas atau keamanan. Cakupan penuh kualitas/rantai pasok meliputi Android Lint, SBOM terurai dan pemeriksaan kebocoran rahasia. Verifikasi APK resmi berarti mengunduh ulang APK terbitan dan memeriksa tanda tangan, paket dan SHA-256, bukan sekadar membangun, menandatangani, atau uji prarilis.


Koeksistensi: catatan otorisasi MonetSU dan Shizuku asli terpisah; Super Monet 2.2.23+ dapat terhubung keduanya. Jangan pasang stub paket sama bersama aplikasi asli. ◐ berarti ko-instalasi, paket terisolasi atau solusi konflik terdokumentasi, tetapi penggunaan stabil kedua layanan tidak terverifikasi. Tergantung klien dan perangkat.

Hanya bahasa dengan cakupan 100% sumber daya terjemahan modul pengelola utama (bahasa default termasuk, Tionghoa sederhana dan tradisional terpisah, varian regional tidak dihitung ganda, merek/nilai internal dikecualikan). Terjemahan parsial dan bahasa README tidak dihitung; bukan sertifikasi mutu atau pengujian semua perangkat.

`v58.27.0101` · `b844bc4` · `32e79c1` · `6ee720e` · `7dc2289` · `bf1e06b` · `8eebdd2` · `10b2a46` · `b828865` · `b17f8c1` · 2026-12-30

✅ Dukungan terverifikasi · ◐ Implementasi terkait/sebagian · ✕ Fitur bawaan tidak ditemukan pada sumber dan dokumen publik yang diperiksa, atau tidak berlaku/dihapus (bukan klaim tentang versi mendatang).

★ Implementasi atau integrasi khas MonetSU (tidak menyatakan proyek lain tidak memiliki fitur serupa; lisensi sumber terbuka tidak berubah)

MonetSU memadukan API sendiri, dua plugin kompatibilitas, Caesar Mode, rish lama, NFC, pengisian daya, aktivasi ADB, Termux, bantuan LSPosed dan Liquid Glass. Pengisian daya hanya panduan/pengaturan sistem; Caesar/LSPosed tidak memberikan hak baru. [Rincian](docs/startup-enhancements-preview.md)

<a name="monetsu-startup-guide"></a>

## Panduan lanjutan pemulaian, otorisasi, dan terminal

- **Mode mulai saat boot** — Jika belum ada pilihan, mulai otomatis melalui debugging nirkabel dan pemulihannya aktif secara bawaan. Pilihan sebelumnya tetap disimpan. Jika tugas boot terlewat, pembukaan aplikasi dapat mencoba pemulihan sekali setelah izin, buka kunci, dan jaringan terpenuhi. Mulai otomatis tidak dijamin di semua perangkat. Saat diaktifkan, pulihkan debugging nirkabel yang sebelumnya aktif dan telah dipasangkan ketika Wi-Fi terhubung kembali saat MonetSU berjalan, atau saat Anda memulai ADB nirkabel secara manual. Memerlukan izin untuk mengubah setelan perangkat; persyaratan pemasangan dan persetujuan jaringan Android tetap berlaku.
- **Pemasangan manual** — Jika notifikasi tidak tersedia, gunakan penyandingan manual di MonetSU. Masukkan kode pemasangan enam digit dan port yang ditampilkan Android. Port ini berbeda dari port koneksi nirkabel.
- **Bantuan penyandingan nirkabel** — Nonaktif secara default. Hanya setelah Anda mengetuk tombol bantuan penyandingan, aksesibilitas membaca kode penyandingan ADB enam digit yang terlihat dan port terkait di setelan Android satu kali. Kode tidak disimpan atau dibagikan
- **Mulai TCP lama (Huawei / HONOR)** — Untuk perangkat tanpa menu debugging nirkabel. Terhubung ke port TCP lokal yang sudah aktif (biasanya 5555). Jika tertutup, aktifkan dahulu dengan USB ADB yang diotorisasi atau pengaturan perangkat. ADB tanpa TLS mungkin terbuka ke jaringan; gunakan jaringan tepercaya saja. Port tidak dibuka secara otomatis TCP lama hanya tersambung ke port lokal non-TLS yang sudah mendengarkan dan diotorisasi. Mengatur nomor port tidak membukanya. Android memakai TLS untuk debugging nirkabel; beberapa HarmonyOS native memakai HDC, bukan ADB. Jangan membuka port TCP pada jaringan yang tidak tepercaya.
- **Deteksi port TCP lokal terotorisasi** — Periksa hanya port yang diketahui pada perangkat ini dengan kunci ADB yang ada; tanpa pemindaian LAN, listener baru, atau melewati penyandingan
- **Mulai ADB nirkabel sebagai Root** — Default nonaktif. Pada mulai nirkabel manual yang terautentikasi, coba su yang diotorisasi; jika tidak gunakan Shell. Boot, pemulihan dan mulai offline tidak berubah. Penurunan hak Root lebih diutamakan.
- **Aktifkan TCP setelah mulai nirkabel** — Nonaktif secara bawaan. Setelah ADB nirkabel berhasil dimulai secara manual, aktifkan port TCP tetap atau acak yang dikonfigurasi. Mematikan opsi ini hanya mencegah aktivasi berikutnya; gunakan tindakan penutupan yang ada untuk menutup listener.
- **Identitas eksekusi** — Perintah dijalankan sebagai ADB Shell (UID 2000). Perintah Root berjalan sebagai UID 0. Jalankan hanya perintah tepercaya. Jalankan MonetSU dalam mode Root terlebih dahulu. Mode Root hanya mendukung adb shell. Gunakan mode ADB untuk adb devices dan adb get-state.
- **Perintah tersimpan** — Maksimal 50 perintah dapat disimpan. Disimpan di perangkat ini, tidak dijalankan otomatis Akses modul secara default menggunakan mode aman; pilih mode lain hanya untuk modul tepercaya. Perintah tersimpan tetap di perangkat dan dijalankan setelah konfirmasi, tidak otomatis saat boot. Versi Scene dan Brevent yang didukung memerlukan layanan ADB independen. Mulai MonetSU sebagai Shell UID 2000, buka aktivasi perintah ADB di pengaturan, lalu pilih aplikasi. Aktivasi otomatis dicoba saat layanan MonetSU berikutnya dimulai.
- **Termux** — Perintah eksternal berjalan di lingkungan Termux yang terpasang, bukan MonetSU atau Root. Jalankan hanya perintah tepercaya. MonetSU tidak menyimpan keluaran; Termux mungkin menyimpan log sendiri. Memerlukan Termux resmi 0.109 atau lebih baru. Atur allow-external-apps=true di ~/.termux/termux.properties dan berikan izin MonetSU untuk menjalankan perintah di Termux melalui pengaturan Android. Cabut keduanya jika tidak diperlukan. Ekspor rish dan rish_monetsu.dex terkini tanpa modifikasi lalu salin keduanya ke direktori home privat Termux. PKG tidak perlu diubah untuk integrasi ini. Mulai MonetSU sebagai Shell UID 2000 dan izinkan Termux saat diminta. Ini menjalankan Android Shell, bukan paket Termux.
- **Termux default rish (UID 2000)** — Nonaktif · Pilih rish Shell yang diotorisasi di sesi perintah Termux baru. Perintah tetap memerlukan tindakan Jalankan, layanan UID 2000 aktif dan izin Termux. Mode normal tetap tersedia.
- **Panduan penggunaan awal** — Perintah prasetel pindah ke baris baru; saat keluaran diperbesar, masukan tetap tersedia. Bantuan awal tersedia di Pengaturan; pemulihan bawaan di dekat bagian bawah memerlukan konfirmasi.
- **Pulihkan setelan default** — Pulihkan default tampilan, navigasi, bahasa, pembaruan dan setelan umum, termasuk opsi mulai nirkabel saat perangkat menyala dan pulihkan debugging nirkabel sesuai izin serta batas keamanan yang ada. Ikon peluncur, kompatibilitas grafis, setelan keamanan, penyandingan ADB, otorisasi aplikasi, plugin, log, perintah tersimpan dan layanan yang sedang berjalan tetap dipertahankan
- **Dhizuku** — Aplikasi ini dapat menyembunyikan, menangguhkan, atau memulihkan aplikasi yang memenuhi syarat lewat peran pemilik Android MonetSU. Selalu izinkan menyimpan akses untuk instalasi aplikasi ini hingga dicabut
- **Personalisasi gender** — Laki-laki, perempuan, atau tidak diatur (bukan jenis kelamin).

[Startup / ADB](docs/startup-recovery.md) · [Terminal / Termux](docs/terminal-guide.md) · [Changelog](CHANGELOG.md) · [Support](SUPPORT.md)

Pembaruan jarang dirilis, menanggapi masalah, saran yang wajar, atau pemeliharaan keamanan yang diperlukan. Sertakan versi aplikasi/OS, model perangkat, kondisi dan langkah reproduksi, tangkapan layar, rekaman, atau log yang disamarkan. Nomor Issue publik dan pelapor dicantumkan pada entri terkait.

## Panduan untuk Aplikasi dengan Kebutuhan Khusus

### Aplikasi yang hanya mengenali Shizuku

Sebagian aplikasi hanya memeriksa nama paket asli Shizuku, `moe.shizuku.privileged.api`, sehingga dapat menganggap Shizuku tidak tersedia meskipun MonetSU berjalan.

1. Buka MonetSU → Pengaturan → Plugin kompatibilitas → Plugin kompatibilitas Shizuku dan instal melalui dialog Android.
2. Pastikan plugin berstatus terinstal; stub kompatibilitas sudah aktif tanpa menjalankan layanan Shizuku terpisah.
3. Jalankan MonetSU, buka kembali aplikasi tujuan, minta otorisasi dan setujui di MonetSU.

Stub hanya untuk pengenalan paket; izin tetap dikelola MonetSU. Selesaikan dahulu konflik dengan Shizuku asli atau stub dengan nama paket sama. Aplikasi yang mendukung MonetSU secara langsung tidak memerlukannya.

### Aplikasi yang memerlukan layanan ADB independen

Beberapa aplikasi membutuhkan layanan ADB sendiri. Saat ini versi Scene (`com.omarea.vtools`) dan Brevent (`me.piebridge.brevent`) yang didukung telah diintegrasikan.

1. Instal aplikasi tujuan. Jalankan MonetSU melalui debugging nirkabel atau ADB komputer dan pastikan mode ADB serta UID 2000.
2. Buka Pengaturan → Aktivasi perintah ADB, masukkan nama paket lengkap, lalu mulai.
3. Tunggu pesan layanan ADB independen berjalan dan periksa statusnya di aplikasi tujuan.
4. Untuk menghentikan, pilih aplikasi di halaman otorisasi aplikasi lalu pilih penghentian layanan ADB independen.

Hanya versi terintegrasi yang lulus verifikasi tanda tangan pada pengguna Android utama yang didukung. Paket sembarang dan aktivasi langsung dalam mode Root tidak didukung. Jika tidak didukung, ikuti petunjuk resmi aplikasi; aktivasi ulang mungkin diperlukan setelah perangkat dimulai ulang atau layanan berhenti.

## Fitur Utama dan Peningkatan

### Otorisasi Aplikasi dan Antarmuka Pengembang

- **Otorisasi per aplikasi.** Pilih Selalu izinkan, Izinkan hanya kali ini, atau Tolak untuk setiap permintaan. Filter aplikasi, periksa status otorisasinya, cabut beberapa otorisasi sekaligus, serta lihat koneksi dan permintaan izin terbaru dalam diagnostik otorisasi.
- **Integrasi klien.** Aplikasi dapat menggunakan API MonetSU untuk memeriksa dan meminta izin, mendengarkan hasil otorisasi, serta mengikat layanan pengguna. Setelah layanan berjalan, Binder dapat dikirim ke klien yang mendeklarasikan provider yang kompatibel; klien kemudian dapat menggunakan layanan setelah mendapat otorisasi.
- **Plugin kompatibilitas Shizuku.** Plugin bawaan opsional mendukung beberapa klien yang bergantung pada nama paket Shizuku. Pasang atau hapus plugin melalui Pengaturan, dengan peringatan mengenai konflik dengan aplikasi Shizuku asli.
- **Plugin kompatibilitas Dhizuku.** Plugin bawaan opsional mendukung beberapa klien yang bergantung pada antarmuka Dhizuku, dengan dukungan pemasangan, penghapusan, dan peringatan konflik.
- **Verifikasi identitas.** Lindungi tindakan sensitif seperti otorisasi aplikasi dan kontrol layanan menggunakan sidik jari, autentikasi wajah yang didukung, atau kredensial kunci layar perangkat. Kredensial kunci layar dapat diprioritaskan; akses normal ke aplikasi tetap tersedia.

### Memulai Layanan, Pemulihan, dan Pengurangan Hak Istimewa

- **Berbagai metode memulai layanan.** Mulai melalui ADB komputer, debugging nirkabel, Root, atau koneksi TCP lokal yang telah diotorisasi. Debugging nirkabel mendukung penemuan port otomatis, pemasukan port koneksi secara manual, dan mulai otomatis setelah kode penyandingan Android dikonfirmasi.
- **Mulai secara luring tanpa Wi-Fi.** Setelah berhasil memulai layanan melalui debugging nirkabel yang sah, siapkan pemulaian luring untuk sesi boot saat ini agar layanan dapat dihentikan dan dimulai kembali setelah Wi-Fi terputus.
- **Mode ADB TCP.** Mendukung port tetap maupun acak, penemuan port lokal yang telah diotorisasi, serta konfigurasi TCP persisten opsional menggunakan Root. Otorisasi ADB yang sudah ada diperlukan dan mode ini dinonaktifkan secara bawaan. Listener non-TLS mungkin dapat diakses melalui jaringan lokal; gunakan hanya pada jaringan tepercaya.
- **Mulai setelah reboot.** Pilih broadcast saat boot, Root, debugging nirkabel, persiapan pemulaian luring, atau koneksi TCP terotorisasi yang tetap tersedia. Metode yang didukung bergantung pada sistem perangkat dan otorisasi yang sudah ada.
- **Pemulihan otomatis dan pemantauan proses.** Lakukan sejumlah percobaan pemulihan yang terbatas setelah layanan mengalami kegagalan tak terduga atau macet, dengan notifikasi penghentian layanan, notifikasi status persisten, dan pembaruan status saat aplikasi dibuka kembali. Penghentian manual dan pembatasan sistem tetap dihormati.
- **Pengaturan pemulaian dan latar belakang.** Secara opsional aktifkan debugging USB saat memulai layanan apabila izin yang diperlukan telah diberikan, minta pengecualian dari pengoptimalan baterai, ikuti panduan mulai otomatis khusus produsen, dan pertahankan layar tetap menyala selama proses pemulaian. Sejumlah merek perangkat utama dikenali, dengan panduan manual apabila entri pengaturan produsen tidak tersedia.
- **Pemulaian kompatibilitas Huawei.** Ditujukan terutama untuk perangkat Huawei yang masih mendukung aplikasi Android dan ADB (bukan HarmonyOS yang hanya mendukung aplikasi native). Fitur ini hanya terhubung ke layanan ADB lokal yang telah diotorisasi untuk MonetSU dan tidak melewati pembatasan keamanan sistem.
- **Pengurangan hak istimewa Root.** Aktifkan pengurangan hak istimewa agar layanan dijalankan dengan identitas Shell setelah dimulai menggunakan akses Root yang sudah tersedia.

### Pengelolaan Aplikasi dan Alat Tambahan

- **Firewall aplikasi.** Menyediakan kontrol tambahan untuk pengelolaan perangkat yang aman.
- **Pengelola izin aplikasi.** Kelola izin aplikasi satu per satu atau sekaligus pada beberapa aplikasi.
- **Bekukan dan pulihkan tanpa Root.** Saat layanan ADB berjalan, filter aplikasi pengguna, aplikasi sistem, dan aplikasi yang dibekukan, lalu bekukan atau pulihkan secara individual maupun sekaligus. Pembekuan memerlukan konfirmasi tambahan.
- **Aktivasi ADB independen.** Mulai layanan ADB independen dari aplikasi yang didukung berdasarkan nama paket melalui MonetSU, serta periksa statusnya atau hentikan layanan tersebut dari layar otorisasi.
- **Terminal dan log sistem.** Alat Shell bawaan, ekspor rish dan berkas runtime, log langsung, diagnostik pemulaian, pencarian kata kunci, filter sumber dan tingkat keparahan, perekaman, snapshot, ekspor, berbagi, dan log crash.
- **Pengelolaan plugin ADB.** Impor paket ZIP, periksa skrip dan keluarannya, mulai atau hentikan plugin, serta hapus plugin. Pilih Aman, Kustom, atau Akses penuh untuk izin modul, atur konfirmasi Action, dan secara opsional biarkan modul yang dimulai secara manual berjalan sebentar di latar belakang. Tidak ada jembatan Shell WebUI maupun tugas otomatis.
- **Berbagi hotspot Wi-Fi.** Periksa dukungan penggunaan Wi-Fi dan hotspot secara bersamaan, konektivitas Wi-Fi, dan status hotspot, lalu buka pengaturan hotspot Android. Jaringan sumber yang sebenarnya dipilih oleh Android.
- **Alat super.** Buka aplikasi Super Monet yang telah terpasang dari layar beranda.
- **Intent otomatisasi.** Kendalikan layanan MonetSU melalui Tasker, MacroDroid, atau ADB.
- **Pengelola aksesibilitas.** Cari layanan aksesibilitas dan periksa statusnya. Aktifkan atau nonaktifkan melalui ADB atau Root yang sah jika diizinkan oleh kebijakan sistem, serta atur pemantauan dan pemulihan setelah reboot untuk layanan yang telah diotorisasi.
- **Pengelolaan pemilik perangkat.** Periksa status pemilik perangkat dan ikuti panduan penghapusannya, dengan dukungan plugin kompatibilitas Dhizuku.

### Antarmuka dan Struktur Proyek

- **Interaksi Liquid Glass.** Menggunakan komponen liquid glass Super Monet dengan panduan pemulaian dan layar otorisasi yang didesain ulang. Mendukung sorotan kaca HDR dan latar belakang opsi HDR pada Android 14 atau lebih baru dengan layar berkemampuan HDR.
- **Personalisasi.** Sesuaikan item navigasi bawah, pilih mode terang, gelap, atau tema sistem, serta sembunyikan MonetSU dari aplikasi terbaru jika diinginkan.
- **Pencarian pengaturan dan interaksi yang konsisten.** Temukan pengaturan berdasarkan nama atau deskripsi. Kolom pencarian dan umpan balik saat daftar ditekan mengikuti gaya visual yang seragam. Judul dialog dan tombol tindakan di bawah tetap pada tempatnya saat konten digulir secara terpisah.
- **Antarmuka multibahasa.** Mendukung 12 bahasa antarmuka, dengan pemilihan bahasa sistem secara otomatis atau penggantian manual serta tata letak kanan-ke-kiri untuk bahasa Arab dan Uyghur.
- **Arsitektur modular.** Pengelola, server, dan API klien disusun dalam modul terpisah. Proyek ini terutama ditulis dalam Kotlin dan Java, dengan komponen C++, C, AIDL, CMake, dan Shell. Proses pemulaian mencakup percobaan koneksi ulang, strategi pemulihan, dan catatan diagnostik.

## Cara kerja dan pemecahan masalah

### Mulai dengan Root dan pelepasan hak istimewa

- **Cara mengaktifkan:** Pada perangkat yang telah memiliki akses Root, buka Setelan, cari “Lepaskan hak Root”, aktifkan opsi tersebut (nonaktif secara default), lalu hentikan layanan dan pilih “Mulai dengan Root”. Setujui permintaan di pengelola Root perangkat Anda
- **Cara kerja:** Peluncur yang telah memperoleh izin Root menjalankan `libmonetsu.so`. Sebelum menjalankan server, peluncur mengubah UID dan GID proses menjadi 2000 (Shell), menghapus keanggotaan grup tambahan, mencegah peningkatan hak istimewa, dan memeriksa bahwa tidak ada kapabilitas Linux yang tersisa. Jika pemeriksaan gagal, proses mulai layanan dihentikan, bukan diam-diam dijalankan dengan Root
- **Penting:** Mode Root biasa menggunakan UID 0, sedangkan mode ADB sudah menggunakan UID 2000. Pelepasan hak istimewa hanya berlaku saat mulai dengan Root, tidak memberikan akses Root pada perangkat, dan menghilangkan kapabilitas khusus Root. Pembatasan SELinux dan Android tetap berlaku. Operasi yang memerlukan Root tidak dapat dilakukan dalam mode Shell

### Kompatibilitas Shizuku dan Dhizuku

- **Cara kerja:** Setelah layanan berjalan, layanan mengirimkan Android Binder ke Provider klien yang kompatibel (`.monetsu` atau `.shizuku`). Layanan memverifikasi identitas aplikasi pemanggil; panggilan berhak istimewa hanya diterima setelah pengguna mengotorisasi klien di MonetSU. Otorisasi ini terpisah dari Shizuku
- **Aktivasi dan penggunaan:** Banyak klien API Shizuku berfungsi melalui kompatibilitas protokol bawaan. Jika klien memeriksa nama paket asli, pasang plugin kompatibilitas Shizuku opsional di Setelan → Plugin kompatibilitas. Mulai MonetSU, lalu buka kembali klien untuk meminta otorisasi. Plugin hanya menyediakan pengenalan nama paket, bukan server Shizuku kedua. Aplikasi asli dan plugin dengan nama paket yang sama tidak dapat terpasang bersamaan
- **Dhizuku:** Tersedia mulai versi 44.26.1224. Plugin opsional menyediakan pengenalan nama paket, tetapi layanan kompatibilitas mengharuskan MonetSU sudah menjadi pemilik perangkat/profil Android, berstatus administrator aktif, dan layanan kompatibilitas harus diaktifkan. Klien yang diberi izin secara eksplisit hanya dapat menyembunyikan, menangguhkan, atau memulihkan aplikasi yang memenuhi syarat. Fitur ini bukan dukungan API Dhizuku secara penuh, tidak memberikan status pemilik secara otomatis, dan bukan pengganti Root atau ADB. Baca panduan penghapusan status pemilik perangkat sebelum mengonfigurasi kepemilikan; aplikasi Dhizuku asli dan pluginnya tidak dapat terpasang bersamaan

### API inti yang didukung

API native `MonetSU` dan protokol Binder yang kompatibel dengan Shizuku menyediakan kemampuan berikut (API server 13, patch 6). Lihat [kode sumber API native](api/api/src/main/java/com/monetcarlos/monetsu/MonetSU.java) dan panduan integrasi pengembang di bawah ini

| API | Kegunaan |
| --- | --- |
| `pingBinder()`, `getVersion()`, `getServerPatchVersion()`, `getUid()` | Status koneksi, versi, dan identitas layanan |
| `addBinderReceivedListenerSticky()`, `addBinderDeadListener()` | Callback saat koneksi tersambung dan terputus |
| `checkSelfPermission()`, `requestPermission()`, `shouldShowRequestPermissionRationale()`, `addRequestPermissionResultListener()` | Otorisasi oleh pengguna dan penanganan hasilnya |
| `bindUserService()`, `peekUserService()`, `unbindUserService()` | Pengelolaan UserService klien |
| `transactRemote()`, `MonetSUBinderWrapper`, `checkRemotePermission()` | Panggilan Binder sistem yang terotorisasi dan pemeriksaan izin layanan |

Endpoint lama `newProcess()` tetap tersedia untuk kompatibilitas protokol lama, tetapi metodenya bersifat privat dalam SDK native. Untuk integrasi baru, gunakan antarmuka publik UserService. Menerima Binder tidak berarti memperoleh izin; periksa status otorisasi dan tangani penolakan, kedaluwarsa izin, serta koneksi yang terputus. Kebijakan perangkat, identitas layanan, dan versi Android menentukan panggilan sistem mana yang benar-benar dapat digunakan

### Mulai luring, mulai saat boot, dan pemulihan

- Mulai secara luring menyiapkan proses pembantu lokal yang terotorisasi setelah berhasil memulai layanan secara nirkabel. Proses tersebut dapat memulai ulang layanan tanpa Wi-Fi dalam sesi boot yang sama selama masih tersedia. Fitur ini tidak melewati penyandingan ADB awal, dan memulai ulang perangkat atau memperbarui aplikasi dapat membuat persiapan tersebut tidak berlaku
- Mulai saat boot melalui debugging nirkabel atau persiapan awal memerlukan pembukaan kunci pertama, Wi-Fi, dan penyandingan yang sudah ada. Mode Root memerlukan izin Root yang telah diberikan. TCP terotorisasi saat boot hanya menyambungkan kembali ke port lokal yang telah diotorisasi dan masih aktif di Android; fitur ini tidak membuka port baru. TCP tradisional tanpa TLS bersifat opsional dan dapat membuat port ADB dapat diakses dari jaringan
- Pemulihan otomatis dan penjaga proses mencoba memulihkan layanan yang berhenti secara tidak terduga hingga tiga kali. Penghentian manual menjeda pemulihan. Pembatasan aktivitas latar belakang dari produsen serta penghentian paksa oleh sistem dapat menghalangi pemulihan

### Masalah umum

- **Klien melaporkan layanan tidak berjalan:** Periksa status di halaman utama MonetSU, buka ulang klien, lalu minta otorisasi; pasang plugin kompatibilitas terkait hanya bila diperlukan. Periksa apakah pengelola lain bersaing melayani klien yang sama dan apakah klien menggunakan API yang berbeda
- **Gagal mulai secara nirkabel atau dengan Root:** Periksa debugging nirkabel Android, penyandingan, akses jaringan lokal (Android 17 ke atas), atau persetujuan di pengelola Root. Jika mulai luring tidak tersedia, mulai sekali lagi melalui debugging nirkabel yang terotorisasi; apabila menggunakan komputer, salin perintah mulai terbaru dari MonetSU
- **Dialog otorisasi tidak muncul atau operasi gagal:** Periksa status otorisasi aplikasi, mode “Hanya persetujuan manual”, serta identitas layanan. Jangan menonaktifkan keamanan sistem untuk memaksakan pemberian izin. Jika kegagalan terus berulang, gunakan Log sistem → Diagnostik mulai dan pemulihan, lalu sertakan versi MonetSU, versi Android, merek perangkat, cara memulai layanan, dan kesalahan yang relevan saat melaporkan masalah

<a name="monetsu-api-guide"></a>

## Panduan Pengembang: Otorisasi MonetSU

[Contoh klien API native yang dapat dibangun (Java)](examples/native-api-client/README.md)

Jika Anda mengembangkan utilitas ADB, pengelola aplikasi, atau aplikasi Android lainnya, Anda dapat mengintegrasikan API otorisasi independen MonetSU. **Pengguna terlebih dahulu memulai layanan ADB atau Root di MonetSU, lalu secara eksplisit menyetujui permintaan otorisasi aplikasi Anda.** Setelah itu, aplikasi Anda dapat menggunakan API yang sesuai dalam batas hak istimewa layanan tanpa memulai layanan ADB terpisah.

### 1. Impor modul kode sumber API

API klien berada di [api/](api) dan membutuhkan empat modul Android Library: `aidl`, `shared`, `api`, dan `provider`. Koordinat dependensi Maven telah diverifikasi melalui build lokal dan klien independen. Gunakan dari repositori jarak jauh hanya setelah versi SDK resmi yang sesuai diterbitkan dan unduhannya diverifikasi; lihat [panduan SDK native](sdk/native-api/README.md). Kami menyarankan menetapkan tag rilis modul sumber untuk build yang dapat direproduksi serta mempertahankan atribusi [lisensi API](api/LICENSE) dan [NOTICE](NOTICE).

Sebagai contoh, jalankan perintah berikut dari direktori utama proyek Android Anda untuk menggunakan versi 60.27.0101:

```sh
git clone --depth 1 --branch v60.27.0101 https://github.com/monetcarlos2026/MonetSU.git vendor/MonetSU
```

Tambahkan konfigurasi berikut ke `settings.gradle` Groovy proyek Anda tanpa menghapus konfigurasi yang sudah ada:

```groovy
def monetApi = file('vendor/MonetSU/api')
['aidl', 'shared', 'api', 'provider'].each { name ->
    include(":$name")
    project(":$name").projectDir = new File(monetApi, name)
}
```

Di `build.gradle` utama, pastikan plugin Android Library terdaftar dan konfigurasikan SDK untuk modul sumber ini. Contoh ini menggunakan AGP 8.11.1, JDK 21, dan Android SDK 36 milik `examples/native-api-client`:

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

Jika proyek Anda sudah mendeklarasikan plugin Android Library, gunakan versi AGP yang konsisten dengan modul aplikasi Anda, bukan mendeklarasikannya dua kali. Pastikan repositori dependensi menyertakan `google()` dan `mavenCentral()` serta modul aplikasi Anda mendukung Android 12 (API 31) atau lebih baru. Nama keempat modul harus cocok dengan dependensi sumber upstream seperti `project(':api')`; sesuaikan semua referensi secara konsisten jika proyek Anda telah memiliki modul dengan nama tersebut.

Tambahkan berikut ke `build.gradle` modul aplikasi Anda:

```groovy
dependencies {
    implementation project(':api')
    implementation project(':provider')
}
```

### 2. Deklarasikan izin dan Provider khusus

Gabungkan konfigurasi berikut ke dalam `AndroidManifest.xml` aplikasi Anda. Konfigurasi ini menggunakan authority Provider khusus MonetSU `.monetsu` untuk klien dengan satu proses. Jangan menyalin nama paket aplikasi lain atau menghapus perlindungan akses Provider.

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

- `moe.shizuku.manager.permission.API_V23` adalah penanda identifikasi klien untuk protokol kompatibel saat ini. Mendeklarasikannya tidak memberikan hak istimewa ADB atau Root; pengguna tetap harus memberi otorisasi aplikasi Anda di MonetSU.
- `android.permission.INTERACT_ACROSS_USERS_FULL` melindungi Provider. Jangan menghapusnya atau menggantinya dengan izin yang tersedia bagi aplikasi biasa. Pertahankan `exported="true"` dan `multiprocess="false"` agar layanan yang terotorisasi dapat mengirimkan Binder.
- Entri `queries` hanya untuk mendeteksi apakah MonetSU telah terpasang pada Android 11 atau lebih baru. Visibilitas paket yang luas tidak diperlukan.
- Jika Anda hanya ingin menggunakan MonetSU, tanpa inisialisasi otomatis Sui, panggil `MonetSUProvider.disableAutomaticSuiInitialization()` dalam inisialisasi statis kelas `Application` yang sudah ada, sebelum Provider dibuat.
- Helper permintaan Binder lintas proses bawaan saat ini masih menggunakan authority `.shizuku`, sehingga contoh integrasi native ini menggunakan satu proses. Klien API Shizuku yang sudah ada dapat mempertahankan Provider `.shizuku` yang terlindungi demi kompatibilitas; jangan menganggap otorisasi kedua pengelola dibagikan.

### 3. Minta otorisasi dan tangani hasilnya (Java)

Impor `com.monetcarlos.monetsu.MonetSU` dan daftarkan `addBinderReceivedListenerSticky`, `addBinderDeadListener`, serta `addRequestPermissionResultListener` selama siklus hidup layar. Tunggu callback penerimaan Binder sebelum mengaktifkan tombol Minta otorisasi bagi pengguna. Logika utama ketika tombol ditekan adalah:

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

`OnRequestPermissionResultListener` yang terdaftar akan menerima hasilnya. Cocokkan `requestCode` yang sama dan lanjutkan fungsi yang memerlukan otorisasi hanya jika hasilnya `PackageManager.PERMISSION_GRANTED`. Tangani penolakan, berakhirnya otorisasi satu kali, dan terputusnya Binder tanpa mengulang permintaan secara otomatis.

Contoh lengkap [MonetSUAuthorizationActivity.java](docs/developer/MonetSUAuthorizationActivity.java) menyertakan tombol permintaan, listener Binder, callback otorisasi, tampilan status, penanganan pengecualian, dan penghapusan listener saat pembersihan siklus hidup. Salin contoh ke kode sumber aplikasi Anda sendiri, perbarui paket Java dan nama Activity di manifest agar sesuai dengan proyek Anda, lalu buka Activity tersebut dari antarmuka aplikasi Anda. Untuk debugging, contoh hanya membaca UID layanan setelah otorisasi; contoh tidak menjalankan perintah Shell.

### 4. Verifikasi integrasi Anda

1. Pada Android 12 (API 31) atau lebih baru, pasang MonetSU terbaru dan mulai layanannya menggunakan ADB atau Root yang diotorisasi pengguna.
2. Pasang dan buka aplikasi yang telah diintegrasikan, tunggu koneksi Binder, lalu ketuk Minta otorisasi. Periksa nama aplikasi dan paket pada dialog otorisasi MonetSU.
3. Setelah memberikan otorisasi, contoh menampilkan UID layanan: biasanya 2000 untuk ADB/Shell dan 0 untuk Root. Pemulaian Root dengan pengurangan hak istimewa juga dapat berjalan sebagai Shell.
4. Uji penolakan, penghentian layanan, pencabutan otorisasi, dan pemulaian ulang layanan. Hentikan tindakan terkait segera setelah otorisasi tidak tersedia, dan jangan menganggap penerimaan Binder saja sebagai otorisasi.
5. Saat menggunakan API yang telah diotorisasi, evaluasi ketersediaannya berdasarkan identitas layanan, izin sistem, kebijakan perangkat, dan versi API. Jangan melewati alur otorisasi MonetSU atau mengekspos tindakan dengan hak istimewa tinggi melalui antarmuka publik yang tidak terlindungi.

Klien Shizuku yang sudah ada dapat menggunakan dukungan kompatibilitas MonetSU. Beberapa klien yang bergantung pada nama paket Shizuku asli mungkin juga memerlukan plugin kompatibilitas Shizuku opsional. Untuk klien MonetSU native baru, gunakan integrasi API independen di atas.

## Penggunaan

1. Pasang dan buka MonetSU, lalu pilih metode pemulaian. Untuk memulai melalui komputer, salin perintah perangkat saat ini dari layar pemulaian komputer, aktifkan debugging USB, lalu jalankan perintah pada komputer yang telah diotorisasi. Jalur pemasangan dapat berubah setelah pembaruan, jadi salin ulang perintah setelah meningkatkan versi.
2. Tanpa Root, gunakan debugging nirkabel. Aktifkan opsi pengembang dan debugging nirkabel, pasangkan melalui sistem, lalu mulai MonetSU. Untuk mulai saat boot, pilih mulai otomatis debugging nirkabel dan berikan izin pengaturan aman bila diminta. Perangkat harus dibuka kuncinya terlebih dahulu dan tersambung ke Wi-Fi tepercaya. Izinkan akses jaringan lokal untuk menemukan layanan debug nirkabel Android; mulai melalui Root atau komputer tidak memerlukan izin ini Jika notifikasi tidak tersedia, gunakan penyandingan manual di MonetSU. Masukkan kode pemasangan enam digit dan port yang ditampilkan Android. Port ini berbeda dari port koneksi nirkabel.

   Saat pemulaian luring diaktifkan, satu pemulaian debugging nirkabel yang berhasil mempersiapkan pemulaian luring untuk sesi boot saat ini. Setelah menghentikan layanan dan memutus Wi-Fi, ketuk Mulai luring di beranda untuk memulainya kembali. Reboot atau pembaruan MonetSU dapat membatalkan persiapan tersebut; ulangi pemulaian yang sah sesuai kebutuhan perangkat. Koneksi TCP yang telah diotorisasi merupakan alternatif opsional.
3. Minta akses dari aplikasi yang memerlukan layanan, lalu periksa nama dan nama paketnya sebelum memberikan otorisasi. Otorisasi memungkinkan aplikasi menggunakan hak istimewa ADB atau Root layanan. Pencabutan otorisasi menghentikan aplikasi terkait dan layanan jarak jauhnya, jadi simpan pekerjaan Anda terlebih dahulu.
4. Atur pemulaian setelah reboot, pemulihan otomatis, dan pemantauan proses melalui Pengaturan. Persiapan nirkabel memerlukan penyandingan yang sudah ada dan Wi-Fi setelah perangkat pertama kali dibuka kuncinya. Pemulaian Root dan TCP yang sah memerlukan otorisasi terkait atau koneksi yang tersedia. Pemulihan otomatis dan pemantauan proses diaktifkan secara bawaan. Menghentikan layanan secara manual menjeda pemulihan otomatis untuk sesi boot saat ini; memulainya kembali secara manual memungkinkan pemulihan lagi. Gunakan pengecualian pengoptimalan baterai dan panduan mulai otomatis produsen untuk mengelola pembatasan latar belakang.
5. Alat super membuka aplikasi Super Monet yang sudah terpasang. Jika belum terpasang, MonetSU meminta membuka [halaman rilis Gitee](https://gitee.com/monetcarlos/super-monet-catalog/releases) di browser agar Anda dapat memilih versi untuk diunduh.
6. Alat terminal mengekspor `rish` dan `rish_monetsu.dex` ke folder pilihan tanpa menimpa berkas yang sudah ada dengan nama sama.
7. Berbagi hotspot Wi-Fi memeriksa dukungan penggunaan Wi-Fi dan hotspot secara bersamaan serta membuka pengaturan hotspot Android. Android memilih jaringan sumber. Untuk menghindari biaya data seluler, nonaktifkan data seluler pada semua kartu SIM sebelum mengaktifkan hotspot dan matikan hotspot jika Wi-Fi terputus.

## Log

Log Sistem menyediakan tampilan Langsung, Rekam, dan Tersimpan. Hanya log aplikasi MonetSU, log layanan, serta diagnostik pemulaian dan pemulihan yang ditampilkan. Cari berdasarkan kata kunci, filter berdasarkan sumber atau tingkat keparahan (informasi, peringatan, atau kesalahan), segarkan, simpan snapshot, ekspor, bagikan, atau hapus log. Pilih masa penyimpanan 1, 3, atau 7 hari. Perekaman hanya berlangsung saat halaman terlihat dan berhenti setelah maksimal 5 menit atau saat batas kapasitas tercapai. Snapshot lokal disimpan dalam direktori privat aplikasi. Log yang direkam sebelumnya tetap tersedia walaupun layanan terputus. Pengaturan log runtime langsung dapat menonaktifkan perekaman terkait, sedangkan Log crash memungkinkan Anda melihat, mengekspor, membagikan, atau menghapus laporan crash aplikasi terbaru.

<a name="compatibility"></a>

## Kompatibilitas

MonetSU mempertahankan antarmuka Binder, tipe data terserialisasi, kunci parameter, serta konvensi Provider klien yang diperlukan oleh klien Shizuku, sekaligus memelihara catatan otorisasi dan alat pengelolaannya sendiri. Nama izin asli yang dideklarasikan dalam manifest klien digunakan untuk mengidentifikasi klien, tetapi akses ke layanan tetap memerlukan otorisasi di MonetSU.

Kompatibilitas Dhizuku ditambahkan sejak **MonetSU 44.26.1224** dan versi berikutnya. Plugin kompatibilitas Dhizuku opsional dalam Pengaturan mendukung beberapa klien yang bergantung pada antarmuka Dhizuku.

Super Monet 2.2.23 dan versi berikutnya, bersama MonetSU 27.0.2 atau lebih baru, dapat terhubung ke MonetSU dan Shizuku secara bersamaan serta meminta otorisasi dari masing-masing secara terpisah. Untuk klien lain yang hanya menyediakan antarmuka Shizuku, menjalankan satu layanan saja disarankan. Klien mungkin tetap menampilkan nama layanan asli. Klien yang memberlakukan pemeriksaan tanda tangan upstream atau izin runtime sistem mungkin tetap mengalami pembatasan.

Layar beranda menampilkan versi Android, identitas eksekusi layanan, serta versi Shizuku API yang kompatibel. Bahasa antarmuka yang tersedia adalah Mandarin Sederhana, Mandarin Tradisional, Tibet (བོད་སྐད།), Inggris, Turki (Türkçe), Arab (العربية), Indonesia (Bahasa Indonesia), Rusia (Русский), Jepang (日本語), Korea (한국어), Uyghur (ئۇيغۇرچە), dan Hindi (हिन्दी). Aplikasi juga dapat mengikuti bahasa sistem.

## Build

Gunakan JDK 21, Android SDK 36 dan 37, Build Tools 36.0.0, NDK 29.0.14206865, dan CMake 3.31.6. Atur `ANDROID_HOME` atau `sdk.dir` lokal, kemudian jalankan perintah berikut dari direktori utama repositori.

```sh
./gradlew :manager:assembleRelease
```

APK tanpa tanda tangan berada di `manager/build/outputs/apk/release/`. Tandatangani secara lokal menggunakan apksigner Android SDK. Untuk build debug, jalankan `./gradlew :manager:assembleDebug` secara terpisah. Kedua jenis build berbagi jalur pembuatan rish, sehingga harus dibangun secara terpisah.

Untuk menyertakan plugin kompatibilitas Shizuku dalam rilis, sediakan variabel lingkungan `MONETSU_SIGNING_STORE`, `MONETSU_SIGNING_PASSWORD`, dan `MONETSU_SIGNING_ALIAS` (bawaan: `monetcarlos`) sebelum melakukan build. Aplikasi dan plugin harus menggunakan sertifikat penandatanganan yang sama.

## Berkontribusi

Semua orang dipersilakan [melakukan fork proyek ini](https://github.com/monetcarlos2026/MonetSU/fork) dan menambahkan fitur, menyempurnakan fungsi yang ada, memperbaiki bug, meningkatkan kompatibilitas perangkat, atau memperbaiki dokumentasi dan terjemahan di cabang masing-masing. Setelah menyelesaikan dan menguji perubahan, silakan [kirim Pull Request (PR)](https://github.com/monetcarlos2026/MonetSU/pulls) ke repositori resmi dengan penjelasan perubahan dan hasil pengujian. Mari kita buat MonetSU lebih baik bersama-sama.

### Ucapan terima kasih dan referensi

Terima kasih kepada para penulis, proyek, dan komunitas berikut atas referensi dan inspirasi kode sumber, komponen, gagasan fitur, serta desain interaksi. Daftar ini tidak lengkap dan tidak diurutkan berdasarkan prioritas.

- **Sumber kode, komponen, dan API yang terdokumentasi**: [Shizuku](https://github.com/RikkaApps/Shizuku) · [Shizuku-API](https://github.com/RikkaApps/Shizuku-API) (RikkaApps / RikkaW) · [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) (Kyant) · [Glasmio](https://github.com/NEORUAA/Glasmio) (NEORUAA) · Super Monet · Kesu (Xavier-nai) · [LumaGlass](third_party/lumaglass/README.md) · [libxposed API](https://github.com/libxposed/api) / LSPosed
- **Inspirasi fitur dan desain serta apresiasi kepada penulis**: Dhizuku · MT管理器 (MT Manager) · Xavierrr · PatrickAlex2019 · Weishu · [Shizuku Next](https://github.com/rushiranpise/Shizuku-Next) · [Shizuku Plus](https://github.com/thejaustin/ShizukuPlus) · Stellar · Shevery · [Nightzuku](https://github.com/kerneldroid/Nightzuku) · KernelSU · 冰箱 (Ice Box) · NFC模拟器 (NFC Emulator) · Dirty2ADB

Daftar ini hanya merupakan ucapan terima kasih dan referensi; bukan berarti semua kode proyek tersebut digunakan, penulisnya ikut mengembangkan MonetSU, atau mereka memberikan izin maupun dukungan terhadap MonetSU. Untuk kode dan dependensi yang benar-benar digunakan atau diadaptasi, lisensi serta atribusinya, lihat [NOTICE](NOTICE), [LICENSE](LICENSE), dan berkas lisensi pihak ketiga terkait.

## Sumber dan Lisensi

MonetSU dikembangkan dan dipelihara secara independen oleh MonetCarlos, dengan API otorisasi native, layanan, dan sistem manajemen otorisasi sendiri. Proyek ini berasal dari kode sumber terbuka [RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku/tree/b844bc491f1790c72328e1a8e5b2349f8978f0ea) dan terus dikembangkan secara independen, dengan adaptasi [Shizuku-API](https://github.com/RikkaApps/Shizuku-API/tree/a27f6e4151ba7b39965ca47edb2bf0aeed7102e5) untuk kompatibilitas klien yang sudah ada serta tetap mempertahankan atribusi pengembang asal.

Antarmuka Liquid Glass menggabungkan komponen sumber terbuka terkait dari Super Monet 2.2.22, [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass), [Glasmio](https://github.com/NEORUAA/Glasmio), [Kesu (Xavier-nai)](https://github.com/Xavier-nai/MonetSU/tree/409f9a4), dan [LumaGlass](third_party/lumaglass/README.md) dengan implementasi khusus MonetSU. Proyek utama menggunakan [Apache-2.0](LICENSE), API menggunakan [MIT](api/LICENSE), dan kedua pustaka LumaGlass beserta modifikasinya menggunakan [MIT](third_party/lumaglass/LICENSE-MIT.txt). Komponen pihak ketiga lainnya mempertahankan lisensi masing-masing; lihat [NOTICE](NOTICE) untuk sumber, versi, dan lisensi.

[repositori GitHub resmi MonetSU](https://github.com/monetcarlos2026/MonetSU) · Ketika mendistribusikan ulang kode sumber atau APK, pertahankan atribusi dan informasi sumber dalam [NOTICE](NOTICE) yang relevan dengan materi yang didistribusikan, sesuai lisensi yang berlaku.

### Penggunaan Nama MonetSU

Berdasarkan [Pasal 6 lisensi Apache-2.0](LICENSE), penggunaan nama proyek MonetSU sebagai merek aplikasi pihak ketiga memerlukan izin terpisah dari MonetCarlos.

- Tanpa izin, aplikasi pihak ketiga dan versi turunan tidak boleh menggunakan `MonetSU`, `MonetSU+`, `MonetSU Plus`, `MonetSU Pro`, atau nama lain yang sangat mirip sehingga dapat menimbulkan kebingungan sebagai merek, nama paket, ID aplikasi, atau bagian dari nama izin kustomnya.
- Referensi yang wajar terhadap MonetSU diizinkan untuk mengidentifikasi sumber, mempertahankan atribusi [NOTICE](NOTICE), atau menjelaskan kompatibilitas (misalnya, "Berdasarkan MonetSU" atau "Kompatibel dengan MonetSU"). Klien dapat merujuk pada izin yang didefinisikan MonetSU sesuai konvensi antarmuka yang dipublikasikan.

### Versi Turunan dan Atribusi Penulis Asli

- Fork, versi yang dimodifikasi, versi gabungan, dan build yang dikemas ulang harus mempertahankan nama penulis asli **MonetCarlos** dan [repositori asli MonetSU](https://github.com/monetcarlos2026/MonetSU). Pertahankan keduanya dalam README proyek dan kredit distribusi yang berlaku, beserta isi [NOTICE](NOTICE) yang relevan. Proyek turunan juga dapat mencantumkan pengelola dan repositorinya sendiri.
- Sebagai konvensi build dan kontribusi repositori ini, segmen numerik pertama versi turunan diperiksa terhadap batas versi mayor resmi. Untuk `60.27.0101`, batas saat ini adalah **60**: `60.x.x` sesuai konvensi dan `61.x.x` melampauinya. Konvensi diterapkan melalui [pemeriksaan versi saat build](gradle/version-policy.gradle). Konvensi ini tidak mengubah lisensi sumber terbuka Apache-2.0, MIT atau lisensi lain yang berlaku dan tidak mempersempit hak yang diberikannya.

Saat berkontribusi pada repositori ini atau menggunakan alat AI untuk menggabungkan, memodifikasi, atau mengemas proyek, ikuti [AGENTS.md](AGENTS.md). Lihat [LICENSE](LICENSE) dan [lisensi API](api/LICENSE) untuk ketentuan lisensi kode sumber.

## Sitasi akademik

Saat mengutip MonetSU dalam makalah, laporan kuliah, skripsi, atau penelitian, gunakan metadata sitasi perangkat lunak dalam [CITATION.cff](CITATION.cff). Penulisnya adalah MonetCarlos; rilis resmi pertama diterbitkan pada 21 Desember 2026. Cantumkan versi atau commit yang benar-benar digunakan, [rilis resmi](https://github.com/monetcarlos2026/MonetSU/releases) terkait, serta tanggal akses jika diperlukan. Opsi Cite this repository di GitHub menyediakan format BibTeX dan APA.

## Dokumentasi pengembangan dan komunitas

[CONTRIBUTING](CONTRIBUTING.md) · [CODE_OF_CONDUCT](CODE_OF_CONDUCT.md) · [SUPPORT](SUPPORT.md) · [CHANGELOG](CHANGELOG.md) · [ARCHITECTURE](ARCHITECTURE.md) · [TESTING](TESTING.md)

## ⭐ Riwayat bintang

<a href="https://www.star-history.com/#monetcarlos2026/MonetSU&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date&amp;theme=dark">
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
    <img alt="MonetSU GitHub Star History" src="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
  </picture>
</a>
