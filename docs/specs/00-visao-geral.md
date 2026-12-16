# Specs — peças externas simuladas (Specification-Driven Development)

Objetivo: um Pix completo (pagar → liquidar → **cair na conta do recebedor**) rodando local, faltando para produção só
o que depende de **ser participante do Pix** (SPI e DICT do Banco Central, RSFN, ISPB real).

Ordem de trabalho por serviço: spec (este diretório) → testes com o ID da regra no `@DisplayName` → código.

> As peças vivem no repositório `pix-sandbox`; o `ms-pix-manager` fica em repositório próprio.

| Serviço (`services/`) | Spec | Porta host | Papel | O que é simulado |
|---|---|---|---|---|
| `ms-spi-gateway` | [01](01-ms-spi-gateway.md) | 18093 | pacs.008/002/004 ↔ Kafka | a liquidação no SPI do BC |
| `ms-core-ledger` | [02](02-ms-core-ledger.md) | 18092 | saldo, reserva, crédito, extrato | nada (ledger real, simplificado) |
| `ms-dict-gateway` | [03](03-ms-dict-gateway.md) | 18091 | chaves e MED | o DICT do BC |
| `ms-utilitarios-pix` | [04](04-ms-utilitarios-pix.md) | 18090 / 18443 (TLS) | dados fictícios, BR Code, OTP, webhook, QR dinâmico | o mundo externo (clientes, outros PSPs) |

O mTLS entre eles (e com o ms) está na [spec 05](05-mtls.md). A tela de teste do fluxo (`frontend/`, http://localhost:18000) está na [spec 06](06-front-web.md).

## Fluxo de um Pix entre duas contas locais
```
POST /v1/payment-orders ─► ms-pix-manager ──lookup──► dict-gateway
                               │ reserva ────────────► core-ledger (bloqueia saldo do pagador)
                               ▼ pix.payment.v1 (PaymentReserved)
                          spi-gateway ── SENT, SETTLED ─► pix.spi.payment-status.v1 ─► ms (confirma débito no ledger)
                               └─ destino é o nosso ISPB ─► pix.spi.payment-settled.v1 ─► ms (Pix recebido)
                                                                  ▼ pix.received.v1
                                                             core-ledger (CREDITA o recebedor)
```

## Diretrizes comuns (herdadas do ms-pix-manager)
| ID | Regra |
|---|---|
| NFR-01 | Java 21, Spring Boot 3, hexagonal: `api → core ← infrastructure`; `core` é Java puro; `*UseCase`, `*PortOut`, `*Adapter`; sem `Impl`. Verificado por ArchUnit em cada serviço. |
| NFR-02 | Identificadores em inglês (termos regulatórios literais); texto em pt-BR. |
| NFR-03 | Erros em `application/problem+json`; no contrato com o ms: 4xx = recusa de negócio (sem retry), 429/503/5xx = falha técnica. |
| NFR-04 | Toda operação que o ms repete é idempotente. |
| NFR-05 | Kafka: Avro + Schema Registry; os `.avsc` do ms-pix-manager (copiados em `contracts/avro`) são a fonte única; erro de negócio ⇒ DLT, técnico ⇒ retry. |
| NFR-06 | Entre o ms e as peças, e entre as peças, mTLS obrigatório no profile `mtls` ([05](05-mtls.md)); sem o profile, HTTP puro (só testes e IDE). |
| NFR-07 | Mesmos padrões de código do ms: contrato REST (interface) separado do `*ControllerImpl`, DTOs em `dto/request` e `dto/response`, persistência JPA (`entity`/`repository`/`adapter`/`mapper`) com Liquibase, `shared/properties`, catálogo `ErrorCodes`, log com máscara de PII, profiles `local`/`hml`/`prd`, piso de cobertura no `verify`: 85% de linhas no core e no serviço inteiro, 65% de branches. |
| NFR-08 | Toda regra `BR-*` tem teste que cita o ID; o mTLS é testado em cada serviço com uma PKI descartável gerada no próprio teste. |

## Definition of Done
`./mvn.sh -f services/<nome>/pom.xml verify` verde · `docker compose up -d --build` saudável · `python3 scripts/e2e-pix.py` verde.

## Fora do escopo (só com participação real no Pix)
SPI/DICT do BC, mensagens ISO 20022 assinadas, RSFN, liquidação em conta PI, certificados ICP-Brasil, homologação.
