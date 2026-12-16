# 09 — Fidelidade da simulação

Passar aqui prova que o `ms-pix-manager` cumpre o **fluxo**, não que está integrado ao Pix.

| Tema | Aqui | No Pix real |
|---|---|---|
| Liquidação | evento Kafka imediato | SPI com pacs.008/002/004 (ISO 20022) assinadas, via RSFN, em conta PI |
| Chaves | contrato mínimo que o ms usa | API DICT oficial, com portabilidade, reivindicação, reconciliação por CID e limites de consulta |
| MED | abrir e cancelar recuperação | fluxo com prazos regulatórios e bloqueio em cadeia |
| Pix Automático | respostas no contrato rascunho do ms | jornadas e prazos do regulamento |
| Core bancário | saldo, reserva, crédito | contabilidade, tarifas, conciliação |
| Certificados | CA própria de desenvolvimento | ICP-Brasil |
| Identidade | Keycloak de dev, segredo conhecido | IdP da instituição |

Para operar de verdade: autorização do Banco Central, ISPB próprio, homologação e os contratos reais no lugar destas peças.
