# pix-sandbox — Documentação

Peças simuladas e tela de teste para rodar o `ms-pix-manager` ponta a ponta na sua máquina.

## Ordem de leitura
| Para | Leia |
|---|---|
| Subir o ambiente | [`README`](../README.md) → [runbooks](runbooks/README.md) se algo falhar |
| Entender o desenho | [`01`](01-architecture.md) → [`02`](02-integration-contracts.md) |
| Mudar uma peça | [`specs/00`](specs/00-visao-geral.md) → a spec da peça → [`03`](03-test-strategy.md) |

## Documentos
| Documento | Conteúdo |
|---|---|
| [01 Arquitetura](01-architecture.md) | peças, fluxo de um Pix, o que é simulado |
| [02 Contratos de integração](02-integration-contracts.md) | o que este repositório espera do ms e como manter em dia |
| [03 Estratégia de testes](03-test-strategy.md) | níveis de teste, gates e o que cada um prova |
| [Runbooks](runbooks/README.md) | o que fazer quando o ambiente não coopera |

## Specs (fonte da verdade do comportamento)
[00 visão geral](specs/00-visao-geral.md) · [01 SPI](specs/01-ms-spi-gateway.md) · [02 ledger](specs/02-ms-core-ledger.md) ·
[03 DICT](specs/03-ms-dict-gateway.md) · [04 utilitários](specs/04-ms-utilitarios-pix.md) · [05 mTLS](specs/05-mtls.md) ·
[06 tela de teste](specs/06-front-web.md)

Cada regra tem um ID (`BR-SPI-*`, `BR-LDG-*`, `BR-DICT-*`, `BR-UTL-*`, `BR-TLS-*`, `BR-WEB-*`) citado pelo teste que a prova.
