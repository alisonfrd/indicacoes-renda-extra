# 06 — Navegação, acessibilidade e testes de UI

Branch: `feat/detail-and-a11y` · Orçamento: 40 min

## Escopo
- Navegação oficial do Compose Multiplatform com rotas tipadas: lista e detalhe (`id`)
- Detalhe simples: os campos do item, data e hora em São Paulo e uma frase explicando o status
- Voltar do detalhe preserva filtros e posição da lista
- A rota passa só o `id`; `id` inexistente mostra erro
- Ocultar valores vale também no detalhe
- Acessibilidade: cada item é lido como uma unidade; ícones de ação têm descrição; área de toque mínima de 48 dp; status nunca depende só da cor; fonte em 200% não quebra a tela; valores ocultos são anunciados como ocultos
- Testes de UI em Compose: conteúdo, sem resultado com "Limpar filtros", erro com retry

Frases de status:
- Válida: "Esta indicação foi validada."
- Pendente: "Esta indicação ainda está pendente."
- Em análise: "Esta indicação está em análise."
- Estornada: "Esta indicação foi estornada."
- Inválida: "Esta indicação não foi validada."

Não prometer prazo nem data de pagamento: os dados não têm essa informação.

## Botão voltar da lista
A lista é a tela inicial. O callback fica exposto para o app hospedeiro; no app de demonstração a seta não é exibida na lista.

## Aceite
- [ ] Verificado com TalkBack ou VoiceOver
- [ ] Testes de UI passando

## Decisões
- **Dependência nova: `navigation-compose` 2.10.0** (`org.jetbrains.androidx.navigation`). Navegação oficial do Compose Multiplatform com rotas tipadas (`@Serializable`), como pede o escopo. Aprovado pelo humano em 2026-12-03.
- **Dependência nova: `ui-test` + `ui-test-junit4` 1.13.0** (mesma versão do `composeMultiplatform`). Necessárias para os testes de UI em Compose pedidos pela spec. `ui-test` vai em `commonTest` (usada via `runComposeUiTest`, funciona em iOS/testes comuns); `ui-test-junit4` vai só em `androidDeviceTest` (testes instrumentados no Android, já que `testAndroidHostTest` — JVM puro — não tem o runtime necessário para medir/desenhar Compose de verdade, o mesmo problema visto na spec 03 com leitura de recursos). Aprovado pelo humano em 2026-12-03.
- **ViewModel compartilhado entre lista e detalhe.** O detalhe não recarrega o JSON nem tem ViewModel próprio: reaproveita a mesma instância de `ReferralsViewModel` (escopada no back-stack entry da rota de lista) e busca a indicação por `id` nos dados já carregados. Isso resolve "preserva filtros e posição" e "ocultar valores vale no detalhe" sem estado duplicado. `id` sem correspondência vira erro no detalhe.
- **Dependência extra: `androidx.test.ext:junit` 1.3.0 e `androidx.compose.ui:ui-test-manifest` 1.13.0.** Necessárias para os testes instrumentados rodarem de fato: `androidx.test.ext:junit` fornece o runner `AndroidJUnit4`; `ui-test-manifest` (artefato AndroidX, não tem equivalente `org.jetbrains.*`) registra a `ComponentActivity` de teste que o `createComposeRule()` precisa para hospedar o conteúdo Compose no instrumentado. Sem ela o teste falha com "Unable to resolve activity". Ambas decorrem diretamente da aprovação de "ui-test + ui-test-junit4", sem necessidade de nova aprovação.
- **Renomeei os nomes de teste com espaço (crase) para `snake_case`** nos arquivos de `commonTest` (specs 02-04). O `androidDeviceTest` roda sobre a mesma árvore de fontes de `commonTest` (`sourceSetTreeName = "test"`, já configurado pelo wizard) e o D8/DEX do Android rejeita nomes de classe sintética com espaço (gerados a partir de nomes de função com crase). Só foi possível descobrir isso rodando de verdade o `connectedAndroidTest` pela primeira vez neste projeto. Mudança cosmética, sem alterar nenhuma asserção.
- **Toque mínimo de 48dp explícito.** O `IconButton` do Material3 1.13.0 não garante 48dp por padrão (medi 40dp via `uiautomator dump`); adicionei `Modifier.size(48.dp)` em todos os botões de ícone (voltar, ocultar valores, filtro) para atender literalmente a regra de acessibilidade da spec.
