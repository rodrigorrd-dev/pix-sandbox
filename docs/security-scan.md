# Varredura de segurança

Última execução local: **16/12/2026**. O CI repete a cada PR.

| Ferramenta | Escopo | Resultado |
|---|---|---|
| Semgrep (Java, JavaScript, OWASP Top 10) | `services/*/src/main`, `frontend` | 0 achados |
| Gitleaks | histórico do git | nenhum segredo |
| Trivy (dependências, segredos, configuração) | repositório | sem HIGH/CRITICAL fora do risco aceito |

## Risco aceito
`CVE-2026-47884` e `CVE-2026-47890` (Spring Framework 6.2.x), **com validade até 31/12/2026** no [`.trivyignore`](../.trivyignore):
a correção só existe no Spring Framework 7, e as peças não usam `XsltView` nem Server-Sent Events.

## Fora da varredura
`docker/mocks/dev-key.pem` é público de propósito (receptor fictício).

## Como repetir
Veja os jobs `security` e `secrets` em `.github/workflows/ci.yml`.
