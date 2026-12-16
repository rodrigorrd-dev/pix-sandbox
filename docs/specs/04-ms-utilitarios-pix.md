# SPEC 04 — ms-utilitarios-pix

**Objetivo:** ser a fonte única dos dados fictícios e fazer o papel de tudo que está fora do banco. Estado em memória.

## Dados fictícios
| Conta | Id | Titular | CPF | Agência/conta | Saldo inicial | Chave |
|---|---|---|---|---|---|---|
| Pagador | `…0001` | Fulano de Tal | 52998224725 | 0001/100001 | 10000.00 | EVP `123e4567-e89b-42d3-a456-426655440000` |
| **Minha conta** | `…0002` | Minha Conta Teste | 39053344705 | 0001/100002 | 0.00 | e-mail `minha.conta@example.com` |
| Externa | — | Maria Beneficiária | 11144477735 | ISPB 60746948, 0001/987654 | — | qualquer chave não registrada |

## Requisitos
| ID | Regra |
|---|---|
| BR-UTL-01 | No start, abrir as contas no core-ledger e registrar as chaves no DICT; repetir até os serviços responderem. Idempotente. |
| BR-UTL-02 | `GET /mock/v1/accounts` e `/{id}` expõem os dados acima (usado pelo spi-gateway). |
| BR-UTL-03 | `POST /mock/v1/br-codes` gera o "copia e cola" estático com CRC16. |
| BR-UTL-04 | OTP: `POST /otp/v1/messages` (202) e `GET /otp/v1/last?destination=`. Guarda os 50 últimos. |
| BR-UTL-05 | Webhook (HTTPS): `/webhook-receiver/{ok\|fail}/pix` confere HMAC e timestamp (±300 s); `GET /webhook-receiver/last`. |
| BR-UTL-06 | `GET /qr/v2/{nome}`: payload JWS RS256 (`ok`, `v-<valor>`, `paga`, `expirada`, `adulterado`). |

O `seed` do banco do ms (`docker/seed`) usa os mesmos ids e documentos da tabela.
