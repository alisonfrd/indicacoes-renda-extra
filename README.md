# Ton REX — Indicações

Tela de **Indicações** de um app de parceiros: o parceiro acompanha as indicações que fez e quanto vai receber. Kotlin Multiplatform + Compose Multiplatform (Android e iOS), sem back-end — a fonte de dados é um JSON local empacotado no app.

> **Ton REX** é o nome do app; **Indicações** é a tela entregue neste desafio.

## Capturas

| Android — lista | Android — detalhe | iOS — lista |
|---|---|---|
| ![Lista no Android](docs/screenshots/android-list.png) | ![Detalhe no Android](docs/screenshots/android-detail.png) | ![Lista no iOS](docs/screenshots/ios-list.png) |

| Android — filtro de período | Android — filtro sem resultado |
|---|---|
| ![Filtro de período no Android](docs/screenshots/android-period-sheet.png) | ![Sem resultado no Android](docs/screenshots/android-no-results.png) |

> Capturas do app rodando, sem ajuste de relógio: é o que você vê ao clonar e rodar hoje.

## Como rodar

### Pré-requisitos

| Ferramenta | Versão usada neste projeto |
|---|---|
| JDK | 21 |
| Gradle | 9.9.3 (via wrapper, `./gradlew`) |
| Kotlin | 2.4.21 |
| Android Gradle Plugin | 9.3.1 |
| Compose Multiplatform | 1.13.0 |
| Xcode (para iOS) | 27.2 |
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
./gradlew :shared:iosSimulatorArm64Test            # testes comuns + iOS (simulador)
./gradlew :shared:connectedAndroidTest             # testes de UI em Compose, instrumentados
```

`connectedAndroidTest` precisa de um emulador ou dispositivo Android já conectado (`adb devices`) antes de rodar — os outros dois não.

## Arquitetura

### Regra de dependência

```
ui ──▶ presentation ──▶ domain ◀── data
```

`domain` é o centro e não depende de ninguém. As setas são a **única** direção permitida: `data`
conhece `domain` (implementa suas interfaces), nunca o contrário; `ui` nunca fala com `data`.

### Estrutura de pastas

```
shared/src/commonMain/kotlin/org/example/project/
│
├── core/                        Formatação dependente de plataforma (expect/actual)
│   ├── DateFormatter.kt         Interface + locale pt-BR; actual em java.time / NSDateFormatter
│   └── MoneyFormatter.kt        Interface + locale pt-BR; actual em java.text / NSNumberFormatter
│
├── designsystem/                Tema e componentes genéricos, sem regra de negócio
│   ├── Color.kt                 Cores semânticas (válida, pendente, em análise, estornada)
│   ├── Typography.kt            Escala tipográfica (Inter)
│   ├── Spacing.kt               Escala de espaçamento (xs…xl)
│   ├── Theme.kt                 ReferralsTheme
│   └── Badge.kt / Card.kt / Chip.kt
│
├── feature/referrals/
│   │
│   ├── domain/                  Kotlin puro: sem Compose, sem serialização, sem recursos
│   │   ├── Referral.kt          Entidade
│   │   ├── Money.kt             Dinheiro em centavos (Long) — nunca Double
│   │   ├── ReferralStatus.kt    Enums com UNKNOWN para dado inesperado
│   │   ├── Channel.kt / PaymentMethod.kt
│   │   ├── PeriodFilter.kt      sealed interface: CurrentMonth, PreviousMonth, All, Custom
│   │   ├── ReferralFilter.kt    Período + status
│   │   ├── ReferralFiltering.kt Funções puras: filtrar, agrupar por dia, resumir
│   │   ├── ReferralDayGroup.kt / ReferralSummary.kt
│   │   ├── ReferralRepository.kt        Interface (a implementação mora em data/)
│   │   └── ReferralLoadException.kt
│   │
│   ├── data/                    Fonte de dados; DTOs não saem daqui
│   │   ├── ReferralDto.kt       internal, kotlinx.serialization
│   │   ├── ReferralMapper.kt    DTO -> domínio, com arredondamento para centavos
│   │   ├── JsonReferralRepository.kt    Lê o JSON via composeResources
│   │   ├── DelayedReferralRepository.kt Decorator de latência simulada (mock)
│   │   └── ReferralRepositoryFactory.kt
│   │
│   ├── presentation/            Estado de tela; sem Compose UI, sem recursos
│   │   ├── ReferralsUiState.kt  sealed interface: Loading, Error, Empty, Content
│   │   └── ReferralsViewModel.kt        StateFlow como fonte única da verdade
│   │
│   └── ui/                      Composables stateless (estado entra, callback sai)
│       ├── ReferralsRoute.kt            Liga ViewModel -> tela
│       ├── ReferralsScreen.kt           Distribui entre os 5 estados
│       ├── ReferralListItem.kt / SummaryCard.kt / DayHeader.kt
│       ├── FilterChipsRow.kt / FilterOptionRow.kt
│       ├── PeriodBottomSheet.kt / StatusBottomSheet.kt
│       ├── ReferralDetailRoute.kt / ReferralDetailScreen.kt
│       ├── ReferralPresentation.kt      Enum do domínio -> texto/cor/ícone
│       ├── Formatters.kt
│       └── ReferralsScreenPreviews.kt
│
└── app/                         Composição e navegação
    ├── ReferralsViewModelFactory.kt     DI manual: repositório + Clock + fuso
    ├── ReferralsDestinations.kt         Rotas tipadas (@Serializable)
    └── ReferralsNavHost.kt              NavHost: lista -> detalhe
