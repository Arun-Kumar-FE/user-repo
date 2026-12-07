# Activate Now

Full-stack "Activate Now" flow: Angular dashboard + activation modal, Spring Boot REST API, MySQL.

**Status:** backend and frontend written. Neither has been compiled or run by the author's tooling yet; see
"Verification status" below.

## Prerequisites

- Java 21, Maven 3.9+
- MySQL 8 reachable on `localhost:3306` (Docker optional)
- Node 20.19+ or 22 (for the frontend)

## Run

### 1. Database

Either `docker compose up -d mysql`, or on a local MySQL create the database and user once:

```sql
CREATE DATABASE activate_now;
CREATE USER 'activate'@'localhost' IDENTIFIED BY 'activate';
GRANT ALL ON activate_now.* TO 'activate'@'localhost';
```

### 2. Backend (port 8080)

```bash
cd backend
SPRING_PROFILES_ACTIVE=dev mvn spring-boot:run
```

Flyway migrates and seeds one student on startup. Check `curl localhost:8080/api/v1/dashboard` and open
`http://localhost:8080/swagger-ui.html`.

### 3. Frontend (port 4200)

```bash
cd frontend
npm install
npm start
```

Open `http://localhost:4200`. `ng serve` proxies `/api` to `localhost:8080` (`frontend/proxy.conf.json`), so run the
backend first. Use a phone-sized viewport (the layout is mobile-first and capped at 480px wide).

Re-run the flow after activating: `curl -X DELETE localhost:8080/api/v1/dev/activations/1` (dev profile only), then refresh.

## Test

```bash
cd backend && mvn test      # validation, service logic, controllers
cd frontend && npm test     # validators, activation modal (needs Chrome)
```

## The flow

1. Dashboard loads from `GET /api/v1/dashboard`: school, student, fee widget (annual fee, interest rate), status.
2. **Activate Now** opens the modal: Phone, PAN Card Number, Name as in PAN Card, Email.
3. Each valid field shows a green tick; invalid fields show an error message. Submitting with errors shows them all
   and does not call the API. Server-side 400s are mapped back onto the same fields.
4. **Activate Now** posts to `POST /api/v1/activations`. On success the modal closes, a success message appears and
   the widget button reads **Activated** (disabled).
5. **Cancel** (or the X, Esc, or a click outside) closes the modal and returns to the dashboard unchanged. The
   dashboard re-reads its status from the API after either action.

## API contract

See [docs/api.md](docs/api.md). Summary:

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/v1/dashboard?studentId=1` | School, student, fee widget, `activationStatus` |
| POST | `/api/v1/activations` | Submit activation (201 / 400 / 404 / 409) |
| GET | `/api/v1/activations/{studentId}` | Activation status |
| DELETE | `/api/v1/dev/activations/{studentId}` | Dev-only reset |

## Database schema

Managed by Flyway (`backend/src/main/resources/db/migration`, V1 schema, V2 seed, V3 fee widget fields).

```
schools(id PK, name, logo_url)
students(id PK, full_name, grade, avatar_url, school_id FK -> schools)
fee_summaries(id PK, student_id FK UNIQUE, annual_fee, interest_rate, currency,
              total_amount, paid_amount, due_amount, due_date)   -- last four unused by the UI
activations(id PK, student_id FK UNIQUE, full_name, phone, email, pan, status, created_at)
```

`UNIQUE(student_id)` on `activations` allows one activation per student and makes concurrent submits safe.

## Design decisions

- No login in the brief, so the app uses the seeded student (id 1, "Jessica John Jones", "FS1 Acacia").
- Phone: the design shows `+91 8329-23039`. Spaces and hyphens are accepted for display and stripped before
  validating and sending; the rule remains `+91` plus 10 digits.
- Email must end in `.com`, as specified; stricter than real-world email rules.
- PAN and the name on the PAN card are upper-cased as you type.
- The student photo and school logo come from `avatar_url` / `logo_url`; with none set, the UI shows initials and a
  plain circle. The design's photo is not included.
- PAN is never logged and is returned masked (`ABCDE****F`). It is stored unencrypted at rest in this assessment
  build; production would encrypt it.
- Colours and sizes in `frontend/src/styles/_tokens.scss` and the component styles were estimated from a screenshot
  of the Figma, not extracted from it. Compare side by side and adjust.

## Repo layout and agent files

`AGENTS.md` (canonical instructions), `CLAUDE.md`, `.cursor/rules/`. See `AGENTS.md` for conventions and commands.

## Verification status

- Backend: not compiled or run when written (no network for Maven). Run `mvn test` first.
- Frontend: TypeScript syntax checked only. `npm install`, `npm start` and `npm test` have not been run, so type,
  template and Angular CLI configuration errors are possible.
- Screenshots / recording of the flow: not captured yet.

## How I used agentic tools

_To be completed honestly before submission._ Suggested points: which tools you used; what you delegated
(boilerplate, DTOs, tests, SCSS) versus did yourself (schema and validation decisions, review, Figma
comparison); one or two cases where the AI was wrong and what you changed. Details in
[docs/ai-usage-log.md](docs/ai-usage-log.md).
