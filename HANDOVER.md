# Handover

This is the restaurant's daily operations app: purchase-order photos, vendor bills, the expense sheet, vendors, prices, staff, and attendance. It is not a point of sale. Kitchen staff have no login. Vendors stay on WhatsApp.

Read next, in this order:

1. `docs/PRD.md`
2. `docs/ARCHITECTURE.md`
3. `docs/TASKS.md`
4. `docs/DESIGN_SYSTEM.md`
5. `.cursorrules`

`docs/HANDOVER.md` is the same briefing.

## Current state

The site and API implement the manager's paper day and staff attendance. A purchase-order photo is read into plain text and confirmed. Bill and expense-sheet photos are stored and queued. Those photos are not read.

Working screens:

- Purchase order, vendor bills, expense sheet
- Staff, with Working and Left filters
- Attendance day view, and a Month switch on that screen with an Anomalies tab
- Roster and duty roster
- Admin: salary, prices, vendors, sections, daily cutoffs
- English and Hindi from the top-right switch
- Copy attendance as text, or share it to WhatsApp as a photo

A manager can submit attendance only on that Asia/Kolkata calendar day, and a submitted mark cannot be changed by the manager. Only an admin changes submitted attendance or marks a past day. Only an admin adds, edits, or removes staff. A week is Monday to Sunday. One weekly off on the dedicated day is blue. A weekly off on another day, or more than one in that week, is red. Aadhaar is yes or no. Do not store the number.

Open work is listed in `docs/TASKS.md`. Do not start it unless the user asks. Guest orders, a kitchen display, a floor plan, and a WhatsApp inbox are specified in the design system and are not built.

## Run

```sh
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
docker compose up -d
cd backend && gradle bootRun
cd frontend && npm install && npm run dev
```

Use system `gradle`, not `./gradlew`, when the JDK does not trust `services.gradle.org`. The site is http://localhost:5173 and proxies `/api` to port 8080.

If the users table is empty, sign in as `admin@localhost` / `admin` or `manager@localhost` / `manager`. Change both before shared use. Environment names are in `.env.example`. The API does not load that file unless the variables are exported.

## Prompt for a new Cursor chat

Paste this as the first message:

```text
You are picking up the restaurant management app in this workspace. Read HANDOVER.md, docs/PRD.md, docs/ARCHITECTURE.md, docs/TASKS.md, docs/DESIGN_SYSTEM.md, and .cursorrules before changing anything.

This app is the manager's paper day: purchase orders by section and vendor, vendor bill photos, one expense-sheet photo on the day it is dated, staff, and attendance. Admin also sets prices, vendors, sections, and cutoffs. Kitchen has no login. Vendors stay on WhatsApp. Purchase-order photos are read and confirmed. Do not OCR bill or expense-sheet photos unless I ask.

A manager can submit attendance only on that Asia/Kolkata calendar day, and a submitted mark cannot be changed by the manager. Only an admin changes submitted attendance or marks a past day. Only an admin adds, edits, or removes staff. A week is Monday to Sunday. One weekly off on the dedicated day is blue. Any other weekly off that week is red. Aadhaar is a boolean. Never store the number.

Do not build a guest POS, kitchen display, floor plan, or WhatsApp inbox. Do not start the open items in docs/TASKS.md unless I ask for one.

The last finished work is attendance sharing: WhatsApp opens with the day or month text, and Copy puts the same text on the clipboard. Phone, salary, and Aadhaar are not in that message. Month is a switch on the Attendance screen, not its own menu item.

Wait for my next task. If I do not name one, summarize the current state and stop.
```
