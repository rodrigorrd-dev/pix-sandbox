# 04 — Modelo de dados

Migrações por Liquibase, uma base por serviço com estado (criadas pelo `db-init` do compose).

## `coreledger` (ms-core-ledger)
```mermaid
erDiagram
  account ||--o{ reservation : bloqueia
  account ||--o{ posting : movimenta
  account { uuid id PK
    text holder_name
    numeric balance
    numeric held
    boolean active }
  reservation { text idempotency_key PK
    text ledger_ref
    uuid account_id FK
    numeric amount
    text purpose
    text status }
  posting { bigint id PK
    uuid account_id FK
    numeric amount
    text direction
    text reference
    timestamptz created_at }
```
Disponível = `balance - held`. `UNIQUE (reference, direction)` em `posting` impede lançar o mesmo movimento duas vezes.

## `dictgateway` (ms-dict-gateway)
| Tabela | Chave | Colunas |
|---|---|---|
| `dict_entry` | `key` | tipo, `cid`, ISPB, agência, conta, tipo de conta, documento e nome do titular (**fictícios**), data de registro |
| `funds_recovery` | `id` | `end_to_end_id`, cancelado |

## Sem banco
`ms-spi-gateway` não guarda estado (só a chave de liquidação automática, em memória). `ms-utilitarios-pix` guarda em memória os
últimos códigos OTP e entregas de webhook; reiniciar apaga.

## Dados fictícios
Contas, titulares, CPFs e chaves estão na [spec 04](specs/04-ms-utilitarios-pix.md). Os ids são os mesmos do seed do ms.
