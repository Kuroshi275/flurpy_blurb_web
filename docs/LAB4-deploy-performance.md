# ЛР4. Розгортання та продуктивність

## 1. Localhost (Docker Compose)

```bash
cd flurpy-blurb-web
cp .env.example .env        # заповни JWT_SECRET і ADMIN_PASSWORD
docker compose up --build
```

| Що | Адреса |
|---|---|
| Сайт (Spring Boot + Thymeleaf) | http://localhost:8080 |
| Гра (React + Unity, nginx) | http://localhost:3000 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Health check | http://localhost:8080/actuator/health |

Зупинити: `docker compose down` (дані БД лишаються у volume `pgdata`; `down -v` - видалити і їх).

## 2. Публічний сервер: Render (бекенд + БД) і Vercel (фронтенд)

Безкоштовні тарифи цих сервісів час від часу змінюються - перед стартом перевір актуальні умови.
Замість Render підійдуть Railway або Fly.io, замість Vercel - Netlify (файл `public/_redirects` вже є).

### Бекенд на Render
1. Залий репозиторій на GitHub.
2. Render -> New -> PostgreSQL -> створи БД, скопіюй "Internal Database URL".
3. Render -> New -> Web Service -> вибери репозиторій.
   - Root Directory: `backend`
   - Runtime: Docker (Render сам знайде Dockerfile)
4. Environment variables:
   - `SPRING_PROFILES_ACTIVE=postgres,prod`
   - `DB_URL=jdbc:postgresql://<host>:5432/<db>` (з Internal URL: заміни `postgresql://user:pass@` на `jdbc:postgresql://` і винеси user/pass окремо)
   - `DB_USER`, `DB_PASSWORD`
   - `JWT_SECRET` (довгий випадковий рядок), `ADMIN_PASSWORD`
   - `FRONTEND_URL=https://<твій-фронтенд>.vercel.app`
   - `CORS_ALLOWED_ORIGINS=https://<твій-фронтенд>.vercel.app`
5. Порт Render передає у змінній `PORT` - застосунок її вже читає.

### Фронтенд на Vercel
1. Vercel -> Add New Project -> той самий репозиторій.
   - Root Directory: `frontend`
   - Framework: Vite
2. Environment variables:
   - `VITE_API_URL=https://<твій-бекенд>.onrender.com`
   - `VITE_SITE_URL=https://<твій-бекенд>.onrender.com`
3. Deploy. Файли гри з `public/unity/Build` потрапляють у збірку автоматично (тому їх треба закомітити).

## 3. Вимірювання продуктивності

### Навантаження на API (k6)
Встанови k6: https://grafana.com/docs/k6/latest/set-up/install-k6/

```bash
# читання (таблиця рекордів), 10 -> 50 -> 100 віртуальних користувачів
k6 run -e BASE_URL=http://localhost:8080 loadtest/leaderboard.js
k6 run -e BASE_URL=https://<бекенд>.onrender.com loadtest/leaderboard.js

# запис (реєстрація, старт забігу, збереження результату)
k6 run -e BASE_URL=http://localhost:8080 loadtest/submit-scores.js
```

Записуй з підсумку k6: `http_req_duration` (avg, p(95)), `http_reqs` (запитів/с), `http_req_failed` (% помилок).

### Швидкість завантаження сторінки (Lighthouse)
Chrome -> F12 -> вкладка Lighthouse -> Performance -> Analyze. Порівняй головну і сторінку гри на localhost і на хостингу.
Цікаво порівняти розмір і час завантаження гри зі стисненням Gzip і без (Unity -> Player Settings -> Publishing Settings -> Compression Format).

## 4. Шаблон звіту

| Сценарій | Середовище | Користувачів | avg, мс | p95, мс | запитів/с | помилок, % |
|---|---|---|---|---|---|---|
| leaderboard | localhost (H2) | 100 | | | | |
| leaderboard | localhost (Docker + PostgreSQL) | 100 | | | | |
| leaderboard | Render | 100 | | | | |
| submit-scores | localhost | 50 | | | | |
| submit-scores | Render | 50 | | | | |

| Сторінка | Середовище | Lighthouse Performance | LCP | Розмір завантаження |
|---|---|---|---|---|
| / | localhost | | | |
| /play | localhost | | | |
| /play | Vercel | | | |

Ідеї для висновків: вплив мережевої затримки, "холодний старт" безкоштовного хостингу (перший запит після простою),
індекси в БД (`idx_scores_points`), стиснення файлів гри.