```

`androidApp/` e `iosApp/` são só pontos de entrada: criam a janela e chamam `ReferralsNavHost`.
Toda a UI é compartilhada.

### Por que cada fronteira existe

| Fronteira | O que ela compra |
|---|---|
| `domain` sem dependência de plataforma | As regras (fuso, período, resumo) rodam em teste de JVM e de iOS sem emulador. Trocar o JSON por uma API não toca em nenhuma regra. |
| DTOs confinados em `data` | O formato do back-end pode mudar sem vazar para a tela. O mapper é o único ponto que conhece os dois lados. |
| `presentation` sem Compose | O estado da tela é testável sem renderizar nada — 11 testes de ViewModel rodam em milissegundos. |
| Composables stateless | Eles não filtram, não agrupam e não somam: só desenham o que o ViewModel já calculou. Isso mantém regra de negócio fora de código que só roda com UI na tela. |
| DI manual em `app/` | Uma dependência nova é visível numa única linha. Sem framework, sem grafo mágico, sem processamento de anotação no build. |

### Fluxo de dados

```
JSON local
   │  JsonReferralRepository (suspend)
   ▼
DelayedReferralRepository  ── latência simulada de 600ms (mock) ┐
   │                                                            │
   ▼                                                            │
ReferralsViewModel                                              │
   │  combine(loadResult, filter, valuesHidden, refreshing)     │
   ▼                                                            │
