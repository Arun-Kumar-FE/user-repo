# AGENTS.md

Instructions for AI coding agents (Claude Code, Cursor, Copilot, etc.) working in this repo.
`CLAUDE.md` and `.cursor/rules/*` point here; keep this file the single source of truth.

## Project

"Activate Now" flow: a mobile-first Angular dashboard (school header, student card, fee widget) plus an
"Activate Now" modal form (phone, PAN, name as in PAN, email), backed by a Spring Boot REST API and MySQL.
All displayed data comes from the API and the DB. Nothing is hardcoded in the frontend.

## Layout

```
backend/    Spring Boot 3 (Java 21, Maven), package com.activatenow
frontend/   Angular 20 (standalone components, signals, Reactive Forms, SCSS)
docs/       api.md, screenshots, ai-usage-log.md
docker-compose.yml   MySQL (+ backend)
```

Frontend structure: `src/app/core` (models, ApiService, error normalising), `src/app/shared` (validators,
uppercase directive), `src/app/features/dashboard` (page + `profile-header`, `fee-widget`, `activation-modal`),
`src/styles/_tokens.scss` (design tokens as CSS variables).

## Commands

Database: local MySQL with db `activate_now`, user/password `activate`/`activate`, or `docker compose up -d mysql`.

Backend (from `backend/`):
- Run: `SPRING_PROFILES_ACTIVE=dev mvn spring-boot:run` (Flyway migrates and seeds on startup)
- Test: `mvn test`
- Package: `mvn -DskipTests package`

Frontend (from `frontend/`):
- Install: `npm install`
- Run: `npm start` (http://localhost:4200, proxies `/api` to :8080, so start the backend first)
- Test: `npm test` (Karma + Jasmine, needs Chrome)
- Build: `npm run build`

## Conventions

Backend
- Layers: controller -> service -> repository. Controllers never touch repositories.
- Never return JPA entities from the API. Use record DTOs in `dto/`.
- Schema changes only through new Flyway migrations in `src/main/resources/db/migration`.
  Never edit an applied migration. `spring.jpa.hibernate.ddl-auto` stays `validate`.
- Validation lives on request DTOs (Bean Validation). Messages are user-facing and shown by the UI.
- Error shape: 400 `{message, errors:{field:msg}}`; 404/409/500 `{message}`. Handled in `GlobalExceptionHandler`.
- API base path is `/api/v1`.
- PAN is sensitive: never log it, never return it unmasked.

Frontend
- Standalone components, Reactive Forms, signals, `HttpClient` only through `ApiService`.
- Validators and error messages mirror the backend exactly (see below). The server remains the authority.
- No mock data in components; the dev proxy talks to the real backend.
- Styling uses the CSS variables from `_tokens.scss`; match the Figma (mobile view, max width 480px).
- Modal accessibility is part of the feature: `role="dialog"`, focus moved in and restored, Esc closes, Tab trapped,
  errors announced with `role="alert"`.

## Validation rules (keep client and server identical)

- Phone: `^\+91\d{10}$` (the UI strips spaces/hyphens used for display before checking)
- Email: `^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.com$` (brief requires `.com`)
- PAN: `^[A-Z]{5}[0-9]{4}[A-Z]$`
- Name as in PAN card (`fullName`): required, max 100 chars

## Definition of done

- `mvn test` and `npm test` pass; new behaviour has tests.
- `README.md` and `docs/api.md` updated if the API or schema changed.
- No secrets committed (use env vars; `.env` is gitignored).
- Add a short entry to `docs/ai-usage-log.md` for notable AI-assisted work, including anything you had to correct.

## Do not

- Do not hardcode dashboard/fee/student data outside Flyway seed files.
- Do not add dependencies without a reason noted in the PR/commit message.
