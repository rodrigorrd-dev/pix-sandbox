# SPEC 06 — Front web de teste (`frontend/`)

**SÓ DESENVOLVIMENTO.** Tela para exercitar o fluxo Pix no ambiente local. Node 22, sem dependências externas.

## Arquitetura
```
navegador ──HTTP (127.0.0.1)──► servidor Node (BFF) ──JWT──► ms-pix-manager
                                                  └──mTLS──► core-ledger, spi-gateway, utilitarios
```
O navegador nunca recebe certificado, chave privada, segredo de client nem token: tudo fica no servidor.

| Variável | Uso |
|---|---|
| `PIX_MTLS_CERTIFICATE`, `PIX_MTLS_PRIVATE_KEY`, `PIX_MTLS_PRIVATE_KEY_PASSWORD`, `PIX_MTLS_CA` | par `operator` (SPEC 05). Valor = PEM, `file:caminho` ou arquivo em `/run/secrets/`; sem nada, `.secrets/mtls` |
| `PIX_API_URL`, `LEDGER_URL`, `SPI_URL`, `UTILITIES_URL`, `KEYCLOAK_TOKEN_URL` | destinos |
| `KEYCLOAK_PUBLIC_HOST` | `Host` enviado ao pedir o token pela rede interna, para o emissor bater com o que o app aceita |
| `PIX_CLIENT_SECRET` | segredo dos clients de dev do Keycloak |
| `HOST`, `PORT` | escuta (padrão `127.0.0.1:18000`) |

## Regras
| ID | Regra |
|---|---|
| BR-WEB-01 | Só passam as rotas da lista de permissões (método + caminho); o resto é 404. Não é um proxy aberto. |
| BR-WEB-02 | `Host` diferente de `localhost`/`127.0.0.1` ⇒ 421 (DNS rebinding). |
| BR-WEB-03 | Escrita sem o cabeçalho `X-Pix-Web: 1` ⇒ 403 (CSRF). |
| BR-WEB-04 | `/api/pix/v2/**` usa o token `pix-partner-dev`; `/v1/**` usa o `pix-backoffice-dev`. |
| BR-WEB-05 | O fluxo completo roda na tela e por `npm run flow` (mesmo código), com resultado por etapa. |

## Fluxo completo
Chaves (EVP e e-mail com código) → Pix por chave e por copia e cola entre as duas contas → Pix de outro banco → cobrança paga
com webhook assinado → devolução → Pix Agendado (criar e cancelar) → MED (abrir, aceitar, devolver até `CLOSED`) →
Pix Automático (autorizar, cobrar, cancelar) → recusas (99.99 sem saldo, 88.88 rejeitado pelo SPI).

O ms aplica o limite de dispositivo não cadastrado (R$ 1.000,00 por dia), e ele vale aqui. Cada rodada gasta R$ 13,50 do limite do
pagador; as recusas saem da "Minha conta" porque ordem recusada devolve o limite. Esgotado o limite, a tela mostra o `PIX-422-050`.

## Definition of Done
`npm test` verde, com o piso de cobertura do `package.json` (servidor e `public/flow.js`; a tela em si, `app.js`, é conferida no navegador) · `docker compose up -d --build` com `web` saudável · `npm run flow` verde.
