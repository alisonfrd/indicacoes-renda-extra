# AGENTS.md

## Projeto
**Ton REX** — tela de Indicações de um app de parceiros: o parceiro acompanha as indicações que fez e quanto vai receber.
Kotlin Multiplatform + Compose Multiplatform (Android e iOS). Sem back-end: a fonte é um JSON local.

## Como trabalhamos (SDD)
1. Leia `docs/specs/00-product.md` e a spec da tarefa atual antes de escrever código.
2. Apresente um plano curto e espere aprovação.
3. Implemente somente o escopo da spec. O que estiver em "Fora do escopo" não entra.
4. Escreva os testes junto do código. Rode-os e mostre o resultado real.
5. Se a spec estiver ambígua ou errada, pare e pergunte. Não invente regra de negócio.
6. Não faça commit, push ou PR: isso é do humano.

## Estrutura
- `shared/`: todo o código compartilhado, incluindo a UI
- `androidApp/`, `iosApp/`: apenas pontos de entrada
- Pacotes em `shared/src/commonMain`:
  - `core/`: formatação de data e moeda por locale (`expect`/`actual`)
  - `designsystem/`: tema, cores, componentes genéricos
  - `feature/referrals/{domain,data,presentation,ui}`
  - `app/`: composição de dependências e navegação

## Regras de arquitetura
- Dependências: `ui -> presentation -> domain <- data`.
- `domain` é Kotlin puro: sem Compose, sem serialização, sem recursos.
- DTOs não saem de `data`.
- MVVM com fluxo unidirecional: `StateFlow<UiState>` imutável e eventos para o ViewModel.
- Composables não filtram, não agrupam e não somam.
- Injeção por construtor, composta manualmente em `app/`. Não adicionar framework de DI.
- Dinheiro em centavos (`Long`). Nunca `Double` fora do DTO.
- Tempo: `kotlin.time.Instant` e `kotlin.time.Clock`, injetado. Nunca ler o relógio do sistema no domínio.
- Fuso de negócio: `America/Sao_Paulo`, nunca o fuso do aparelho.

## Código
- Identificadores em inglês. Textos de tela em pt-BR, em `composeResources`.
- Sem `!!`. Estados modelados com `sealed interface`.
- Composables stateless recebem estado e callbacks.
- Não adicionar dependência sem justificar e pedir aprovação.
- Confirme APIs e versões na documentação oficial; não presuma.

## Testes
- `kotlin.test` e `kotlinx-coroutines-test` em `commonTest`.
- Fakes em vez de mocks.
- Nunca altere um valor esperado da spec para o teste passar.

## Comandos
- Build Android: `./gradlew :androidApp:assembleDebug`
- Testes Android (`shared`): `./gradlew :shared:testAndroidHostTest`
- Build do framework iOS (simulador arm64): `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64`
- Testes iOS (simulador arm64): `./gradlew :shared:iosSimulatorArm64Test`
- Testes de UI em Compose, instrumentados no Android (precisa de emulador/dispositivo conectado): `./gradlew :shared:connectedAndroidTest`
