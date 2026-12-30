# Android LumaGlass 0.9.0 (MIT)

The maintainer authorizes distribution of the Android LumaGlass glass and UIKit
libraries and MonetSU's modifications under MIT. See LICENSE-MIT.txt. The
license does not cover other MonetSU sources, dependencies, or AndroidX.
Original and modified binary artifacts are provided with pinned checksums;
only the modified binary pair is packaged. This is a binary dependency
distribution, not a claim that the original full Kotlin sources are present.

Gradle verifies both modified SHA-256 digests before building. The library
renderer is gated to Android 13+ vivo/iQOO normal mode and refractive
appearance; all other devices and Android 12/12L use the pre-existing rendering
paths. The application retains minSdk 31 and the original authorization model.

MonetSU 自身继续采用 Apache-2.0；上述 Android LumaGlass 两个库及库修改部分单独采用 MIT，保留原第三方组件的许可和署名
