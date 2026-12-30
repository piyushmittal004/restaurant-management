# Architecture

React site and Spring Boot API. PostgreSQL is the database. Photos live on the API machine, not in the database.

## Processes

| Piece | Where | Port |
| --- | --- | --- |
| Site | `frontend` — Vite, React 19, React Router 7 | 5173 |
| API | `backend` — Spring Boot, Java 21 | 8080 |
| Database | PostgreSQL 16 | 5432 |

The site proxies `/api` and `/actuator` to port 8080. The browser never talks to Postgres.

## API

Stateless HS256 JWT, BCrypt passwords, method security. CORS allows `http://localhost:5173` and `https://frontend.piyush-mittal004.workers.dev`. The production site calls the API origin in `frontend/.env.production` (`VITE_API_URL`). Local `npm run dev` leaves that unset and proxies `/api` to port 8080.

Public: `POST /api/auth/login`, `GET /api/health`, actuator health. Everything else needs `Authorization: Bearer`. A 401 means sign in again. A 403 means the role cannot do that. Error JSON is `{ "message": "..." }` in English. The site translates known messages.

Session in the browser: `sessionStorage` key `restaurant.session`. Language: `localStorage` key `restaurant.language`. The working date for the three paper screens: `sessionStorage` key `restaurant.date`.

Admin-only endpoints use `@PreAuthorize("hasRole('ADMIN')")`: create and edit vendor, add and rename a section, set a rate, save cutoffs, reopen a day, add a duty timing, add, edit, and remove staff, the salary report, and adding and removing salary advances.

`AttendanceService` lets a manager create a mark only for today and returns 409 when that mark already exists. `POST /api/attendance/submit` saves several marks in one transaction. An admin can write today and past days. `open` on the day response depends on the caller's role.

| Area | Routes |
| --- | --- |
| Auth | `POST /api/auth/login`, `GET /api/me` |
| Day window | `GET /api/days/{date}`, `GET /api/settings`, `PUT /api/settings/cutoffs`, `POST /api/days/{date}/reopen` |
| Papers | `POST/GET /api/purchase-orders`, `PUT/DELETE /api/purchase-orders/{id}`, `POST/GET /api/bills`, `POST/GET /api/expense-sheets`, `GET /api/images/{id}` |
| Catalog | `GET/POST /api/vendors`, `PATCH /api/vendors/{id}`, `GET/POST /api/sections`, `PATCH /api/sections/{id}`, `GET /api/items`, `GET /api/vendors/{id}/rates`, `POST /api/rates` |
| Staff | `GET/POST /api/staff`, `PATCH/DELETE /api/staff/{id}`, `GET/POST /api/duty-types` |
| Attendance | `GET /api/attendance?date=`, `GET /api/attendance/range?from&to`, `PUT /api/attendance`, `POST /api/attendance/submit`, `GET /api/attendance/anomalies?month=YYYY-MM` |
| Salary | `GET /api/salary?month=YYYY-MM`, `POST /api/salary/advances`, `DELETE /api/salary/advances/{id}` |

Reopen body: `{ "scope": "PURCHASE_ORDER" \| "BILL", "until": "<future datetime>" }`.

Attendance body: `{ "staffId", "businessDate", "status": "P"\|"A"\|"W"\|"H"\|"L", "overtimeHours" }`. A closed day returns 423.

Uploads are `multipart` with `businessDate` and `file`. Bills and purchase orders also send `vendorId`. Images are `image/*` only, max 10MB. `GET /api/images/{id}` needs the bearer token, so the site loads a blob and uses an object URL.

One purchase order per vendor per business date. One expense sheet per business date. Many bills per day. A second sheet for the same date, or a second order for the same vendor and date, returns 409.

A purchase-order upload stores the photo and reads it with Gemini when `GEMINI_API_KEY` is set. The reading is plain text. Confirming saves the text the manager or admin accepted. If reading is not set up or fails, the photo is still stored and the text can be typed.

## Data

Flyway owns the schema. Hibernate validates and does not create tables.

- `V1__schema.sql` — users, vendors, sections, catalog, rates, settings, operating days, orders, bills, images, extraction jobs, audit
- `V2__seed_catalog.sql` — the eight sections and the item list
- `V3__expense_sheets.sql` — one sheet per date, plus vendor-row and line tables that have no JPA entities yet
- `V4__staff.sql` — staff, attendance, attendance reopen columns (no longer used)
- `V5__staff_department.sql` — department on staff
- `V6__duty_roster.sql` — duty types, their working periods, and the duty on staff
- `V7__salary_advances.sql` — salary advances per staff member
- `V8__purchase_order_sections.sql` — one purchase order per vendor per day, confirmed order text, and a section on each vendor

Bill and expense-sheet uploads still queue an extraction job and do not read the photo. A purchase-order upload reads the photo during the request.

Photos are stored under `app.storage.dir` (default `storage`, relative to the API working directory). The database stores the key and content type.

Rates: the effective rate on a date is the latest `item_rates` row whose `effective_on` is on or before that date, per vendor and item.

Weekly-off tone is calculated in `WeeklyOffRules`. The week starts Monday. A range query widens to the full weeks so a mark just outside the month still counts. The client does not recompute the color.

`MonthlyReportService` builds the salary report with `SalaryRules` and the anomaly report with `AnomalyRules`. Both are calculated from attendance when requested and are not stored.

## Site

Routes are in `frontend/src/routes/AppRoutes.jsx`. The shell menu is in `frontend/src/components/AppShell.jsx`. Copy lives in `frontend/src/i18n/messages.js`. English and Hindi keys must stay in parity.

Attendance text for Copy is built in `frontend/src/attendanceShare.js`. The WhatsApp photo is drawn on a canvas in `frontend/src/attendanceImage.js` and sent through the browser share sheet. Where the browser cannot share files, a dialog offers copy and download. That is a share-out. It is not a vendor chat and not an inbox.

UI tokens and the four unbuilt surfaces are in `docs/DESIGN_SYSTEM.md`.

## Config

`backend/src/main/resources/application.yml` reads:

- `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`
- `JWT_SECRET`
- `STORAGE_DIR`

See `.env.example`. Spring Boot will not read that file unless the variables are exported.

If `users` is empty at boot, `LocalUserSeeder` inserts `admin@localhost` / `admin` and `manager@localhost` / `manager`.

## Run

On this Mac, Docker may be absent and Postgres may already be running from Homebrew. `docker compose up -d` is the documented database. `JAVA_HOME` must be Java 21. Use system `gradle bootRun` here. `./gradlew` fails when the JDK does not trust `services.gradle.org`.

```sh
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
cd backend && gradle bootRun
cd frontend && npm install && npm run dev
```

Checks: `cd frontend && npm run lint` and `cd backend && gradle test`. Gradle needs to run outside a restricted sandbox on this machine.
