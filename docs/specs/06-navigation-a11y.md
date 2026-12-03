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
