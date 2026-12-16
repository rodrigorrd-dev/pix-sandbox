# SPEC 03 — ms-dict-gateway

**Objetivo:** o diretório de chaves (DICT) e as notificações de infração (MED). PostgreSQL (`dictgateway`).

## Requisitos
| ID | Regra |
|---|---|
| BR-DICT-01 | Registrar chave devolve `cid`; repetir o registro do mesmo dono/conta devolve o mesmo `cid`. |
| BR-DICT-02 | Chave já registrada para **outra** conta → 409. |
| BR-DICT-03 | Remover é idempotente. |
| BR-DICT-04 | Consulta: chave registrada devolve titular e conta. |
| BR-DICT-05 | Chave que contém `naoexiste` → 404. |
| BR-DICT-06 | Demais chaves desconhecidas são de "outro banco": titular fictício (ISPB `60746948`). Desligável (`DICT_EXTERNAL_FALLBACK=false` → 404). |
| BR-DICT-07 | MED: abrir pedido de recuperação devolve `id`; cancelar é idempotente. |

## Contrato HTTP
`POST /dict/v1/entries` · `POST /dict/v1/entries/deletion` · `POST /dict/v1/entries/lookup` ·
`POST /dict/v1/funds-recoveries` · `POST /dict/v1/funds-recoveries/{id}/cancellation`
(formatos: os de `DictGatewayHttpAdapter` e `MedGatewayHttpAdapter`).

## Cenário
```gherkin
Scenario: BR-DICT-04 chave da casa
  Given a chave minha.conta@example.com registrada para a conta 100002
  When ela é consultada
  Then a resposta traz a conta 100002 no ISPB da instituição
```
