#!/usr/bin/env bash
# Önce: docker compose up --build -d
set -euo pipefail
API="http://localhost:${APP_PORT:-8080}/api"

echo "Uygulama bekleniyor..."
for i in $(seq 1 60); do
  curl -sf "$API/stats" >/dev/null && break
  if [ "$i" = 60 ]; then echo "Uygulama açılmadı. Bakın: docker compose logs app"; exit 1; fi
  sleep 2
done

echo; echo "1) Redis: aynı ürün 100 kez okunuyor"
echo "Önce : $(curl -sf "$API/stats")"
for _ in $(seq 1 100); do curl -sf "$API/products/1" >/dev/null; done
echo "Sonra: $(curl -sf "$API/stats")"

echo; echo "2) RabbitMQ: sipariş hemen kabul ediliyor, arka planda işleniyor"
ORDER=$(curl -sf -X POST "$API/orders" -H 'Content-Type: application/json' -d '{"productId":1,"quantity":2}')
echo "Yanıt: $ORDER"
ID=$(echo "$ORDER" | sed -E 's/.*"id":([0-9]+).*/\1/')
for _ in $(seq 1 15); do
  sleep 1
  ORDER=$(curl -sf "$API/orders/$ID")
  echo "Durum: $ORDER"
  case "$ORDER" in *PENDING*) ;; *) break ;; esac
done

echo; echo "3) Stok düştü, eski cache kaydı silindi"
curl -sf "$API/products/1"; echo
