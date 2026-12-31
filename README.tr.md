<p align="center">
  <img src="manager/src/main/res/drawable-nodpi/ic_launcher.png" alt="MonetSU uygulama simgesi" width="120" height="120">
</p>

<h1 align="center">MonetSU</h1>

<p align="center">
  <a href="README.md">简体中文</a> | <a href="README.zh-TW.md">繁體中文</a> | <a href="README.en.md">English</a> | <a href="README.bo.md">བོད་སྐད།</a> | <strong>Türkçe</strong> | <a href="README.ar.md">العربية</a><br>
  <a href="README.id.md">Bahasa Indonesia</a> | <a href="README.ru.md">Русский</a> | <a href="README.ja.md">日本語</a> | <a href="README.ko.md">한국어</a> | <a href="README.ug.md">ئۇيغۇرچە</a> | <a href="README.hi.md">हिन्दी</a><br>
  <a href="README.pt.md">Português</a> | <a href="README.es.md">Español</a>
</p>

<p align="center">
  <strong>MonetSU, kendi yerel API’sine sahip bir Android geliştirme, hata ayıklama ve yetkilendirme projesidir<br>
  Android 17 ve üzeri için önerilen, tamamen ücretsiz ve açık kaynaklı bir araç projesi; kablosuz hata ayıklama, bilgisayar üzerinden ADB ve Root ile başlatma, yetkilendirme hizmetini otomatik başlatma ve çevrimdışı yeniden başlatma, uygulama yetkilendirme, ADB eklentileri, uygulama dondurma, NFC okuma ve yazma, şarj kontrolü, özel izin ayarları, Sezar Modu (Caesar Mode), uygulama güvenlik duvarı, otomasyon Intent’leri, erişilebilirlik yetkilendirme yönetimi, cihaz güvenli modu, gelişmiş harici araçlar, otomasyon entegrasyonu, terminal komutları ve Termux araçları sunar; iOS tarzı gerçek zamanlı Liquid Glass UX tasarımı kullanır</strong>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU"><img src="https://img.shields.io/static/v1?label=GitHub&amp;message=monetcarlos2026%2FMonetSU&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="GitHub · monetcarlos2026/MonetSU"></a>
  <a href="LICENSE"><img src="https://img.shields.io/static/v1?label=License&amp;message=Apache-2.0&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="Lisans · Apache-2.0"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/releases"><img src="https://badgen.net/github/assets-dl/monetcarlos2026/MonetSU/total?label=GitHub%20Downloads&amp;color=1855a5&amp;labelColor=343e50&amp;cache=300" alt="GitHub sürüm dosyalarının toplam indirme sayısı"></a>
  <img src="https://img.shields.io/static/v1?label=Design%20Style&amp;message=Liquid%20Glass&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="Design Style · Liquid Glass">
</p>

<p align="center">
  <a href="#compatibility"><img src="docs/badges/platform.svg" alt="Platform · Android"></a>
  <a href="#compatibility"><img src="docs/badges/android.svg" alt="Desteklenen en düşük Android sürümü: Android 12 (API 31)"></a>
  <a href="#compatibility"><img src="docs/badges/api-level.svg" alt="Android API düzeyi 31 ve sonrası"></a>
  <a href="#compatibility"><img src="docs/badges/shizuku-api.svg" alt="Shizuku API 13.6 ile uyumlu"></a>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU/actions/workflows/android-ci.yml"><img src="https://github.com/monetcarlos2026/MonetSU/actions/workflows/android-ci.yml/badge.svg?branch=main&amp;event=push" alt="Android CI"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/actions/workflows/security-codeql.yml"><img src="https://github.com/monetcarlos2026/MonetSU/actions/workflows/security-codeql.yml/badge.svg?branch=main&amp;event=push" alt="Security CodeQL"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/actions/workflows/quality-supply-chain.yml"><img src="https://github.com/monetcarlos2026/MonetSU/actions/workflows/quality-supply-chain.yml/badge.svg?branch=main&amp;event=push" alt="Android quality and supply chain"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/actions/workflows/release-verification.yml"><img src="https://github.com/monetcarlos2026/MonetSU/actions/workflows/release-verification.yml/badge.svg?event=release" alt="Verify official release APK"></a>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU/releases"><img src="docs/badges/download-github.svg" height="26" alt="GitHub Sürümleri"></a>
  <a href="https://gitee.com/monetcarlos/monetsu/releases"><img src="docs/badges/download-gitee.svg" height="26" alt="Gitee Sürümleri"></a>
  <br><a href="https://github.com/monetcarlos2026/MonetSU/releases/tag/v60.27.0101"><strong>MonetSU 60.27.0101</strong></a> · <a href="CHANGELOG.md">CHANGELOG</a>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU/releases/latest">İndir</a> · <a href="#monetsu-preview">Önizleme</a> · <a href="#monetsu-comparison">Karşılaştırma</a> · <a href="#monetsu-startup-guide">Başlatma rehberi</a> · <a href="#monetsu-api-guide">Geliştirici API</a>
</p>

