# Pendências funcionais

| Item | Situação |
|---|---|
| Iniciação por terceiros e Pix por aproximação | sem peça simulada |
| Entrada de solicitações e notificações do SPI por Kafka (Pix Automático) | só a aprovação por HTTP |
| Rastreamento MED em camadas | não simulado |
| Reconciliação DICT por CID | não implementada |
| Estado dos utilitários | em memória |
| Teste automatizado da tela no navegador (`public/app.js`) | conferência manual |
| Teste de carga das peças | não há |
| Ponta a ponta no CI | depende de o ms ter as mudanças de [`06`](06-events-messaging.md) na branch usada |
