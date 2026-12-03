# Playbook

## Antes de começar
- Xcode, Android Studio com o plugin Kotlin Multiplatform, JDK, `gh` autenticado
- Gerar o projeto em kmp.jetbrains.com e rodar nas duas plataformas (se travar aqui, resolva antes de tudo)

```bash
git init -b main
git add . && git commit -m "chore: add project template, specs and agent context"
gh repo create <nome> --public --source=. --push
```
Evite "stone" ou "ton" no nome do repositório.

## Ciclo de cada spec (uma sessão nova do Claude Code por spec)
```bash
git switch main && git pull
git switch -c <branch da spec>
```
Prompt 1, em plan mode:
> Leia AGENTS.md, docs/specs/00-product.md e docs/specs/NN-xxx.md. Apresente o plano de implementação, os arquivos que vai criar e as dúvidas. Não escreva código ainda.

Prompt 2:
> Plano aprovado. Implemente somente o escopo da spec, com os testes. Rode os testes e mostre o resultado. Não faça commit.

Prompt 3:
> Revise o diff contra os critérios de aceite da spec e o AGENTS.md. Liste o que não atende, o que está além do escopo e o que um revisor sênior questionaria.

Depois, você: lê o diff inteiro, roda o app e commita em partes pequenas (Conventional Commits).
```bash
git push -u origin HEAD
gh pr create --fill-first --web
```
Faça o merge com merge commit (preserva o histórico), com CI verde.

## Cronograma (6 h)
| Spec | Min | Acumulado |
|---|---|---|
| 01 setup | 40 | 0:40 |
| 02 domínio | 55 | 1:35 |
| 03 dados | 35 | 2:10 |
| 04 estado | 40 | 2:50 |
| 05 UI | 90 | 4:20 |
| 06 navegação e a11y | 40 | 5:00 |
| 07 README | 30 | 5:30 |
| folga | 30 | 6:00 |

## Se atrasar, cortar nesta ordem
1. Job de iOS no CI (testar localmente)
2. Testes de UI
3. Previews e refinamento visual
4. Tela de detalhe (navegação é critério avaliado: corte por último e explique)

Nunca cortar: testes de filtro e agrupamento, estados de carregamento/erro/vazio e README.

## Ao fim de cada PR
Explique em voz alta o que o código faz e por quê. Se não conseguir, não faça o merge ainda.
