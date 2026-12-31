<p align="center">
  <img src="manager/src/main/res/drawable-nodpi/ic_launcher.png" alt="MonetSU app icon" width="120" height="120">
</p>

<h1 align="center">MonetSU</h1>

<p align="center">
  <a href="README.md">简体中文</a> | <a href="README.zh-TW.md">繁體中文</a> | <a href="README.en.md">English</a> | <a href="README.bo.md">བོད་སྐད།</a> | <a href="README.tr.md">Türkçe</a> | <a href="README.ar.md">العربية</a><br>
  <a href="README.id.md">Bahasa Indonesia</a> | <a href="README.ru.md">Русский</a> | <a href="README.ja.md">日本語</a> | <a href="README.ko.md">한국어</a> | <a href="README.ug.md">ئۇيغۇرچە</a> | <a href="README.hi.md">हिन्दी</a><br>
  <a href="README.pt.md">Português</a> | <strong>Español</strong>
</p>

<p align="center">
  <strong>MonetSU es un proyecto Android de desarrollo, depuración y autorización con API nativa propia<br>
  Proyecto gratuito de código abierto para desarrollo Android: API MonetSU, ADB/Root, inicio automático del servicio de autorización y reinicio sin conexión, compatibilidad Shizuku y Dhizuku, herramientas avanzadas y diseño Liquid Glass</strong>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU"><img src="https://img.shields.io/static/v1?label=GitHub&amp;message=monetcarlos2026%2FMonetSU&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="GitHub · monetcarlos2026/MonetSU"></a>
  <a href="LICENSE"><img src="https://img.shields.io/static/v1?label=License&amp;message=Apache-2.0&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="License · Apache-2.0"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/releases"><img src="https://badgen.net/github/assets-dl/monetcarlos2026/MonetSU/total?label=GitHub%20Downloads&amp;color=1855a5&amp;labelColor=343e50&amp;cache=300" alt="Total GitHub release asset downloads"></a>
  <img src="https://img.shields.io/static/v1?label=Design%20Style&amp;message=Liquid%20Glass&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="Design Style · Liquid Glass">
</p>

<p align="center">
  <a href="#compatibilidad"><img src="docs/badges/platform.svg" alt="Platform · Android"></a>
  <a href="#compatibilidad"><img src="docs/badges/android.svg" alt="Minimum supported Android version: Android 12 (API 31)"></a>
  <a href="#compatibilidad"><img src="docs/badges/api-level.svg" alt="Android API level 31 and later"></a>
  <a href="#compatibilidad"><img src="docs/badges/shizuku-api.svg" alt="Shizuku API 13.6 compatible"></a>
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
  <a href="https://github.com/monetcarlos2026/MonetSU/releases/latest">Descargar</a> · <a href="#monetsu-preview">Vista previa</a> · <a href="#monetsu-comparison">Comparación</a> · <a href="#monetsu-startup-guide">Guía de inicio</a> · <a href="#monetsu-api-guide">API de desarrollador</a>
</p>

