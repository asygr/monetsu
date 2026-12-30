# Android LumaGlass 0.9.0 (MIT)

The maintainer authorizes distribution of the Android LumaGlass glass and UIKit
libraries and MonetSU's modifications under MIT. See LICENSE-MIT.txt. The
license does not cover other MonetSU sources, dependencies, or AndroidX.
Original and modified binary artifacts are provided with pinned checksums;
only the modified binary pair is packaged. This is a binary dependency
distribution, not a claim that the original full Kotlin sources are present.

- Original glass: 0.9.0-kesu.2 (SHA-256 fb2e17e7efbbe6e11d9b898fc4c4f3f4fa7022e8c27b98ed58d5cc16683c6799)
- Original UIKit: 0.9.0 (SHA-256 2207fd9af96507ad6a9b599c6eaf14f7a732897f3cea8ac016d6d8c7e5927b43)
- Modified glass (SHA-256 d88523da34ee3e84971757b852f7bfc0e755aca6b4b1c399e114811726570f32)
- Modified UIKit (SHA-256 8d31bdda3405d38b8cf55a2f864a76edee35d833ea1a8886f4ad5bb8f927ca95)

Modifications are deterministic and documented in scripts/PrepareKesuReference.java.
With JDK 21 and ASM 9 from the pinned Gradle distribution:

```sh
java --class-path "$ASM_JAR" scripts/PrepareKesuReference.java third_party/lumaglass/original/glass-0.9.0-kesu.2.aar third_party/lumaglass/patched/glass-0.9.0-kesu.2-clear.aar
java --class-path "$ASM_JAR" scripts/PrepareKesuReference.java third_party/lumaglass/original/uikit-0.9.0.aar third_party/lumaglass/patched/uikit-0.9.0-monetsu.aar
```

Gradle verifies both modified SHA-256 digests before building. The library
renderer is gated to Android 13+ vivo/iQOO normal mode and refractive
appearance; all other devices and Android 12/12L use the pre-existing rendering
paths. The application retains minSdk 31 and the original authorization model.

MonetSU 自身继续采用 Apache-2.0；上述 Android LumaGlass 两个库及库修改部分单独采用 MIT，保留原第三方组件的许可和署名
