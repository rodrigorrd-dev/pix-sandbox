# Como contribuir

## Modelo de branches: git flow
| Branch | Origem | Volta para | Nome |
|---|---|---|---|
| `main` | | | só código em produção; cada merge recebe uma tag `vX.Y.Z` |
| `develop` | `main` | | integração da próxima versão; é a base de todo trabalho |
| `feature/*` | `develop` | `develop` | `feature/123-extrato-paginado` |
| `release/*` | `develop` | `main` e `develop` | `release/1.2.0` |
| `hotfix/*` | `main` | `main` e `develop` | `hotfix/1.2.1-timeout-ledger` |

- `main` e `develop` são **protegidas** (sem push direto, só por Pull Request).
- `feature/*`, `release/*` e `hotfix/*` são temporárias e apagadas após o merge.
- `release/*` e `hotfix/*` só existem quando há uma versão a publicar ou um incidente em produção. Fora disso o repositório tem apenas `main` e `develop`.
- Merge: `feature/*` entra em `develop` com **squash** (o título do PR vira o commit). `release/*` e `hotfix/*` entram com **merge commit** (`--no-ff`), para preservar o histórico entre `main` e `develop`.
- Mudança incompleta entra atrás de configuração (feature flag), não numa feature branch longa.

## Fluxo
1. Abra/escolha uma issue (templates em `.github/ISSUE_TEMPLATE`). Mudança de comportamento começa pela **spec** (`docs/specs`) e pelo contrato.
2. Crie a `feature/*` a partir da `develop` atualizada.
3. Escreva o teste a partir do cenário; rode o `verify` da peça (`./mvn.sh -f services/<nome>/pom.xml verify`) ou `npm test` em `frontend/` (gates de cobertura inclusos).
4. Abra o PR para `develop` preenchendo o checklist, com `Closes #<issue>`. O CI precisa passar e é exigida 1 aprovação (CODEOWNERS).
5. Squash merge. A branch é apagada.

## Commits e PRs
`tipo(escopo): descrição` em minúsculas, no imperativo. Tipos: `feat fix perf refactor test docs chore ci build revert`; `!` ou `BREAKING CHANGE:` no rodapé para quebra de contrato.
O `pr-title` valida o título de todo PR, inclusive os de release e hotfix (`chore(release): 1.2.0`, `fix(ledger): ...`).
Não inclua PII, segredos nem trailers de coautoria automáticos nos commits e PRs.

Hook local (opcional, recomendado): `pip install pre-commit && pre-commit install --hook-type pre-commit --hook-type commit-msg`. Roda gitleaks, higiene de arquivos e valida a mensagem do commit.

## Peças (`services/`) e tela (`frontend/`)
Cada serviço é um projeto Maven independente, com spec própria em `docs/specs/`: mude a spec, depois os testes (ID da regra no
`@DisplayName`), depois o código. O escopo do commit é a peça (`fix(core-ledger): ...`, `feat(front): ...`).

```bash
./mvn.sh -f services/ms-core-ledger/pom.xml verify   # unit + ArchUnit + IT + mTLS + cobertura
cd frontend && npm test                              # tela de teste
./up.sh && python3 scripts/e2e-pix.py                # ambiente completo (precisa do ms ao lado)
```
Os contratos de evento são do `ms-pix-manager`: mude lá, depois `./scripts/sync-contracts.sh` aqui.

## Comandos

### Feature
```bash
git switch develop && git pull --ff-only origin develop
git switch -c feature/123-extrato-paginado

./mvn.sh -f services/ms-core-ledger/pom.xml verify
git status && git diff

# adicione só o que pertence a esta mudança (evite `git add -A` às cegas)
git add services/ms-core-ledger/... docs/specs/02-ms-core-ledger.md
git commit -m "feat(core-ledger): pagina o extrato" -m "Closes #123"

git fetch origin && git rebase origin/develop       # mantém em dia, histórico linear
git push -u origin feature/123-extrato-paginado
gh pr create --base develop --title "feat(core-ledger): pagina o extrato" --body "Closes #123"

# depois do squash merge
git switch develop && git pull --ff-only origin develop
git branch -d feature/123-extrato-paginado
```
Ajustes após a revisão: novo commit na mesma branch e `git push`. Depois de um `rebase`, use `git push --force-with-lease` (nunca `--force`).

### Release
Congela a versão; só correções entram na `release/*`.
```bash
git switch develop && git pull --ff-only origin develop
git switch -c release/1.2.0
git push -u origin release/1.2.0
gh pr create --base main --title "chore(release): 1.2.0" --body "Release 1.2.0"   # merge commit

# depois do merge do PR
git switch main && git pull --ff-only origin main
git tag -a v1.2.0 -m "v1.2.0" && git push origin v1.2.0
git switch develop && git pull --ff-only origin develop
git merge --no-ff main                               # traz as correções da release de volta
git push origin develop && git push origin --delete release/1.2.0
git branch -d release/1.2.0
```

### Hotfix
Correção urgente em produção.
```bash
git switch main && git pull --ff-only origin main
git switch -c hotfix/1.2.1-timeout-ledger
git add <arquivos> && git commit -m "fix(ledger): respeita o timeout de leitura"
git push -u origin hotfix/1.2.1-timeout-ledger
gh pr create --base main --title "fix(ledger): respeita o timeout de leitura" --body "Hotfix 1.2.1"   # merge commit

# depois do merge do PR
git switch main && git pull --ff-only origin main
git tag -a v1.2.1 -m "v1.2.1" && git push origin v1.2.1
git switch develop && git pull --ff-only origin develop
git merge --no-ff main && git push origin develop
git push origin --delete hotfix/1.2.1-timeout-ledger && git branch -d hotfix/1.2.1-timeout-ledger
```

