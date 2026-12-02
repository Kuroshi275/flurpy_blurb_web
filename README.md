# Flurpy Blurb Web - лабораторні з веб-технологій

Гра на Unity, вбудована у вебзастосунок з акаунтами, таблицею рекордів, новинами та адмінкою.

```
┌──────────────────── Браузер ────────────────────┐        ┌──────────── Spring Boot (Java) ────────────┐
│  React (frontend)                   ЛР2         │  JSON  │  /api/**  REST API + JWT          ЛР3      │
│   ├─ сторінки: гра, рекорди, профіль, вхід     ├───────►│  /, /leaderboard, /news, /admin   ЛР1      │
│   └─ гра Unity WebGL ──(WebBridge.jslib)──┐    │        │  Thymeleaf, Spring Security, GitHub OAuth  │
│        події: старт забігу, кінець гри ◄──┘    │        └──────────────────┬─────────────────────────┘
│   + localStorage                               │                           ▼
└────────────────────────────────────────────────┘                 H2 (локально) / PostgreSQL
```

## Структура проєкту

Це окремий проєкт: копія гри + вебчастина. Оригінальний desktop-репозиторій гри не змінюється.

| Шлях | Що це |
|---|---|
| `unity/` | копія Unity-проєкту гри (Assets, Packages, ProjectSettings) з доданим мостом до браузера |
| `unity/Assets/Plugins/WebGL/WebBridge.jslib` | **новий** - міст Unity -> JavaScript |
| `unity/Assets/Scripts/Web/WebBridge.cs` | **новий** - API моста для C#-скриптів |
| `unity/Assets/Scripts/BirdScript.cs` | змінено: повідомляє про старт забігу (перший помах) |
| `unity/Assets/Scripts/GameOverLogicScript.cs` | змінено: передає рахунок у браузер, захист від подвійного Game Over |
| `unity/Assets/Scripts/MainMenuLogicScript.cs` | змінено: кнопка Exit ховається у браузері |
| `unity/Assets/Scripts/Web/WebFontFix.cs` + `unity/Assets/Resources/WebFonts/` | **новий** - шрифт з кирилицею для браузера |
| `unity/Assets/Localization/Locales/Ukrainian...asset` | виправлено: код мови `uk`, щоб збігався з таблицею перекладів |
| `backend/` | Spring Boot: сайт (ЛР1) + REST API (ЛР3) |
| `frontend/` | React + TypeScript: клієнт з грою (ЛР2) |
| `docker-compose.yml`, `Dockerfile`-и, `loadtest/` | розгортання і заміри (ЛР4) |
| `docs/` | інструкції ЛР4, ЛР5, колекція Postman |

У Player Settings копії вже виставлено Compression Format = Gzip і Decompression Fallback = увімкнено.

Якщо в desktop-версії гри з'являться оновлення, скопіюй змінені файли з `Assets` оригіналу в `unity/Assets`
(крім 4 змінених скриптів вище - їх переносити вручну, зберігаючи додані рядки з `WebBridge`).

---

## Як створити репозиторій

1. Розпакуй архів у будь-яку папку (не всередину репозиторію гри).
2. На GitHub: New repository -> назва, наприклад, `flurpy-blurb-web` -> **без** README, .gitignore і ліцензії (вони вже є).
3. У папці проєкту:
   ```bash
   git init
   git add .
   git commit -m "Flurpy Blurb Web: Unity game + Spring Boot + React"
   git branch -M main
   git remote add origin https://github.com/<твій-нік>/flurpy-blurb-web.git
   git push -u origin main
   ```
4. Після першого відкриття `unity/` в Unity з'являться `.meta`-файли для нових файлів (`WebBridge.cs`, `WebBridge.jslib`,
   папки `Plugins`, `Web`) - закоміть їх.

---

## Що встановити

