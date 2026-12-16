# pix-sandbox

Ambiente local para fazer um Pix de ponta a ponta com o [`ms-pix-manager`](https://github.com/rodrigorrd-dev/ms-pix-manager): as peças que ficam **fora** dele,
simuladas, e uma tela para testar o fluxo inteiro.

> **Só desenvolvimento.** Dinheiro, contas e Banco Central são fictícios. Nada daqui vai para produção.

## Subir
Precisa de Docker (com Compose 2.24 ou mais novo), `openssl` e Python 3.

```bash
git clone https://github.com/rodrigorrd-dev/ms-pix-manager.git
git clone https://github.com/rodrigorrd-dev/pix-sandbox.git      # ao lado do ms
cd pix-sandbox
./up.sh                              # gera os certificados de dev, sobe tudo e espera o build
python3 scripts/e2e-pix.py           # um Pix cai na conta do recebedor
```
Abra **http://localhost:18000** e clique em **Rodar tudo**.

> O ms precisa ter o perfil `mtls` e os campos de destino no evento `payment-order-event` (veja
> [contratos](docs/06-events-messaging.md)). Use uma versão dele que já traga essas mudanças.

## O que há aqui
| Peça | Pasta | Porta | Papel |
|---|---|---|---|
| Tela de teste | [`frontend/`](frontend) | 18000 | Node, sem dependências: fluxo completo e operações manuais |
| Ledger | [`services/ms-core-ledger`](services/ms-core-ledger) | 18092 | saldo, reserva, crédito, extrato |
| DICT | [`services/ms-dict-gateway`](services/ms-dict-gateway) | 18091 | chaves Pix e MED |
| SPI | [`services/ms-spi-gateway`](services/ms-spi-gateway) | 18093 | liquidação (no lugar do Banco Central) |
| Utilitários | [`services/ms-utilitarios-pix`](services/ms-utilitarios-pix) | 18090 / 18443 | dados fictícios, BR Code, código OTP, webhook, QR dinâmico |

Infraestrutura (Postgres, Kafka, Keycloak, observabilidade) e o próprio app vêm do `docker-compose.yml` do ms, incluído pelo
[compose deste repositório](docker-compose.yml). As peças falam entre si com **mTLS**.

## Como usar cada recurso
| Recurso | URL / comando | Como usar |
|---|---|---|
| **Tela de teste** | http://localhost:18000 | **Rodar tudo** executa o fluxo; há também operações manuais |
| **API do ms** e Swagger | http://localhost:8088/swagger-ui/index.html | token do Keycloak; veja o README do [ms](https://github.com/rodrigorrd-dev/ms-pix-manager) |
| **Peças (mTLS)** | `curl --cacert .secrets/mtls/ca.crt --cert .secrets/mtls/operator.crt --key .secrets/mtls/operator.key --pass "$(cat .secrets/mtls/password)" https://localhost:18092/ledger/v1/accounts/00000000-0000-0000-0000-000000000001` | rotas em [05](docs/05-api-contracts.md) |
| **Postman** | [`docs/postman/`](docs/postman/README.md) | collection gerada dos OpenAPI |
| **Kafka UI** | http://localhost:18080 | tópicos, schemas e lag |
| **Keycloak** | http://localhost:18180 | realm `pix` (credenciais de dev no README do ms) |
| **Grafana** | http://localhost:13000 | logs e traces |

## Testar o fluxo
| Comando | O que faz |
|---|---|
| `python3 scripts/e2e-pix.py` | Pix por chave, por copia e cola e vindo de outro banco, conferindo saldo |
| `python3 scripts/demo-flow.py` | todo o produto, com as falhas (chaves, QR, webhook, agendado, MED, Pix Automático) |
| `cd frontend && npm run flow` | o mesmo fluxo da tela, no terminal |
| `python3 scripts/simulate-spi.py --help` | publica eventos do SPI à mão |
| `python3 scripts/brcode.py --help` | gera um copia e cola |

**Gatilhos de falha:** 99.99 sem saldo · 66.66 conta bloqueada · 50.50 ledger indisponível · 88.88 rejeitado pelo SPI · chave com
`naoexiste` não encontrada.

## Desenvolvimento
```bash
./mvn.sh -f services/ms-core-ledger/pom.xml verify   # uma peça (Maven em contêiner)
cd frontend && npm test                              # tela
python3 scripts/check-docs.py                        # documentação em dia
./scripts/sync-contracts.sh --check                  # contrato igual ao do ms
docker compose up -d --build core-ledger             # reconstruir uma peça
docker compose down                                  # parar (`-v` apaga os dados)
```

## Configuração
Sem `.env` valem os padrões; para mudar portas ou o local do ms: `cp .env.example .env`.

## Documentação
| Documento | Conteúdo |
|---|---|
| [Índice](docs/00-index.md) | ordem de leitura e todos os documentos |
| [Arquitetura](docs/03-architecture.md) · [APIs](docs/05-api-contracts.md) · [Eventos](docs/06-events-messaging.md) | como funciona |
| [Specs](docs/specs/00-visao-geral.md) | regras de cada peça |
| [Runbooks](docs/runbooks/README.md) | quando algo falha |
| [Pendências](docs/pendencias-funcionais.md) · [Fidelidade](docs/09-simulation-fidelity.md) | o que não é real ou falta |

A [wiki](https://github.com/rodrigorrd-dev/pix-sandbox/wiki) é gerada destes arquivos a cada push na `main`.
Contribuição, branches e quadro: [CONTRIBUTING.md](CONTRIBUTING.md). Segurança: [SECURITY.md](SECURITY.md).
