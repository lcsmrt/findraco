#!/usr/bin/env bash
# Writes what the end-to-end stack needs and the repository never holds: a throwaway CA, the edge's TLS certificate
# for every host of the stack (signed by that CA, which the APIs trust), and the account's RSA signing key. Run once;
# a later run keeps what exists.
set -euo pipefail
cd "$(dirname "$0")"
out=.generated
mkdir -p "$out"
[[ -f "$out/edge.pem" && -f "$out/signing-key.pem" ]] && exit 0

openssl req -x509 -newkey rsa:2048 -nodes -days 30 -subj "/CN=e2e CA" \
  -keyout "$out/ca.key" -out "$out/ca.pem" 2>/dev/null
openssl req -newkey rsa:2048 -nodes -subj "/CN=apps.test" \
  -keyout "$out/edge.key" -out "$out/edge.csr" 2>/dev/null
printf 'subjectAltName=DNS:account.apps.test,DNS:findraco.apps.test,DNS:daruma.apps.test,DNS:claude.test\n' \
  > "$out/edge.ext"
openssl x509 -req -in "$out/edge.csr" -CA "$out/ca.pem" -CAkey "$out/ca.key" -CAcreateserial -days 30 \
  -extfile "$out/edge.ext" -out "$out/edge.pem" 2>/dev/null
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out "$out/signing-key.pem" 2>/dev/null
chmod 644 "$out"/*