| Інструмент | Навіщо |
|---|---|
| **JDK 21** (https://adoptium.net) | бекенд |
| **IntelliJ IDEA** (студентська ліцензія JetBrains безкоштовна) | відкрити й запустити бекенд, Maven уже вбудований |
| **Node.js 22 LTS** (https://nodejs.org) | фронтенд |
| **Unity 6000.3 + модуль "Web Build Support"** (Unity Hub) | зібрати гру під браузер |
| Docker Desktop (необов'язково, для ЛР4) | запуск усього з PostgreSQL однією командою |

---

## Крок 1. Збірка гри для браузера (Unity)

1. Unity Hub -> Installs -> твоя версія -> Add modules -> **Web Build Support**.
2. Unity Hub -> Projects -> Add -> **Add project from disk** -> вибери папку `unity` цього проєкту.
   Перше відкриття довге: Unity створює папку `Library` (вона в .gitignore).
3. **File -> Build Profiles -> Web -> Switch Platform.**
4. Перевір у **Player Settings -> Publishing Settings**: Compression Format = **Gzip**, Decompression Fallback = **увімкнено**
   (вже виставлено, але Build Profile може мати власні налаштування).
5. Перевір, що в списку сцен є `MainMenu` і `GameScene`.
6. **Build** -> створи папку **`unity/Builds/flurpy`** і вибери її (папка `Builds` ігнорується Git'ом).
   Назва папки = назва файлів збірки, тому саме `flurpy`.
7. Скопіюй **вміст** `unity/Builds/flurpy/Build/` у `frontend/public/unity/Build/`. Має вийти:
   ```
   frontend/public/unity/Build/flurpy.loader.js
   frontend/public/unity/Build/flurpy.data.unityweb
   frontend/public/unity/Build/flurpy.framework.js.unityweb
   frontend/public/unity/Build/flurpy.wasm.unityweb
   ```
   Також скопіюй папку `unity/Builds/flurpy/StreamingAssets` у `frontend/public/` (там переклади гри).
   Ці файли варто закомітити - тоді гра задеплоїться разом із фронтендом без Unity.

Якщо обереш іншу назву чи Compression Format = Disabled, зміни `VITE_UNITY_BUILD_NAME` / `VITE_UNITY_FILE_SUFFIX`
у `frontend/.env` (приклад - `frontend/.env.example`).

## Крок 2. Бекенд (Spring Boot)

**Через IntelliJ:** File -> Open -> `backend/pom.xml` -> Open as Project. Дочекайся, поки Maven завантажить
залежності, і запусти `FlurpyApplication` (зелений трикутник).

**Або з терміналу** (якщо встановлено Maven): `cd backend` і `mvn spring-boot:run`.

Після запуску:
- сайт: http://localhost:8080
- Swagger UI (документація API): http://localhost:8080/swagger-ui.html
- **пароль адміністратора** з'явиться в консолі рядком `=== Створено адміністратора 'admin' з паролем: ... ===`
  (свій пароль можна задати змінною середовища `ADMIN_PASSWORD` до першого запуску).

Без налаштувань використовується база **H2 у файлі** `backend/data/` - нічого встановлювати не треба, дані
зберігаються між запусками. Щоб почати з чистої бази - зупини сервер і видали папку `data`.
Демо-гравці в таблиці рекордів додаються автоматично (вимкнути: `SEED_DEMO=false`).

## Крок 3. Фронтенд (React)

```bash
cd frontend
npm install
npm run dev
```

Відкрий http://localhost:5173/play. Запити `/api/*` Vite перенаправляє на `localhost:8080`, тому бекенд має бути запущений.

**Перевірка, що все зв'язано:** зареєструйся -> зіграй -> після Game Over праворуч з'явиться "Результат" з місцем у
рейтингу -> результат видно на http://localhost:8080/leaderboard і в профілі.

---

## Відповідність вимогам лабораторних

### ЛР1 - серверна частина (`backend`, сторінки Thymeleaf)
| Вимога | Де реалізовано |
|---|---|
| Робота з БД | JPA-сутності `Player`, `Score`, `GameRun`, `NewsPost`, `Comment`; H2 / PostgreSQL |
| Динамічні HTML-сторінки | `/` (топи, новини), `/leaderboard`, `/players/{нік}`, `/news/{id}` |
| Статичний контент | `/about`, `/how-to-play` |
| Реєстрація і логін | `/register`, `/login` (Spring Security, BCrypt), вхід через GitHub (OAuth2) |
| Дії користувачів зі збереженням | коментарі до новин, редагування профілю, рекорди з гри |
| Адміністратори | `/admin`: новини (створити/редагувати/видалити), гравці (бан, роль), модерація рекордів |

### ЛР2 - клієнтська частина (`frontend`)
| Вимога | Де реалізовано |
|---|---|
| Frontend-фреймворк | React 19 + TypeScript + React Router (Vite) |
| Дії користувача з оновленням інтерфейсу | гра, результат після Game Over, фільтри й сторінки рейтингу, редагування профілю, налаштування |
| Власний web API | `src/api/endpoints.ts` - логін, забіги, рекорди, профілі, новини |
| Публічний web API | Open-Meteo: віджет поточної погоди в Києві на сторінці гри (`src/lib/weather.ts`) |
| Локальне збереження | `src/lib/storage.ts`: токен, налаштування, історія забігів, локальний рекорд, черга результатів без мережі, кеш погоди |

### ЛР3 - web API (`backend/.../api`)
| Вимога | Де реалізовано |
|---|---|
| REST | `/api/leaderboard`, `/api/players/{нік}`, `/api/stats`, `/api/news` (GET) |
| Дії зі збереженням у БД | `POST /api/runs`, `POST /api/scores`, `PATCH /api/me`, `POST /api/news/{id}/comments`, адмінські `POST/PUT/DELETE /api/news` |
| Авторизація | JWT (`POST /api/auth/login`), ролі USER/ADMIN |
| Інструменти розробки | Swagger UI + колекція Postman `docs/flurpy.postman_collection.json` (File -> Import) |
| Клієнт | React-застосунок з ЛР2 |

### ЛР4 і ЛР5
Покрокові інструкції, команди і шаблони звітів: `docs/LAB4-deploy-performance.md`, `docs/LAB5-security.md`.
Для ЛР5 вже є готова тема - **накрутка рекордів** і серверний античит, який можна вмикати/вимикати (`ANTICHEAT_ENABLED`).

---

## Вхід через GitHub (необов'язково)

1. GitHub -> Settings -> Developer settings -> OAuth Apps -> New OAuth App.
   - Homepage URL: `http://localhost:8080`
   - Authorization callback URL: `http://localhost:8080/login/oauth2/code/github`
2. Скопіюй Client ID і згенеруй Client Secret.
3. В IntelliJ: Run -> Edit Configurations -> `FlurpyApplication` -> Environment variables:
   `SPRING_PROFILES_ACTIVE=github;GITHUB_CLIENT_ID=...;GITHUB_CLIENT_SECRET=...`
4. На сторінці входу з'явиться кнопка "Увійти через GitHub".

Ключі ніколи не комітяться в Git - лише змінні середовища.

## Налаштування бекенду (змінні середовища)

| Змінна | За замовчуванням | Що робить |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | - | `postgres` - PostgreSQL, `github` - вхід через GitHub, `prod` - для деплою |
| `JWT_SECRET` | тестовий | секрет підпису токенів, мінімум 32 символи; **обов'язково змінити на сервері** |
| `ADMIN_USERNAME` / `ADMIN_PASSWORD` | `admin` / випадковий | адміністратор, створюється при першому запуску |
| `FRONTEND_URL` | `http://localhost:5173` | куди веде кнопка "Грати" на сайті |
| `CORS_ALLOWED_ORIGINS` | localhost-адреси | з яких доменів фронтенд може звертатися до API |
| `ANTICHEAT_ENABLED` | `true` | перевірка правдоподібності рекордів |
| `SEED_DEMO` | `true` | демо-гравці в таблиці рекордів |

## Типові проблеми

| Симптом | Причина і рішення |
|---|---|
| "Збірку гри не знайдено" на сторінці гри | файли не скопійовані в `frontend/public/unity/Build/` або назва не `flurpy` |
| Гра вантажиться, але висне з помилкою про розпакування | у Unity не ввімкнено Decompression Fallback або Build Profile перекрив налаштування - див. Крок 1 |
| Гра не реагує на пробіл | клікни по грі, щоб вона отримала фокус клавіатури |
| Результат не з'являється в рейтингу | ти не увійшов у React-застосунку (вхід на сайті і в грі окремий: сайт - сесія, гра - токен) |
| `Сервер недоступний` у React | бекенд не запущений на 8080 |
| Порт 8080 зайнятий | `server.port` в `application.properties` або змінна `PORT` |
| Помилки компіляції Java | перевір, що проєкт відкрито з JDK 21 (File -> Project Structure -> SDK) |
