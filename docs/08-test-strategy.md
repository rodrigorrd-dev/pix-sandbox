# 08 — Estratégia de testes

Ordem de trabalho: **spec → teste com o ID da regra no `@DisplayName` → código**.

| Nível | Onde | O que prova | Comando |
|---|---|---|---|
| Unitário e ArchUnit | `services/*/src/test` | regras do core e a arquitetura | `./mvn.sh -f services/<nome>/pom.xml verify` |
| Integração | `*IT` (Testcontainers) | HTTP, banco, eventos Avro | o mesmo `verify` |
| mTLS | `MtlsIT` em cada serviço | BR-TLS-*, com PKI descartável gerada no teste | o mesmo `verify` |
| Tela | `frontend/test` | lista de permissões, proteções do BFF, fluxo contra um banco falso | `cd frontend && npm test` |
| Ponta a ponta | `scripts/` e `npm run flow` | o Pix de verdade, com o ms e o ambiente no ar | `python3 scripts/e2e-pix.py` |

## Gates (só sobem)
| Onde | Piso |
|---|---|
| Cada serviço | 85% de linhas no `core` e no serviço inteiro; 65% de branches |
| Tela (servidor e fluxo) | 90% de linhas; 80% de branches |

A interface no navegador (`frontend/public/app.js`) não tem teste automatizado: confira à mão ao mudá-la.

## Limite conhecido
Os testes das peças não sobem o `ms-pix-manager`. A compatibilidade com ele só é provada pelo ponta a ponta (job `nightly`).

## Documentação
`python3 scripts/check-docs.py` roda no job `ops` do CI: regra `BR-*` sem teste, matriz desatualizada ou documento fora do índice
falham o build.