StateFlow<ReferralsUiState>  ──▶  ReferralsScreen  ──▶  eventos ┘
```

Filtrar **não** recarrega os dados: o filtro é só mais uma entrada do `combine`, e as funções puras
de `domain` recalculam lista e resumo juntos. Só `retry()` e `refresh()` chamam o repositório.

### Estados da tela

| Estado | Quando | O que mostra |
|---|---|---|
| `Loading` | Carga inicial | Indicador circular |
| `Error` | Falha na carga | Mensagem + "Tentar novamente" |
| `Empty` | A fonte não tem nenhuma indicação | Ilustração + mensagem |
| Sem resultado | Há dados, mas o filtro não retorna nada | Ilustração + "Limpar filtros", mantendo os chips |
| `Content` | Caso normal | Resumo + lista agrupada por dia |
| Atualizando | Pull-to-refresh | A lista **continua visível**, só o indicador do gesto aparece |

"Sem resultado" não é um estado do `sealed interface`: é um `Content` com `dayGroups` vazio. Isso
é intencional — os chips precisam continuar na tela para o usuário desfazer o filtro.

## Decisões de produto e premissas

- **Fuso de negócio:** `America/Sao_Paulo`, sempre explícito — nunca o fuso do aparelho. Data de exibição, agrupamento por dia e períodos usam esse fuso. Há um teste que roda com o fuso do sistema alterado para garantir isso.
- **Data de referência:** o app injeta `Clock.System` — "hoje" é a data real do aparelho, não uma data fixa de demonstração. Os testes usam relógio fixo para determinismo.
- **Filtro padrão "Todo o período":** o JSON de exemplo só tem indicações de fev/mar 2026, então com relógio real um padrão de "Mês atual" abriria o app no estado "sem resultado" — correto pela regra, mas uma primeira tela ruim para quem só quer ver a feature. O padrão abre mostrando os 40 itens; "Mês atual" e "Mês anterior" continuam a um toque. Num app com dados do mês corrente, "Mês atual" seria o padrão natural.
- **Latência simulada:** a leitura de um JSON local é instantânea, e os estados de carregando/atualizando passariam despercebidos. `app/` envolve o repositório num decorator que atrasa 600ms — o bastante para o estado aparecer, pouco o suficiente para não irritar. É um mock para demonstrar os estados de tela, e sai removendo uma linha quando houver back-end.
- **Regra do resumo:** o card acompanha o filtro de status — "Todos" soma apenas `VALID`; cada status específico soma só aquele status (tabela completa em `docs/specs/00-product.md`).
- **`amount`:** tratado como o valor que a indicação representa *para o parceiro* — não confirmamos com o time se é comissão ou valor de venda.
- **Dinheiro em centavos (`Long`):** `Double` só existe no DTO. A conversão com arredondamento acontece uma vez, no mapper.
- **Status/canal/forma de pagamento desconhecidos:** viram `UNKNOWN`. Status desconhecido aparece como "Status desconhecido" e nunca entra em total.
- **Dados inválidos:** campo obrigatório ausente, data ou valor inválido fazem a carga falhar por completo — nunca mostramos total parcial.
- **Botão de funil:** limpa os filtros, e fica desabilitado quando já estão no padrão, para não ser um botão sem efeito. O comportamento não vinha especificado; a decisão está registrada na regra 10 de `docs/specs/00-product.md`.

## Acessibilidade

- Cada item da lista é um nó único para o leitor de tela (`mergeDescendants`), com rótulo que junta nome, produto, canal, forma de pagamento, valor e status, e `Role.Button`.
- Valores ocultos são anunciados como "valor oculto", não como a máscara `R$ ••••`.
- Ícones decorativos têm `contentDescription = null`; ícones acionáveis têm rótulo próprio ("Limpar filtros", "Mostrar valores", "Voltar").
- Alvos de toque de 48dp: os botões de ícone são 48dp explícitos e o item da lista tem `heightIn(min = 48.dp)`. Os chips de filtro têm 40dp visuais, mas o `Surface` clicável do Material3 aplica `minimumInteractiveComponentSize()` e expande o alvo para 48dp.
- Cor nunca é o único portador de informação: todo status tem texto junto do selo colorido.

## Testes

| Suíte | Onde | O que cobre |
|---|---|---|
| Domínio | `commonTest` | 16 testes de filtro, agrupamento e resumo: períodos, virada de ano, intervalo personalizado inclusivo, as 3 fronteiras de fuso do JSON, listas vazias |
| Dinheiro | `commonTest` | Arredondamento e formatação em centavos |
| Dados | `commonTest` | 7 testes do repositório: JSON válido, campo ausente, valor/data inválidos, enum desconhecido |
| Estado | `commonTest` | 11 testes do ViewModel: transições, filtro sem recarregar, refresh, falha no refresh preservando conteúdo |
| Fuso do sistema | `androidHostTest` | Garante que mudar o fuso do aparelho não muda o agrupamento |
| UI (Android) | `androidDeviceTest` | 6 testes instrumentados: lista, erro, sem resultado, vazio, pull-to-refresh |
| UI (iOS) | `iosTest` | 3 testes com `runComposeUiTest` |

## O que foi além do pedido

O enunciado pede a tela de Indicações com filtro por status e período, e avisa que *"uma solução
simples e bem decidida vale mais que uma completa e polida"*. Levei isso a sério — nada aqui
entrou por inércia. Mas quatro coisas passaram do escopo mínimo, e acho justo dizer quais são e o
que cada uma custou:

| O que | Por que entrou | O que custou |
|---|---|---|
| **Tela de detalhe + navegação** | "Navegação" está entre os pontos avaliados, e sem uma segunda tela não haveria o que navegar. A seta no item da lista, que veio do layout de referência, precisava levar a algum lugar. | Uma tela e um `NavHost`. O ViewModel é compartilhado entre lista e detalhe via back stack, então não há recarga nem segunda fonte de verdade. |
| **Período personalizado** | Com dados de só dois meses, os três presets cobrem quase tudo; um intervalo livre é o que torna o filtro de período realmente útil. | O maior custo da lista, e carrega um **débito conhecido** (padding do `DateRangePicker`, abaixo). Se fosse para cortar uma coisa, seria esta. |
| **Pull-to-refresh** | Os estados de carregando e erro já existiam, mas nada no app permitia recarregar sem matar o processo. É o gesto que o usuário tenta por instinto. | Um `isRefreshing` no estado e uma decisão de produto: falha no refresh preserva a lista em vez de jogar o usuário na tela de erro. |
| **Latência simulada (600ms)** | Com JSON local a leitura é instantânea e os estados de carregando/atualizando ficariam invisíveis — modelados no código, invisíveis na demonstração. | Um decorator de 22 linhas em `data/`, isolado e removível numa linha. Não toca em domínio nem em ViewModel. |

Fora da lista, mas vale dizer: o **nome e o ícone (Ton REX)** são identidade visual, não
funcionalidade — não disputam espaço com o que foi avaliado.

## O que ficou de fora e por quê

- **Back-end, login, cache, tema escuro** — fora do escopo do produto (`docs/specs/00-product.md`).
- **Padding lateral no seletor de intervalo personalizado** — débito conhecido, não disfarçado. O `DateRangePicker` do Material3 crava 360dp de largura mínima interna, que é exatamente a largura da tela em aparelhos de 360dp (o que usei para testar). Não há folga para margem sem empurrar o componente abaixo do mínimo da biblioteca. Tentei padding externo, escala e um diálogo próprio; nenhum resolveu sem efeito colateral pior. A saída real é um seletor próprio, que não cabia no tempo.
- **Testes de UI no iOS com toque real** — `runComposeUiTest` não tem driver de toque. A cobertura equivalente roda instrumentada no Android, com `ui-test-junit4` e toque de verdade.
- **Ícone monocromático do Android 13 e variantes dark/tinted do iOS** — fora do escopo da spec de identidade (`docs/specs/08-branding.md`).

## Próximos passos sugeridos

- Resolver o padding do `DateRangePicker` (provavelmente com um seletor próprio).
- Confirmar a premissa sobre `amount` e ajustar o texto da tela se for "valor da venda".
- Cache local, quando a fonte deixar de ser 100% local.
- Tema escuro — o design system já está em cores semânticas, então o custo é baixo.

## Uso de IA

Este projeto foi construído **IA-first**, com o [Claude Code](https://claude.com/claude-code)
(Anthropic) como executor e eu no papel de quem define o escopo, aprova e revisa. O método foi
*spec-driven development* (SDD): **a spec vem antes do código, sempre**.

### O fluxo, na prática

1. **Spec primeiro.** Cada fatia do trabalho virou um arquivo em `docs/specs/`, numerado e com
   escopo, regras, o que está fora e critérios de aceite. `00-product.md` concentra as regras de
   negócio e vale para todas as outras.
2. **Plano antes da implementação.** Antes de escrever código, a IA apresenta um plano curto e
   espera aprovação. Quando a spec estava ambígua ou errada, a regra era **parar e perguntar**, não
   inventar regra de negócio.
3. **Implementação restrita ao escopo.** O que está em "Fora do escopo" não entra, mesmo que seja
   fácil.
4. **Testes junto do código, com resultado real.** Nada de "deve funcionar": cada entrega mostra a
   saída real de `./gradlew`. Valor esperado de spec nunca é alterado para o teste passar.
5. **Verificação no app de verdade.** Build e teste passando não encerram a tarefa — as mudanças
   visuais foram conferidas rodando o app em aparelho Android e no simulador iOS, com captura de
   tela. Isso pegou coisas que o compilador não pega (ver abaixo).
6. **Spec atualizada junto.** Quando uma decisão mudou o produto (pull-to-refresh, latência
   simulada, comportamento do funil), a spec foi atualizada no mesmo commit — a spec é documento
   vivo, não arqueologia.
7. **Commits só por decisão humana.** A IA não faz commit, push ou PR por conta própria.

### Onde o fluxo se provou

Alguns exemplos concretos de atrito produtivo, todos registrados no histórico de commits:

- **O relógio fixo.** A primeira versão injetava uma data fixa em 2026 para casar com os dados de
  exemplo. Isso mascarava o estado "sem resultado" e divergia do aparelho. Trocamos por
  `Clock.System` e, mais tarde, trocamos o filtro padrão para "Todo o período" para que o app abra mostrando dados. A regra 2 da spec explica por que "Mês atual" vazio é o
  comportamento correto (`3125aa3`).
- **O calendário colado na borda.** Três tentativas de adicionar padding falharam antes de a causa
  real aparecer: o `DateRangePicker` do Material3 crava 360dp de largura mínima, exatamente a
  largura da tela do aparelho de teste. Está documentado como pendência em vez de escondido.
- **O teste de pull-to-refresh.** O `swipeDown()` padrão do Compose não cruzava o limiar do gesto e
  o teste passava falso-negativo por timeout. Trocado por um arrasto em passos, com o porquê
  comentado no código para ninguém "simplificar" de volta.
- **A spec desatualizada.** Duas funcionalidades já implementadas continuavam listadas como "fora
  do escopo". Em vez de só apagar a linha, o comportamento do funil virou regra documentada
  (`02a1be2`).

### O que a IA não decidiu

Direção visual (o layout de referência, o logo, a identidade **Ton REX**), prioridade do que
construir, e o aceite de cada entrega. Escolhas de produto com mais de um caminho razoável — o que
fazer quando o refresh falha, como lidar com o ícone que não cabe na máscara do Android — foram
apresentadas como opções com trade-offs explícitos, e decididas por mim.
