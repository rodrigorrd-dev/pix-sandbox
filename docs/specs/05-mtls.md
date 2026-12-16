# SPEC 05 — mTLS entre os serviços

**Objetivo:** tráfego entre os serviços cifrado e autenticado nos dois sentidos, sem chave no repositório nem na imagem.
Ligado pelo profile `mtls` (o compose liga). Substitui o NFR-06 da visão geral no tráfego HTTP interno.

## Variáveis secretas
| Nome | Conteúdo (PEM) |
|---|---|
| `PIX_MTLS_CERTIFICATE` | certificado (chave **pública**) do serviço |
| `PIX_MTLS_PRIVATE_KEY` | chave **privada** do serviço, **cifrada** (PKCS#8, AES-256) |
| `PIX_MTLS_PRIVATE_KEY_PASSWORD` | senha que decifra a chave privada |
| `PIX_MTLS_CA` | certificado da CA que assina os pares |

No compose são Docker secrets montados em `/run/secrets/<NOME>` (`configtree`). Em hml/prd o cofre injeta os mesmos nomes.
Em dev os pares são gerados por `scripts/gen-mtls-certs.sh` em `.secrets/` (fora do git e da imagem).

## Requisitos
| ID | Regra |
|---|---|
| BR-TLS-01 | Sem certificado de cliente assinado pela CA, o handshake falha. |
| BR-TLS-02 | Certificado válido mas fora da lista do serviço (CN) → 403. |
| BR-TLS-03 | Faltou uma das variáveis com o profile `mtls` ⇒ o serviço não sobe. |
| BR-TLS-04 | Health fica na porta de gerenciamento 8081, HTTP, **não publicada**. |
| BR-TLS-05 | A porta externa do utilitarios (8443) só aceita `POST /webhook-receiver/*/pix` e `GET /qr/v2/*` (simula terceiros, sem certificado de cliente). |

## Quem pode chamar quem
| Serviço | CNs aceitos |
|---|---|
| core-ledger, dict-gateway | `pix-manager`, `utilitarios`, `operator` |
| spi-gateway | `pix-manager`, `operator` |
| utilitarios (18090) | `pix-manager`, `spi-gateway`, `operator` |

`operator` é o certificado dos roteiros rodados no host.

## Fora do escopo
Kafka, Schema Registry e Postgres (o ms já tem os profiles `kafka-tls`/`kafka-mtls`); API pública do ms (JWT); rotação automática.
