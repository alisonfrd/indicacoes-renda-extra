# 03 — Dados

Branch: `feat/referrals-data` · Orçamento: 35 min

## Escopo (`feature/referrals/data`)
- `ReferralDto` com `kotlinx.serialization`, ignorando chaves desconhecidas
- Mapper para o domínio (regra 9). Converter `amount` para centavos com arredondamento
- `JsonReferralRepository`, que recebe a leitura do texto por parâmetro (testável sem recursos)
- Leitura real via recursos do Compose Multiplatform
- Falhas viram um erro de domínio; `CancellationException` é propagada
- Latência artificial não entra no repositório

## Testes
- Registro válido; enums desconhecidos; campo ausente; data inválida; JSON malformado; array vazio
- `310.0` vira `31000`
- O arquivo real carrega 40 registros e bate com a tabela de conferência

## Fora do escopo
Cache, rede, paginação.

## Aceite
- [ ] DTOs são `internal`
- [ ] Nenhuma falha de leitura derruba o app

## Decisões
- **Dependência nova: `kotlinx-serialization-json` 1.13.0** (+ plugin `org.jetbrains.kotlin.plugin.serialization`, versionado junto do Kotlin). É a biblioteca oficial de serialização do Kotlin, com suporte Multiplatform e `ignoreUnknownKeys` para o parsing do `ReferralDto`. Aprovado pelo humano em 2026-12-03.
