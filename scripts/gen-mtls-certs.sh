#!/usr/bin/env bash
# Gera a CA e os pares de chaves SÓ DE DEV do mTLS (docs/specs/05-mtls.md). Saída em .secrets/ (fora do git e da imagem).
#   ./scripts/gen-mtls-certs.sh          # não sobrescreve o que já existe
#   ./scripts/gen-mtls-certs.sh --force  # gera tudo de novo (depois: docker compose up -d --force-recreate)
set -euo pipefail
cd "$(dirname "$0")/.."
DIR=.secrets/mtls
if [[ -f $DIR/ca.crt && ${1:-} != --force ]]; then echo "certificados já existem em $DIR (use --force para recriar)"; exit 0; fi

# o diretório .secrets é 0700: outros usuários do host não entram; os arquivos são 0644 para o usuário sem privilégio do contêiner ler
mkdir -p "$DIR" && chmod 700 .secrets
rm -f "$DIR"/*
export PASS; PASS=$(openssl rand -hex 24)
printf '%s' "$PASS" > "$DIR/password"

key() { openssl genpkey -algorithm EC -pkeyopt ec_paramgen_curve:P-256 -aes-256-cbc -pass env:PASS -out "$1"; }

key "$DIR/ca.key"
openssl req -x509 -new -key "$DIR/ca.key" -passin env:PASS -days 365 -subj "/CN=pix-dev-ca" -out "$DIR/ca.crt" \
  -addext "basicConstraints=critical,CA:TRUE" -addext "keyUsage=critical,keyCertSign,cRLSign"

issue() {   # nome (= CN e hostname no compose), usos
  key "$DIR/$1.key"
  openssl req -new -key "$DIR/$1.key" -passin env:PASS -subj "/CN=$1" -out "$DIR/$1.csr"
  openssl x509 -req -in "$DIR/$1.csr" -CA "$DIR/ca.crt" -CAkey "$DIR/ca.key" -passin env:PASS -CAcreateserial -days 365 -out "$DIR/$1.crt" \
    -extfile <(printf '%s\n' "basicConstraints=CA:FALSE" "keyUsage=critical,digitalSignature" "extendedKeyUsage=$2" \
      "subjectAltName=DNS:$1,DNS:localhost,IP:127.0.0.1$3" "subjectKeyIdentifier=hash" "authorityKeyIdentifier=keyid") 2>/dev/null
}
for s in pix-manager core-ledger dict-gateway spi-gateway; do issue "$s" serverAuth,clientAuth ""; done
issue utilitarios serverAuth,clientAuth ",DNS:mocks"
issue operator clientAuth ""

rm -f "$DIR"/*.csr "$DIR"/*.srl
chmod 644 "$DIR"/*
chmod 600 "$DIR/ca.key"
echo "certificados gerados em $DIR (validade: 365 dias)"
