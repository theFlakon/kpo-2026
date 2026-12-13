#!/usr/bin/env bash
# Exactly once: один заказ — одно списание, сколько бы раз ни пришло сообщение.
# Публикует запрос на оплату прямо в RabbitMQ (как будто брокер доставил дубль).
# Запуск при поднятом docker compose:  ./scripts/duplicate-delivery.sh
set -euo pipefail

GATEWAY=${GATEWAY:-http://localhost:8080}
RABBIT=${RABBIT:-http://localhost:15672}
USER_ID="dup-$RANDOM"

uuid() { python3 -c 'import uuid; print(uuid.uuid4())'; }

publish() { # messageId orderId
    local payload="{\\\"messageId\\\":\\\"$1\\\",\\\"orderId\\\":\\\"$2\\\",\\\"userId\\\":\\\"$USER_ID\\\",\\\"amount\\\":50}"
    curl -sf -u market:market -H 'Content-Type: application/json' \
        "$RABBIT/api/exchanges/%2F/amq.default/publish" \
        -d "{\"properties\":{\"content_type\":\"application/json\",\"delivery_mode\":2},\"routing_key\":\"payment.requests\",\"payload\":\"$payload\",\"payload_encoding\":\"string\"}"
    echo
}

curl -sf -X POST -H "X-User-Id: $USER_ID" "$GATEWAY/accounts" > /dev/null
curl -sf -X POST -H "X-User-Id: $USER_ID" -H 'Content-Type: application/json' \
    -d '{"amount": 100}' "$GATEWAY/accounts/top-up" > /dev/null
echo "Счёт $USER_ID: баланс 100.00"

ORDER=$(uuid); MESSAGE=$(uuid)
echo "Сообщение A три раза и сообщение B для того же заказа $ORDER:"
publish "$MESSAGE" "$ORDER"
publish "$MESSAGE" "$ORDER"
publish "$MESSAGE" "$ORDER"
publish "$(uuid)" "$ORDER"

sleep 3
echo "Баланс (ожидается 50.00 — списание одно):"
curl -s -H "X-User-Id: $USER_ID" "$GATEWAY/accounts/balance"
echo
