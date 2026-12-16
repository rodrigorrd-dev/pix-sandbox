# 05 — Contratos de API

Erros em `application/problem+json`. Na conversa com o ms: **4xx** é recusa de negócio (sem retry); **429/503/5xx** é falha
técnica. Os formatos que o ledger e o DICT recebem são os dos adapters do ms (`infrastructure/rest`).

Os OpenAPI em `docs/api/` são gerados dos serviços no ar (`/v3/api-docs`, com o certificado `operator`); regere-os quando uma
rota mudar. Para Postman: [`docs/postman/`](postman/README.md).

## ms-core-ledger (18092)
Certificados aceitos: pix-manager, utilitarios, operator. [OpenAPI](api/core-ledger.openapi.json)

| Método | Rota | Códigos |
|---|---|---|
| `POST` | `/ledger/v1/accounts` | 200 |
| `GET` | `/ledger/v1/accounts/{id}` | 200 |
| `GET` | `/ledger/v1/accounts/{id}/statement` | 200 |
| `POST` | `/ledger/v1/reservations` | 200 |
| `POST` | `/ledger/v1/reservations/{key}/cancellation` | 200 |
| `POST` | `/ledger/v1/reservations/{key}/confirmation` | 200 |

## ms-dict-gateway (18091)
Certificados aceitos: pix-manager, utilitarios, operator. [OpenAPI](api/dict-gateway.openapi.json)

| Método | Rota | Códigos |
|---|---|---|
| `POST` | `/dict/v1/entries` | 200 |
| `POST` | `/dict/v1/entries/deletion` | 200 |
| `POST` | `/dict/v1/entries/lookup` | 200 |
| `POST` | `/dict/v1/funds-recoveries` | 200 |
| `POST` | `/dict/v1/funds-recoveries/{id}/cancellation` | 200 |

## ms-spi-gateway (18093)
Certificados aceitos: pix-manager, operator. [OpenAPI](api/spi-gateway.openapi.json)

| Método | Rota | Códigos |
|---|---|---|
| `POST` | `/spi/v1/automatic/authorizations/{idRec}/{action}` | 200 |
| `PUT` | `/spi/v1/simulations/auto-settle` | 200 |
| `POST` | `/spi/v1/simulations/incoming-pix` | 200 |

## ms-utilitarios-pix (18090; 18443 para webhook e QR)
Certificados aceitos: pix-manager, spi-gateway, operator. [OpenAPI](api/utilitarios.openapi.json)

| Método | Rota | Códigos |
|---|---|---|
| `GET` | `/mock/v1/accounts` | 200 |
| `GET` | `/mock/v1/accounts/{id}` | 200 |
| `POST` | `/mock/v1/br-codes` | 200 |
| `GET` | `/otp/v1/last` | 200 |
| `POST` | `/otp/v1/messages` | 200 |
| `GET` | `/qr/v2/{name}` | 200 |
| `GET` | `/webhook-receiver/last` | 200 |
| `POST` | `/webhook-receiver/{mode}/pix` | 200 |

## BFF da tela (18000)
Só repassa o que está na lista de permissões de [`frontend/src/routes.mjs`](../frontend/src/routes.mjs) (`BR-WEB-01`), para o ms
(`/v1`, `/api/pix/v2`), o ledger (leitura), o SPI (simulações) e os utilitários. Escrita exige o cabeçalho `X-Pix-Web: 1`.
