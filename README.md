# Flurpy Blurb Web

A web version of my Unity game **Flurpy Blurb** (a Flappy Bird-style game with rockets). The game runs in the browser, and players can create accounts, compete in a leaderboard and read news.

## How it works

- **Game** - the Unity project is built for WebGL. A small bridge (`WebBridge.jslib` + `WebBridge.cs`) tells the web page when a run starts and when the game is over.
- **Frontend** - a React + TypeScript app that shows the game, sends scores to the server and has pages for the leaderboard, profile and settings.
- **Backend** - a Spring Boot (Java 21) server with a REST API (JWT login) and a website with news, comments, player pages and an admin panel.
- **Database** - H2 for local development, PostgreSQL in production.

The server checks every score: a run is registered when the game starts, and impossible results are rejected.

## Project structure

```
backend/    Spring Boot server (website + REST API)
frontend/   React app with the game
unity/      Unity project of the game
```

## Run locally

1. Build the game in Unity for **Web** and copy the files from `Build/` to `frontend/public/unity/Build/`.
2. Start the backend: open `backend/pom.xml` in IntelliJ and run `FlurpyApplication` (http://localhost:8080).
3. Start the frontend:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Open http://localhost:5173.

API documentation: http://localhost:8080/swagger-ui.html

## Deployment

- Backend - Render (Docker)
- Database - Neon (PostgreSQL)
- Frontend - Vercel

Settings such as `JWT_SECRET`, `ADMIN_PASSWORD` and database access are passed as environment variables (see `.env.example`).

## Tech stack

Java 21, Spring Boot, Spring Security, Spring Data JPA, Thymeleaf, React, TypeScript, Vite, Unity 6.

