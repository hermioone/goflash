# GoFlash

Affiliate deals & cashback site. Users browse curated deals, save favorites, and track orders/coupons; admins manage deals, categories, brands, affiliate stores, banners, users, and permissions from a separate dashboard.

Live demo: https://discount.densewillow.com/

## Screenshots

Storefront homepage:

![Storefront homepage](docs/screenshots/storefront.png)

Deal detail page:

![Deal detail](docs/screenshots/deal-detail.png)

Admin dashboard (deals management):

![Admin dashboard](docs/screenshots/admin-dashboard.png)

OpenAPI / Swagger UI:

![API docs](docs/screenshots/api-docs.png)

## Repo layout

```
.
├── api/        Spring Boot 3.4 backend (JDK 21, MyBatis-Plus, Sa-Token, SpringDoc)
├── web/        User-facing storefront (Next.js 14, React 18, MUI, Tailwind)
├── admin/      Admin dashboard (Umi 4 / @umijs/max, React 18, Ant Design 5)
├── nginx/      Reverse proxy config routing /, /api/, and /admin/
└── docker-compose.yml
```

## Tech stack

- **Backend (`api/`)**: Java 21, Spring Boot 3.4, Maven, MyBatis-Plus 3.5, Sa-Token 1.40 (Redis session/token store), SpringDoc OpenAPI 2.8, Spring Mail, Apache POI 5.3 (Excel export), BCrypt
- **Storefront (`web/`)**: Next.js 14 (Pages Router), React 18, TypeScript 5, MUI 5, Tailwind CSS 3 + DaisyUI, MobX 6, SWR, Axios, Swiper
- **Admin (`admin/`)**: Umi 4 (`@umijs/max`), React 18, TypeScript 5, Ant Design 5, ProComponents 2, React Quill, Axios
- **Infra**: MySQL 8.0, Redis 7, Nginx, Docker / Docker Compose

## Quick start (Docker Compose)

The easiest way to run everything locally is with Docker Compose. It brings up MySQL 8, Redis 7, the Java API, Next.js frontend, admin SPA, and an Nginx gateway on port `8080`.

```bash
docker compose up -d --build
```

On a fresh database, the API runs `schema.sql` automatically and seeds sample categories, deals, banners, orders, and default accounts (set `RUN_SEED=false` if you don't want demo data).

Once the containers are healthy:

- Storefront: http://localhost:8080/
- Admin panel: http://localhost:8080/admin/
- Swagger / OpenAPI docs: http://localhost:8080/api/docs

Default seeded accounts:

- Admin: `admin` / `123456aA$`
- Regular user: `xiaoming` / `123456aA$`

To stop everything (keeping DB volumes):

```bash
docker compose down
```

To wipe volumes and start clean:

```bash
docker compose down -v && docker compose up -d --build
```

## Running services individually (local dev)

If you want hot reload while working on a single app, start just MySQL and Redis via Docker:

```bash
docker compose up -d mysql redis
```

### Backend (`api/`)

Requires JDK 21 and Maven 3.9+.

```bash
cd api
mvn spring-boot:run
```

Listens on `http://localhost:3101`. Config defaults are in `api/src/main/resources/application.yml` and can be overridden with env vars (see `api/env.example`).

### Storefront (`web/`)

Requires Node 20+ and pnpm.

```bash
cd web
cp env.example .env.local   # point NEXT_PUBLIC_API_HOST to http://localhost:3101/api
pnpm install
pnpm dev
```

Runs on `http://localhost:5555`.

### Admin (`admin/`)

Requires Node 20+ and pnpm.

```bash
cd admin
pnpm install
pnpm dev
```

## Environment variables

Most settings have working local defaults in `docker-compose.yml`. Optional integrations are disabled cleanly if left blank:

| Variable | Default | Notes |
| --- | --- | --- |
| `DB_PASSWORD` | `goflash123456` | MySQL root password |
| `DB_NAME` | `goflash` | MySQL database name |
| `SUPER_ADMIN_USERNAME` | `admin` | Initial creator username |
| `SUPER_ADMIN_PASSWORD` | `123456aA$` | Initial creator password |
| `RUN_SEED` | `true` | Seed sample data when tables are empty |
| `SMTP_HOST` / `SMTP_USER` / `SMTP_PASSWORD` / `SMTP_FROM` | *(empty)* | Email verification codes. If omitted, codes are stored in DB and logged to stdout instead of sending mail |
| `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` | *(empty)* | Google OAuth2 sign-in |
