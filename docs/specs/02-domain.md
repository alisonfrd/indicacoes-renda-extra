# 02 — Domínio

Branch: `feat/referrals-domain` · Orçamento: 55 min

## Escopo (`feature/referrals/domain`)
- `Referral(id, name, product, channel, paymentMethod, amount, status, createdAt)`
- `Money(cents: Long)`, com soma
- Enums `ReferralStatus`, `Channel`, `PaymentMethod`, todos com `UNKNOWN`
- `PeriodFilter`: `CURRENT_MONTH`, `PREVIOUS_MONTH`, `ALL`
- `ReferralFilter(period, status: ReferralStatus?)`
- Funções puras: filtrar, agrupar por dia local, resumir (regra 5)
- `ReferralRepository` (interface, `suspend`)
- Relógio e fuso recebidos por parâmetro

Prefira funções simples a uma classe de use case por operação.

## Testes
- Cada período e cada status
- Fronteiras de mês e de dia do `00-product.md`
- Virada de ano: referência em janeiro, mês anterior é dezembro
- Ordenação, lista vazia, resumo sem itens, status `UNKNOWN` fora do total
- O resultado não muda quando o fuso padrão do sistema muda (o fuso é sempre explícito)

## Fora do escopo
JSON, ViewModel, UI, formatação de texto.

## Aceite
- [ ] `domain` sem import de Compose, serialização ou recursos
- [ ] Testes passam em Android (host) e iOS

## Decisões
- **Dependência nova: `kotlinx-datetime` 0.8.0.** `kotlin.time.Instant`/`Clock` (stdlib) não têm conversão para data/hora civil em um fuso (`LocalDate`, `LocalDateTime`, mês/dia locais). `kotlinx-datetime` fornece `TimeZone`, `LocalDate` e `Instant.toLocalDateTime(TimeZone)`, interoperando diretamente com `kotlin.time.Instant` (a partir da 0.6.0), sem reintroduzir um tipo de instante próprio. Aprovado pelo humano em 2026-12-03.
