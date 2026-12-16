# pix-sandbox

Ambiente local para fazer um Pix de ponta a ponta com o [`ms-pix-manager`](https://github.com/rodrigorrd-dev/ms-pix-manager): as peças que ficam **fora** dele,
simuladas, e uma tela para testar o fluxo inteiro.

> **Só desenvolvimento.** Dinheiro, contas e Banco Central são fictícios. Nada daqui vai para produção.

## Como rodar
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
> [contratos](docs/02-integration-contracts.md)). Use uma versão dele que já traga essas mudanças.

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

## Roteiros
| Comando | O que faz |
|---|---|
| `python3 scripts/e2e-pix.py` | Pix por chave, por copia e cola e vindo de outro banco, conferindo saldo |
| `python3 scripts/demo-flow.py` | todo o produto, com as falhas (chaves, QR, webhook, agendado, MED, Pix Automático) |
| `cd frontend && npm run flow` | o mesmo fluxo da tela, no terminal |
| `python3 scripts/simulate-spi.py --help` | publica eventos do SPI à mão |
| `python3 scripts/brcode.py --help` | gera um copia e cola |
| `./scripts/sync-contracts.sh --check` | confere se o contrato copiado ainda é o do ms |

## Documentação
Comece pelo [índice](docs/00-index.md). Contribuição, branches e quadro: [CONTRIBUTING.md](CONTRIBUTING.md). Segurança:
[SECURITY.md](SECURITY.md).
