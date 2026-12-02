# ЛР5. Безпека застосунку

## 1. Автоматичне сканування

### OWASP ZAP (сайт і API)
1. Завантаж ZAP: https://www.zaproxy.org/download/
2. Запусти проєкт (`docker compose up` або локально).
3. Automated Scan -> URL `http://localhost:8080` -> Attack. Окремо - `http://localhost:3000`.
4. Для API: Import -> Import an OpenAPI definition from URL -> `http://localhost:8080/v3/api-docs`, потім Active Scan.
5. Report -> Generate Report (HTML) - додай у звіт.

### Залежності
```bash
# Java: перевірка бібліотек на відомі вразливості (CVE). Потрібен безкоштовний ключ NVD API.
cd backend
mvn org.owasp:dependency-check-maven:check -DnvdApiKey=<ключ>
# звіт: target/dependency-check-report.html

# JavaScript
cd frontend
npm audit
```

### Статичний аналіз коду Java
Найпростіше - плагін SpotBugs для IntelliJ IDEA (з набором правил FindSecBugs):
Settings -> Plugins -> "SpotBugs" -> Analyze -> Analyze Project Files.

## 2. Ручні перевірки (чек-лист)

| # | Що перевірити | Як | Очікуваний результат |
|---|---|---|---|
| 1 | XSS у коментарі | Коментар `<script>alert(1)</script>` | Показується як текст, скрипт не виконується (th:text екранує) |
| 2 | XSS у ніку | Реєстрація з ніком `<b>x</b>` | Відхилено валідацією (лише латиниця, цифри, _) |
| 3 | SQL-ін'єкція | `/leaderboard?period=all' OR 1=1--`, `/api/players/x' OR '1'='1` | Звичайна відповідь або 404 - JPA використовує параметризовані запити |
| 4 | Доступ до адмінки | Увійти звичайним гравцем, відкрити `/admin` | 403 |
| 5 | IDOR | Видалити чужий коментар: POST `/comments/{чужий id}/delete` | 403 |
| 6 | Чужий забіг | Відправити результат з `runId` іншого гравця | 403 |
| 7 | CSRF | Форма на сторонньому сайті шле POST на `/news/1/comments` | 403 (немає CSRF-токена) |
| 8 | JWT | Змінити payload токена (roles: ADMIN) без зміни підпису | 401 |
| 9 | Прострочений JWT | `JWT_TTL_HOURS=0`, отримати токен, зачекати 1-2 хвилини (сервер допускає розбіжність годинників до 60 с) | 401 |
| 10 | Перебір паролів | 100 невдалих логінів поспіль | Зараз не обмежено - кандидат на виправлення (див. нижче) |
| 11 | Заголовки | DevTools -> Network -> Response Headers | Є Content-Security-Policy, X-Frame-Options, X-Content-Type-Options |
| 12 | Секрети в репозиторії | Пошук паролів/ключів у Git | Лише `.env.example`, реальні значення - у змінних середовища |

## 3. Головна тема: накрутка рекордів (античит)

Рахунок рахує гра в браузері, тому гравець може підробити запит.

**Атака (до захисту).** Вимкни античит: `ANTICHEAT_ENABLED=false`, перезапусти бекенд.
Увійди в гру, відкрий DevTools -> Console і виконай:

```js
const token = localStorage.getItem('flurpy.token').replaceAll('"', '')
const h = { 'Content-Type': 'application/json', Authorization: 'Bearer ' + token }
const run = await (await fetch('/api/runs', { method: 'POST', headers: h })).json()
await fetch('/api/scores', { method: 'POST', headers: h,
  body: JSON.stringify({ runId: run.runId, score: 99999, durationMs: 1000 }) })
```
Результат 99999 з'явиться в таблиці рекордів.

**Захист (після).** `ANTICHEAT_ENABLED=true`. Сервер:
1. видає `runId` на початку забігу і запам'ятовує час старту;
2. приймає результат лише один раз для кожного `runId` і лише від власника;
3. перевіряє, що заявлена тривалість не більша за реальний час на сервері;
4. перевіряє, що рахунок можливий за таку тривалість (у грі не більше ~1 труби за секунду).

Той самий запит тепер отримує `422 Неможливий рахунок для такої тривалості гри`, а в логах бекенду з'являється
`Anti-cheat rejected score`. Адміністратор може видалити підозрілі результати на `/admin/scores`.

Обмеження: гравець усе ще може надіслати правдоподібний, але завищений рахунок. Повністю чесний рейтинг
вимагає перевірки ігрової логіки на сервері - це варто згадати у висновках.

## 4. Що можна покращити (пункти для звіту)
- Обмеження частоти запитів на `/login` і `/api/auth/login` (наприклад, бібліотека Bucket4j).
- Підтвердження email при реєстрації.
- Content-Security-Policy без `'unsafe-inline'`.
- Ротація JWT-секрету і коротший час життя токена + refresh-токени.

## 5. Варіант "змагання"
Внеси 2-3 вразливості навмисно і дай одногрупникам їх знайти. Приклади:
- у `news/view.html` заміни `th:text="${c.text}"` на `th:utext` (збережений XSS);
- прибери перевірку автора в `NewsService.deleteComment` (IDOR);
- `ANTICHEAT_ENABLED=false` (накрутка рекордів).
