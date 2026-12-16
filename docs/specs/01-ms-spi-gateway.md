# SPEC 01 — ms-spi-gateway

**Objetivo:** fazer o papel do SPI para o ms-pix-manager: receber ordens/devoluções pelos eventos e devolver o resultado.
**Sem estado**: a idempotência vem de `messageId` determinístico (o inbox do ms descarta repetições).

## Requisitos
| ID | Regra |
|---|---|
| BR-SPI-01 | Em `pix.payment.v1` com `status=RESERVED`, publicar `SENT` e depois `SETTLED` em `pix.spi.payment-status.v1` (key `endToEndId`). Outros status são ignorados. |
| BR-SPI-02 | Se `destinationIspb` é o ISPB da instituição, publicar também `pix.spi.payment-settled.v1` para a conta de destino (com `txid` e dados do pagador obtidos do ms-utilitarios-pix; sem eles, o Pix segue sem documento). |
| BR-SPI-03 | Destino de outra instituição: só o status (o dinheiro "saiu" do banco). |
| BR-SPI-04 | Valor `88.88` ⇒ `REJECTED` com `AC03` (cenário de rejeição). |
| BR-SPI-05 | Em `pix.refund.v1` com `eventType=RefundReserved` (saldo já reservado) e `rtrId`, publicar `SETTLED` em `pix.spi.refund-status.v1`. |
| BR-SPI-06 | `messageId` = `spi-<id>-<status>`: a reentrega não duplica efeito. |
| BR-SPI-07 | Liquidação automática pode ser desligada (`PUT /spi/v1/simulations/auto-settle`) para os roteiros que dirigem os status à mão. Desligada, o evento é descartado. |
| BR-SPI-08 | `POST /spi/v1/simulations/incoming-pix`: Pix vindo de **outro banco** para uma conta nossa. |

## Contrato HTTP
| Método e rota | Corpo → resposta |
|---|---|
| `POST /spi/v1/simulations/incoming-pix` | `{accountId, amount, txid?, payerName?}` → 202 `{endToEndId}`; conta desconhecida → 404 |
| `PUT /spi/v1/simulations/auto-settle` | `{enabled}` → 200 `{enabled}` |
| `POST /spi/v1/automatic/authorizations/{idRec}/{approval\|rejection\|cancellation}` | Pix Automático (contrato rascunho do ms) → 200 |

## Contrato de eventos (mudança compatível no ms)
`PaymentOrderEvent` ganha, com default `null`: `destinationIspb`, `destinationBranch`, `destinationAccount`, `destinationAccountType`, `txid`.
São os dados que um pacs.008 leva; sem documento.

## Cenários
```gherkin
Scenario: BR-SPI-02 Pix entre contas da casa
  Given uma ordem RESERVED de 50.00 para a conta 100002 do ISPB da instituição
  When o evento chega
  Then saem SENT, SETTLED e um payment-settled para a conta 100002

Scenario: BR-SPI-04 rejeição
  Given uma ordem RESERVED de 88.88
  Then saem SENT e REJECTED (AC03) e nenhum payment-settled
```
