# 07 — Requisitos não funcionais

Os `NFR-01` a `NFR-08` (padrão de código, erros, idempotência, Kafka, mTLS, testes) estão na
[visão geral das specs](specs/00-visao-geral.md). Complementos:

| Tema | O que há |
|---|---|
| Segurança | mTLS com lista de CNs por serviço; chave privada cifrada em Docker secret; PII mascarada no log; tela só em `127.0.0.1`, com proteção contra DNS rebinding e CSRF |
| Segredos | `.secrets/` fora do git e das imagens; certificados de dev valem 365 dias |
| Resiliência | operações repetidas pelo ms são idempotentes; consumers com retry e DLT; `restart: unless-stopped` |
| Saúde | `/actuator/health` na porta 8081, só dentro da rede (`BR-TLS-04`) |
| Observabilidade | traces OTLP para o collector do ms; logs no Loki e painéis no Grafana do ms |
| Portabilidade | Linux com Docker; Compose 2.24 ou mais novo; Git 2.42 ou mais novo (repositório SHA-256) |

**Sem meta de desempenho e sem teste de carga** nas peças: os números de carga do ms não valem para este ambiente.
