# 02 — Contratos de integração com o ms-pix-manager

O ms é o dono dos contratos. Este repositório os **consome**.

## Eventos (Avro)
`contracts/avro/` é uma cópia de `src/main/resources/avro` do [`ms-pix-manager`](https://github.com/rodrigorrd-dev/ms-pix-manager).

```bash
./scripts/sync-contracts.sh --check   # falha se divergiu
./scripts/sync-contracts.sh           # atualiza a cópia; depois rode o verify das peças
```
| Tópico | Sentido | Peça |
|---|---|---|
| `pix.payment.v1` | ms → SPI | `ms-spi-gateway` |
| `pix.refund.v1` | ms → SPI | `ms-spi-gateway` |
| `pix.spi.payment-status.v1` · `pix.spi.payment-settled.v1` · `pix.spi.refund-status.v1` | SPI → ms | `ms-spi-gateway` |
| `pix.received.v1` | ms → ledger | `ms-core-ledger` |

## O que o ms precisa ter
| Requisito | Para quê |
|---|---|
| Perfil `mtls` (variáveis `PIX_MTLS_*`) | chamar as peças apresentando certificado ([spec 05](specs/05-mtls.md)) |
| `destinationIspb/Branch/Account/AccountType` e `txid` em `payment-order-event` | o SPI saber para quem creditar |
| Segunda conta no seed (`…0002`, `minha.conta@example.com`) | o Pix cair em uma conta da casa |

## HTTP
Os formatos são os que os adapters do ms enviam (`infrastructure/rest/dict` e `infrastructure/rest/ledger`); cada spec traz a
tabela de rotas da sua peça.

## Ambiente
[`docker-compose.yml`](../docker-compose.yml) inclui o compose do ms; [`compose/ms-override.yml`](../compose/ms-override.yml)
troca os mocks dele pelas peças e liga o mTLS.
