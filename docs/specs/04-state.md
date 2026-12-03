# 04 — Estado

Branch: `feat/referrals-state` · Orçamento: 40 min

## Escopo (`feature/referrals/presentation`)
- `ReferralsViewModel` (ViewModel multiplataforma do AndroidX) expondo `StateFlow<ReferralsUiState>`
- Estados: `Loading`, `Error`, `Empty`, `Content`
- `Content` tem: filtro atual, resumo, grupos por dia (vazios significam "sem resultado") e `valuesHidden`
- Ações: selecionar período, selecionar status, limpar filtros, alternar valores, tentar novamente
- Filtrar não recarrega os dados
- "Limpar filtros" volta para Mês atual e Todos. Se o resultado padrão também for vazio, não oferecer a ação

## Testes (fake repository, `kotlinx-coroutines-test`)
- Loading -> Content, Loading -> Empty, Loading -> Error -> retry -> Content
- Filtro atualiza lista e resumo juntos
- Sem resultado e limpar filtros
- Ocultar valores sobrevive à troca de filtro
- Filtrar não chama o repositório de novo

## Fora do escopo
Composables, persistir preferências.

## Aceite
- [ ] Estado é imutável e há uma única fonte de verdade
- [ ] ViewModel sem referência a Compose UI ou recursos
