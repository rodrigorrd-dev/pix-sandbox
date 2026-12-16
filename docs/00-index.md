# 00 — Índice e guia de leitura

## Ordem de leitura por papel
| Papel | Leia nesta ordem |
|---|---|
| Quem vai só subir e testar | [`README`](../README.md) → [runbooks](runbooks/README.md) |
| Produto | [`01`](01-rfc-pix-sandbox.md) → [`02`](02-requirements-business-rules.md) → [`09`](09-simulation-fidelity.md) |
| Arquiteto | [`01`](01-rfc-pix-sandbox.md) → [`03`](03-architecture.md) → [`06`](06-events-messaging.md) → [`07`](07-non-functional.md) |
| Backend | [`02`](02-requirements-business-rules.md) → `specs/` → [`04`](04-data-model.md) → [`05`](05-api-contracts.md) → [`08`](08-test-strategy.md) |
| QA | [`02`](02-requirements-business-rules.md) → [`08`](08-test-strategy.md) |
| Segurança | [`07`](07-non-functional.md) → [spec 05](specs/05-mtls.md) → [varredura](security-scan.md) → [`SECURITY`](../SECURITY.md) |

## Documentos
| # | Documento | Conteúdo |
|---|---|---|
| 01 | [RFC](01-rfc-pix-sandbox.md) | objetivo, ponto de partida, alvo, definição de pronto |
| 02 | [Requisitos e regras](02-requirements-business-rules.md) | requisitos funcionais, regras `BR-*` e rastreabilidade com os testes |
| 03 | [Arquitetura](03-architecture.md) | peças, C4, pacotes, decisões |
| 04 | [Modelo de dados](04-data-model.md) | tabelas, estado em memória, dados fictícios |
| 05 | [Contratos de API](05-api-contracts.md) | rotas de cada peça e do BFF, OpenAPI, Postman |
| 06 | [Eventos](06-events-messaging.md) | tópicos, Avro, idempotência, DLT, contrato com o ms |
| 07 | [Não funcionais](07-non-functional.md) | segurança, resiliência, observabilidade, limites |
| 08 | [Testes](08-test-strategy.md) | níveis, gates, o que cada um prova |
| 09 | [Fidelidade da simulação](09-simulation-fidelity.md) | o que difere do Pix real |
| 10 | [Decisões e pendências](10-decisions-and-open-questions.md) | por que é assim |
| 11 | [Glossário](11-naming-glossary.md) | nomes e termos |
| — | [Pendências funcionais](pendencias-funcionais.md) · [Varredura de segurança](security-scan.md) · [Runbooks](runbooks/README.md) | operação e qualidade |

## Specs (fonte da verdade do comportamento)
[00 visão geral](specs/00-visao-geral.md) · [01 SPI](specs/01-ms-spi-gateway.md) · [02 ledger](specs/02-ms-core-ledger.md) ·
[03 DICT](specs/03-ms-dict-gateway.md) · [04 utilitários](specs/04-ms-utilitarios-pix.md) · [05 mTLS](specs/05-mtls.md) ·
[06 tela de teste](specs/06-front-web.md)

## Convenções de ID
`FR-*` requisito funcional · `BR-<PEÇA>-*` regra de negócio (`SPI`, `LDG`, `DICT`, `UTL`, `TLS`, `WEB`) · `NFR-*` não funcional ·
`ADR-*` decisão de arquitetura.

## Como manter em dia
README e `docs/` mudam **no mesmo PR** que o código. A wiki é gerada deles a cada push na `main`; não a edite direto.
`python3 scripts/check-docs.py` (também no CI) falha se uma regra `BR-*` ficar sem teste ou fora da matriz, ou se um
documento ficar fora deste índice.
