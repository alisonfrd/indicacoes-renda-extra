# 04 — Estado

Branch: `feat/referrals-state` · Orçamento: 40 min

## Escopo (`feature/referrals/presentation`)
- `ReferralsViewModel` (ViewModel multiplataforma do AndroidX) expondo `StateFlow<ReferralsUiState>`
- Estados: `Loading`, `Error`, `Empty`, `Content`
- `Content` tem: filtro atual, resumo, grupos por dia (vazios significam "sem resultado"), `valuesHidden` e `isRefreshing`
- Ações: selecionar período, selecionar status, limpar filtros, alternar valores, tentar novamente, atualizar
- Filtrar não recarrega os dados
- `refresh()` recarrega sem passar por `Loading`: a lista continua na tela com `isRefreshing = true`.
  Falha no refresh preserva o conteúdo atual (não vai para `Error`); só uma falha sem conteúdo
  carregado leva a `Error`. Refresh concorrente é ignorado enquanto um está em andamento
- "Limpar filtros" volta para Todo o período e Todos, e só é oferecido quando há filtro aplicado.
  Como o padrão não descarta nada, limpar sempre volta a mostrar a lista inteira — não há o caso
  de o padrão também ficar vazio

## Testes (fake repository, `kotlinx-coroutines-test`)
- Loading -> Content, Loading -> Empty, Loading -> Error -> retry -> Content
- Filtro atualiza lista e resumo juntos
- Sem resultado e limpar filtros
- Ocultar valores sobrevive à troca de filtro
- Filtrar não chama o repositório de novo
- Refresh recarrega e liga/desliga `isRefreshing`; refresh que falha mantém o conteúdo;
  refresh durante refresh não chama o repositório de novo

## Fora do escopo
Composables, persistir preferências.

## Aceite
- [ ] Estado é imutável e há uma única fonte de verdade
- [ ] ViewModel sem referência a Compose UI ou recursos
