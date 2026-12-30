# Redis + RabbitMQ PoC

Java 21 ve Spring Boot ile yazılmış küçük bir sipariş servisi. İki şeyi gösterir:

- **Redis** ürün okumalarını karşılar, veritabanına inen sorgu sayısı azalır.
- **RabbitMQ** sipariş işlemeyi arka plana alır, API işin bitmesini beklemeden yanıt verir.

## Çalıştırma

Yalnızca Docker Desktop gerekir.

```bash
docker compose up --build -d
bash demo.sh
```

8080 doluysa: `export APP_PORT=8081`, sonra aynı komutlar. Kapatmak için: `docker compose down`

RabbitMQ paneli: http://localhost:15672 (kullanıcı ve parola: `poc`)

## Akış

```
GET /api/products/1 -> Redis'te var mı? -> varsa dön
                                        -> yoksa PostgreSQL'den oku, Redis'e yaz (TTL 10 dk)

POST /api/orders -> PENDING kaydet -> 202 dön
                                   -> RabbitMQ -> consumer -> stok düş -> COMPLETED / REJECTED
```

## API

| İstek | Açıklama |
|---|---|
| `GET /api/products/{id}` | Ürün (1, 2, 3) |
| `PUT /api/products/{id}/price` | `{"price": 1600}`; cache kaydını siler |
| `POST /api/orders` | `{"productId": 1, "quantity": 2}` |
| `GET /api/orders/{id}` | Sipariş durumu |
| `GET /api/stats` | Toplam istek, DB okuması, Redis'ten karşılanan |

## Hata durumları

- Redis kapalıysa istekler veritabanından karşılanır.
- İşlenemeyen mesaj 3 kez denenir, sonra `orders.created.dlq` kuyruğuna gider.
- Aynı mesaj iki kez gelirse stok bir kez düşer.

## Bilinen sınırlar

- Sipariş kaydedildikten sonra RabbitMQ'ya ulaşılamazsa sipariş PENDING kalır. Üretimde outbox deseni gerekir.
- `/api/stats` sayaçları bellektedir, yeniden başlatınca sıfırlanır.
- Kimlik doğrulama ve otomatik test yoktur; parolalar yalnızca yerel kullanım içindir.
