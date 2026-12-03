# 01 — Setup

Branch: `chore/project-setup` · Orçamento: 40 min

## Pré-requisito (humano)
Gerar o projeto em https://kmp.jetbrains.com com Android e iOS, UI compartilhada em Compose, com testes. Copiar para o repositório e confirmar que roda nas duas plataformas.

## Escopo
- Conferir a estrutura gerada (`shared`, `androidApp`, `iosApp`) e manter as versões do wizard
- Remover o código de exemplo
- Criar os pacotes descritos no `AGENTS.md` quando houver o primeiro arquivo de cada um
- Copiar o JSON para `shared/src/commonMain/composeResources/files/statements.json`
- `.gitignore` cobrindo Gradle, Xcode, IDE, `local.properties` e `*.pdf`
- `.github/workflows/ci.yml`: em PR e push na `main`, compilar Android e rodar os testes (Ubuntu); compilar e testar iOS (macOS)
- Preencher a seção "Comandos" do `AGENTS.md` com comandos que você executou com sucesso

## Fora do escopo
Qualquer código de feature, lint, publicação.

## Aceite
- [ ] App abre em Android e iOS
- [ ] Comandos do `AGENTS.md` funcionam localmente
- [ ] CI verde
- [ ] Nenhum arquivo do enunciado (PDF ou imagem) no repositório
