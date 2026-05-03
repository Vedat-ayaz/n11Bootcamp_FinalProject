# Vedat E-Commerce Platform

🟢 **Canlı:** [http://13.50.246.94](http://13.50.246.94)

**Demo hesaplar:**

| Rol | E-posta | Şifre |
|-----|---------|-------|
| Kullanıcı | `hesap@gmail.com` | `hesap1234!` |
| Admin | `admin@vedat.com` | `Admin1234!` |
| Satıcı (onaylı) | `satici1@vedat.com` | `Satici1234!` |
| Satıcı (onaysız) | `satici2@vedat.com` | `Satici1234!` |


## Mimari

```
                              ┌──────────────┐
                              │  React SPA   │
                              └──────┬───────┘
                                     │ HTTP :80
                              ┌──────▼───────┐
                              │  API Gateway │  Spring Cloud Gateway + JWT filter
                              └──────┬───────┘
        ┌──────────────────────────┬─┴────┬──────────────────────────┐
        │                          │      │                          │
  ┌─────▼─────┐  ┌────────────┐  ┌─▼─────▼─┐  ┌────────────┐  ┌─────▼─────┐
  │auth-svc   │  │product-svc │  │cart-svc │  │order-svc   │  │payment-svc│
  └─────┬─────┘  └─────┬──────┘  └────┬────┘  └─────┬──────┘  └─────┬─────┘
        │              │               │             │               │
        │      ┌───────▼─────┐         │       ┌─────▼─────┐         │
        │      │inventory-svc│         │       │notif-svc  │◄────────┘
        │      └─────────────┘         │       └───────────┘
        │
   PostgreSQL (coklu schema)   Redis (sepet + onbellek + blacklist)
   Eureka (servis kesfı)        RabbitMQ (asenkron event'ler)
   Config Server                Iyzico (odeme)
```

### Tasarim kararlari
- **Mikroservis ayrimi**: Her domain bagimsiz deploy edilebilir; servisler arasi senkron cagri minimize edilmis, asenkron event mimarisi tercih edilmistir.
- **Outbox Pattern**: Siparis ve odeme event'leri, DB transaction'i ile atomik sekilde yayilir.
- **Stok rezervasyon modeli**: `stock_quantity` + `reserved_stock` ile overselling onlenir.
- **JWT + Refresh Token**: Access token kisa omurlu; refresh token DB'de saklanir ve revoke edilebilir.
- **API Gateway**: Tek giris noktasi; downstream servisleri Eureka uzerinden discover eder.

## Teknoloji

- **Backend**: Java 21, Spring Boot 3.5, Spring Cloud 2025.x
- **Veritabani**: PostgreSQL 16 + Flyway, Redis 7
- **Mesajlasma**: RabbitMQ 3.13
- **Guvenlik**: JWT (jjwt), Bucket4j (rate limiting)
- **Yardimci**: MapStruct, Lombok, Spring Boot Actuator + Micrometer
- **Odeme**: Iyzipay Java SDK
- **Frontend**: React 18, Vite, TypeScript, TanStack Query, Zustand, Tailwind CSS
- **Gozlemlenebilirlik**: Prometheus + Grafana (metrik toplama, dashboard)
- **AI Entegrasyonu**: MCP (Model Context Protocol) server — Claude AI destekli akıllı asistan
- **Altyapi**: Docker, Docker Compose, GitHub Actions, GHCR

## Hizli Baslangic (lokal)

```bash
cp .env.example .env
# .env icindeki sifreleri doldurun

docker compose up -d vedat-postgres vedat-redis vedat-rabbitmq vedat-mailhog
docker compose up -d vedat-discovery vedat-config
docker compose up -d vedat-gateway vedat-auth-service vedat-user-service
docker compose up -d  # geri kalan servisleri baslat
```

### Yerel URL'ler

| Servis       | Adres                                       |
|--------------|---------------------------------------------|
| Frontend     | http://localhost:5173 (npm run dev)         |
| Eureka       | http://localhost:8761                       |
| Gateway      | http://localhost:8080                       |
| Swagger (auth) | http://localhost:8081/swagger-ui/index.html |
| RabbitMQ UI  | http://localhost:15672                      |
| Mailhog      | http://localhost:8025                       |
| Prometheus   | http://localhost:9090                       |
| Grafana      | http://localhost:3001                       |

## Servis portlari

| Servis               | Port |
|----------------------|------|
| discovery-server     | 8761 |
| config-server        | 8888 |
| api-gateway          | 8080 |
| auth-service         | 8081 |
| user-service         | 8082 |
| product-service      | 8083 |
| inventory-service    | 8084 |
| cart-service         | 8085 |
| order-service        | 8086 |
| payment-service      | 8087 |
| notification-service | 8088 |

## EC2 Deployment

```bash
# EC2 uzerinde ilk kurulum
bash deploy.sh

# Imajlar GitHub Actions tarafindan otomatik build edilip GHCR'a gonderilir.
# Manuel deploy icin:
cd /opt/vedat-ecommerce
docker compose -f docker-compose.ec2.yml pull
docker compose -f docker-compose.ec2.yml up -d
```

GitHub Secrets gereklilikler: `EC2_HOST`, `EC2_SSH_KEY`, `POSTGRES_PASSWORD`,
`REDIS_PASSWORD`, `RABBITMQ_PASSWORD`, `JWT_SECRET`, `IYZICO_API_KEY`,
`IYZICO_SECRET_KEY`, `PAYMENT_CALLBACK_BASE_URL`, `PAYMENT_CARD_ENCRYPTION_KEY`.

---

Vedat Ayaz — 2026
