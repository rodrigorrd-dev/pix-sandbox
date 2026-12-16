# 06 — Eventos e contrato com o ms-pix-manager

O ms é o dono dos contratos. Este repositório os **consome**.

## Tópicos
| Tópico | Produz | Consome | Efeito |
|---|---|---|---|
| `pix.payment.v1` | ms | `ms-spi-gateway` | ordem `RESERVED` é liquidada ou rejeitada |
| `pix.refund.v1` | ms | `ms-spi-gateway` | devolução `RefundReserved` é liquidada |
| `pix.spi.payment-status.v1` | SPI | ms | `SENT`, `SETTLED`, `REJECTED` |
| `pix.spi.payment-settled.v1` | SPI | ms | Pix recebido em conta da casa |
| `pix.spi.refund-status.v1` | SPI | ms | resultado da devolução |
| `pix.received.v1` | ms | `ms-core-ledger` | crédito do recebedor |

Chave das mensagens de status: `endToEndId`. Idempotência: `messageId = spi-<id>-<status>`; no ledger, uma vez por `endToEndId`.
Erro de negócio vai para a DLT; erro técnico tem retry (tópicos `-retry-N` e `.dlt` criados pelos consumers).

## Avro
`contracts/avro/` é uma cópia de `src/main/resources/avro` do [`ms-pix-manager`](https://github.com/rodrigorrd-dev/ms-pix-manager). Contrato muda **primeiro no ms**.
```bash
./scripts/sync-contracts.sh --check   # falha se divergiu
./scripts/sync-contracts.sh           # atualiza a cópia; depois rode o verify das peças
```

## O que o ms precisa ter
| Requisito | Para quê |
|---|---|
| Perfil `mtls` (variáveis `PIX_MTLS_*`) | chamar as peças apresentando certificado ([spec 05](specs/05-mtls.md)) |
| `destinationIspb/Branch/Account/AccountType` e `txid` em `payment-order-event` | o SPI saber para quem creditar |
| Segunda conta no seed (`…0002`, `minha.conta@example.com`) | o Pix cair em uma conta da casa |
