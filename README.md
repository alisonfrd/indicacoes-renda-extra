# Indicações

Tela de **Indicações** de um app de parceiros: o parceiro acompanha as indicações que fez e quanto vai receber. Kotlin Multiplatform + Compose Multiplatform (Android e iOS), sem back-end — a fonte de dados é um JSON local empacotado no app.

## Capturas

| Android — lista | Android — detalhe | iOS — lista |
|---|---|---|
| ![Lista no Android](docs/screenshots/android-list.png) | ![Detalhe no Android](docs/screenshots/android-detail.png) | ![Lista no iOS](docs/screenshots/ios-list.png) |

## Como rodar

### Pré-requisitos

| Ferramenta | Versão usada neste projeto |
|---|---|
| JDK | 21 |
| Gradle | 9.9.3 (via wrapper, `./gradlew`) |
| Kotlin | 2.4.21 |
| Android Gradle Plugin | 9.3.1 |
| Compose Multiplatform | 1.13.0 |
| Xcode (para iOS) | 27.2 ou mais recente, com suporte a simulador iOS 18 |
| Android SDK | `compileSdk`/`targetSdk` 37, `minSdk` 24 |

Todas as versões de dependências ficam centralizadas em `gradle/libs.versions.toml`.

### Android

Configure o SDK do Android antes do primeiro build (o Android Studio faz isso sozinho; via linha de comando, exporte `ANDROID_HOME` ou crie um `local.properties` na raiz com `sdk.dir=/caminho/para/o/Android/sdk`).

```bash
./gradlew :androidApp:assembleDebug
```

Abra o projeto no Android Studio e rode a configuração `androidApp`, ou instale o APK gerado em `androidApp/build/outputs/apk/debug/` num emulador/dispositivo com API 24+.

### iOS

Abra `iosApp/iosApp.xcodeproj` no Xcode e rode no simulador (o passo de build do framework Kotlin roda automaticamente via build phase). Para só compilar o framework compartilhado:

```bash
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
```

### Testes

```bash
./gradlew :shared:testAndroidHostTest              # testes comuns + Android (JVM)
./gradlew :shared:iosSimulatorArm64Test             # testes comuns + iOS (simulador)
./gradlew :shared:connectedAndroidTest              # testes de UI em Compose, instrumentados (precisa de emulador/dispositivo conectado)
```

`connectedAndroidTest` precisa de um emulador ou dispositivo Android já conectado (`adb devices`) antes de rodar — os outros dois não.

## Arquitetura

```
ui ──depends on──▶ presentation ──depends on──▶ domain ◀──depends on── data
```

- **`core/`** — formatação de moeda e data (`expect`/`actual`: `java.text`/`java.time` no Android, `NSNumberFormatter`/`NSDateFormatter` no iOS), locale `pt-BR` explícito.
- **`designsystem/`** — tema, cores semânticas e componentes genéricos (chip, badge).
- **`feature/referrals/domain`** — Kotlin puro: `Referral`, `Money` (centavos), enums com `UNKNOWN`, filtros/agrupamento/resumo como funções puras. Sem Compose, sem serialização, sem recursos.
- **`feature/referrals/data`** — `ReferralDto` (`internal`, `kotlinx.serialization`) + mapeamento para o domínio + `JsonReferralRepository`, que lê o JSON via recursos do Compose Multiplatform.
- **`feature/referrals/presentation`** — `ReferralsViewModel` (AndroidX multiplataforma), `StateFlow<ReferralsUiState>` como única fonte de verdade, fluxo unidirecional.
- **`feature/referrals/ui`** — composables stateless (recebem estado e callbacks), nenhuma regra de negócio.
- **`app/`** — composição manual de dependências (sem framework de DI) e navegação tipada entre lista e detalhe.

**Por que essa separação:** manter `domain` sem dependências de plataforma permite testá-lo em qualquer lugar e trocar a fonte de dados (`data`) sem tocar em regra de negócio; `presentation` isola o estado de tela do framework de UI, então os composables (`ui`) só decidem *como* desenhar o que o ViewModel já calculou — nunca filtram, agrupam ou somam.

## Decisões de produto e premissas

- **Fuso de negócio:** `America/Sao_Paulo`, sempre explícito — nunca o fuso do aparelho. Data de exibição, agrupamento por dia e períodos (mês atual/anterior) usam esse fuso.
- **Data de referência:** o app de demonstração usa um relógio fixo em `2026-03-12T15:00:00Z` (injetado em `app/ReferralsViewModelFactory.kt`), porque os dados de exemplo são de fevereiro/março de 2026. Um app real injetaria `Clock.System`.
- **Regra do resumo:** o card de resumo acompanha o filtro de status selecionado — "Todos" soma apenas `VALID`; cada status específico soma só aquele status (tabela completa em `docs/specs/00-product.md`).
- **`amount`:** tratado como o valor que a indicação representa *para o parceiro* — não confirmamos com o time se é comissão ou valor de venda (ver "Perguntas para o time").
- **Status/canal/forma de pagamento desconhecidos:** viram `UNKNOWN` no domínio. Status desconhecido aparece como "Status desconhecido" e nunca entra em nenhum total.
- **Dados inválidos:** campo obrigatório ausente, data ou valor inválido fazem a carga falhar por completo (nunca mostramos total parcial).

## O que ficou de fora e por quê

Fora do escopo das specs (`docs/specs/`), não implementado:

- **Back-end, login, cache, intervalo de datas personalizado** — explicitamente fora do escopo do produto.
- **Botão de funil** — renderizado para fidelidade visual com a referência, mas sem ação: o comportamento nunca foi especificado.
- **Tema escuro** — fora do escopo.
- **Testes de UI automatizados no simulador iOS clicando em itens da lista** — os testes de UI em Compose no iOS usam `runComposeUiTest` (sem driver de toque real); a cobertura equivalente roda instrumentada no Android (`connectedAndroidTest`), que tem suporte real a toque via `ui-test-junit4`.

## Próximos passos sugeridos

- Definir e implementar o comportamento do botão de funil.
- Confirmar a premissa sobre `amount` e ajustar o texto da tela se for "valor da venda" em vez de "valor para o parceiro".
- Cache local para a fonte de dados, se o app deixar de ser 100% local.
- Tema escuro.
- Intervalo de datas personalizado como período de filtro.

## Perguntas para o time

- `amount` é a comissão do parceiro ou o valor total da venda?
- `America/Sao_Paulo` é mesmo o fuso oficial do negócio, ou varia por região do parceiro?
- O que o botão de funil deveria fazer?

## Uso de IA

Este projeto foi desenvolvido com o Claude Code (Anthropic), seguindo um fluxo de *spec-driven development*: cada branch correspondeu a uma spec em `docs/specs/`, com plano apresentado e aprovado antes da implementação, testes escritos junto do código e execução real (builds, testes automatizados, emulador Android e simulador iOS) antes de cada entrega.

<!--
TODO (humano): preencher esta seção antes de publicar o repositório, descrevendo
o que você revisou e corrigiu pessoalmente — por exemplo, decisões de design
visual, trade-offs de arquitetura, nomes/textos revisados, bugs encontrados
na revisão manual do diff, etc. Não invente por mim; a regra da spec é que
só o humano preenche esta parte.
-->
