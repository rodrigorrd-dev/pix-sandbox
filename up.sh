#!/usr/bin/env bash
# Sobe o ambiente completo (infra e app do ms-pix-manager + peças simuladas + tela de teste).
set -euo pipefail
cd "$(dirname "$0")"
MS="${MS_PIX_MANAGER_DIR:-../ms-pix-manager}"
[[ -f $MS/docker-compose.yml ]] || { echo "clone o ms-pix-manager em $MS (ou defina MS_PIX_MANAGER_DIR)"; exit 1; }
./scripts/gen-mtls-certs.sh
# quem rodou antes o compose do próprio ms tem os mocks Python no ar, disputando o nome `mocks` com o ms-utilitarios-pix
docker compose --profile mocks-do-ms rm -sf mocks
docker compose up -d --build "$@"
echo "tela de teste: http://localhost:${WEB_PORT:-18000}"