> **Önemli güvenlik bildirimi**
>
> **Amaçlanan kullanım ve projenin tutumu** — MonetSU yalnızca geliştiricilerin yasal olarak yetkilendirilmiş cihaz ve ortamlarda yazılım geliştirme, hata ayıklama ve test yapmaları için tasarlanmış ve önerilmiştir. Proje bu amaçlarla ilgisiz kullanımları onaylamaz veya teşvik etmez; bu kullanımlara özel destek ya da onay sunmaz. Bu açıklama projenin amacını ve bakım tutumunu belirtir, geçerli açık kaynak lisanslarını değiştirmez.
>
> MonetSU’yu yalnızca size ait veya yasal olarak yetkilendirildiğiniz cihazlarda ve ortamlarda, yürürlükteki yasalara uygun kullanın. ADB / Root ayrıcalıkları, üçüncü taraf uygulamalar ve eklentiler güvenlik riski taşır; izin verirken dikkatli olun ve önemli verileri yedekleyin. Proje yasa dışı kullanımı desteklemez; yazılım geçerli açık kaynak lisansları kapsamında sunulur. Yasal olarak hariç tutulamayan sorumluluklar saklıdır. [Sorumluluk ve Güvenlik Bildirimi (English)](DISCLAIMER.en.md) · [简体中文](DISCLAIMER.md).
>
> [Güvenlik Politikası](SECURITY.md) · [Güvenlik Önerileri](docs/security-recommendations.md) · [Gizlilik Bildirimi](PRIVACY.md) · [Açık Güvenlik Denetimi](SECURITY_AUDIT.md)
>
> **Küresel uyum ve inceleme gereklilikleri**: MonetSU dünya genelindeki kullanıcılara yöneliktir ve farklı ülke ve bölgelerde geçerli yasa ve düzenlemelere, gizlilik ve veri koruma gerekliliklerine, uygulama dağıtım platformlarının inceleme ve güvenlik politikalarına uyum sağlamak için sürekli çaba gösterir. Gereklilikler farklılık gösterebilir ve zamanla değişebilir; proje her ülkede, bölgede veya platformda onaylandığını iddia etmez. Eksik veya geliştirilebilecek bir konu varsa, yerel gereklilikleri ve ilgili kaynakları [Issues](https://github.com/monetcarlos2026/MonetSU/issues) ya da [Pull Request](https://github.com/monetcarlos2026/MonetSU/pulls) üzerinden paylaşarak projeyi geliştirmeye katkıda bulunabilirsiniz.

## Genel Bakış

Bu proje **2027** yılı için geliştirilmiştir ve geliştirme ile bakım çalışmaları devam etmektedir. İlk resmî sürüm olan [MonetSU 27.0.0](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.0.0), **21 Aralık 2026** tarihinde yayımlanmıştır. [En güncel sürümü](https://github.com/monetcarlos2026/MonetSU/releases/latest) kullanmanızı öneririz.

MonetSU, bağımsız çalışan ve bakımı yapılan bir Android yetkilendirme yöneticisidir. Kendi [yerel MonetSU yetkilendirme API’si](#monetsu-api-guide), hizmeti, paket adı (`com.monetcarlos.monetsu`) ve yetkilendirme sistemi vardır. Shizuku API 13.6 mevcut istemciler için bir uyumluluk arayüzüdür; MonetSU’nun yerel entegrasyonu ve çalışması için orijinal Shizuku kurulumu gerekmez. Dhizuku ile kısmi uyumluluk da sunulur. Tam kaynak kodu ayrı bir GitHub deposunda tutulur.

MonetSU hizmeti kablosuz hata ayıklama, bilgisayar üzerinden ADB veya mevcut bir Root ortamı ile başlatıldıktan sonra, yetkilendirilmiş üçüncü taraf uygulamalar kendileri Root erişimi edinmeden hizmetin çalıştığı kimliğe açık sistem API'lerini kullanabilir. MonetSU, Android 12 (API 31) ve sonraki sürümleri destekler. Android 17 veya üzeri önerilir.

<a name="monetsu-preview"></a>

## Arayüz Önizlemesi

![MonetSU 58.27.0101 · English-localized interface preview (translated text overlay)](docs/screenshots/monetsu-preview-58-en.png)

[58.27.0101 uyumluluk testleri ve Android 12 emülatör ayarları ekran görüntüsü](docs/compatibility-matrix.md)

**60.27.0101** · Normal mod Glasmio 0.1.8 kullanır ve vivo ile iQOO cihazlarda camın siyah görünmesi sorununu giderir. Uyumluluk modu elle seçilebilir. Üst çubuğu ve geri dönüş animasyonunu seçebilir, vurgu, kaydırıcı ve anahtar renklerini ayrı ayarlayabilir ve başlatma başarısız olursa tanılama bilgilerine bakabilirsiniz.

[60.27.0101](docs/startup-enhancements-preview.md) · [LumaGlass MIT](third_party/lumaglass/README.md) · [LSPosed](docs/lsposed-helper.md) · [Charging](docs/charging-tools.md)

## Proje kimliği

MonetSU bağımsız bakımı yapılan bir Android geliştirme, hata ayıklama ve yetkilendirme projesidir; yalnızca adı veya görünümü değiştirilmiş bir Shizuku sürümü değildir. Kendi paket kimliği, hizmeti, yetki kayıtları ve [MonetSU API](api/api/src/main/java/com/monetcarlos/monetsu/MonetSU.java) arayüzü vardır. Shizuku/Dhizuku uyumluluk katmanlarıdır, ayrı kurulum gerekmez. GitHub fork ağı dışında yönetilir; Shizuku kaynak kodunun lisansları ve [NOTICE](NOTICE) atıfları korunur.

<a name="monetsu-system-requirements"></a>

## Sistem gereksinimleri

| Bileşen | Gereksinim |
| --- | --- |
| **Android** | En az Android 12 (API 31), Android 17 (API 37) ve üzeri önerilir; gerçek uyumluluğa bağlı |
| **CPU mimarisi** | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| **Hizmeti başlatma** | Yetkili kablosuz hata ayıklama, PC USB ADB veya mevcut Root; ayrı Shizuku gerekmez |
| **İzinler** | Ayrıcalıklı araçlar MonetSU hizmeti ve kullanıcı onayı gerektirir; normal NFC ADB/Root gerektirmez |
| **Depolama** | Resmi APK yaklaşık 8.6 MB (60.27.0101); kurulu boyut değişir |
| **İsteğe bağlı** | Erişilebilirlik eşleştirmesi onay gerektirir; HDR, NFC ve şarj donanıma bağlıdır |

<a name="monetsu-comparison"></a>

## Yetkilendirme yöneticileri ve gelişmiş araçlar

MonetSU 58.27.0101 ve 2026-12-30 tarihindeki açık belgelerdeki seçili özellikler karşılaştırılır; kapsamlı liste, performans sıralaması veya cihaz testi değildir.

Bu tablo ihtiyaçlara uygun araç seçimi içindir; projeleri, teknik yetkinliği, güvenliği veya geliştiricileri sıralamaz. Tüm geliştiricilerin katkılarına saygı duyuyor, hakaret ve kötü niyetli karşılaştırmaları teşvik etmiyoruz. ✅ incelenen kaynaklarda doğrulanmış destek, ◐ ilgili veya koşullu destek, ✕ ise incelenen açık kaynak ve belgelerde ilgili yerleşik uygulamanın bulunmadığı veya uygulanamadığı anlamına gelir; gelecekte desteği dışlamaz. ★ MonetSU'nun kendi uygulamasını veya entegrasyonunu vurgular; münhasır hak ya da yasal benzer uygulamalara kısıtlama anlamına gelmez. Hata ve eksikleri doğrulanabilir bilgilerle Issue üzerinden bildirebilirsiniz.

Çevrimdışı yeniden başlatma, önceden yetki ve yardımcı süreç geçerliyken aynı açılış oturumunda Wi-Fi olmadan yetkilendirme hizmetini yeniden başlatır; cihaz yeniden başlatıldığında yetkiyi atlamaz. Otomatik kurtarma ayarlara, sisteme ve cihaza bağlıdır ve elle durdurmaya saygı gösterir.

Liquid Glass stilleri görsel referanstır; Apple sertifikası, iOS uyumluluğu veya performans sıralaması değildir. Belirli bir stilin bulunmaması cam efektlerinin hiç olmadığı anlamına gelmez. Önce ana depo lisansı, ardından doğrulanan ayrı API/bileşen lisansları listelenir; tüm bağımlılıklar değildir. Her projenin lisanslarına ve NOTICE dosyasına bakın.

| Özellik | [**MonetSU**](https://github.com/monetcarlos2026/MonetSU) | Shizuku | Shi\*\*ku N\*\*t | Xhi\*\*ku | Shi\*\*ku P\*\*s | St\*\*ar | Om\*\*Shi\*\*ku | Nig\*\*zuku | She\*\*ry | Shi\*\*kuX |
| --- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| Liquid Glass stili (görsel referans) | **iOS 27.4** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | **iOS 26** |
| Orijinal Shizuku ile birlikte kurulum ve bağımsız kullanım (nota bakın) | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| [Yerel MonetSU yetkilendirme API’si](#monetsu-api-guide) (`com.monetcarlos.monetsu`) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Super Monet harici eklentisi (resmi araç entegrasyonu) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Gerçek zamanlı Liquid Glass yönetici arayüzü | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✅ |
| HDR vurguları ve seçenek arka planı (destekli cihazlar) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Tam yerelleştirilmiş arayüz dilleri | <img src="docs/badges/languages-monetsu.svg" alt="12" height="24"> | <img src="docs/badges/languages-shizuku.svg" alt="21" height="24"> | **7** | **1** | **1** | **2** | **1** | **5** | **1** | **1** |
| Kablosuz hata ayıklama / USB ADB / Root | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Shizuku API uyumluluğu | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Projeye özgü yetkilendirme API'si | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✅ | ✕ | ✅ | ✕ | ✅ |
| Ayrı Shizuku paket uyumluluk eklentisi | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✅ |
| Dhizuku API / cihaz sahibi | **◐** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ |
| Açılışta başlatma / gözetim | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ◐ | ✅ | ✅ | ✅ |
| Yetkili yerel TCP / çevrimdışı başlatma | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Yetkilendirme hizmetini çevrimdışı yeniden başlatma (aynı açılış, önceden yetkili) | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ |
| Uygulama içinde eşleştirme + mDNS | **✅** | ✅ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| İsteğe bağlı erişilebilirlik eşleştirmesi | **✅** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ✅ | ✕ | ✅ |
| Root → Shell yetki düşürme | **✅** | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ | ◐ |
| Eski rish uyumluluğu | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ◐ |
| ADB ZIP modülleri | **✅** | ✕ | ✅ | ✅ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| Uygulama dondurma / geri yükleme | **✅** | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✕ | ◐ | ✅ |
| Uygulama izin yönetimi | **✅** | ✕ | ✅ | ◐ | ✅ | ◐ | ✅ | ✕ | ✅ | ✅ |
| Uygulama güvenlik duvarı | **✅** | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| Dahili terminal | **✅** | ✕ | ✅ | ✅ | ✅ | ✅ | ✅ | ✕ | ✅ | ✅ |
| Sistem günlükleri / tanılama | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Otomasyon Intent | **✅** | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| Biyometrik yetki koruması | **✅ ★** | ✕ | ✅ | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ◐ |
| Caesar Mode: yetkili çevrimdışı yollar | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Resmi NFC/NDEF okuma-yazma | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Şarj sınırı / bypass rehberi | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ✕ | ✅ | ✕ | ✕ | ✕ |
| LSPosed (LSP) yardımlı başlatma (mevcut Root yetkisi gerekir) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Scene / Brevent bağımsız ADB | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ |
| Termux + rish UID 2000 | **✅ ★** | ◐ | ✕ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Yetkileri koruyarak varsayılanlara dön | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Başlatıcı uzun basma kısayolları | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ◐ | ◐ | ✕ | ◐ | ✕ |
| Simge temaları / özel fotoğraf kısayolu | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ |
| Ayrı Shell / ADB komut ön ayarları | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| Oturumu koruyan tam ekran terminal çıktısı | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ◐ |
| Yerel sistem bilgisi (kernel / SELinux / Seccomp) | **✅** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Güç denetimi (yeniden başlat / Recovery / Fastboot / kapat / ekranı kapat) | **✅ ★** | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ | ✕ | ◐ |
| Wi-Fi / hotspot eşzamanlılık denetimi ve rehber | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✕ |
| Erişilebilirlik yönetimi / yetkili geri yükleme | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ✅ | ◐ |
| Otomatik ve manuel güncelleme kontrolü ana anahtarı | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| ADB modülleri güvenli / özel / tam erişim | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Canlı günlük / yerel anlık görüntü / çökme günlüğü | **✅ ★** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Root başarısızlığında yetkili kablosuz ADB | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Yetki sonrası isteğe bağlı sabit / rastgele TCP portu | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ | ◐ | ◐ |
| Uygulama içi MonetSU API entegrasyon rehberi | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Android CI | **✅** | ⚠ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ⚠ |
| Security CodeQL | **✅** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Android quality and supply chain | **✅** | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Verify official release APK | **✅** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Açık kaynak lisansları (ana proje / ayrı bileşenler) | **Apache-2.0**<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT<br>LGPL-3.0 | MPL-2.0 | GPL-3.0<br>MIT<br>Apache-2.0 | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT |

CI karşılaştırması 2026-12-30 (İstanbul saati, TRT, UTC+3) itibarıyla projelerin varsayılan dalındaki en son tamamlanmış ilgili açık GitHub Actions çalıştırmalarına ve ayarlarına dayanır; commit ve ortamlar farklıdır. ✅ ilgili kontrol başarılı; ◐ kısmi kapsam, eşdeğer başarı doğrulanmamış yapılandırma veya atlanan adımlar; ⚠ en son ilgili açık çalıştırma başarısız; ✕ eşdeğer açık iş akışı bulunmadı, kalite veya güvenlik yargısı değildir. Tam kalite/tedarik zinciri kapsamı Android Lint, çözümlenmiş SBOM ve gizli bilgi sızıntısı kontrolüdür. Resmi APK doğrulaması yayımlanan APK’yı yeniden indirip imza, paket ve SHA-256 doğrulamasıdır; yalnızca derleme, imzalama veya yayın öncesi test değildir.


Birlikte kullanım: MonetSU ve orijinal Shizuku ayrı yetki kayıtlarına sahiptir; Super Monet 2.2.23+ her ikisine bağlanır. Aynı paketli uyumluluk eklentisi ile orijinali birlikte kurmayın. ◐ birlikte kurulumu, bağımsız paketi veya geçici çözümü gösterir; iki hizmetin kararlı bağımsız kullanımı doğrulanmamıştır. İstemci ve cihaz kısıtları geçerlidir.

Ana yönetici modülündeki çevrilebilir kaynakların %100 kapsamı sayılır (varsayılan dil dahil, basitleştirilmiş ve geleneksel Çince ayrı, bölgesel varyantlar tek, marka ve dahili değerler hariç). Kısmi çeviriler ve README dilleri sayılmaz; kaliteyi veya cihaz testlerini garanti etmez.

`v58.27.0101` · `b844bc4` · `32e79c1` · `6ee720e` · `7dc2289` · `bf1e06b` · `8eebdd2` · `10b2a46` · `b828865` · `b17f8c1` · 2026-12-30

✅ Doğrulanmış destek · ◐ İlgili/kısmi uygulama · ✕ İncelenen açık kaynak ve belgelerde yerleşik işlev bulunmadı veya uygulanamaz/kaldırıldı (gelecekteki sürümleri kapsamaz).

★ MonetSU'ya özgü uygulama veya entegrasyon (diğer projelerde benzer özelliklerin olmadığı anlamına gelmez; açık kaynak lisansları değişmez)

Özgün API, iki uyumluluk eklentisi, Caesar Mode, eski rish, NFC, şarj ayarları, bağımsız ADB etkinleştirmesi, Termux, LSPosed yardımcısı ve Liquid Glass birlikte sunulur. Şarj yalnızca yönerge ve sistem ayarıdır; Caesar ve LSPosed yeni yetki vermez. [Ayrıntılar](docs/startup-enhancements-preview.md)

<a name="monetsu-startup-guide"></a>

## Gelişmiş başlatma, yetkilendirme ve terminal rehberi

- **Açılış modu** — Daha önce seçim yapılmadıysa kablosuz otomatik başlatma ve geri yükleme varsayılan olarak açıktır. Önceki seçimler korunur. Açılış görevi atlanırsa izin, kilit açma ve ağ koşulları sağlandığında uygulama açılırken bir kez kurtarma denenebilir. Her cihazda garanti edilmez. Etkinleştirildiğinde, MonetSU çalışırken Wi-Fi yeniden bağlandığında veya kablosuz ADB elle başlatıldığında daha önce etkinleştirilmiş ve eşleştirilmiş kablosuz hata ayıklamayı geri yükler. Cihaz ayarlarını değiştirme izni gerekir; Android eşleştirme ve ağ onayı koşulları geçerliliğini korur.
- **Elle eşleştir** — Bildirim yoksa MonetSU içinde elle eşleştirin. Android üzerinde gösterilen altı haneli kodu ve eşleştirme portunu girin. Bu, kablosuz bağlantı portu değildir.
- **Erişilebilirlikle kablosuz eşleme yardımı** — Varsayılan olarak kapalıdır. Yalnızca yardım düğmesine dokunduğunuzda erişilebilirlik, Android ayarlarında görünen altı haneli ADB eşleme kodunu ve ilgili bağlantı noktasını bir kez okur. Kod kaydedilmez veya paylaşılmaz
- **Geleneksel TCP başlatma (Huawei / HONOR)** — Kablosuz hata ayıklama menüsü olmayan cihazlar içindir. Zaten açık olan yerel TCP bağlantı noktasına (genellikle 5555) bağlanır. Kapalıysa, önce yetkilendirilmiş USB ADB veya sistem ayarlarıyla açın. TLS olmayan ADB ağa açık olabilir; yalnızca güvenilir ağ kullanın. Bağlantı noktası otomatik açılmaz Geleneksel TCP, yalnızca dinleyen ve yetkilendirilmiş yerel TLS olmayan porta bağlanır. Port numarasını ayarlamak onu açmaz. Android kablosuz hata ayıklama TLS, bazı HarmonyOS sürümleri ise ADB yerine HDC kullanır. Güvenilmeyen ağda TCP portu açmayın.
- **Yetkili yerel TCP bağlantı noktalarını bul** — Yalnızca bu cihazın bilinen bağlantı noktalarını mevcut ADB anahtarıyla denetle. LAN taraması, yeni dinleyici veya eşleştirme atlama yok
- **Kablosuz ADB ile Root başlat** — Varsayılan kapalı. Elle yetkilendirilmiş kablosuz başlatmada su denenir, aksi halde Shell kullanılır. Önyükleme, kurtarma ve çevrimdışı başlatma değişmez. Yetki düşürme önceliklidir.
- **Kablosuz başlatmadan sonra TCP etkinleştir** — Varsayılan olarak kapalıdır. Başarılı bir elle kablosuz ADB başlatmasının ardından yapılandırılmış sabit veya rastgele TCP bağlantı noktasını etkinleştirir. Bu anahtarı kapatmak yalnızca gelecekteki etkinleştirmeyi engeller; mevcut dinleyiciyi kapatma işlemini kullanın.
- **Çalıştırma kimliği** — Komutlar ADB Shell (UID 2000) ile çalıştırılır. Root komutları UID 0 ile çalışır. Yalnızca güvenilir komutları çalıştırın. Önce MonetSU uygulamasını Root modunda başlatın. Root modu yalnızca adb shell destekler. adb devices ve adb get-state için ADB modunu kullanın.
- **Kayıtlı komutlar** — En fazla 50 komut kaydedilebilir. Bu cihazda saklanır, otomatik çalıştırılmaz Modül erişimi varsayılan olarak güvenli moddur; yalnızca güvendiğiniz modüller için değiştirin. Kayıtlı komutlar cihazda kalır ve onaydan sonra çalışır; açılışta otomatik çalışmaz. Desteklenen Scene ve Brevent sürümleri bağımsız ADB hizmeti ister. MonetSU uygulamasını Shell UID 2000 ile başlatıp ayarlardaki ADB komut etkinleştirmeden uygulamayı seçin. Otomatik etkinleştirme sonraki hizmet başlangıcında denenir.
- **Termux** — Harici komutlar MonetSU veya Root yerine kurulu Termux ortamında çalışır. Yalnızca güvendiğiniz komutları çalıştırın. MonetSU çıktıyı kaydetmez; Termux kendi günlüklerini tutabilir. Resmî Termux 0.109 veya üzeri gerekir. Termux içinde ~/.termux/termux.properties dosyasında allow-external-apps=true ayarlayın ve Android ayarlarında MonetSU uygulamasına Termux komut çalıştırma izni verin. Gerek kalmadığında ikisini de iptal edin. Güncel ve değiştirilmemiş rish ile rish_monetsu.dex dosyalarını dışa aktarın ve Termux özel ana dizinine kopyalayın. Bu entegrasyon için PKG değiştirilmez. MonetSU uygulamasını Shell UID 2000 olarak başlatın ve istendiğinde Termux için yetki verin. Termux paketleri değil Android Shell kullanılır.
- **Termux varsayılan rish (UID 2000)** — Kapalı · Yeni Termux komut oturumlarında yetkili rish Shell seçilir. Komutun çalıştırılması için açık işlem, etkin UID 2000 hizmeti ve Termux izni gerekir. Normal mod kullanılabilir.
- **İlk kullanım kılavuzu** — Hazır komutlar satıra sığmazsa alt satıra geçer; tam ekran çıktıda giriş sürebilir. İlk kullanım yardımı ayarlardan açılabilir; ayarların sonundaki varsayılanları geri yükleme onay gerektirir.
- **Varsayılanları geri yükle** — Görünüm, gezinme, dil, güncelleme ve genel ayarları varsayılanlarına döndürür. Kablosuz açılış ve kablosuz hata ayıklamayı geri yükleme seçenekleri mevcut izinlere ve güvenlik sınırlarına tabidir. Başlatıcı simgesi, grafik uyumluluğu, güvenlik ayarları, ADB eşlemesi, uygulama izinleri, eklentiler, günlükler, kayıtlı komutlar ve çalışan hizmet korunur
- **Dhizuku** — Bu izinle uygulama, MonetSU’nun Android sahip rolü üzerinden uygun uygulamaları gizleyebilir, askıya alabilir ve geri yükleyebilir. Her zaman izin ver, izin iptal edilene kadar bu kuruluma ait erişimi saklar
- **Cinsiyet kişiselleştirme** — Erkek, kadın veya belirtilmemiş (cinsiyet seçeneği değildir).

[Startup / ADB](docs/startup-recovery.md) · [Terminal / Termux](docs/terminal-guide.md) · [Changelog](CHANGELOG.md) · [Support](SUPPORT.md)

Güncellemeler sık yayımlanmaz; sorun bildirimleri, makul öneriler veya gerekli güvenlik bakımı doğrultusunda yayımlanır. Uygulama/OS sürümü, cihaz modeli, yeniden üretme koşulları ve adımları, ekran görüntüsü, kayıt veya arındırılmış günlükleri ekleyin. Açık Issue numarası ve bildiren kişi ilgili değişiklik kaydında yer alır.

## Özel Gereksinimli Uygulamalar İçin Rehber

### Yalnızca Shizuku'yu tanıyan uygulamalar

Bazı uygulamalar yalnızca orijinal Shizuku paket adını (`moe.shizuku.privileged.api`) denetler ve MonetSU çalışsa bile Shizuku'yu bulamayabilir.

1. MonetSU → Ayarlar → Uyumluluk eklentileri → Shizuku uyumluluk eklentisini açın ve Android yönergeleriyle yükleyin.
2. Eklentinin yüklü olduğunu doğrulayın; uyumluluk paketi etkindir ve ayrı bir Shizuku hizmeti başlatmanız gerekmez.
3. MonetSU hizmetini başlatın, hedef uygulamayı yeniden açın, yetki isteyin ve MonetSU'da onaylayın.

Uyumluluk paketi yalnızca paket tanıma içindir; izinleri MonetSU yönetir. Orijinal Shizuku veya aynı paket adlı başka bir uyumluluk paketiyle çakışmayı önce giderin. MonetSU'yu doğrudan destekleyen uygulamalar bu eklentiye ihtiyaç duymaz.

### Bağımsız ADB hizmeti gerektiren uygulamalar

Bazı uygulamaların kendi ADB hizmeti gerekir. Şu anda Scene (`com.omarea.vtools`) ve Brevent (`me.piebridge.brevent`) uygulamalarının desteklenen sürümleri entegredir.

1. Hedef uygulamayı yükleyin. Kablosuz hata ayıklama veya bilgisayar ADB ile MonetSU'yu başlatıp ADB modu ile UID 2000'i doğrulayın.
2. Ayarlar → ADB komutuyla etkinleştirme bölümüne tam paket adını girip başlatın.
3. Bağımsız ADB hizmetinin çalıştığı mesajını bekleyip hedef uygulamada durumu doğrulayın.
4. Durdurmak için uygulama yetkilendirme sayfasında hedefi seçin ve bağımsız ADB hizmetini durdurun.

Yalnızca birincil Android kullanıcısındaki imzası doğrulanmış desteklenen sürümler geçerlidir. Rastgele paketler ve Root modunda doğrudan etkinleştirme desteklenmez. Desteklenmiyorsa hedef uygulamanın resmî yönergelerini izleyin; yeniden başlatma veya hizmet durdurma sonrasında tekrar etkinleştirme gerekebilir.

## Temel Özellikler ve İyileştirmeler

### Uygulama Yetkilendirme ve Geliştirici Arayüzleri

- **Uygulama bazında yetkilendirme.** Her istek için Her zaman izin ver, Yalnızca bu sefer izin ver veya Reddet seçeneklerinden birini seçin. Uygulamaları filtreleyin, yetkilendirme durumlarını inceleyin, birden fazla yetkiyi iptal edin ve yetkilendirme tanılama ekranında son bağlantıları ve izin isteklerini görüntüleyin.
- **İstemci entegrasyonu.** Uygulamalar MonetSU API üzerinden izinleri kontrol edebilir ve isteyebilir, yetkilendirme sonuçlarını dinleyebilir ve kullanıcı hizmetlerine bağlanabilir. Hizmet çalışırken uyumlu bir sağlayıcı bildiren istemcilere Binder iletebilir; istemciler yetki aldıktan sonra hizmetten yararlanabilir.
- **Shizuku uyumluluk eklentisi.** İsteğe bağlı olarak sunulan eklenti, Shizuku'nun paket adına bağımlı bazı istemcileri destekler. Ayarlar üzerinden yüklenebilir veya kaldırılabilir; orijinal Shizuku uygulamasıyla oluşabilecek çakışmalar hakkında uyarı verilir.
- **Dhizuku uyumluluk eklentisi.** İsteğe bağlı olarak sunulan eklenti, Dhizuku arayüzlerine bağımlı bazı istemcileri destekler; yükleme, kaldırma ve çakışma uyarılarını içerir.
- **Kimlik doğrulama.** Uygulama yetkilendirme ve hizmet denetimleri gibi hassas işlemleri parmak izi, desteklenen yüz doğrulaması veya cihazın ekran kilidi kimlik bilgileriyle koruyun. Ekran kilidi kimlik bilgileri tercih edilebilir; uygulamaya normal erişim devam eder.

### Hizmet Başlatma, Kurtarma ve Ayrıcalıkları Azaltma

- **Birden çok başlatma yöntemi.** Bilgisayar üzerinden ADB, kablosuz hata ayıklama, Root veya önceden yetkilendirilmiş yerel bir TCP bağlantısı aracılığıyla başlatın. Kablosuz hata ayıklama, bağlantı noktasını otomatik keşfetmeyi, elle bağlantı noktası girmeyi ve Android eşleştirme kodu doğrulandıktan sonra otomatik başlatmayı destekler.
- **Wi-Fi olmadan çevrimdışı başlatma.** Yetkilendirilmiş bir kablosuz hata ayıklama başlatması başarıyla tamamlandığında, mevcut açılış oturumu için çevrimdışı başlatmayı hazırlayın; Wi-Fi bağlantısı kesildikten sonra hizmet durdurulup yeniden başlatılabilir.
- **ADB TCP modu.** Sabit ve rastgele seçilen bağlantı noktalarını, önceden yetkilendirilmiş yerel bağlantı noktalarının keşfini ve Root kullanarak isteğe bağlı kalıcı TCP yapılandırmasını destekler. Mevcut ADB yetkilendirmesi gereklidir ve bu mod varsayılan olarak kapalıdır. TLS kullanmayan dinleyicilere yerel ağdan erişilebilmesi mümkündür; bunları yalnızca güvenilir ağlarda kullanın.
- **Yeniden başlatma sonrası başlatma.** Açılış yayınları, Root, kablosuz hata ayıklama, çevrimdışı başlatma hazırlığı veya erişilebilir durumda kalan yetkilendirilmiş TCP bağlantısı arasından seçim yapın. Desteklenen yöntemler cihazın sistemine ve mevcut yetkilendirmeye bağlıdır.
- **Otomatik kurtarma ve süreç izleme.** Beklenmedik hizmet arızaları veya takılmalar sonrasında sınırlı sayıda kurtarma denemesi yapın; hizmet durdurma bildirimleri, kalıcı durum bildirimleri ve uygulamaya dönüldüğünde durum yenileme sunulur. Elle durdurma ve sistem kısıtlamaları dikkate alınır.
- **Başlatma ve arka plan ayarları.** Gerekli izin verilmişse isteğe bağlı olarak başlatma sırasında USB hata ayıklamayı etkinleştirin, pil optimizasyonundan muafiyet isteyin, üreticiye özgü otomatik başlatma rehberini izleyin ve başlatma sırasında ekranı açık tutun. Birçok büyük cihaz markası tanınır; üreticinin ilgili ayarına erişilemediğinde elle işlem yapma rehberi sunulur.
- **Huawei uyumluluk başlatması.** Öncelikle Android uygulamalarını ve ADB'yi hâlâ destekleyen Huawei cihazları için tasarlanmıştır (yalnızca yerel uygulamaları destekleyen HarmonyOS için değildir). Yalnızca MonetSU için önceden yetkilendirilmiş yerel ADB hizmetlerine bağlanır ve sistem güvenlik kısıtlamalarını aşmaz.
- **Root ayrıcalıklarını azaltma.** Mevcut Root erişimiyle hizmeti başlattıktan sonra Shell kimliği altında çalıştırmak için ayrıcalık azaltmayı etkinleştirin.

### Uygulama Yönetimi ve Genişletilmiş Araçlar

- **Uygulama güvenlik duvarı.** Güvenli cihaz yönetimi için ek denetimler sağlar.
- **Uygulama izin yöneticisi.** Uygulama izinlerini tek tek veya toplu olarak yönetin.
- **Root olmadan dondurma ve geri yükleme.** ADB hizmeti çalışırken kullanıcı uygulamalarını, sistem uygulamalarını ve dondurulmuş uygulamaları filtreleyin; bunları tek tek veya toplu olarak dondurun ya da geri yükleyin. Dondurma ek onay gerektirir.
- **Bağımsız ADB etkinleştirme.** Desteklenen uygulamaların bağımsız ADB hizmetlerini paket adlarına göre MonetSU üzerinden başlatın; yetkilendirme ekranından durumlarını inceleyin veya durdurun.
- **Terminal ve sistem günlükleri.** Yerleşik Shell araçları, rish ve çalışma zamanı dosyalarını dışa aktarma, canlı günlükler, başlatma tanılaması, anahtar kelime araması, kaynak ve önem düzeyi filtreleri, kayıtlar, anlık görüntüler, dışa aktarma, paylaşma ve çökme günlükleri.
- **ADB eklenti yönetimi.** ZIP paketlerini içe aktarın, betikleri ve çıktılarını inceleyin, eklentileri başlatın, durdurun veya kaldırın. Modül izinleri için Güvenli, Özel veya Tam erişim seçeneğini belirleyin, Action onaylarını yapılandırın ve elle başlatılan modüllerin kısa süre arka planda çalışmaya devam etmesine isteğe bağlı olarak izin verin. WebUI Shell köprüsü veya otomatik görevler sunulmaz.
- **Wi-Fi erişim noktası paylaşımı.** Wi-Fi ve erişim noktasının eşzamanlı çalışma desteğini, Wi-Fi bağlantısının ve erişim noktasının durumunu kontrol edin ve Android'in erişim noktası ayarlarını açın. Gerçek üst ağ bağlantısını Android seçer.
- **Super araçlar.** Yüklü Super Monet uygulamasını ana ekrandan açın.
- **Otomasyon Intent'leri.** Tasker, MacroDroid veya ADB aracılığıyla MonetSU hizmetini kontrol edin.
- **Erişilebilirlik yöneticisi.** Erişilebilirlik hizmetlerini arayın ve durumlarını inceleyin. Sistem politikası izin veriyorsa yetkilendirilmiş ADB veya Root aracılığıyla etkinleştirin ya da devre dışı bırakın; önceden yetkilendirilmiş hizmetlerin yeniden başlatma sonrası izleme ve kurtarma ayarlarını yapılandırın.
- **Cihaz sahibi yönetimi.** Cihaz sahibi durumunu kontrol edin ve kaldırma rehberini izleyin; Dhizuku uyumluluk eklentisi desteklenir.

### Arayüz ve Proje Yapısı

- **Liquid Glass etkileşimleri.** Yeniden tasarlanan başlatma rehberleri ve yetkilendirme ekranlarında Super Monet'nin Liquid Glass bileşenleri kullanılır. HDR destekli bir ekrana sahip Android 14 veya sonraki sürümlerde HDR cam parlamaları ve HDR seçenek arka planları desteklenir.
- **Kişiselleştirme.** Alt gezinme öğelerini özelleştirin, açık mod, koyu mod veya sistem temasını seçin ve isteğe bağlı olarak MonetSU'yu son kullanılan uygulamalardan gizleyin.
- **Ayar araması ve tutarlı etkileşimler.** Ayarları adlarına veya açıklamalarına göre arayın. Arama alanları ve listelere basıldığındaki görsel geri bildirim tutarlı bir stille sunulur. İçerik bağımsız olarak kaydırılırken iletişim kutusu başlıkları ve alttaki işlem düğmeleri sabit kalır.
- **Çok dilli arayüz.** Sistem dilini otomatik seçme veya elle dil değiştirme seçenekleriyle 12 arayüz dili desteklenir; Arapça ve Uygurca için sağdan sola düzenler kullanılır.
- **Modüler mimari.** Yönetici, sunucu ve istemci API'si ayrı modüller hâlinde düzenlenmiştir. Proje ağırlıklı olarak Kotlin ve Java ile yazılmıştır; C++, C, AIDL, CMake ve Shell bileşenleri de bulunur. Başlatma süreci, bağlantıyı yeniden deneme, kurtarma stratejileri ve tanılama kayıtları içerir.

## Çalışma prensibi ve sorun giderme

### Root ile başlatma ve yetkileri azaltma

- **Etkinleştirme:** Root erişimi olan bir cihazda Ayarlar'ı açın, “Root yetkilerini bırak” seçeneğini arayıp etkinleştirin (varsayılan olarak kapalıdır). Ardından hizmeti durdurup Root ile başlatmayı seçin. Root yöneticinizde isteği onaylayın
- **Çalışma prensibi:** Root yetkisi verilmiş başlatıcı `libmonetsu.so` dosyasını çalıştırır. Sunucuyu başlatmadan önce UID ve GID değerlerini 2000'e (Shell) geçirir, ek grup üyeliklerini kaldırır, yetki yükseltmeyi engeller ve hiçbir Linux yeteneğinin (capability) kalmadığını denetler. Denetimler başarısız olursa sessizce Root olarak çalışmaya devam etmek yerine başlatma işlemi durdurulur
- **Dikkat:** Normal Root modu UID 0 kullanır; ADB modu zaten UID 2000 kullanır. Yetkileri azaltma yalnızca Root ile başlatmayı etkiler, cihazınıza Root erişimi kazandırmaz ve Root'a özgü yetenekleri kaldırır. SELinux ve Android kısıtlamaları geçerliliğini korur. Root gerektiren bir işlem Shell modunda yapılamaz

### Shizuku ve Dhizuku uyumluluğu

- **Çalışma prensibi:** Hizmet başlatıldığında uyumlu istemcinin Provider'ına (`.monetsu` veya `.shizuku`) bir Android Binder iletir. Çağrıyı yapan uygulamanın kimliğini doğrular; ayrıcalıklı çağrıların kabul edilmesi için kullanıcı önce MonetSU'da istemciye yetki vermelidir. Bu yetkilendirme Shizuku'dan bağımsızdır
- **Etkinleştirme ve kullanım:** Birçok Shizuku API istemcisi yerleşik protokol uyumluluğuyla çalışır. İstemci özgün paket adını denetliyorsa Ayarlar → Uyumluluk eklentileri bölümünden isteğe bağlı Shizuku uyumluluk eklentisini yükleyin. MonetSU'yu başlatıp yetki istemek için istemciyi yeniden açın. Eklenti yalnızca paketin tanınmasını sağlar; ikinci bir Shizuku sunucusu değildir. Özgün uygulama ile aynı paket adını kullanan eklentisi birlikte yüklenemez
- **Dhizuku:** 44.26.1224 sürümünden itibaren kullanılabilir. İsteğe bağlı eklenti paketin tanınmasını sağlar ancak uyumluluk hizmetinin çalışabilmesi için MonetSU'nun önceden Android cihaz veya profil sahibi olarak yapılandırılmış, etkin yönetici olması ve uyumluluk hizmetinin etkinleştirilmesi gerekir. Açıkça yetkilendirilmiş istemciler, uygun uygulamaları gizleyebilir, askıya alabilir veya geri yükleyebilir. Bu, Dhizuku API'sinin tamamını desteklemez; tek başına sahiplik kazandırmaz ve Root veya ADB'nin yerini tutmaz. Sahipliği yapılandırmadan önce cihaz sahibi yetkisini kaldırma yönergelerini okuyun; özgün Dhizuku ve eklentisi birlikte yüklenemez

### Desteklenen temel API'ler

Yerel `MonetSU` API'si ve Shizuku uyumlu Binder protokolü aşağıdaki yetenekleri sunar (sunucu API 13, yama 6). Ayrıntılar için [yerel API kaynak koduna](api/api/src/main/java/com/monetcarlos/monetsu/MonetSU.java) ve aşağıdaki geliştirici entegrasyon kılavuzuna bakın

| API | Kullanım amacı |
| --- | --- |
| `pingBinder()`, `getVersion()`, `getServerPatchVersion()`, `getUid()` | Bağlantı, sürüm ve hizmet kimliği |
| `addBinderReceivedListenerSticky()`, `addBinderDeadListener()` | Bağlantı ve bağlantı kesilmesi geri çağrıları |
| `checkSelfPermission()`, `requestPermission()`, `shouldShowRequestPermissionRationale()`, `addRequestPermissionResultListener()` | Kullanıcı yetkilendirmesi ve sonuçların işlenmesi |
| `bindUserService()`, `peekUserService()`, `unbindUserService()` | İstemci UserService yönetimi |
| `transactRemote()`, `MonetSUBinderWrapper`, `checkRemotePermission()` | Yetkilendirilmiş sistem Binder çağrıları ve hizmet izinlerinin denetlenmesi |

Eski `newProcess()` uç noktası eski protokollerle uyumluluk için korunmaktadır ancak yöntem yerel SDK'da özeldir (private). Yeni entegrasyonlar için herkese açık UserService arayüzlerini kullanın. Binder almak, izin almak anlamına gelmez; yetkiyi denetleyin ve reddedilme, sürenin dolması ve bağlantı kesilmelerini işleyin. Gerçekte hangi sistem çağrılarının çalışacağı cihaz politikasına, hizmet kimliğine ve Android sürümüne bağlıdır

### Çevrimdışı başlatma, açılış ve kurtarma

- Çevrimdışı başlatma, başarılı kablosuz başlatmadan sonra yetkilendirilmiş bir yerel yardımcı hazırlar. Yardımcı kullanılabilir olduğu sürece aynı açılış oturumunda hizmeti Wi-Fi olmadan yeniden başlatabilir. İlk ADB eşleştirmesini atlamaz; cihazın yeniden başlatılması veya uygulamanın güncellenmesi hazırlığı geçersiz kılabilir
- Kablosuz hata ayıklama veya ön hazırlıkla açılışta başlatma için cihaz kilidinin ilk kez açılması, Wi-Fi ve mevcut eşleştirme gerekir. Root modunda önceden verilmiş Root izni gerekir. Yetkilendirilmiş TCP ile açılışta başlatma yalnızca Android'in etkin tuttuğu, önceden yetkilendirilmiş yerel dinleyiciye yeniden bağlanır; yeni bir dinleyici açmaz. Geleneksel TLS'siz TCP isteğe bağlıdır ve bir ADB bağlantı noktasını ağa açabilir
- Otomatik kurtarma ve süreç izleme, beklenmedik hizmet arızalarında en fazla üç kez yeniden başlatmayı dener. Elle durdurma kurtarmayı duraklatır. Üreticinin arka plan kısıtlamaları ve sistemin zorla durdurma işlemi kurtarmayı engelleyebilir

### Yaygın sorunlar

- **İstemci hizmetin çalışmadığını söylüyor:** MonetSU ana ekranındaki hizmet durumunu kontrol edin, istemciyi yeniden açıp yetki isteyin; uygun uyumluluk eklentisini yalnızca gerekiyorsa yükleyin. Başka bir yöneticinin aynı istemciye bağlanmaya çalışıp çalışmadığını ve istemcinin farklı bir API kullanıp kullanmadığını kontrol edin
- **Kablosuz veya Root ile başlatma başarısız:** Android'in kablosuz hata ayıklama ayarını, eşleştirmeyi, yerel ağ erişimini (Android 17+) veya Root yöneticisindeki onayı denetleyin. Çevrimdışı başlatma kullanılamıyorsa yetkilendirilmiş kablosuz hata ayıklamayla bir kez daha başlatın; bilgisayar kullanıyorsanız güncel başlatma komutunu MonetSU'dan tekrar kopyalayın
- **Yetkilendirme iletişim kutusu görünmüyor veya işlem başarısız:** Uygulamanın yetki durumunu, yalnızca elle onay modunu ve hizmet kimliğini denetleyin. Zorla yetki vermek için sistem güvenliğini devre dışı bırakmayın. Tekrarlanan sorunlarda Sistem günlükleri → Başlatma ve kurtarma tanılaması bölümünü kullanın; sorun bildirirken MonetSU sürümünü, Android sürümünü, cihaz markasını, başlatma modunu ve ilgili hataları belirtin

<a name="monetsu-api-guide"></a>

## Geliştirici Rehberi: MonetSU Yetkilendirmesi

[Derlenebilir yerel API istemci örneği (Java)](examples/native-api-client/README.md)

Bir ADB aracı, uygulama yöneticisi veya başka bir Android uygulaması geliştiriyorsanız MonetSU'nun bağımsız yetkilendirme API'sini entegre edebilirsiniz. **Kullanıcı önce MonetSU'da ADB veya Root hizmetini başlatır, ardından uygulamanızın yetkilendirme isteğini açıkça onaylar.** Uygulamanız ayrı bir ADB hizmeti başlatmadan, hizmetin izin verilen ayrıcalıkları kapsamında ilgili API'leri kullanabilir.

### 1. API kaynak modüllerini içe aktarın

İstemci API'si [api/](api) dizinindedir ve dört Android Library modülü gerektirir: `aidl`, `shared`, `api` ve `provider`. Maven bağımlılık koordinatları yerel derleme ve bağımsız bir istemciyle doğrulandı. Uzak depodan yalnızca ilgili resmi SDK sürümü yayımlandıktan ve indirilen dosyalar doğrulandıktan sonra kullanın; [yerel SDK rehberine](sdk/native-api/README.md) bakın. Tekrarlanabilir derlemeler için kaynak modüllerin sürüm etiketini sabitlemenizi, [API lisansını](api/LICENSE) ve [NOTICE](NOTICE) içindeki kaynak atıflarını korumanızı öneririz.

Örneğin, 60.27.0101 sürümünü kullanmak için kendi Android projenizin kök dizininde şu komutu çalıştırın:

```sh
git clone --depth 1 --branch v60.27.0101 https://github.com/monetcarlos2026/MonetSU.git vendor/MonetSU
```

Mevcut yapılandırmayı koruyarak projenizin Groovy `settings.gradle` dosyasına şunları ekleyin:

```groovy
def monetApi = file('vendor/MonetSU/api')
['aidl', 'shared', 'api', 'provider'].each { name ->
    include(":$name")
    project(":$name").projectDir = new File(monetApi, name)
}
```

Kök `build.gradle` dosyasında Android Library eklentisinin tanımlandığından emin olun ve bu kaynak modülleri için SDK'yı yapılandırın. Bu örnekte `examples/native-api-client`'nun kullandığı AGP 8.11.1, JDK 21 ve Android SDK 36 kullanılır:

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

Projenizde Android Library eklentisi zaten tanımlıysa iki kez tanımlamak yerine uygulama modülünüzle uyumlu AGP sürümünü kullanın. Bağımlılık depolarının `google()` ve `mavenCentral()` içerdiğinden ve uygulama modülünüzün Android 12 (API 31) veya sonrasını desteklediğinden emin olun. Dört modülün adı, `project(':api')` gibi üst kaynak projenin bağımlılıklarıyla eşleşmelidir; projenizde aynı adlara sahip modüller varsa başvuruları tutarlı biçimde değiştirin.

Uygulama modülünüzün `build.gradle` dosyasına ekleyin:

```groovy
dependencies {
    implementation project(':api')
    implementation project(':provider')
}
```

### 2. İzni ve özel Provider'ı bildirin

Aşağıdakileri uygulamanızın `AndroidManifest.xml` dosyasına birleştirin. Bu örnek, tek süreçli bir istemci için MonetSU'nun özel `.monetsu` Provider authority değerini kullanır. Başka bir uygulamanın paket adını kopyalamayın ve Provider erişim korumasını kaldırmayın.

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

- `moe.shizuku.manager.permission.API_V23`, mevcut uyumlu protokol için istemci tanımlama işaretidir. Bu izni bildirmek ADB veya Root ayrıcalıkları vermez; kullanıcı uygulamanızı yine MonetSU'da yetkilendirir.
- `android.permission.INTERACT_ACROSS_USERS_FULL` Provider'ı korur. Bu izni kaldırmayın veya sıradan uygulamaların edinebileceği bir izinle değiştirmeyin. Yetkilendirilmiş hizmetin Binder iletebilmesi için `exported="true"` ve `multiprocess="false"` değerlerini koruyun.
- `queries` girdisi yalnızca Android 11 ve sonrasında MonetSU'nun yüklü olup olmadığını belirlemek içindir. Geniş kapsamlı paket görünürlüğü gerekli değildir.
- Otomatik Sui başlatması olmadan yalnızca MonetSU'yu kullanmak istiyorsanız, Provider oluşturulmadan önce mevcut `Application` sınıfınızın statik başlatma bölümünde `MonetSUProvider.disableAutomaticSuiInitialization()` çağrısını yapın.
- Yerleşik süreçler arası Binder isteği yardımcı işlevi hâlâ `.shizuku` authority değerini kullanır; bu nedenle bu yerel entegrasyon örneği tek süreçlidir. Mevcut Shizuku API istemcileri, uyumluluk için korumalı `.shizuku` Provider'larını kullanmaya devam edebilir. Yetkilendirmenin iki yönetici arasında paylaşıldığını varsaymayın.

### 3. Yetki isteyin ve sonucu işleyin (Java)

`com.monetcarlos.monetsu.MonetSU` sınıfını içe aktarın ve ekranın yaşam döngüsü boyunca `addBinderReceivedListenerSticky`, `addBinderDeadListener` ve `addRequestPermissionResultListener` dinleyicilerini kaydedin. Kullanıcının Yetkilendirme iste düğmesini etkinleştirmeden önce Binder alındı geri çağrısını bekleyin. Düğmeye basıldığında çalışan temel akış şöyledir:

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

Kaydedilen `OnRequestPermissionResultListener` sonucu alır. Aynı `requestCode` değeriyle eşleştirin ve yetkili işlevleri yalnızca sonuç `PackageManager.PERMISSION_GRANTED` olduğunda sürdürün. Reddetme, tek seferlik yetkinin süresinin dolması ve Binder bağlantısının kesilmesi durumlarını, istekleri otomatik olarak yinelemeden ele alın.

Tam [MonetSUAuthorizationActivity.java](docs/developer/MonetSUAuthorizationActivity.java) örneği; istek düğmesi, Binder dinleyicileri, yetkilendirme geri çağrısı, durum gösterimi, istisna işleme ve yaşam döngüsü temizliğinde dinleyicilerin kaldırılmasını içerir. Örneği kendi uygulamanızın kaynak koduna kopyalayın, Java paketini ve manifestteki Activity adını projenizle eşleşecek şekilde güncelleyin ve bu Activity'yi uygulamanızın arayüzünden açın. Örnek, hata ayıklama için hizmetin UID değerini yalnızca yetki alındıktan sonra okur; Shell komutu çalıştırmaz.

### 4. Entegrasyonunuzu doğrulayın

1. Android 12 (API 31) veya sonrasında en güncel MonetSU sürümünü yükleyin ve kullanıcı tarafından yetkilendirilmiş ADB ya da Root kullanarak hizmeti başlatın.
2. Entegre uygulamanızı yükleyin ve açın; Binder bağlantısını bekleyip Yetkilendirme iste düğmesine dokunun. MonetSU'nun yetkilendirme iletişim kutusunda uygulama adını ve paketini doğrulayın.
3. Yetki verildikten sonra örnek hizmetin UID değerini gösterir: ADB/Shell için genellikle 2000, Root için 0. Ayrıcalık azaltmalı Root başlatması da Shell kimliğinde çalışabilir.
4. Yetkilendirme reddini, hizmetin kapatılmasını, yetkinin iptalini ve hizmetin yeniden başlatılmasını test edin. Yetki kullanılamaz hâle gelir gelmez ilgili işlemleri durdurun; yalnızca Binder alınmış olmasını yetkilendirme olarak değerlendirmeyin.
5. Yetkilendirilmiş bir API kullanırken erişilebilirliğini hizmet kimliğine, sistem izinlerine, cihaz politikasına ve API sürümüne göre değerlendirin. MonetSU'nun yetkilendirme akışını atlamayın ve yüksek ayrıcalık gerektiren işlemleri korumasız herkese açık arayüzler üzerinden sunmayın.

Mevcut Shizuku istemcileri MonetSU'nun uyumluluk desteğini kullanabilir. Shizuku'nun orijinal paket adına bağımlı bazı istemciler, isteğe bağlı Shizuku uyumluluk eklentisine de ihtiyaç duyabilir. Yeni ve doğrudan MonetSU istemcisi için yukarıdaki bağımsız API entegrasyonunu kullanın.

## Kullanım

1. MonetSU'yu yükleyip açın ve bir başlatma yöntemi seçin. Bilgisayar aracılığıyla başlatmak için ilgili ekrandan mevcut cihazın komutunu kopyalayın, USB hata ayıklamayı etkinleştirin ve komutu yetkilendirilmiş bir bilgisayarda çalıştırın. Güncellemeden sonra kurulum yolu değişebileceğinden komutu yeniden kopyalayın.
2. Root yoksa kablosuz hata ayıklama önerilir. Geliştirici seçeneklerini ve kablosuz hata ayıklamayı açın, önce sistem eşleştirmesini yapıp MonetSU uygulamasını başlatın. Açılışta otomatik başlatmayı seçin ve istenirse güvenli ayarları değiştirme izni verin. İlk kilit açma ve güvenilir Wi-Fi gerekir. Android kablosuz hata ayıklama hizmetini bulmak için yerel ağ erişimine izin verin; Root ve bilgisayarla başlatma bu izni gerektirmez Bildirim yoksa MonetSU içinde elle eşleştirin. Android üzerinde gösterilen altı haneli kodu ve eşleştirme portunu girin. Bu, kablosuz bağlantı portu değildir.

   Çevrimdışı başlatma etkinleştirildiğinde, bir başarılı kablosuz hata ayıklama başlatması mevcut açılış oturumu için çevrimdışı başlatmayı hazırlar. Hizmeti durdurup Wi-Fi bağlantısını kestikten sonra yeniden başlatmak için ana ekrandaki Çevrimdışı başlat seçeneğine dokunun. Cihazı yeniden başlatmak veya MonetSU'yu güncellemek bu hazırlığı geçersiz kılabilir; cihazınız gerektirdiğinde yetkili bir başlatmayı tekrarlayın. Önceden yetkilendirilmiş TCP bağlantısı isteğe bağlı bir alternatiftir.
3. Hizmete ihtiyaç duyan bir uygulamadan erişim isteyin, ardından yetkilendirmeden önce uygulama adını ve paket adını doğrulayın. Yetkilendirme, uygulamanın hizmetin ADB veya Root ayrıcalıklarını kullanmasına izin verir. Yetkiyi iptal etmek etkilenen uygulamayı ve uzak hizmetlerini durdurur; önce çalışmalarınızı kaydedin.
4. Ayarlar'da yeniden başlatma sonrası başlatma, otomatik kurtarma ve süreç izlemeyi yapılandırın. Kablosuz hazırlık, önceden eşleştirme yapılmış olmasını ve ilk kilit açma sonrasında Wi-Fi bağlantısı bulunmasını gerektirir. Root ve yetkilendirilmiş TCP başlatması için ilgili yetki veya kullanılabilir bağlantı gerekir. Otomatik kurtarma ve süreç izleme varsayılan olarak etkindir. Hizmeti elle durdurmak mevcut açılış oturumu boyunca otomatik kurtarmayı duraklatır; elle başlatmak kurtarmayı yeniden etkinleştirir. Arka plan kısıtlamaları için pil optimizasyonu muafiyetini ve üreticinin otomatik başlatma rehberini kullanın.
5. Super araçlar yüklü Super Monet uygulamasını açar. Yüklü değilse MonetSU, indirmek istediğiniz sürümü seçebilmeniz için tarayıcıda [Gitee sürümler sayfasını](https://gitee.com/monetcarlos/super-monet-catalog/releases) açmayı ister.
6. Terminal araçları, `rish` ve `rish_monetsu.dex` dosyalarını aynı adlı mevcut dosyaların üzerine yazmadan seçtiğiniz klasöre dışa aktarır.
7. Wi-Fi erişim noktası paylaşımı, cihazın eşzamanlı çalışma desteğini denetler ve Android'in erişim noktası ayarlarını açar. Üst ağ bağlantısını Android seçer. Mobil veri ücretlerinden kaçınmak için erişim noktasını açmadan önce tüm SIM kartların mobil verisini kapatın ve Wi-Fi bağlantısı kesilirse erişim noktasını kapatın.

## Günlükler

Sistem Günlükleri; Canlı, Kayıt ve Kaydedilenler görünümlerini sunar. Yalnızca MonetSU uygulama günlüklerini, hizmet günlüklerini ve başlatma ile kurtarma tanılamasını gösterir. Anahtar kelimeyle arayın, kaynak veya önem düzeyine (bilgi, uyarı ya da hata) göre filtreleyin, yenileyin, anlık görüntü kaydedin, dışa aktarın, paylaşın veya günlükleri temizleyin. Saklama süresini 1, 3 veya 7 gün olarak seçin. Kayıt yalnızca sayfa görünürken çalışır ve en fazla 5 dakika sonra ya da kapasite sınırına ulaşıldığında durur. Yerel anlık görüntüler uygulamanın özel dizininde saklanır. Önceden kaydedilen günlükler hizmet bağlantısı kesildiğinde de kullanılabilir. Canlı çalışma zamanı günlükleri ayarı ilgili kaydı devre dışı bırakabilir; Çökme günlükleri ise uygulamanın en son çökme raporunu görüntüleme, dışa aktarma, paylaşma veya temizleme olanağı sunar.

<a name="compatibility"></a>

## Uyumluluk

MonetSU, kendi yetkilendirme kayıtlarını ve yönetim araçlarını korurken Shizuku istemcilerinin ihtiyaç duyduğu Binder arayüzlerini, serileştirilmiş türleri, parametre anahtarlarını ve istemci sağlayıcı kurallarını muhafaza eder. İstemci manifestlerinde belirtilen orijinal izin adları istemcileri tanımlamak için kullanılır; ancak hizmete erişim yine de MonetSU'da yetkilendirme gerektirir.

Dhizuku uyumluluğu **MonetSU 44.26.1224** ve sonraki sürümlerde eklenmiştir. Ayarlar'daki isteğe bağlı Dhizuku uyumluluk eklentisi, Dhizuku arayüzlerine bağımlı bazı istemcileri destekler.

Super Monet 2.2.23 ve sonrası, MonetSU 27.0.2 veya sonrası ile birlikte kullanıldığında MonetSU ve Shizuku'ya eşzamanlı bağlanabilir ve her birinden ayrı ayrı yetki isteyebilir. Yalnızca Shizuku arayüzü sunan diğer istemciler için tek bir hizmeti çalıştırmak önerilir. İstemciler orijinal hizmet adını göstermeye devam edebilir. Üst kaynak projenin imza denetimlerini veya sistem çalışma zamanı izinlerini zorunlu tutan istemciler yine de kısıtlanabilir.

Ana ekranda Android sürümü, hizmetin çalışma kimliği ve uyumlu Shizuku API sürümü gösterilir. Kullanılabilir arayüz dilleri: Basitleştirilmiş Çince, Geleneksel Çince, Tibetçe (བོད་སྐད།), İngilizce, Türkçe (Türkçe), Arapça (العربية), Endonezce (Bahasa Indonesia), Rusça (Русский), Japonca (日本語), Korece (한국어), Uygurca (ئۇيغۇرچە) ve Hintçe (हिन्दी). Uygulama sistem dilini de izleyebilir.

## Derleme

JDK 21, Android SDK 36 ve 37, Build Tools 36.0.0, NDK 29.0.14206865 ve CMake 3.31.6 kullanın. `ANDROID_HOME` ortam değişkenini veya yerel `sdk.dir` değerini ayarlayın, ardından depo kök dizininde aşağıdaki komutu çalıştırın.

```sh
./gradlew :manager:assembleRelease
```

İmzasız APK, `manager/build/outputs/apk/release/` dizinindedir. Android SDK'nın apksigner aracıyla yerel olarak imzalayın. Hata ayıklama derlemesi için `./gradlew :manager:assembleDebug` komutunu ayrı olarak çalıştırın. Her iki derleme türü de rish üretim yolunu paylaştığından ayrı ayrı derleyin.

Shizuku uyumluluk eklentisini sürüme dâhil etmek için derlemeden önce `MONETSU_SIGNING_STORE`, `MONETSU_SIGNING_PASSWORD` ve `MONETSU_SIGNING_ALIAS` (varsayılan: `monetcarlos`) ortam değişkenlerini sağlayın. Uygulama ve eklentiler aynı imzalama sertifikasını kullanmalıdır.

## Katkıda Bulunma

Herkesi [projeyi fork etmeye](https://github.com/monetcarlos2026/MonetSU/fork), kendi dalında yeni özellikler eklemeye, mevcut işlevleri geliştirmeye, hataları düzeltmeye, cihaz uyumluluğunu iyileştirmeye veya belgeler ve çevirilere katkıda bulunmaya davet ediyoruz. Değişikliklerinizi tamamlayıp test ettikten sonra resmî depoya [Pull Request (PR) gönderin](https://github.com/monetcarlos2026/MonetSU/pulls) ve değişiklikleri ve test sonuçlarını açıklayın. MonetSU’yu birlikte daha iyi hale getirelim.

### Teşekkür ve referanslar

Kaynak kodu, bileşenler, özellik fikirleri ve etkileşim tasarımı açısından ilham veren aşağıdaki yazarlara, projelere ve topluluklara teşekkür ederiz. Liste kapsamlı değildir ve sıralama önem taşımaz.

- **Belgelenmiş kaynak kodu, bileşen ve API kaynakları**: [Shizuku](https://github.com/RikkaApps/Shizuku) · [Shizuku-API](https://github.com/RikkaApps/Shizuku-API) (RikkaApps / RikkaW) · [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) (Kyant) · [Glasmio](https://github.com/NEORUAA/Glasmio) (NEORUAA) · Super Monet · Kesu (Xavier-nai) · [LumaGlass](third_party/lumaglass/README.md) · [libxposed API](https://github.com/libxposed/api) / LSPosed
- **Özellik ve tasarım ilhamı ile yazarlara teşekkür**: Dhizuku · MT管理器 (MT Manager) · Xavierrr · PatrickAlex2019 · Weishu · [Shizuku Next](https://github.com/rushiranpise/Shizuku-Next) · [Shizuku Plus](https://github.com/thejaustin/ShizukuPlus) · Stellar · Shevery · [Nightzuku](https://github.com/kerneldroid/Nightzuku) · KernelSU · 冰箱 (Ice Box) · NFC模拟器 (NFC Emulator) · Dirty2ADB

Bu liste yalnızca teşekkür ve referans amacı taşır; tüm projelerin kaynak kodunun kullanıldığını, yazarlarının MonetSU geliştirmesine katıldığını veya MonetSU’ya izin ya da destek verdiğini göstermez. Kullanılan ve uyarlanan kod, bağımlılıklar, geçerli lisanslar ve atıflar için [NOTICE](NOTICE), [LICENSE](LICENSE) ve ilgili üçüncü taraf lisans dosyalarına bakın.

## Kaynaklar ve Lisanslama

MonetSU, MonetCarlos tarafından bağımsız olarak geliştirilip sürdürülür; kendi yerel yetkilendirme API’sine, hizmetine ve yetkilendirme yönetim sistemine sahiptir. [RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku/tree/b844bc491f1790c72328e1a8e5b2349f8978f0ea) açık kaynak kodundan doğmuş ve bağımsız olarak gelişmeye devam etmektedir. Mevcut istemcilerle uyumluluk için uyarlanmış [Shizuku-API](https://github.com/RikkaApps/Shizuku-API/tree/a27f6e4151ba7b39965ca47edb2bf0aeed7102e5) içerir ve kaynak yazarlarının atıflarını korur.

Liquid Glass arayüzü Super Monet 2.2.22, [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass), [Glasmio](https://github.com/NEORUAA/Glasmio), [Kesu (Xavier-nai)](https://github.com/Xavier-nai/MonetSU/tree/409f9a4) ve [LumaGlass](third_party/lumaglass/README.md) projelerinin ilgili açık kaynak bileşenlerini MonetSU’nun kendi uygulamalarıyla birleştirir. Ana proje [Apache-2.0](LICENSE), API [MIT](api/LICENSE), iki LumaGlass kütüphanesi ve bunların değişiklikleri [MIT](third_party/lumaglass/LICENSE-MIT.txt) lisansını kullanır. Diğer üçüncü taraf bileşenleri kendi geçerli lisanslarını korur; kaynaklar, sürümler ve lisanslar için [NOTICE](NOTICE) dosyasına bakın.

[resmî MonetSU GitHub deposunda](https://github.com/monetcarlos2026/MonetSU) · yayımlanır. Kaynak kodunu veya APK'ları yeniden dağıtırken geçerli lisanslara uygun biçimde, dağıtılan materyalle ilgili [NOTICE](NOTICE) dosyasındaki atıfları ve kaynak bilgilerini koruyun.

### MonetSU Adının Kullanımı

[Apache-2.0 lisansının 6. Bölümü](LICENSE) uyarınca MonetSU proje adını üçüncü taraf bir uygulamanın markası olarak kullanmak, MonetCarlos'tan ayrı izin alınmasını gerektirir.

- İzin alınmadan, üçüncü taraf uygulamalar ve türev sürümler `MonetSU`, `MonetSU+`, `MonetSU Plus`, `MonetSU Pro` veya karışıklığa yol açacak ölçüde benzer diğer adları marka, paket adı, uygulama kimliği veya özel izin adlarının bir parçası olarak kullanmamalıdır.
- Kaynağı belirtmek, [NOTICE](NOTICE) içindeki atıfları korumak veya uyumluluğu açıklamak (örneğin, "MonetSU tabanlı" veya "MonetSU ile uyumlu") amacıyla MonetSU'ya makul atıflar yapılabilir. İstemciler, yayımlanmış arayüz kurallarına uygun olarak MonetSU tarafından tanımlanan izinlere başvurabilir.

### Türev Sürümler ve Orijinal Yazara Atıf

- Çatallar, değiştirilmiş sürümler, birleştirilmiş sürümler ve yeniden paketlenmiş derlemeler, orijinal yazar adı **MonetCarlos** ile [orijinal MonetSU deposunu](https://github.com/monetcarlos2026/MonetSU) korumalıdır. Her ikisini de projenin README dosyasına ve ilgili dağıtım atıflarına, ilgili [NOTICE](NOTICE) içeriğiyle birlikte dâhil edin. Türev projeler kendi bakımcılarını ve depolarını da belirtebilir.
- Bu deponun derleme ve katkı sözleşmesi kapsamında türev sürümün ilk sayısal bölümü resmî ana sürüm üst sınırıyla karşılaştırılır. `60.27.0101` örneğinde güncel sınır **60**’dir: `60.x.x` sözleşmeye uygundur, `61.x.x` sınırı aşar. [Derleme zamanı sürüm denetimi](gradle/version-policy.gradle) bu sözleşmeyi uygular. Bu sözleşme Apache-2.0, MIT veya diğer geçerli açık kaynak lisanslarını değiştirmez ve bunların tanıdığı hakları daraltmaz.

Bu depoya katkıda bulunurken veya projeyi birleştirmek, değiştirmek ya da paketlemek için yapay zekâ araçları kullanırken [AGENTS.md](AGENTS.md) kurallarına uyun. Kaynak kodu lisans koşulları için [LICENSE](LICENSE) ve [API lisansı](api/LICENSE) dosyalarına bakın.

## Akademik atıf

MonetSU’yu makalelerde, ders raporlarında, tezlerde veya araştırmalarda kaynak gösterirken [CITATION.cff](CITATION.cff) dosyasındaki yazılım atıf bilgilerini kullanın. Yazar MonetCarlos’tur; ilk resmî sürüm 21 Aralık 2026 tarihinde yayımlanmıştır. Kullandığınız sürümü veya commit kimliğini, ilgili [resmî sürümü](https://github.com/monetcarlos2026/MonetSU/releases) ve gerektiğinde erişim tarihini belirtin. GitHub’ın Cite this repository seçeneği BibTeX ve APA biçimlerini sağlar.

## Geliştirme ve topluluk belgeleri

[CONTRIBUTING](CONTRIBUTING.md) · [CODE_OF_CONDUCT](CODE_OF_CONDUCT.md) · [SUPPORT](SUPPORT.md) · [CHANGELOG](CHANGELOG.md) · [ARCHITECTURE](ARCHITECTURE.md) · [TESTING](TESTING.md)

## ⭐ Yıldız geçmişi

<a href="https://www.star-history.com/#monetcarlos2026/MonetSU&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date&amp;theme=dark">
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
    <img alt="MonetSU GitHub Star History" src="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
  </picture>
</a>
