#!/usr/bin/env bash
set -Eeuo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
E2E_DIR="$REPO_ROOT/e2e"

for command_name in node npm npx docker; do
  if ! command -v "$command_name" >/dev/null 2>&1; then
    echo "[ERRO] $command_name nao foi encontrado no PATH." >&2
    exit 1
  fi
done

if ! node -e 'process.exit(Number(process.versions.node.split(".")[0]) >= 20 ? 0 : 1)'; then
  echo "[ERRO] Instale Node.js 20 ou superior." >&2
  exit 1
fi

if ! docker compose version >/dev/null 2>&1; then
  echo "[ERRO] Docker Compose nao esta disponivel." >&2
  exit 1
fi

if ! docker info >/dev/null 2>&1; then
  echo "[ERRO] Inicie o Docker Engine/Desktop e tente novamente." >&2
  exit 1
fi

cd "$E2E_DIR"

if [[ ! -f node_modules/@playwright/test/package.json ]]; then
  echo "Instalando as dependencias da automacao E2E..."
  npm ci
fi

echo "Verificando/instalando o Chromium do Playwright..."
npx playwright install chromium

echo "Executando os testes E2E..."
npm run test:e2e
