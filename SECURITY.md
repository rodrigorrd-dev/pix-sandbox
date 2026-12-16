# Política de segurança

Este repositório é um **ambiente de desenvolvimento**: não lida com dados reais, contas reais nem dinheiro.

- **Reporte vulnerabilidades em privado**: aba *Security* → *Report a vulnerability* do repositório. Não abra issue pública.
- Informe versão/commit, passos para reproduzir e impacto. Não inclua PII real.
- Só a `main` recebe correções.
- O que é público de propósito: o par `docker/mocks/dev-cert.pem`/`dev-key.pem` (autoassinado, só do receptor fictício) e as
  senhas de exemplo do compose. **Nunca** use nada disso fora da sua máquina.
- Os pares do mTLS são gerados em `.secrets/` (fora do git e das imagens) por `scripts/gen-mtls-certs.sh`.
- Não exponha as portas do ambiente à rede: a tela de teste movimenta dinheiro fictício sem login.
