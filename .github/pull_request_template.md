## Documentação
- [ ] README e `docs/` atualizados com o que mudou (`python3 scripts/check-docs.py` verde)

## O que muda e por quê
<!-- Link da issue: Closes #123 -->

## Tipo
- [ ] feat · [ ] fix · [ ] perf · [ ] refactor · [ ] test · [ ] docs · [ ] chore · [ ] ci
<!-- Os labels type/* e area/* são aplicados automaticamente (branch e arquivos). Quebra de contrato: acrescente `type/breaking-change` e `!` no título. -->

## Checklist
- [ ] Spec (regra `BR-*` em `docs/specs`) e contrato atualizados **no mesmo PR** quando o comportamento muda
- [ ] Teste escrito a partir do cenário, citando o ID da regra; `verify` da peça ou `npm test` verde
- [ ] Se mexeu no contrato de eventos: `./scripts/sync-contracts.sh --check` verde
- [ ] Sem PII (CPF/CNPJ/chave Pix) em log, teste, fixture ou descrição deste PR
- [ ] Sem segredo no diff (`.env` não é versionado)
- [ ] Se mexeu no fluxo: `python3 scripts/e2e-pix.py` verde com o ambiente no ar
- [ ] Título no padrão Conventional Commits (`feat(charge): ...`), pois vira o commit do squash e o changelog
