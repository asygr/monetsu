<p align="center">
  <img src="manager/src/main/res/drawable-nodpi/ic_launcher.png" alt="MonetSU app icon" width="120" height="120">
</p>

<h1 align="center">MonetSU</h1>

<p align="center">
  <a href="README.md">简体中文</a> | <a href="README.zh-TW.md">繁體中文</a> | <a href="README.en.md">English</a> | <a href="README.bo.md">བོད་སྐད།</a> | <a href="README.tr.md">Türkçe</a> | <a href="README.ar.md">العربية</a><br>
  <a href="README.id.md">Bahasa Indonesia</a> | <a href="README.ru.md">Русский</a> | <a href="README.ja.md">日本語</a> | <a href="README.ko.md">한국어</a> | <a href="README.ug.md">ئۇيغۇرچە</a> | <a href="README.hi.md">हिन्दी</a><br>
  <strong>Português</strong> | <a href="README.es.md">Español</a>
</p>

<p align="center">
  <strong>MonetSU é um projeto Android de desenvolvimento, depuração e autorização com API nativa própria<br>
  Projeto gratuito de código aberto para desenvolvimento Android: API MonetSU, ADB/Root, início automático do serviço de autorização e reinício offline, compatibilidade Shizuku e Dhizuku, ferramentas avançadas e design Liquid Glass</strong>
</p>

<p align="center">
  <a href="https://github.com/monetcarlos2026/MonetSU"><img src="https://img.shields.io/static/v1?label=GitHub&amp;message=monetcarlos2026%2FMonetSU&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="GitHub · monetcarlos2026/MonetSU"></a>
  <a href="LICENSE"><img src="https://img.shields.io/static/v1?label=License&amp;message=Apache-2.0&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="License · Apache-2.0"></a>
  <a href="https://github.com/monetcarlos2026/MonetSU/releases"><img src="https://badgen.net/github/assets-dl/monetcarlos2026/MonetSU/total?label=GitHub%20Downloads&amp;color=1855a5&amp;labelColor=343e50&amp;cache=300" alt="Total GitHub release asset downloads"></a>
  <img src="https://img.shields.io/static/v1?label=Design%20Style&amp;message=Liquid%20Glass&amp;color=1855a5&amp;labelColor=343e50&amp;style=flat" alt="Design Style · Liquid Glass">
</p>

<p align="center">
  <a href="#compatibilidade"><img src="docs/badges/platform.svg" alt="Platform · Android"></a>
  <a href="#compatibilidade"><img src="docs/badges/android.svg" alt="Minimum supported Android version: Android 12 (API 31)"></a>
  <a href="#compatibilidade"><img src="docs/badges/api-level.svg" alt="Android API level 31 and later"></a>
  <a href="#compatibilidade"><img src="docs/badges/shizuku-api.svg" alt="Shizuku API 13.6 compatible"></a>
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
  <a href="https://github.com/monetcarlos2026/MonetSU/releases/latest">Baixar</a> · <a href="#monetsu-preview">Prévia</a> · <a href="#monetsu-comparison">Comparação</a> · <a href="#monetsu-startup-guide">Guia de início</a> · <a href="#monetsu-api-guide">API de desenvolvedor</a>
</p>

