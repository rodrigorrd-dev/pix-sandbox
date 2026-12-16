# 01 — RFC: pix-sandbox

## Objetivo
Fazer um Pix completo (pagar, liquidar e **cair na conta do recebedor**) numa máquina de desenvolvimento, sem ser participante do
Pix, usando o [`ms-pix-manager`](https://github.com/rodrigorrd-dev/ms-pix-manager) sem atalhos no código dele.

## Ponto de partida
O ms cuida da gestão do Pix e depende de sistemas que não são dele: core bancário, DICT, SPI, notificação e um pagador ou
recebedor externo. Os mocks em Python do ms respondem a chamadas isoladas, mas não mantêm saldo nem liquidam, então o dinheiro
não chega a lugar nenhum.

## Alvo
| Peça | Entrega |
|---|---|
| Ledger com saldo real | débito e crédito conferíveis no extrato |
| DICT com chaves persistidas | pagar por chave entre contas da casa |
| SPI que responde por evento | a ordem liquida sozinha e o Pix chega ao recebedor |
| Utilitários | dados fictícios, BR Code, OTP, webhook, QR dinâmico |
| mTLS entre as peças | certificado obrigatório, chave fora do git |
| Tela de teste | o fluxo inteiro em um clique, sem expor segredo no navegador |

## Não objetivos
SPI e DICT do Banco Central, ISO 20022, RSFN, liquidação em conta PI, ICP-Brasil, homologação, produção.

## Lacunas conhecidas
Veja [pendências](pendencias-funcionais.md) e [fidelidade](09-simulation-fidelity.md).

## Definição de pronto de uma mudança
Spec atualizada → teste citando o ID → código → `verify` da peça ou `npm test` verde → ponta a ponta verde quando mexer no fluxo →
README e `docs/` atualizados → PR com CI verde.
