# 00 — Produto e regras de negócio

Vale para todas as specs.

## Problema
O parceiro precisa saber quais indicações fez, em que situação estão e quanto elas valem.

## Tela
- Barra superior: voltar e título "Indicações"
- Chips: período (padrão "Todo o período") e status (padrão "Status", sem filtro)
- Botão de funil: atalho para limpar os filtros (regra 10)
- Botão de ocultar/mostrar valores
- Card de resumo: quantidade e valor total
- Lista agrupada por dia: nome, produto, canal, ícone da forma de pagamento, valor, selo de status, seta

## Dados
Array JSON com `id`, `name`, `product`, `channel`, `paymentMethod`, `amount`, `status`, `createdAt` (ISO 8601 em UTC).

| Campo | Valor | Texto na tela |
|---|---|---|
| status | VALID | Válida |
| status | PENDING | Pendente |
| status | IN_REVIEW | Em análise |
| status | REVERSED | Estornada |
| status | INVALID | Inválida |
| channel | REFERRAL_LINK | Link de indicação |
| channel | READY_DELIVERY | Pronta entrega |
| channel | TON_IN_HAND | Ton na mão |
| paymentMethod | BOLETO | Boleto (ícone de código de barras) |
| paymentMethod | CARD | Cartão (ícone de cartão) |

## Regras
1. **Fuso:** data de exibição, agrupamento e período usam `America/Sao_Paulo`.
2. **Data de referência:** o relógio é injetado (`Clock`), nunca lido direto do sistema no domínio. Em produção, `app/` injeta `Clock.System`: "hoje" é a data real do aparelho. Como o `.json` de exemplo só tem indicações de fevereiro/março de 2026, períodos relativos ao mês corrente ("Mês atual", "Mês anterior") legitimamente retornam "Sem resultado" fora dessa janela — é esperado, não um bug. Por isso o padrão é "Todo o período" (regra 3). Testes usam relógios fixos para determinismo.
3. **Períodos:** "Todo o período" (padrão), "Mês atual" e "Mês anterior", pelo mês civil; mais "Personalizado", que abre um seletor de intervalo de datas (`DateRangePicker` do Material3) e filtra por `createdAt` dentro do intervalo escolhido, inclusive nas duas pontas. O chip mostra o intervalo formatado (ex. "12/11 – 20/11").
4. **Status:** seleção única ou "Todos".
5. **Resumo** acompanha período e status:

| Filtro de status | Rótulo da quantidade | Rótulo do valor | O que soma |
|---|---|---|---|
| Todos | Indicações válidas | Valor total | somente VALID |
| Válida | Indicações válidas | Valor total | VALID |
| Pendente | Indicações pendentes | Valor pendente | PENDING |
| Em análise | Indicações em análise | Valor em análise | IN_REVIEW |
| Estornada | Indicações estornadas | Valor estornado | REVERSED |
| Inválida | Indicações inválidas | Valor das inválidas | INVALID |

6. **Ordem:** dias do mais recente ao mais antigo; dentro do dia, idem.
7. **Cabeçalho do dia:** "Hoje, &lt;data&gt;" para a data de referência (ex.: "Hoje, 12 março 2026"); senão só a data (ex.: "11 março 2026"). Caixa alta é só visual.
8. **Valor:** `amount` é tratado como o valor que a indicação representa para o parceiro (premissa, declarar no README).
9. **Dados inesperados:**
   - `status`, `channel` ou `paymentMethod` desconhecido vira `UNKNOWN`. Status desconhecido aparece como "Status desconhecido" e não entra em total.
   - Campo obrigatório ausente, data ou valor inválido: a carga falha com erro. Nunca mostrar total parcial.
10. **Botão de funil:** limpa os filtros, voltando para "Todo o período" e "Todos" — o mesmo efeito de
    "Limpar filtros". Fica desabilitado quando período e status já estão no padrão, para não
    ser um botão sem efeito.

## Estados da tela
- Carregando: indicador circular ocupando a área de conteúdo
- Erro, com "Tentar novamente"
- Vazio: a fonte não tem nenhuma indicação
- Sem resultado: há dados, mas o filtro não retorna nada; mostra "Limpar filtros" e mantém os chips
- Conteúdo
- Atualizando: puxar a lista para baixo recarrega os dados. Diferente de "Carregando", a lista
  continua visível e só o indicador do gesto aparece; se a recarga falhar, o conteúdo atual
  permanece na tela

## Latência simulada
Como a fonte é um JSON local, a leitura é instantânea e os estados de carregando/atualizando
passariam despercebidos. `app/` envolve o repositório num decorator que atrasa a carga em 2s
(`DelayedReferralRepository`). É um mock para demonstrar os estados de tela, não uma regra de
negócio: quando houver back-end, deixa de envolver o repositório.

## Fora do escopo
Back-end, login, cache, tema escuro.

## Valores de conferência (referência 12/03/2026, fuso de São Paulo)

| Período | Itens | VALID | PENDING | IN_REVIEW | REVERSED | INVALID |
|---|---|---|---|---|---|---|
| Mês atual | 18 | 4 / 366000 | 4 / 124000 | 3 / 93000 | 4 / 124000 | 3 / 93000 |
| Mês anterior | 22 | 11 / 341000 | 3 / 93000 | 3 / 93000 | 3 / 146000 | 2 / 251000 |
| Todo o período | 40 | 15 / 707000 | 7 / 217000 | 6 / 186000 | 7 / 270000 | 5 / 344000 |

Formato: quantidade / centavos.

Casos de fronteira:
- `ind_019` (`2026-03-01T01:30:17Z`) pertence a **28/02**.
- `ind_004` (`2026-03-12T03:20:05Z`) pertence a **12/03**.
- `ind_005` (`2026-03-12T01:40:12Z`) pertence a **11/03**.
- 12/03 tem 4 itens e 11/03 tem 4 itens.