> **Aviso importante de segurança**
>
> MonetSU foi projetado e é recomendado exclusivamente para desenvolvedores desenvolverem, depurarem e testarem software em dispositivos e ambientes legalmente autorizados. O projeto não aprova nem incentiva outros usos; essa posição não modifica as licenças de código aberto aplicáveis
>
> Use apenas dispositivos próprios ou autorizados. ADB/Root, aplicativos e plugins de terceiros apresentam riscos. Examine cada solicitação e faça backup dos dados importantes. Consulte o [aviso de segurança](DISCLAIMER.md), a [política de segurança](SECURITY.md), [recomendações](docs/security-recommendations.md), [privacidade](PRIVACY.md), [auditoria aberta](SECURITY_AUDIT.md), [roteiro](ROADMAP.md), [verificação de versões](docs/release-verification.md) e [testes de compatibilidade](docs/compatibility-matrix.md)
>
> O projeto busca cumprir a legislação, requisitos de proteção de dados e políticas de distribuição aplicáveis em cada região, mas não declara aprovação em todas as plataformas. Contribuições documentadas são bem-vindas em [Issues](https://github.com/monetcarlos2026/MonetSU/issues) e [PR](https://github.com/monetcarlos2026/MonetSU/pulls)

## Visão geral

Projeto gratuito de código aberto para 2027, mantido por MonetCarlos. A primeira versão oficial [27.0.0](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.0.0) foi publicada em 21 de dezembro de 2026. Recomendamos a [versão mais recente](https://github.com/monetcarlos2026/MonetSU/releases/latest)

MonetSU é um gerenciador de autorização Android de manutenção e funcionamento independentes, centrado em sua [API nativa MonetSU](#monetsu-api-guide), com serviço e sistema de autorização próprios. A Shizuku API 13.6 é uma interface de compatibilidade para clientes existentes; não é necessário instalar o Shizuku para integrar ou executar o MonetSU de forma nativa. Também oferece compatibilidade parcial com Dhizuku.

O pacote é `com.monetcarlos.monetsu`, com suporte a Android 12 (API 31) ou posterior. Após iniciar o serviço com ADB ou Root autorizado, aplicativos aprovados pelo usuário podem acessar APIs permitidas pela identidade do serviço. Isso não concede Root automaticamente a outros apps

<a name="monetsu-preview"></a>

## Prévia da interface

![MonetSU 58.27.0101 · English-localized interface preview (translated text overlay)](docs/screenshots/monetsu-preview-58-en.png)

[Testes de compatibilidade 58.27.0101 e captura das configurações do emulador Android 12](docs/compatibility-matrix.md)

**60.27.0101** · O modo normal usa o Glasmio 0.1.8 e corrige o efeito de vidro preto em aparelhos vivo e iQOO. O modo de compatibilidade manual continua disponível. Escolha a barra superior e a animação de retorno, ajuste separadamente as cores de destaque, dos controles deslizantes e dos interruptores e consulte o diagnóstico se a inicialização falhar.

[Versão 60.27.0101](docs/startup-enhancements-preview.md) · [LumaGlass MIT](third_party/lumaglass/README.md) · [LSPosed](docs/lsposed-helper.md) · [Carregamento](docs/charging-tools.md)

## Identidade do projeto

MonetSU é um projeto Android de desenvolvimento, depuração e autorização mantido de forma independente, não apenas uma versão do Shizuku com outro nome ou aparência. Tem pacote, serviço, registros de autorização e [API nativa MonetSU](api/api/src/main/java/com/monetcarlos/monetsu/MonetSU.java) próprios. Shizuku e Dhizuku são camadas de compatibilidade, não instalações obrigatórias. O repositório é mantido fora da rede de forks do GitHub, preservando as licenças e os créditos [NOTICE](NOTICE) do código aberto Shizuku.

<a name="monetsu-system-requirements"></a>

## Requisitos do sistema

| Componente | Requisito |
| --- | --- |
| **Android** | Android 12 (API 31) no mínimo; Android 17 (API 37) ou posterior recomendado conforme compatibilidade real |
| **Arquiteturas CPU** | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| **Início do serviço** | Depuração sem fio autorizada, USB ADB pelo PC ou Root existente; não requer Shizuku separado |
| **Permissões** | Ferramentas privilegiadas exigem serviço MonetSU e autorização do usuário; NFC comum não requer ADB/Root |
| **Armazenamento** | APK oficial de cerca de 8.6 MB (60.27.0101); tamanho instalado varia por dispositivo, cache e plugins |
| **Opcional** | Pareamento assistido exige autorização explícita; HDR, NFC e carregamento dependem do dispositivo |

<a name="monetsu-comparison"></a>

## Comparação de gerenciadores de autorização e ferramentas avançadas

Recursos selecionados do MonetSU 58.27.0101 e da documentação pública em 2026-12-30; não é uma lista completa, classificação de desempenho ou teste em todos os dispositivos.

Esta tabela ajuda a escolher ferramentas conforme a necessidade; não classifica projetos, capacidade técnica, segurança nem desenvolvedores. Respeitamos as contribuições de todos os desenvolvedores e não incentivamos ataques ou comparações maliciosas. ✅ indica suporte verificado; ◐ suporte relacionado ou condicional; ✕ indica que a implementação integrada não foi encontrada no código e na documentação públicos analisados ou não se aplica, não uma ausência permanente. ★ destaca implementação ou integração própria do MonetSU, sem reivindicar exclusividade nem restringir implementações legais semelhantes. Envie um Issue com dados verificáveis em caso de erros, mudanças ou omissões.

Reinício offline significa reiniciar o serviço de autorização sem Wi-Fi na mesma sessão de inicialização, com autorização prévia e auxiliar ainda válido; não dispensa autorização após reiniciar o dispositivo. A recuperação automática depende das configurações, do sistema e do dispositivo e respeita a parada manual.

Os estilos Liquid Glass são referências visuais, não certificação da Apple, compatibilidade com iOS nem classificação de desempenho. Não encontrar um estilo específico equivalente não significa ausência de efeitos de vidro. A licença principal do repositório vem primeiro, seguida das licenças verificadas de API e componentes independentes; não é uma lista completa de dependências. Consulte as licenças e NOTICE de cada projeto.

| Recurso | [**MonetSU**](https://github.com/monetcarlos2026/MonetSU) | Shizuku | Shi\*\*ku N\*\*t | Xhi\*\*ku | Shi\*\*ku P\*\*s | St\*\*ar | Om\*\*Shi\*\*ku | Nig\*\*zuku | She\*\*ry | Shi\*\*kuX |
| --- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| Estilo Liquid Glass (referência visual) | **iOS 27.4** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | **iOS 26** |
| Instalação conjunta e uso independente com Shizuku original (ver nota) | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| [API nativa de autorização MonetSU](#monetsu-api-guide) (`com.monetcarlos.monetsu`) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Plugin externo Super Monet (integração oficial de ferramentas) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Interface Liquid Glass em tempo real do gerenciador | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✅ |
| Destaques HDR e fundos de opções (dispositivos compatíveis) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Idiomas de interface com localização completa | <img src="docs/badges/languages-monetsu.svg" alt="12" height="24"> | <img src="docs/badges/languages-shizuku.svg" alt="21" height="24"> | **7** | **1** | **1** | **2** | **1** | **5** | **1** | **1** |
| Depuração sem fio / USB ADB / Root | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Compatibilidade Shizuku API | **✅** | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| API própria de autorização além da original | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✅ | ✕ | ✅ | ✕ | ✅ |
| Plugin separado de compatibilidade do pacote Shizuku | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✅ |
| Dhizuku API / proprietário do dispositivo | **◐** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ |
| Início no boot / watchdog | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ◐ | ✅ | ✅ | ✅ |
| TCP local autorizado / início offline | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Reinício offline do serviço de autorização (mesma sessão de inicialização, autorização prévia) | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ |
| Pareamento no app + mDNS | **✅** | ✅ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| Pareamento assistido opcional | **✅** | ✕ | ✅ | ✕ | ✅ | ✕ | ✅ | ✅ | ✕ | ✅ |
| Redução Root → Shell | **✅** | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ | ◐ |
| Modo de compatibilidade rish legado | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ◐ |
| Módulos ADB ZIP | **✅** | ✕ | ✅ | ✅ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| Congelar / restaurar apps | **✅** | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✕ | ◐ | ✅ |
| Gerenciamento de permissões de apps | **✅** | ✕ | ✅ | ◐ | ✅ | ◐ | ✅ | ✕ | ✅ | ✅ |
| Firewall por app | **✅** | ✕ | ✅ | ✕ | ◐ | ✕ | ✅ | ✕ | ✅ | ✅ |
| Terminal integrado | **✅** | ✕ | ✅ | ✅ | ✅ | ✅ | ✅ | ✕ | ✅ | ✅ |
| Logs do sistema / diagnóstico | **✅** | ◐ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Intents de automação | **✅** | ✕ | ✅ | ✕ | ✅ | ◐ | ✅ | ✅ | ✅ | ✅ |
| Proteção biométrica de autorização | **✅ ★** | ✕ | ✅ | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ◐ |
| Caesar Mode: rotas offline autorizadas | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Leitura e gravação NFC/NDEF oficial | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Limite de carga / orientação bypass | **✅ ★** | ✕ | ✕ | ✕ | ◐ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Modo de início assistido LSPosed (LSP) (Root previamente autorizado) | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Ativação ADB independente Scene / Brevent | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✅ |
| Termux + rish UID 2000 | **✅ ★** | ◐ | ✕ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Restaurar padrões mantendo autorizações | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Atalhos de toque longo no launcher | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ◐ | ◐ | ✕ | ◐ | ✕ |
| Temas de ícone / atalho com foto personalizada | **✅ ★** | ✕ | ✕ | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ |
| Predefinições separadas de comandos Shell / ADB | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| Saída do terminal em tela cheia preservando sessão | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ◐ |
| Informações locais (kernel / SELinux / Seccomp) | **✅** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Energia (reinício / Recovery / Fastboot / desligar / apagar tela) | **✅ ★** | ✕ | ✅ | ✕ | ◐ | ✕ | ◐ | ✕ | ✕ | ◐ |
| Verificação de Wi-Fi/hotspot simultâneo e orientação | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ◐ | ✕ | ✕ | ✕ |
| Gerenciamento de acessibilidade / recuperação autorizada | **✅ ★** | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ✕ | ✅ | ◐ |
| Chave geral para desativar verificações de atualização | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ |
| Módulos ADB: seguro / personalizado / acesso completo | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Logs ao vivo / snapshots / falhas separados | **✅ ★** | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ | ◐ |
| Fallback Root para ADB sem fio autorizado | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ |
| Porta TCP fixa / aleatória opcional após autorização | **✅ ★** | ✕ | ◐ | ◐ | ◐ | ✅ | ◐ | ◐ | ◐ | ◐ |
| Tutorial de integração MonetSU API no app | **✅ ★** | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ | ✕ |
| Android CI | **✅** | ⚠ | ✅ | ◐ | ✅ | ◐ | ✅ | ✅ | ✅ | ⚠ |
| Security CodeQL | **✅** | ✕ | ✕ | ✕ | ✅ | ✕ | ✅ | ✕ | ✕ | ✕ |
| Android quality and supply chain | **✅** | ◐ | ◐ | ◐ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Verify official release APK | **✅** | ✕ | ◐ | ✕ | ◐ | ✕ | ◐ | ◐ | ◐ | ◐ |
| Licenças de código aberto (projeto principal / componentes independentes) | **Apache-2.0**<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT<br>LGPL-3.0 | MPL-2.0 | GPL-3.0<br>MIT<br>Apache-2.0 | Apache-2.0<br>MIT | Apache-2.0<br>MIT | Apache-2.0<br>MIT |

A comparação de CI usa as últimas execuções públicas relevantes concluídas do GitHub Actions no branch padrão e a configuração de cada projeto, em 2026-12-30 (horário de Brasília, BRT, UTC−3); commits e ambientes diferem. ✅ verificação aprovada; ◐ cobertura parcial, configuração sem aprovação equivalente confirmada ou etapas ignoradas; ⚠ última execução pública relevante falhou; ✕ fluxo público equivalente não encontrado, sem julgar qualidade ou segurança. A cobertura completa de qualidade e cadeia inclui Android Lint, SBOM resolvido e análise de segredos. Verificação do APK oficial significa baixar novamente o APK publicado e conferir assinatura, pacote e SHA-256, não apenas compilar, assinar ou testar pré-lançamentos.


Coexistência: MonetSU e Shizuku original têm registros de autorização separados; Super Monet 2.2.23+ se conecta aos dois. Não instale o original ao lado de um stub com mesmo pacote. ◐ indica coinstalação documentada, pacotes isolados ou correção de conflitos, sem verificar uso estável dos dois serviços. Depende do dispositivo e cliente.

Contagem de idiomas com 100% de cobertura dos recursos traduzíveis do módulo principal do gerenciador (idioma padrão incluso, chinês simplificado/tradicional separados, variantes regionais sem duplicar, marcas e valores internos excluídos). Traduções parciais e idiomas do README ficam de fora; não certifica qualidade nem testes em todos os dispositivos.

`v58.27.0101` · `b844bc4` · `32e79c1` · `6ee720e` · `7dc2289` · `bf1e06b` · `8eebdd2` · `10b2a46` · `b828865` · `b17f8c1` · 2026-12-30

✅ Suporte verificado · ◐ Implementação relacionada ou parcial verificada · ✕ Recurso integrado não encontrado no código e documentos públicos revisados, ou não aplicável/removido (não exclui versões futuras).

★ Implementação ou integração própria do MonetSU (não significa que outros projetos não ofereçam funções semelhantes nem altera licenças de código aberto)

MonetSU reúne API própria, dois plugins de compatibilidade, Caesar Mode, rish legado, NFC, ajustes de carregamento, ativação ADB independente, Termux, assistente LSPosed opcional e Liquid Glass. Carregamento oferece somente orientações e ajustes nativos; Caesar e LSPosed não concedem novos privilégios. [Detalhes](docs/startup-enhancements-preview.md)

<a name="monetsu-startup-guide"></a>

## Guia avançado de inicialização, autorização e terminal

- **Inicialização e recuperação:** início no boot e restauração da depuração sem fio com autorização prévia, desbloqueio e rede. Respeita desligamento manual, limita tentativas e não abre novas escutas TCP automaticamente. A reconexão inteligente pode ocorrer ao abrir o app; Caesar Mode (desativado por padrão) orienta caminhos offline previamente autorizados, Root existente, USB/OTG ou pareamento permitido pelo Android
- **Pareamento:** informe o código de seis dígitos e a porta de pareamento local, diferente da porta de conexão; mDNS descobre a porta quando disponível. Após dez segundos sem descoberta, informe a porta manualmente. Assistência por acessibilidade é opcional e lê uma vez o código visível do sistema, sem guardar ou compartilhar. Início automático após parear é opcional
- **TCP tradicional:** conecta apenas a porta local aberta e autorizada; TCP sem TLS pode ficar exposto à rede. Não procura portas em outros dispositivos nem ignora autorização. Em Huawei/Honor compatível com Android, use a porta autorizada; HarmonyOS nativo pode usar HDC. Início manual sem fio pode ativar uma porta fixa/aleatória se configurado explicitamente
- **Root e Shell:** modo Root requer aprovação do gerenciador Root do dispositivo. UID 0 é Root e UID 2000 é Shell. Redução opcional de privilégios remove capacidades Root, não as amplia
- **Terminal:** comandos Shell/ADB, até 50 comandos salvos localmente e executados com confirmação; não executados no boot. Exporta `rish` e `rish_monetsu.dex`. Termux 0.109+ exige ativação voluntária da integração de comandos externos e respectiva permissão; sessão UID 2000 requer serviço e autorização existentes. Consulte o [guia de terminal](docs/terminal-guide.md)
- **Ajuda e configurações:** cartão de primeiro uso dispensável, pesquisa, verificação de atualizações desativável e restauração de preferências sem remover chaves ADB, autorizações, plugins, logs, comandos nem serviço ativo

[Inicialização e recuperação](docs/startup-recovery.md) · [Histórico de mudanças](CHANGELOG.md) · [Ajuda](SUPPORT.md)

As atualizações não serão frequentes: prioritariamente por feedback, sugestões ou manutenção de segurança. Inclua versão, dispositivo, passos, capturas, gravações e logs anonimizados nos relatórios

## Aplicativos com requisitos especiais

### Clientes exclusivos do Shizuku

Se um app verificar `moe.shizuku.privileged.api`, instale o plugin opcional Shizuku em Configurações → Plugins de compatibilidade. Inicie MonetSU, reabra o cliente e confirme a autorização. O plugin reconhece o pacote, não executa um segundo servidor. Não pode coexistir com outro APK da mesma identidade

### Serviços ADB independentes

Versões compatíveis do Scene (`com.omarea.vtools`) e Brevent (`me.piebridge.brevent`) exigem serviço próprio. Inicie MonetSU como Shell UID 2000, abra Configurações → Ativação ADB e informe o pacote; confira o estado e encerre o serviço pelo gerenciamento de autorização quando necessário. Apenas versões compatíveis verificadas por assinatura; não ativa qualquer pacote nem executa em modo Root

## Principais recursos

- **Autorização e API:** permitir sempre, uma vez ou negar, revogação em lote, diagnósticos; proteção biométrica ou senha; API nativa, Binder e serviço de usuário; plugins Shizuku/Dhizuku
- **Inicialização e estabilidade:** ADB sem fio/USB, Root, TCP local autorizado, recuperação no boot, watchdog, Wi-Fi, modo offline, rish legado, orientação para bateria e inicialização do fabricante
- **Gerenciamento de apps:** congelar/restaurar individualmente ou em lote mediante confirmação, permissões Android, firewall, ativação ADB de clientes compatíveis, gerenciamento de proprietário e acessibilidade; mudanças dependem das permissões existentes
- **Ferramentas:** módulos ADB ZIP com modos seguro, personalizado e acesso completo; ações confirmadas, sem WebUI Shell ou tarefas automáticas; terminal, logs, informações do sistema, energia, NFC/NDEF normal, orientações e ajustes nativos de carga, hotspot Android, automação Intent e acesso ao Super Monet
- **NFC:** usa API oficial em primeiro plano, sem ADB ou Root. Grava apenas etiquetas NDEF compatíveis sob controle do usuário, após confirmação e verificação, sem clonar nem quebrar proteção
- **Design:** Liquid Glass, HDR no Android 14+ com tela compatível, temas claro/escuro, barra configurável, pesquisa e 12 idiomas de interface incluindo árabe e uigur (RTL); gerenciador, servidor e API em módulos separados

## Funcionamento e solução de problemas

Root normal usa UID 0; a redução de privilégios inicia mediante concessão Root válida, muda para UID/GID 2000 e verifica ausência de capacidades Root. SELinux e restrições do Android continuam vigentes

A compatibilidade Binder do Shizuku exige Provider protegida e autorização explícita no MonetSU. Dhizuku (desde 44.26.1224) é parcial: exige MonetSU já como proprietário do dispositivo/perfil e administrador ativo; apenas clientes autorizados podem ocultar, suspender ou restaurar apps elegíveis. O plugin não concede propriedade por si

Modo offline prepara um auxiliar local autorizado para a sessão de boot atual; reiniciar ou atualizar pode invalidá-lo. Recuperação limitada a três tentativas, e desligamento manual pausa recuperação. Verifique Binder, permissões, UID, Wi-Fi, depuração e aprovação Root; inclua diagnósticos anonimizados se houver falha

<a name="monetsu-api-guide"></a>

## Guia para desenvolvedores: autorização MonetSU

[Exemplo compilável de cliente da API nativa (Java)](examples/native-api-client/README.md)

API cliente em [api/](api), sob MIT. São quatro módulos necessários: `aidl`, `shared`, `api` e `provider`. As coordenadas Maven foram verificadas por compilação local e um cliente independente; use-as remotamente apenas depois da publicação oficial da versão do SDK e da verificação dos downloads. Consulte o [guia do SDK nativo](sdk/native-api/README.md). Para usar o código-fonte, fixe uma tag de versão e mantenha as licenças. Consulte o [guia completo com Gradle, Manifest e Java](README.en.md#developer-guide-monetsu-authorization) e o [exemplo de Activity](docs/developer/MonetSUAuthorizationActivity.java)

| API | Finalidade |
| --- | --- |
| `pingBinder()`, `getVersion()`, `getServerPatchVersion()`, `getUid()` | Conexão, versão e identidade |
| `addBinderReceivedListenerSticky()`, `addBinderDeadListener()` | Eventos de conexão e desconexão |
| `checkSelfPermission()`, `requestPermission()`, `shouldShowRequestPermissionRationale()`, `addRequestPermissionResultListener()` | Autorização e resultado |
| `bindUserService()`, `peekUserService()`, `unbindUserService()` | Serviço de usuário |
| `transactRemote()`, `MonetSUBinderWrapper`, `checkRemotePermission()` | Binder autorizado e verificação de permissões |

Declare a identidade e Provider `${applicationId}.monetsu` do seu próprio app conforme o guia, preservando `android.permission.INTERACT_ACROSS_USERS_FULL`. Receber Binder não significa autorização. Solicite somente por ação do usuário; trate recusa, expiração, revogação e desconexão; não exponha operações privilegiadas sem proteção. Prefira UserService à API antiga `newProcess()`

## Uso

1. Instale e abra MonetSU; escolha um método permitido. Para PC, copie o comando atual do app e execute em computador autorizado
2. Sem Root, habilite depuração sem fio nas opções de desenvolvedor e faça o pareamento indicado pelo Android. Início no boot requer autorização existente, primeiro desbloqueio e condições de rede
3. Confirme nome e pacote do cliente antes de conceder acesso. Revogar autorização encerra o cliente afetado e seus serviços remotos
4. Configure recuperação e bateria em Configurações. Restrições dos fabricantes podem impedir início em segundo plano
5. Abra Super Monet nas ferramentas avançadas ou visite sua [página de versões](https://gitee.com/monetcarlos/super-monet-catalog/releases)
6. Exporte rish sem sobrescrever arquivos; compartilhamento hotspot abre ajustes nativos. Evite custos de dados móveis desligando-os antes de compartilhar Wi-Fi

## Logs

Visualizações ao vivo, gravação e salvos; somente logs do MonetSU, serviço, inicialização e recuperação. Pesquisa, filtros, snapshots, exportação e limpeza; retenção de 1, 3 ou 7 dias. A gravação encerra ao sair da página, após cinco minutos ou no limite de capacidade. Logs de falha podem ser consultados e exportados localmente

## Compatibilidade

Preserva contratos Binder, tipos, chaves e Providers Shizuku, com autorização própria do MonetSU. Clientes que verificam a assinatura original podem ter restrições. Super Monet 2.2.23+ com MonetSU 27.0.2+ permite ambos os serviços com autorização separada; outros clientes que só suportam Shizuku devem preferir um serviço único. O app tem 12 idiomas de interface; português e espanhol são idiomas adicionais da documentação

## Compilação

JDK 21, Android SDK 36 e 37, Build Tools 36.0.0, NDK 29.0.14206865 e CMake 3.31.6. Defina `ANDROID_HOME` ou `sdk.dir` e execute na raiz:

```sh
./gradlew :manager:assembleRelease
```

APK não assinado em `manager/build/outputs/apk/release/`. Assine localmente com apksigner. Execute `./gradlew :manager:assembleDebug` separadamente. Para incluir plugin oficial, configure `MONETSU_SIGNING_STORE`, `MONETSU_SIGNING_PASSWORD` e `MONETSU_SIGNING_ALIAS` (padrão `monetcarlos`); app e plugins devem usar o mesmo certificado

## Contribuições

Crie um [fork](https://github.com/monetcarlos2026/MonetSU/fork), teste alterações e envie um [PR](https://github.com/monetcarlos2026/MonetSU/pulls) com resultados. APKs oficiais não são publicados automaticamente por contribuições externas

### Agradecimentos e referências

Código e componentes: [Shizuku](https://github.com/RikkaApps/Shizuku), [Shizuku-API](https://github.com/RikkaApps/Shizuku-API), [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass), [Glasmio](https://github.com/NEORUAA/Glasmio), Super Monet, Kesu (Xavier-nai), [LumaGlass](third_party/lumaglass/README.md), [libxposed API](https://github.com/libxposed/api) / LSPosed

Ideias e design: Dhizuku, MT Manager, Xavierrr, PatrickAlex2019, Weishu, Shizuku Next, Shizuku Plus, Xhizuku, Stellar, OmniShizuku, Shevery, [Nightzuku](https://github.com/kerneldroid/Nightzuku), KernelSU, Ice Box, NFC Emulator, Dirty2ADB. Agradecer não implica contribuição de código nem endosso; veja [NOTICE](NOTICE) e respectivas licenças

## Fontes e licenciamento

MonetSU é desenvolvido e mantido de forma independente por MonetCarlos no [repositório oficial](https://github.com/monetcarlos2026/MonetSU), com API nativa de autorização, serviço e sistema de gerenciamento próprios. Originou-se do código aberto de [RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku/tree/b844bc491f1790c72328e1a8e5b2349f8978f0ea) e continua evoluindo de forma independente, incorporando uma adaptação de [Shizuku-API](https://github.com/RikkaApps/Shizuku-API/tree/a27f6e4151ba7b39965ca47edb2bf0aeed7102e5) para compatibilidade com clientes existentes e preservando os créditos originais.

A interface Liquid Glass integra componentes de código aberto do Super Monet 2.2.22, [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass), [Glasmio](https://github.com/NEORUAA/Glasmio), [Kesu (Xavier-nai)](https://github.com/Xavier-nai/MonetSU/tree/409f9a4) e [LumaGlass](third_party/lumaglass/README.md), além das implementações personalizadas do MonetSU. O projeto principal usa [Apache-2.0](LICENSE), a API usa [MIT](api/LICENSE) e as duas bibliotecas LumaGlass e suas alterações usam [MIT](third_party/lumaglass/LICENSE-MIT.txt). Os demais componentes mantêm suas licenças aplicáveis; consulte [NOTICE](NOTICE) para fontes, versões e licenças e preserve os créditos ao redistribuir o código ou APK

### Nome e versões derivadas

Não use marca, ícones ou nomes confundíveis com MonetSU sem autorização; referências descritivas e de compatibilidade são permitidas pelas licenças. Preserve MonetCarlos, link original e avisos aplicáveis. A convenção de contribuição/build limita o primeiro segmento de versões derivadas ao teto publicado (atualmente 60); consulte [AGENTS.md](AGENTS.md) e [política de versões](gradle/version-policy.gradle). Trata-se de uma convenção de build e contribuição deste repositório, não de uma alteração da Apache-2.0, MIT ou de outras licenças de código aberto aplicáveis, nem de uma restrição dos direitos que elas concedem

## Citação acadêmica

Use [CITATION.cff](CITATION.cff), autor MonetCarlos, versão ou commit exato e data de acesso

## Desenvolvimento e comunidade

[CONTRIBUTING](CONTRIBUTING.md) · [CODE_OF_CONDUCT](CODE_OF_CONDUCT.md) · [SUPPORT](SUPPORT.md) · [CHANGELOG](CHANGELOG.md) · [ARCHITECTURE](ARCHITECTURE.md) · [TESTING](TESTING.md)

## ⭐ Histórico de estrelas

<a href="https://www.star-history.com/#monetcarlos2026/MonetSU&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date&amp;theme=dark">
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
    <img alt="MonetSU GitHub Star History" src="https://api.star-history.com/svg?repos=monetcarlos2026/MonetSU&amp;type=Date">
  </picture>
</a>
