#!/usr/bin/env bash
# contracts/avro é uma CÓPIA do contrato de eventos do ms-pix-manager (a fonte da verdade é lá).
#   ./scripts/sync-contracts.sh           # copia do ms
#   ./scripts/sync-contracts.sh --check   # falha se a cópia divergiu
# MS_PIX_MANAGER_DIR aponta para o repositório do ms (padrão: ../ms-pix-manager).
set -euo pipefail
cd "$(dirname "$0")/.."
FROM="${MS_PIX_MANAGER_DIR:-../ms-pix-manager}/src/main/resources/avro"
[[ -d $FROM ]] || { echo "não achei $FROM (defina MS_PIX_MANAGER_DIR)"; exit 2; }
if [[ ${1:-} == --check ]]; then
  diff -r "$FROM" contracts/avro && echo "contrato em dia"
else
  rm -f contracts/avro/*.avsc && cp "$FROM"/*.avsc contracts/avro/ && git status --short contracts
fi
