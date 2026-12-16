# Runbook — Pix recusado ou parado

| Situação | O que é | O que fazer |
|---|---|---|
| `REJECTED` com 88.88, 99.99 ou erro com 66.66 / 50.50 | gatilhos de teste (specs 01 e 02) | use outro valor |
| `422 PIX-422-050` | limite do ms (dispositivo não cadastrado: R$ 1.000 por dia) | espere o dia virar ou pague de outra conta |
| parado em `RESERVED` | liquidação automática desligada (o `demo-flow` a desliga) | `PUT /spi/v1/simulations/auto-settle {"enabled": true}` (BR-SPI-07) |
| parado em `VALIDATED` | ledger fora ou circuito aberto | `docker compose ps core-ledger` e o log do app |
| liquidou e o saldo do recebedor não mudou | crédito assíncrono | veja `pix.received.v1` e a DLT no Kafka UI |