## Labels: tipo, prioridade, área e status
Definidos em `.github/labels.yml` (sincronizados pelo workflow `labels`). Toda issue e todo PR tem **um** `type/*`; issues têm também `priority/*` e `status/*`; `area/*` é opcional e múltiplo.

| Prefixo | Valores | Quem aplica |
|---|---|---|
| `type/*` | `feature` `bug` `hotfix` `release` `refactor` `perf` `test` `docs` `chore` `ci` `security` `dependencies` `breaking-change` | template da issue; no PR, automático pela branch (`feature/*` → `type/feature`, `hotfix/*`, `release/*`, `dependabot/*`) e pelos arquivos (docs, ci, test) |
| `priority/*` | `p0-critical` `p1-high` `p2-medium` `p3-low` | triagem |
| `status/*` | `triage` `needs-info` `ready` `in-progress` `blocked` `wontfix` | triagem e autor |
| `area/*` | `spi` `ledger` `dict` `utilitarios` `front` `contracts` `security` `ops` `docs` | automático pelos arquivos do PR |
| `skip-changelog` | | exclui o PR das notas de release |

Tipo da issue → templates: **Bug**, **Funcionalidade**, **Tarefa técnica**, **Segurança (não sensível)** e **Release**. Bug em produção com impacto: `priority/p0-critical` e branch `hotfix/*`.
As notas da GitHub Release são agrupadas por `type/*` (`.github/release.yml`).

## Tags e versões
- SemVer anotada em `main`: `vMAJOR.MINOR.PATCH` (ex.: `v1.2.0`). Pré-release: `v1.3.0-rc.1`.
- MAJOR: quebra de contrato (API, evento, schema) · MINOR: funcionalidade compatível · PATCH: correção.
- A versão é a da tag do repositório; os `pom.xml` das peças ficam em `0.1.0-SNAPSHOT`, porque nada é publicado.
- `CHANGELOG.md` (Keep a Changelog) é atualizado na `release/*`.

## Versionamento e release
SemVer por tag anotada em `main` (`vX.Y.Z`). A tag dispara a GitHub Release (este repositório não publica imagem) com as notas dos PRs (categorias em `.github/release.yml`).
O CI roda em PRs e em push nas branches `main`, `develop`, `release/**` e `hotfix/**`.

## Branches protegidas (Settings → Branches, para `main` **e** `develop`)
Require a pull request (1 aprovação, *code owners*), require status checks (`services`, `frontend`, `ops`, `security`, `secrets`, `title`), branch atualizada antes do merge, bloquear force-push e exclusão, apagar branches após o merge. Em `develop` permita squash; em `main` permita só merge commit.

## Documentação acompanha a mudança
O que entra de novo (peça, rota, tópico, variável, comando) entra no **mesmo PR** no `README.md` e no documento de `docs/` do assunto.
Rota mudou: regere `docs/api/` e a collection. Regra mudou: `python3 scripts/check-docs.py --write`.

## Wiki
A Wiki do GitHub é **gerada** de `README.md` e `docs/**/*.md` por `scripts/build-wiki.py`, via `.github/workflows/wiki.yml`, a cada push na `main`. Não edite a Wiki direto: a edição é sobrescrita. Para pré-visualizar: `python3 scripts/build-wiki.py /tmp/wiki`.

## Issues automáticas e quadro
- PR com título `feat`, `fix` ou `perf` e sem `Closes #N` ganha uma issue criada pelo workflow `issue-from-pr` (a issue é vinculada no corpo do PR e fecha no merge). Para controlar a issue, abra-a antes e escreva `Closes #N` no PR.
- O quadro (GitHub Projects) se move sozinho pelas automações do próprio projeto: item novo entra em **Aberto**; PR/issue fechado ou mergeado vai para **Resolvido** (*Projects → Workflows*).

## Merge automático
O workflow `automerge` liga o auto-merge em PRs com o label `automerge` (squash) e no PR `develop` → `main` do dono (merge commit, para a `develop` não divergir da `main`). Ao mergear à mão um PR `develop` → `main`, escolha **Create a merge commit**, nunca squash. O merge só acontece quando os checks obrigatórios da `main` passam. Configuração única no GitHub: *Settings → General → Allow auto-merge* e *Settings → Branches → regra da `main`* com os checks `services`, `frontend`, `security`, `secrets`, `codeql`, `image` e `title`. Para o merge também disparar a imagem e a wiki, crie o secret `AUTOMERGE_TOKEN` (PAT com escopo `repo`).

## Versões e tags (automático)
Ninguém cria tag à mão. A cada push na `main` o workflow `release-please` calcula a próxima versão pelos Conventional Commits (`feat` → minor, `fix`/`perf` → patch, `!`/`BREAKING CHANGE` → major) e mantém aberto o PR `chore(main): release X.Y.Z` (CHANGELOG). Esse PR leva o label `automerge`; ao ser mergeado, saem a tag `vX.Y.Z` e a GitHub Release. Depois de cada release, faça merge da `main` na `develop` para trazer a versão e o CHANGELOG. Requer o secret `AUTOMERGE_TOKEN` (PAT com `repo`).

## Formato do repositório
O repositório usa objetos **SHA-256**. Precisa de Git 2.42 ou mais novo, e no CI de `actions/checkout@v7` (o v4 não consegue baixar o código).
