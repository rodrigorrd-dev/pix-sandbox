# 03 — Arquitetura

## Contexto (C4)
```mermaid
flowchart LR
  dev(("Desenvolvedor")) --> web["Tela de teste"]
  dev --> scripts["Roteiros em scripts/"]
  web --> app["ms-pix-manager"]
  scripts --> app
  app --> pecas["Peças simuladas<br/>(este repositório)"]
  web --> pecas
```

## Contêineres
```mermaid
flowchart LR
  web["frontend (BFF Node)"] -->|HTTP, JWT| app(["ms-pix-manager"])
  web -->|HTTPS mTLS| ledger["ms-core-ledger"]
  web -->|HTTPS mTLS| spi["ms-spi-gateway"]
  web -->|HTTPS mTLS| utl["ms-utilitarios-pix"]
  app -->|HTTPS mTLS| ledger
  app -->|HTTPS mTLS| dict["ms-dict-gateway"]
  app -->|HTTPS mTLS| spi
  app -->|HTTPS mTLS: OTP| utl
  app <-->|Kafka Avro| spi
  app -->|Kafka: pix.received.v1| ledger
  spi -->|HTTPS mTLS| utl
  utl -->|HTTPS mTLS| ledger
  utl -->|HTTPS mTLS| dict
  app -->|HTTPS: webhook e QR| utl
  ledger --> db1[("Postgres coreledger")]
  dict --> db2[("Postgres dictgateway")]
```
Infraestrutura (Postgres, Kafka, Schema Registry, Keycloak, observabilidade) e o app vêm do compose do ms, incluído pelo
[`docker-compose.yml`](../docker-compose.yml); [`compose/ms-override.yml`](../compose/ms-override.yml) troca os mocks pelas peças.

## Um Pix entre duas contas locais
```mermaid
sequenceDiagram
  participant W as Tela
  participant M as ms-pix-manager
  participant D as DICT
  participant L as Ledger
  participant S as SPI
  W->>M: POST /v1/payment-orders
  M->>D: consulta a chave
  M->>L: reserva o saldo do pagador
  M-)S: pix.payment.v1 (RESERVED)
  S-)M: payment-status SENT, SETTLED
  M->>L: confirma a reserva (debita)
  S-)M: payment-settled (destino é da casa)
  M-)L: pix.received.v1 (credita o recebedor)
```

## Pacotes de cada serviço
`br.com.pixmanager.<peça>`: `api/` (REST e consumers) → `core/` (domínio e casos de uso, Java puro, `port/in` e `port/out`) ←
`infrastructure/` (persistência, Kafka, HTTP); `shared/` (config, erros, log, segurança). ArchUnit verifica em cada serviço.

## Decisões
| ID | Decisão | Motivo |
|---|---|---|
| ADR-01 | Um projeto Maven por peça, sem módulo comum | cada uma pode virar repositório ou ser trocada pelo sistema real |
| ADR-02 | Repositório separado do ms, com o ms como pasta irmã | o ms fica só com o que vai para produção |
| ADR-03 | SPI sem estado, `messageId` determinístico | o inbox do ms descarta a repetição |
| ADR-04 | Ledger e DICT com PostgreSQL; utilitários em memória | saldo e chave precisam sobreviver a reinício; o resto é descartável |
| ADR-05 | Tela em Node sem dependências, com BFF | o navegador nunca recebe certificado nem token |
