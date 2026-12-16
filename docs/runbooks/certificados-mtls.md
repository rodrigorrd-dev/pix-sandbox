# Runbook — Certificados mTLS

| Sintoma | Causa provável | O que fazer |
|---|---|---|
| handshake falha depois de um ano | os pares de dev valem 365 dias | `./scripts/gen-mtls-certs.sh --force` e `docker compose up -d --force-recreate` |
| handshake falha logo após o `--force` | serviço ainda com o par antigo | `docker compose up -d --force-recreate` |
| 403 entre serviços | o CN do chamador não está na lista da peça | tabela da [spec 05](../specs/05-mtls.md) |
| serviço não sobe no perfil `mtls` | falta uma das quatro variáveis (BR-TLS-03) | confira `docker compose config` e a pasta `.secrets/mtls` |

Testar à mão:
```bash
S=.secrets/mtls
curl --cacert $S/ca.crt --cert $S/operator.crt --key $S/operator.key --pass "$(cat $S/password)" \
  https://localhost:18092/ledger/v1/accounts/00000000-0000-0000-0000-000000000001
```
