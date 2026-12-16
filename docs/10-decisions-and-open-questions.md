# 10 — Decisões e perguntas em aberto

As decisões de arquitetura estão em [`03`](03-architecture.md#decisões).

| Data | Decisão |
|---|---|
| 2026-12 | Peças e tela saem do repositório do ms para este |
| 2026-12 | Automações de PR usam o gatilho `pull_request`: `pull_request_target` falha na inicialização neste repositório SHA-256 |
| 2026-12 | Dependabot agrupado; versões major são migração planejada, como no ms |
| 2026-12 | Este repositório não publica imagem |

## Em aberto
| Pergunta | Impacto |
|---|---|
| Manter o repositório em SHA-256 ou recriá-lo em SHA-1? | ferramentas com suporte parcial a SHA-256 |
| Publicar imagens das peças? | hoje cada máquina compila |
| Migrar para Spring Boot 4 junto com o ms? | encerra o risco aceito das CVEs do Spring |