> **Aviso importante de seguridad**
>
> MonetSU se diseña y recomienda exclusivamente para que desarrolladores desarrollen, depuren y prueben software en dispositivos y entornos legalmente autorizados. No aprueba ni fomenta otros usos; esta posición no modifica las licencias de código abierto aplicables
>
> Usa únicamente dispositivos propios o autorizados. ADB/Root, aplicaciones y complementos de terceros conllevan riesgos. Comprueba cada solicitud y respalda tus datos. Consulta el [aviso de seguridad](DISCLAIMER.md), la [política de seguridad](SECURITY.md), las [recomendaciones](docs/security-recommendations.md), [privacidad](PRIVACY.md), [auditoría abierta](SECURITY_AUDIT.md), [hoja de ruta](ROADMAP.md), [verificación de versiones](docs/release-verification.md) y [pruebas de compatibilidad](docs/compatibility-matrix.md)
>
> El proyecto procura cumplir la legislación, la protección de datos y las políticas de distribución aplicables en cada región; no afirma haber superado todas las revisiones. Las aportaciones documentadas son bienvenidas en [Issues](https://github.com/monetcarlos2026/MonetSU/issues) y [PR](https://github.com/monetcarlos2026/MonetSU/pulls)

## Descripción

Proyecto gratuito de código abierto para 2027, mantenido por MonetCarlos. La primera versión oficial [27.0.0](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.0.0) se publicó el 21 de diciembre de 2026. Recomendamos la [versión más reciente](https://github.com/monetcarlos2026/MonetSU/releases/latest)

MonetSU es un gestor de autorización de Android de mantenimiento y funcionamiento independientes, centrado en su [API nativa MonetSU](#monetsu-api-guide), con su propio servicio y sistema de autorización. Shizuku API 13.6 se ofrece como interfaz de compatibilidad para clientes existentes; no es necesario instalar Shizuku para integrar o ejecutar MonetSU de forma nativa. También ofrece compatibilidad parcial con Dhizuku.

MonetSU utiliza el paquete `com.monetcarlos.monetsu`, compatible con Android 12 (API 31) y posterior. Tras iniciar su servicio con ADB o Root autorizado, las aplicaciones aprobadas por el usuario pueden acceder a las API permitidas por la identidad del servicio. No adquieren Root automáticamente

<a name="monetsu-preview"></a>

## Vista previa de la interfaz

![MonetSU 58.27.0101 · English-localized interface preview (translated text overlay)](docs/screenshots/monetsu-preview-58-en.png)

[Pruebas de compatibilidad 58.27.0101 y captura de ajustes del emulador Android 12](docs/compatibility-matrix.md)

**60.27.0101** · El modo normal usa Glasmio 0.1.8 y corrige el efecto de cristal negro en vivo e iQOO. Se conserva el modo de compatibilidad manual. Se puede elegir la barra superior y la animación de retroceso, ajustar por separado los colores de acento, deslizadores e interruptores y consultar el diagnóstico si falla el inicio.

[Versión 60.27.0101](docs/startup-enhancements-preview.md) · [LumaGlass MIT](third_party/lumaglass/README.md) · [LSPosed](docs/lsposed-helper.md) · [Carga](docs/charging-tools.md)

## Identidad del proyecto

MonetSU es un proyecto Android independiente de desarrollo, depuración y autorización, no una simple variante de Shizuku con otro nombre o aspecto. Tiene su propio paquete, servicio, registros de autorización y [API nativa MonetSU](api/api/src/main/java/com/monetcarlos/monetsu/MonetSU.java). Shizuku y Dhizuku son capas de compatibilidad, no instalaciones imprescindibles. El repositorio se mantiene fuera de la red de forks de GitHub; conserva las licencias y los créditos [NOTICE](NOTICE) del código abierto de Shizuku.

<a name="monetsu-system-requirements"></a>

## Requisitos del sistema

| Componente | Requisito |
| --- | --- |
| **Android** | Android 12 (API 31) mínimo; Android 17 (API 37) o posterior recomendado según compatibilidad real |
| **Arquitecturas CPU** | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| **Inicio del servicio** | Depuración inalámbrica autorizada, USB ADB desde PC o Root existente; no requiere Shizuku separado |
| **Permisos** | Las funciones privilegiadas requieren servicio MonetSU y autorización del usuario; NFC ordinario no necesita ADB/Root |
| **Almacenamiento** | APK oficial de unos 8.6 MB (60.27.0101); el tamaño instalado varía según dispositivo, caché y complementos |
| **Opcional** | Emparejamiento asistido requiere autorización explícita; HDR, NFC y carga dependen del dispositivo |

<a name="monetsu-comparison"></a>

## Comparación de gestores de autorización y herramientas avanzadas

Selección de funciones de MonetSU 58.27.0101 y documentación pública al 2026-12-30; no es una lista exhaustiva, clasificación de rendimiento ni prueba en todos los dispositivos.

Esta tabla ayuda a elegir herramientas según las necesidades; no clasifica proyectos, capacidad técnica, seguridad ni desarrolladores. Respetamos las aportaciones de todos los desarrolladores y rechazamos las descalificaciones y comparaciones maliciosas. ✅ indica soporte verificado; ◐ soporte relacionado o condicional; ✕ que no se encontró la implementación integrada en las fuentes y documentos públicos revisados o que no es aplicable, no una ausencia permanente. ★ destaca una implementación o integración propia de MonetSU, sin afirmar exclusividad ni limitar implementaciones legales similares. Si hay errores, cambios de versión u omisiones, abre un Issue con datos verificables.

El reinicio sin conexión significa reiniciar el servicio de autorización sin Wi-Fi en la misma sesión de arranque, con autorización previa y un asistente aún válido; no evita la autorización tras reiniciar el dispositivo. La recuperación automática depende de los ajustes, el sistema y el dispositivo, y respeta la detención manual.

Las etiquetas de estilo Liquid Glass son referencias visuales, no certificación de Apple, compatibilidad con iOS ni clasificación de rendimiento. No encontrar un estilo específico equivalente no implica ausencia de efectos de vidrio. Se indica primero la licencia principal del repositorio y después las licencias verificadas de API y componentes independientes, no todas las dependencias. Consulta las licencias y NOTICE de cada proyecto.

| Función | [**MonetSU**](https://github.com/monetcarlos2026/MonetSU) | Shizuku | Shi\*\*ku N\*\*t | Xhi\*\*ku | Shi\*\*ku P\*\*s | St\*\*ar | Om\*\*Shi\*\*ku | Nig\*\*zuku | She\*\*ry | Shi\*\*kuX |
| --- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| Estilo Liquid Glass (referencia visual) | **iOS 27.4** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | **iOS 26** |
| Instalación conjunta y uso independiente con Shizuku original (ver nota) | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| [API nativa de autorización MonetSU](#monetsu-api-guide) (`com.monetcarlos.monetsu`) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Complemento externo Super Monet (integración oficial de herramientas) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Interfaz Liquid Glass en tiempo real del gestor | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✅ |
| Brillos HDR y fondos de opciones (dispositivos compatibles) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Idiomas de interfaz con localización completa | <img src="docs/badges/languages-monetsu.svg" alt="12" height="24"> | <img src="docs/badges/languages-shizuku.svg" alt="21" height="24"> | **7** | **1** | **1** | **2** | **1** | **5** | **1** | **1** |
| Depuración inalámbrica / USB ADB / Root | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Compatibilidad Shizuku API | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| API de autorización propia fuera de la original | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✅ | ✕ | ✅ | ✕ | ✅ |
| Complemento de compatibilidad de paquete Shizuku | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✅ |
| Dhizuku API / propietario del dispositivo | **◐** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ |
| Inicio al arrancar / watchdog | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ◐ | ✅ | ✅ | ✅ |
| TCP local autorizado / inicio sin conexión | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Reinicio sin conexión del servicio de autorización (misma sesión de arranque, autorización previa) | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ |
| Emparejamiento en la app + mDNS | **✅** | ✅ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| Emparejamiento asistido opcional | **✅** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ✅ | ✕ | ✅ |
| Reducción Root → Shell | **✅** | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ | ◐ |
| Compatibilidad con rish antiguo | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ◐ |
| Módulos ADB ZIP | **✅** | ✕ | ✅ | ✅ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| Congelar / restaurar apps | **✅** | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✕ | ◐ | ✅ |
| Gestión de permisos de apps | **✅** | ✕ | ✅ | ◐ | ✅ | ◐ | ✅ | ✕ | ✅ | ✅ |
| Firewall por aplicación | **✅** | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| Terminal integrado | **✅** | ✕ | ✅ | ✅ | ✅ | ✅ | ✅ | ✕ | ✅ | ✅ |
| Registros del sistema / diagnóstico | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Intents de automatización | **✅** | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| Protección biométrica de autorización | **✅ ★** | ✕ | ✅ | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ◐ |
| Caesar Mode: rutas offline autorizadas | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Lectura y escritura NFC/NDEF oficial | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Límite de carga / guía de bypass | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Modo de inicio asistido LSPosed (LSP) (requiere Root autorizado existente) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Activación ADB independiente Scene / Brevent | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ |
| Termux + rish UID 2000 | **✅ ★** | ◐ | ✕ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Restablecimiento sin borrar autorizaciones | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Accesos directos al mantener pulsado en el lanzador | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ◐ | ◐ | ✕ | ◐ | ✕ |
| Temas de iconos / acceso directo con foto propia | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ |
| Preajustes separados de comandos Shell / ADB | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| Salida del terminal a pantalla completa conservando sesión | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ◐ |
| Información local (kernel / SELinux / Seccomp) | **✅** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Energía (reinicio / Recovery / Fastboot / apagado / pantalla apagada) | **✅ ★** | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ | ✕ | ◐ |
| Comprobación de concurrencia Wi-Fi/hotspot y guía de ajustes | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✕ |
| Gestión de accesibilidad / recuperación autorizada | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ✅ | ◐ |
| Interruptor general de comprobaciones de actualización | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| Módulos ADB: seguro / personalizado / acceso completo | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Logs en directo / instantáneas / fallos separados | **✅ ★** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Retorno de Root a ADB inalámbrico autorizado | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Puerto TCP fijo / aleatorio opcional tras autorización | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ | ◐ | ◐ |
| Tutorial de integración MonetSU API dentro de la app | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Android CI | **✅** | ⚠ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ⚠ |
| Security CodeQL | **✅** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Android quality and supply chain | **✅** | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Verify official release APK | **✅** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Licencias de código abierto (proyecto principal / componentes independientes) | **Apache-2.0**<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT<br>LGPL-3.0 | MPL-2.0 | GPL-3.0<br>MIT<br>Apache-2.0 | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT |

La comparación de CI usa los últimos resultados públicos pertinentes y completados de GitHub Actions en la rama predeterminada y la configuración de cada proyecto, al 2026-12-30 (hora de Madrid, CET, UTC+1); los commits y entornos difieren. ✅ prueba aprobada; ◐ cobertura parcial, configuración sin aprobación equivalente confirmada o pasos omitidos; ⚠ último resultado público pertinente fallido; ✕ no se encontró un flujo público equivalente, sin juzgar la calidad ni la seguridad. La cobertura completa de calidad y suministro incluye Android Lint, SBOM resuelto y análisis de secretos. La verificación del APK oficial implica volver a descargar el APK publicado y comprobar firma, paquete y SHA-256, no solo compilar, firmar o realizar pruebas de prepublicación.


Coexistencia: MonetSU y Shizuku original tienen registros de autorización separados; Super Monet 2.2.23+ conecta ambos. No instales el original junto a un stub del mismo paquete. ◐ indica instalación conjunta documentada, paquetes independientes o solución de conflictos, sin verificar uso estable de ambos servicios. Depende del dispositivo y cliente.

Se cuentan los idiomas con cobertura del 100% de recursos traducibles del módulo principal del gestor (idioma predeterminado incluido, chino simplificado/tradicional separados, variantes regionales sin duplicar, marcas y valores internos excluidos). Se excluyen traducciones parciales e idiomas README; no certifica calidad ni pruebas en todos los dispositivos.

`v58.27.0101` · `b844bc4` · `32e79c1` · `6ee720e` · `7dc2289` · `bf1e06b` · `8eebdd2` · `10b2a46` · `b828865` · `b17f8c1` · 2026-12-30

✅ Soporte verificado · ◐ Implementación relacionada o parcial verificada · ✕ No se encontró la función integrada en el código y documentación públicos revisados, o no aplica/fue retirada (no incluye versiones futuras).

★ Implementación o integración propia de MonetSU (no implica que otros proyectos carezcan de funciones similares ni modifica las licencias de código abierto)

MonetSU combina API nativa, dos complementos de compatibilidad, Caesar Mode, rish antiguo, NFC, ajustes de carga, activación ADB independiente, Termux, asistente LSPosed opcional y Liquid Glass. La carga solo ofrece orientación y ajustes nativos; Caesar y LSPosed no conceden nuevos privilegios. [Detalles](docs/startup-enhancements-preview.md)

<a name="monetsu-startup-guide"></a>

## Guía avanzada de inicio, autorización y terminal

- **Inicio y recuperación:** inicio al arrancar y restauración de depuración inalámbrica, con autorización previa, desbloqueo y conexión disponibles. Respeta la detención manual, limita reintentos y no abre escuchas TCP nuevas automáticamente. La reconexión inteligente puede iniciarse al abrir la app; Caesar Mode (desactivado por defecto) orienta el uso de rutas previamente autorizadas offline, Root existente, USB/OTG o emparejamiento permitido por Android
- **Emparejamiento:** introduce el código de seis cifras y el puerto de emparejamiento local, distinto del puerto de conexión; mDNS lo descubre si está disponible. Si no se descubre en diez segundos, introduce el puerto manualmente. La asistencia por accesibilidad es opcional y lee una vez el código visible del sistema, sin guardarlo ni compartirlo. El inicio automático después de emparejar es opcional
- **TCP tradicional:** solo conecta a un puerto local ya abierto y autorizado; el TCP sin TLS puede estar expuesto a la red. No escanea otros dispositivos ni evita la autorización. En Huawei/Honor con Android compatible, usa el puerto autorizado; HarmonyOS nativo puede usar HDC. El inicio manual inalámbrico puede habilitar un puerto fijo/aleatorio si se configura explícitamente
- **Root y Shell:** el modo Root exige aprobación del gestor Root del dispositivo. UID 0 es Root y UID 2000 es Shell. La reducción de privilegios es opcional y elimina capacidades Root, no las amplía
- **Terminal:** comandos Shell/ADB, hasta 50 comandos guardados localmente y ejecutados con confirmación; no se ejecutan al arrancar. Exporta `rish` y `rish_monetsu.dex`. Termux 0.109+ requiere habilitar voluntariamente su integración de comandos externos y el permiso correspondiente; la sesión UID 2000 necesita servicio y autorización existentes. Consulta la [guía de terminal](docs/terminal-guide.md)
- **Ayuda y ajustes:** guía de primer uso descartable, búsqueda, actualización desactivable y restauración de preferencias sin eliminar claves ADB, permisos, complementos, registros, comandos ni servicio activo

[Inicio y recuperación](docs/startup-recovery.md) · [Registro de cambios](CHANGELOG.md) · [Ayuda](SUPPORT.md)

Las actualizaciones no serán frecuentes: se publicarán principalmente por comentarios, sugerencias o mantenimiento de seguridad. Incluye versión, dispositivo, pasos, capturas, grabaciones y logs anonimizados en los informes

## Aplicaciones con requisitos especiales

### Clientes exclusivamente Shizuku

Si una app comprueba `moe.shizuku.privileged.api`, instala el complemento opcional Shizuku desde Ajustes → Complementos de compatibilidad. Inicia MonetSU, vuelve a abrir el cliente y confirma la autorización. El complemento facilita el reconocimiento del paquete, no ejecuta un segundo servidor. No puede coexistir con otro APK de la misma identidad

### Servicios ADB independientes

Las versiones compatibles de Scene (`com.omarea.vtools`) y Brevent (`me.piebridge.brevent`) requieren su propio servicio. Inicia MonetSU como Shell UID 2000, entra en Ajustes → Activación ADB e introduce su paquete, verifica el estado y detén el servicio desde la gestión de autorización cuando corresponda. Solo versiones compatibles verificadas por firma; no se activa cualquier paquete ni se ejecuta desde Root

## Funciones principales

- **Autorización y API:** permitir siempre, una vez o denegar, revocación múltiple, diagnósticos; protección biométrica o contraseña; API nativa, Binder y servicio de usuario; complementos Shizuku/Dhizuku
- **Inicio y estabilidad:** ADB inalámbrico/USB, Root, TCP local autorizado, recuperación al arrancar, guardián, Wi-Fi, modo offline, compatibilidad con rish antiguo, orientación para batería e inicio del fabricante
- **Gestión de apps:** congelación/restauración individual o por lotes con confirmación, permisos Android, firewall, activación ADB de clientes compatibles, gestión de propietarios y accesibilidad; los cambios dependen de permisos existentes
- **Herramientas:** módulos ADB ZIP con modos seguro, personalizado y acceso completo; acciones confirmadas, sin WebUI Shell ni tareas automáticas; terminal, logs, información del sistema, energía, NFC/NDEF normal, orientación de carga y ajustes nativos, hotspot de Android, automatización Intent y acceso a Super Monet
- **NFC:** usa API oficial en primer plano, no precisa ADB ni Root. Escribe únicamente etiquetas NDEF compatibles bajo control del usuario, previa confirmación y verificación; no clona ni rompe protección
- **Diseño:** Liquid Glass, HDR en Android 14+ con pantalla compatible, tema claro/oscuro, barra configurable, ajustes buscables y 12 idiomas de interfaz incluyendo árabe y uigur (RTL); gestor, servidor y API en módulos separados

## Funcionamiento y solución de problemas

Root tradicional funciona con UID 0; la reducción de Root inicia con una concesión válida, después cambia a UID/GID 2000 y comprueba que no quedan privilegios Root. SELinux y las restricciones de Android siguen vigentes

La compatibilidad Binder de Shizuku requiere una Provider protegida y autorización explícita en MonetSU. Dhizuku (desde 44.26.1224) es parcial: requiere que MonetSU ya sea propietario del dispositivo/perfil y administrador activo; solo los clientes autorizados pueden ocultar, suspender o restaurar aplicaciones elegibles. El complemento no concede propiedad por sí mismo

El modo offline prepara un ayudante local autorizado para la sesión de arranque actual; reiniciar o actualizar puede invalidarlo. Reintentos de recuperación limitados a tres, y detención manual pausa la recuperación. Comprueba conexión Binder, permisos, UID, Wi-Fi, depuración y aprobación Root; si falla, incluye diagnósticos anonimizados

<a name="monetsu-api-guide"></a>

## Guía para desarrolladores: autorización MonetSU

[Ejemplo compilable de cliente API nativa (Java)](examples/native-api-client/README.md)

La API cliente se mantiene en [api/](api), bajo MIT. Se requieren cuatro módulos: `aidl`, `shared`, `api` y `provider`. Las coordenadas Maven se han verificado mediante compilación local y un cliente independiente; úsalas de forma remota solo después de publicar y verificar las descargas de la versión oficial del SDK. Consulta la [guía del SDK nativo](sdk/native-api/README.md). Para usar el código fuente, fija una etiqueta de versión y conserva las licencias. Consulta la [guía completa con configuración Gradle, Manifest y código Java](README.en.md#developer-guide-monetsu-authorization) y el [ejemplo de Activity](docs/developer/MonetSUAuthorizationActivity.java)

| API | Propósito |
| --- | --- |
| `pingBinder()`, `getVersion()`, `getServerPatchVersion()`, `getUid()` | Conexión, versión e identidad |
| `addBinderReceivedListenerSticky()`, `addBinderDeadListener()` | Eventos de conexión y desconexión |
| `checkSelfPermission()`, `requestPermission()`, `shouldShowRequestPermissionRationale()`, `addRequestPermissionResultListener()` | Autorización y resultado |
| `bindUserService()`, `peekUserService()`, `unbindUserService()` | Servicio de usuario |
| `transactRemote()`, `MonetSUBinderWrapper`, `checkRemotePermission()` | Binder autorizado y comprobación de permisos |

Declara la identidad y Provider `${applicationId}.monetsu` de tu propia app según la guía, manteniendo la protección `android.permission.INTERACT_ACROSS_USERS_FULL`. Recibir Binder no concede autorización. Solicita permiso solo cuando el usuario lo decida; trata denegación, expiración, revocación y desconexión; nunca expongas operaciones privilegiadas sin protección. Recomendamos UserService frente a la antigua API `newProcess()`

## Uso

1. Instala y abre MonetSU; selecciona un método permitido. Si usas PC, copia el comando actual desde la app y ejecútalo en un ordenador autorizado
2. Sin Root, habilita depuración inalámbrica desde opciones de desarrollador y empareja como indica Android. Para inicio al arrancar se necesitan autorización previa, primer desbloqueo y condiciones de red
3. Comprueba nombre y paquete del cliente antes de otorgar permisos; la revocación detiene el cliente afectado y sus servicios remotos
4. Configura recuperación y batería desde Ajustes. Los fabricantes pueden impedir el inicio en segundo plano
5. Abre Super Monet desde herramientas avanzadas o consulta su [página de versiones](https://gitee.com/monetcarlos/super-monet-catalog/releases)
6. Exporta los archivos rish sin sobreescribirlos; la gestión de hotspot abre los ajustes nativos. Evita cargos por datos móviles desactivándolos antes de compartir Wi-Fi

## Registros

Vistas en directo, grabación y guardados; solo logs de MonetSU, servicio, inicio y recuperación. Filtros, búsqueda, instantáneas, exportación y borrado; conservación de 1, 3 o 7 días. La grabación se detiene al salir de la página, tras cinco minutos o al alcanzar el límite. Los registros de fallos pueden consultarse y exportarse localmente

## Compatibilidad

Se conservan contratos Binder, tipos, claves y Providers de Shizuku, pero la autorización es propia de MonetSU. Los clientes que comprueban firma original pueden presentar restricciones. Super Monet 2.2.23+ con MonetSU 27.0.2+ admite ambos servicios por separado; para otros clientes que solo soportan Shizuku se recomienda ejecutar un único servicio. La app tiene 12 idiomas de interfaz; español y portugués son idiomas adicionales de la documentación

## Compilación

JDK 21, Android SDK 36 y 37, Build Tools 36.0.0, NDK 29.0.14206865 y CMake 3.31.6. Define `ANDROID_HOME` o `sdk.dir` y ejecuta desde la raíz:

```sh
./gradlew :manager:assembleRelease
```

El APK sin firma queda en `manager/build/outputs/apk/release/`. Firma localmente con apksigner. Ejecuta `./gradlew :manager:assembleDebug` por separado. Para incluir el complemento oficial configura `MONETSU_SIGNING_STORE`, `MONETSU_SIGNING_PASSWORD` y `MONETSU_SIGNING_ALIAS` (por defecto `monetcarlos`); app y complementos requieren el mismo certificado

## Contribuciones

Puedes [crear un fork](https://github.com/monetcarlos2026/MonetSU/fork), probar cambios y enviar una [PR](https://github.com/monetcarlos2026/MonetSU/pulls) con resultados. No se publican APK oficiales automáticamente desde contribuciones externas

### Agradecimientos y referencias

Código y componentes: [Shizuku](https://github.com/RikkaApps/Shizuku), [Shizuku-API](https://github.com/RikkaApps/Shizuku-API), [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass), [Glasmio](https://github.com/NEORUAA/Glasmio), Super Monet, Kesu (Xavier-nai), [LumaGlass](third_party/lumaglass/README.md), [libxposed API](https://github.com/libxposed/api) / LSPosed

Ideas y diseño: Dhizuku, MT Manager, Xavierrr, PatrickAlex2019, Weishu, Shizuku Next, Shizuku Plus, Xhizuku, Stellar, OmniShizuku, Shevery, [Nightzuku](https://github.com/kerneldroid/Nightzuku), KernelSU, Ice Box, NFC Emulator, Dirty2ADB. El agradecimiento no significa que todos hayan aportado código o respalden MonetSU; consulta [NOTICE](NOTICE) y las licencias aplicables

## Fuentes y licencias

MonetSU es desarrollado y mantenido de forma independiente por MonetCarlos en el [repositorio oficial](https://github.com/monetcarlos2026/MonetSU), con API nativa de autorización, servicio y sistema de gestión propios. Nació del código abierto de [RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku/tree/b844bc491f1790c72328e1a8e5b2349f8978f0ea) y sigue evolucionando de forma independiente; incorpora una adaptación de [Shizuku-API](https://github.com/RikkaApps/Shizuku-API/tree/a27f6e4151ba7b39965ca47edb2bf0aeed7102e5) para la compatibilidad con clientes existentes y conserva los créditos originales.

La interfaz Liquid Glass integra componentes de código abierto de Super Monet 2.2.22, [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass), [Glasmio](https://github.com/NEORUAA/Glasmio), [Kesu (Xavier-nai)](https://github.com/Xavier-nai/MonetSU/tree/409f9a4) y [LumaGlass](third_party/lumaglass/README.md), junto con las implementaciones personalizadas de MonetSU. El proyecto principal usa [Apache-2.0](LICENSE), la API usa [MIT](api/LICENSE) y las dos bibliotecas LumaGlass y sus modificaciones usan [MIT](third_party/lumaglass/LICENSE-MIT.txt). Los demás componentes conservan sus licencias aplicables; consulta [NOTICE](NOTICE) para fuentes, versiones y licencias, y conserva los créditos al redistribuir código o APK

### Nombre y versiones derivadas

No utilices la marca, iconos o nombres confundibles con MonetSU sin autorización; las referencias descriptivas y de compatibilidad están permitidas conforme a las licencias. Conserva MonetCarlos, enlace original y avisos aplicables. La convención de contribución/build limita el primer segmento de versiones derivadas al máximo publicado (actualmente 60); consulta [AGENTS.md](AGENTS.md) y [política de versiones](gradle/version-policy.gradle). Es una convención de compilación y contribución de este repositorio, no una modificación de Apache-2.0, MIT u otras licencias de código abierto aplicables ni una restricción de los derechos que conceden

## Cita académica

Utiliza [CITATION.cff](CITATION.cff), autor MonetCarlos, versión o commit exacto y fecha de consulta

## Desarrollo y comunidad

[CONTRIBUTING](CONTRIBUTING.md) · [CODE_OF_CONDUCT](CODE_OF_CONDUCT.md) · [SUPPORT](SUPPORT.md) · [CHANGELOG](CHANGELOG.md) · [ARCHITECTURE](ARCHITECTURE.md) · [TESTING](TESTING.md)

## ⭐ Historial de estrellas

<a href="https://www.star-history.com/#monetcarlos2026/MonetSU&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date&amp;theme=dark">
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
    <img alt="MonetSU GitHub Star History" src="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
  </picture>
</a>
