# 01 — Arquitetura

## Peças
```mermaid
flowchart LR
  web["frontend (tela de teste)"] -->|HTTP, JWT| app(["ms-pix-manager"])
  web -->|HTTPS mTLS| ledger["ms-core-ledger"]
  web -->|HTTPS mTLS| spi["ms-spi-gateway"]
  web -->|HTTPS mTLS| utl["ms-utilitarios-pix"]
  app -->|HTTPS mTLS| ledger
  app -->|HTTPS mTLS| dict["ms-dict-gateway"]
  app -->|HTTPS mTLS| spi
  app -->|HTTPS mTLS: código OTP| utl
  app <-->|Kafka Avro| spi
  app -->|Kafka: pix.received.v1| ledger
  spi -->|HTTPS mTLS| utl
  utl -->|HTTPS mTLS| ledger
  utl -->|HTTPS mTLS| dict
  app -->|HTTPS: webhook e QR, porta externa| utl
```

## Um Pix entre duas contas locais
```
POST /v1/payment-orders ─► ms-pix-manager ──consulta──► DICT
                               │ reserva ────────────► ledger (bloqueia o saldo do pagador)
                               ▼ pix.payment.v1
                             SPI ── SENT, SETTLED ──► pix.spi.payment-status.v1 ──► ms (confirma o débito)
                               └─ destino é da casa ─► pix.spi.payment-settled.v1 ─► ms (Pix recebido)
                                                                  ▼ pix.received.v1
                                                              ledger (credita o recebedor)
```

## Real ou simulado
| Aqui | No mundo real | Fidelidade |
|---|---|---|
| `ms-core-ledger` | core bancário | regras de saldo e idempotência de verdade, modelo simplificado |
| `ms-dict-gateway` | DICT do Banco Central | contrato mínimo que o ms usa; não é o contrato oficial |
| `ms-spi-gateway` | SPI (pacs.008/002/004) | responde sucesso ou rejeita por gatilho; sem ISO 20022 |
| `ms-utilitarios-pix` | clientes, outros PSPs, notificação | dados fictícios, estado em memória |

Passar aqui prova que o `ms-pix-manager` cumpre o **fluxo**, não que está integrado ao Pix: isso exige ser participante,
ISPB real, RSFN, certificados ICP-Brasil e homologação.

## Padrão de código
Cada serviço é um projeto Maven independente, hexagonal (`api → core ← infrastructure`), verificado por ArchUnit. As regras
comuns são os `NFR-*` da [visão geral das specs](specs/00-visao-geral.md).
