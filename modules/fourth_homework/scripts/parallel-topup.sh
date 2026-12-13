#!/usr/bin/env bash
# Параллельные пополнения не теряются (Compare-and-Swap по версии счёта).
# Запуск при поднятом docker compose:  ./scripts/parallel-topup.sh [N]
set -euo pipefail

GATEWAY=${GATEWAY:-http://localhost:8080}
USER_ID="parallel-$RANDOM"
N=${1:-100}

curl -sf -X POST -H "X-User-Id: $USER_ID" "$GATEWAY/accounts" > /dev/null
echo "Счёт $USER_ID создан, отправляю $N пополнений по 1.00 одновременно..."

seq "$N" | xargs -P 20 -I{} curl -s -o /dev/null -w '%{http_code}\n' \
    -X POST -H "X-User-Id: $USER_ID" -H 'Content-Type: application/json' \
    -d '{"amount": 1.00}' "$GATEWAY/accounts/top-up" | sort | uniq -c

echo "Баланс (ожидается $N.00, если все ответы 200):"
curl -s -H "X-User-Id: $USER_ID" "$GATEWAY/accounts/balance"
echo
