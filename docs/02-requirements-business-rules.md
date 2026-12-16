# 02 — Requisitos e regras de negócio

## Requisitos funcionais
| ID | Requisito | Regras |
|---|---|---|
| FR-01 | Liquidar uma ordem de pagamento e uma devolução reservadas | `BR-SPI-01` a `06` |
| FR-02 | Dirigir a liquidação à mão e receber Pix de outro banco | `BR-SPI-07`, `08` |
| FR-03 | Reservar, confirmar e cancelar saldo; creditar Pix recebido; extrato | `BR-LDG-*` |
| FR-04 | Registrar, consultar e remover chaves; abrir e cancelar recuperação (MED) | `BR-DICT-*` |
| FR-05 | Prover dados fictícios, BR Code, OTP, webhook e QR dinâmico | `BR-UTL-*` |
| FR-06 | Autenticar mutuamente as chamadas internas | `BR-TLS-*` |
| FR-07 | Testar o fluxo por uma tela e por linha de comando | `BR-WEB-*` |

## Regras
O texto de cada regra, com cenários, está na spec da peça: [SPI](specs/01-ms-spi-gateway.md) · [ledger](specs/02-ms-core-ledger.md) ·
[DICT](specs/03-ms-dict-gateway.md) · [utilitários](specs/04-ms-utilitarios-pix.md) · [mTLS](specs/05-mtls.md) ·
[tela](specs/06-front-web.md).

## Matriz de rastreabilidade
Gerada por `python3 scripts/check-docs.py --write`; não edite a tabela à mão.

<!-- matriz:inicio -->
| Regra | Spec | Testes |
|---|---|---|
| `BR-SPI-01` | [01](specs/01-ms-spi-gateway.md) | SpiEventsContractTest.java |
| `BR-SPI-02` | [01](specs/01-ms-spi-gateway.md) | SettlementServiceTest.java, UtilitiesAccountDirectoryAdapterTest.java |
| `BR-SPI-03` | [01](specs/01-ms-spi-gateway.md) | SettlementServiceTest.java |
| `BR-SPI-04` | [01](specs/01-ms-spi-gateway.md) | SettlementServiceTest.java |
| `BR-SPI-05` | [01](specs/01-ms-spi-gateway.md) | SettlementServiceTest.java, SpiEventsContractTest.java |
| `BR-SPI-06` | [01](specs/01-ms-spi-gateway.md) | SpiEventsContractTest.java |
| `BR-SPI-07` | [01](specs/01-ms-spi-gateway.md) | SettlementServiceTest.java, SimulationApiIT.java |
| `BR-SPI-08` | [01](specs/01-ms-spi-gateway.md) | SettlementServiceTest.java, SimulationApiIT.java |
| `BR-LDG-01` | [02](specs/02-ms-core-ledger.md) | LedgerIT.java |
| `BR-LDG-02` | [02](specs/02-ms-core-ledger.md) | LedgerIT.java |
| `BR-LDG-03` | [02](specs/02-ms-core-ledger.md) | LedgerIT.java |
| `BR-LDG-04` | [02](specs/02-ms-core-ledger.md) | LedgerApiIT.java |
| `BR-LDG-05` | [02](specs/02-ms-core-ledger.md) | LedgerIT.java |
| `BR-LDG-06` | [02](specs/02-ms-core-ledger.md) | LedgerApiIT.java |
| `BR-LDG-07` | [02](specs/02-ms-core-ledger.md) | LedgerApiIT.java, ReservationSimulationsOffTest.java |
| `BR-DICT-01` | [03](specs/03-ms-dict-gateway.md) | DictIT.java |
| `BR-DICT-02` | [03](specs/03-ms-dict-gateway.md) | DictApiIT.java |
| `BR-DICT-03` | [03](specs/03-ms-dict-gateway.md) | DictApiIT.java, DictIT.java |
| `BR-DICT-04` | [03](specs/03-ms-dict-gateway.md) | DictApiIT.java |
| `BR-DICT-05` | [03](specs/03-ms-dict-gateway.md) | DictApiIT.java |
| `BR-DICT-06` | [03](specs/03-ms-dict-gateway.md) | DictApiIT.java |
| `BR-DICT-07` | [03](specs/03-ms-dict-gateway.md) | DictApiIT.java, DictIT.java |
| `BR-UTL-01` | [04](specs/04-ms-utilitarios-pix.md) | BankLoadingTest.java, UtilitiesServicesTest.java |
| `BR-UTL-02` | [04](specs/04-ms-utilitarios-pix.md) | UtilitiesApiIT.java |
| `BR-UTL-03` | [04](specs/04-ms-utilitarios-pix.md) | UtilitiesApiIT.java, UtilitiesServicesTest.java |
| `BR-UTL-04` | [04](specs/04-ms-utilitarios-pix.md) | UtilitiesApiIT.java, UtilitiesServicesTest.java |
| `BR-UTL-05` | [04](specs/04-ms-utilitarios-pix.md) | UtilitiesApiIT.java, UtilitiesServicesTest.java |
| `BR-UTL-06` | [04](specs/04-ms-utilitarios-pix.md) | UtilitiesApiIT.java, UtilitiesServicesTest.java |
| `BR-TLS-01` | [05](specs/05-mtls.md) | MtlsIT.java |
| `BR-TLS-02` | [05](specs/05-mtls.md) | MtlsIT.java |
| `BR-TLS-03` | [05](specs/05-mtls.md) | MtlsIT.java |
| `BR-TLS-04` | [05](specs/05-mtls.md) | MtlsIT.java |
| `BR-TLS-05` | [05](specs/05-mtls.md) | MtlsIT.java |
| `BR-WEB-01` | [06](specs/06-front-web.md) | web.test.mjs |
| `BR-WEB-02` | [06](specs/06-front-web.md) | web.test.mjs |
| `BR-WEB-03` | [06](specs/06-front-web.md) | web.test.mjs |
| `BR-WEB-04` | [06](specs/06-front-web.md) | web.test.mjs |
| `BR-WEB-05` | [06](specs/06-front-web.md) | web.test.mjs |
<!-- matriz:fim -->
