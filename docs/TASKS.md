# Tasks

Done means the behavior is in the running app. Open means it was agreed and not built. Do not start an open item unless the task asks for it.

## Done

- Sign in for admin and manager, English and Hindi, hamburger menu
- Purchase-order photo, one per business date, with the cutoff window
- Vendor bill photos, many per day, vendor required, inactive vendors hidden
- Expense-sheet photo, one per business date, only on the dated day
- Photos stored and an extraction job queued. No reader
- Vendor create and edit. Prices and old bills stay on the same vendor
- Section owner, raw-material price with an effective date, daily cutoffs
- Admin reopen for purchase order and bills
- Staff add, edit, remove, Working and Left filters
- Staff department, with designation choices for that department and Add new on both
- Attendance day view, month view switched from attendance, roster
- Staff duty timings and a duty roster screen, separate from attendance
- Weekly-off blue and red, overtime hours
- Color for every attendance status
- Monthly salary report for the admin
- Anomalies tab on the attendance month view
- Copy attendance as text, or share it to WhatsApp as a photo
- Admin-only staff changes; manager submits today's attendance once, and only an admin changes submitted or past attendance
- Design system applied to the screens that exist

## Open

- Read a purchase order, bill, or expense sheet, then let the manager confirm the lines
- Split a confirmed order by vendor and prepare the WhatsApp text. Open WhatsApp when the vendor destination is `CHAT` and a phone exists
- Create and edit catalog items
- Read the sales boxes on the expense sheet
- Compare expense lines with the day's bills
- Adhoc bills that skip the bill cutoff and must match the bill date
- Pay down old vendor balances
- Choose the real cutoff clock times. Null still means the window stays open

## Not in the product

Guest order grid, kitchen display, floor plan, and WhatsApp inbox. The intended layout is at the bottom of `docs/DESIGN_SYSTEM.md`. Do not add routes or sample data for them.

## Local data

The database on this machine may contain practice rows, including a vendor named Hariyana Dairy and photos for 2026-10-12. Those rows are not fixtures. Do not delete them unless asked. Do not treat them as the catalog.
