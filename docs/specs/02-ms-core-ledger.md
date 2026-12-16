# SPEC 02 — ms-core-ledger

**Objetivo:** o "core bancário": saldo por conta, reserva idempotente e crédito do Pix recebido. PostgreSQL (`coreledger`).

## Requisitos
| ID | Regra |
|---|---|
| BR-LDG-01 | Reserva bloqueia o valor: exige `balance - held >= amount` (UPDATE atômico, sem corrida). |
| BR-LDG-02 | Idempotente por `idempotencyKey`: repetir devolve o mesmo `ledgerRef` sem bloquear de novo. |
| BR-LDG-03 | Confirmar debita o saldo e libera o bloqueio; cancelar só libera. Repetir não tem efeito; inverter uma decisão é recusado. |
| BR-LDG-04 | Recusas (422): `INSUFFICIENT_FUNDS`, `ACCOUNT_BLOCKED`, `ACCOUNT_NOT_FOUND`, `RESERVATION_NOT_FOUND`, `RESERVATION_ALREADY_DECIDED`. |
| BR-LDG-05 | `pix.received.v1` credita `receiverAccountId`, uma única vez por `endToEndId`. Conta desconhecida ⇒ DLT. |
| BR-LDG-06 | Todo movimento de saldo gera um lançamento no extrato. |
| BR-LDG-07 | Gatilhos de dev: reserva de `99.99` → `INSUFFICIENT_FUNDS`, `66.66` → `ACCOUNT_BLOCKED`, `50.50` → 503. Desligáveis (`LEDGER_SIMULATIONS=false`). |

## Contrato HTTP
| Método e rota | Corpo → resposta |
|---|---|
| `POST /ledger/v1/reservations` | `{idempotencyKey, accountId, amount, purpose}` → `{ledgerRef}` |
| `POST /ledger/v1/reservations/{key}/confirmation` \| `/cancellation` | → `{ledgerRef}` |
| `POST /ledger/v1/accounts` | `{accountId, holderName, initialBalance}` → 200 (cria se não existir; nunca altera saldo existente) |
| `GET /ledger/v1/accounts/{id}` | `{accountId, holderName, balance, held, available}`; 404 |
| `GET /ledger/v1/accounts/{id}/statement` | lançamentos, mais recente primeiro |

## Cenários
```gherkin
Scenario: BR-LDG-03 pagamento liquidado
  Given uma conta com 100.00 e uma reserva de 40.00
  When a reserva é confirmada duas vezes
  Then o saldo é 60.00, o bloqueado 0.00 e há um único débito

Scenario: BR-LDG-05 dinheiro cai na conta
  Given uma conta com 0.00
  When o mesmo PixReceived de 50.00 chega duas vezes
  Then o saldo é 50.00
```
