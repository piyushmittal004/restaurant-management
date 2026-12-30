# Handover

The pickup brief, including the prompt for a new Cursor chat, is [`HANDOVER.md`](../HANDOVER.md) at the repo root. Start there. Then read `docs/PRD.md`, `docs/ARCHITECTURE.md`, `docs/TASKS.md`, and `docs/DESIGN_SYSTEM.md`.

This is the restaurant's daily operations app: papers, vendors, prices, staff, and attendance. It is not a point of sale.

## First hour

1. Export `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `JWT_SECRET`, `STORAGE_DIR`, and `GEMINI_API_KEY`, or accept the defaults in `backend/src/main/resources/application.yml`. The template is `.env.example`. The API does not load that file on its own. Without `GEMINI_API_KEY`, a purchase-order photo is stored and the order text is typed by hand.
2. Postgres database `restaurant_management`, user `restaurant`. `docker compose up -d` if Docker is available. On this Mac the database has also been run with Homebrew Postgres because Docker was not installed.
3. API: Java 21, from `backend`, `gradle bootRun`. Do not use `./gradlew` on this Mac until the JDK trusts `services.gradle.org`.
4. Site: from `frontend`, `npm install` then `npm run dev`. Open http://localhost:5173.
5. If the users table is empty, sign in as `admin@localhost` / `admin` or `manager@localhost` / `manager`. Change both before anyone else uses the app.

Admin lands on Prices. Manager lands on the purchase order.

## Rules that are easy to break

- Aadhaar is a boolean. Never add a column or field for the number.
- A manager writing past attendance gets 423, and changing a submitted mark gets 409. An admin can write past days directly.
- A weekly-off color comes from `weeklyOffTone` on the API. Do not recompute it in the page.
- A week is Monday through Sunday.
- A bill or expense-sheet upload must not start a reader. The job stays `QUEUED`. A purchase-order upload is read, then confirmed as plain text.
- Keep `messages.en` and `messages.hi` key-for-key.
- Catalog item names are Hindi or mixed as printed. Do not translate them in the client.
- Guest POS, kitchen display, floor plan, and a WhatsApp inbox are specified only. They have no tables and no routes.

## Where to change things

| Change | Look at |
| --- | --- |
| A screen | `frontend/src/pages` and `frontend/src/routes/AppRoutes.jsx` |
| Menu | `frontend/src/components/AppShell.jsx` |
| Wording | `frontend/src/i18n/messages.js` |
| Attendance colors | `frontend/src/attendanceColors.js` and `frontend/src/index.css` |
| Salary and anomalies | `SalaryRules.java`, `AnomalyRules.java` |
| Attendance text for Copy | `frontend/src/attendanceShare.js` |
| Attendance photo for WhatsApp | `frontend/src/attendanceImage.js` |
| A business rule | `backend/src/main/java/com/restaurant/management/service` |
| A table | the next Flyway file under `backend/src/main/resources/db/migration` |
| Visual tokens | `docs/DESIGN_SYSTEM.md` and `frontend/src/index.css` |

## Checks

```sh
cd frontend && npm run lint
cd backend && gradle test
```

After a UI change, use the site as the manager and the admin, in both languages, on a phone width and a desktop width.

## Workspace files

| File | Status |
| --- | --- |
| `.cursorrules` | Present. Short rules for any agent |
| `.cursor/rules/project.mdc` | Present. Same rules, always applied in Cursor |
| `.env.example` | Present. No secrets that are safe to ship as real passwords |
| `docs/PRD.md` | Present |
| `docs/ARCHITECTURE.md` | Present |
| `docs/DESIGN_SYSTEM.md` | Present. Already existed |
| `docs/TASKS.md` | Present |
| `HANDOVER.md` | Present. Root pickup brief and the prompt for a new Cursor chat |
| `docs/HANDOVER.md` | This file |
