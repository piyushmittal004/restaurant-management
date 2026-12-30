# Product

A restaurant manager runs the raw-material day on paper and WhatsApp. This app replaces that paper for the manager and the admin. The kitchen does not log in. Vendors do not log in.

Language is English or Hindi, switched from the top right. The choice is kept in the browser. Item names and vendor names stay as stored, because those are the names on the printed forms. Section names translate.

Timezone for every business day is Asia/Kolkata.

## Roles

| Role | Can do |
| --- | --- |
| Admin | Everything the manager can do, plus prices, vendor create and edit, sections, daily cutoffs, reopening a closed day, staff records, the salary report, and changing submitted or past attendance |
| Manager | Purchase order, vendor bills, expense sheet, view staff and rosters, submit today's attendance, Copy and WhatsApp |
| Kitchen | No account |
| Vendor | No account. They stay on WhatsApp |

## A working day

1. At night the manager chooses a section, then a vendor in that section, and photographs that vendor's handwritten purchase order. One photo per vendor per business date.
2. The photo is read into plain text, one item per line, such as `Malai Paneer — 6 kg`. The manager or admin checks the text, edits it if the reading is wrong, and confirms it.
3. The Purchase order screen shows that day's orders for every vendor. Each confirmed order has Copy, which copies only that vendor's text.
4. During the day the manager photographs each vendor bill and chooses the vendor. Many bills per day.
5. On the same calendar day the manager photographs the expense sheet. One sheet per business date. Sales boxes on that sheet are not read.
6. Bill and expense-sheet photos are stored. They are not read.
7. Tax and GST are ignored. A price is the rate the admin set, and it carries forward from its effective date until a newer rate.

## Windows

A manager must submit and confirm purchase orders by midnight Asia/Kolkata. After that the day's purchase orders are locked, and only an admin can reopen that date until a chosen time.

Bill upload has a daily cutoff. An empty cutoff means the window stays open. After the cutoff, only an admin can reopen that date until a chosen time.

The expense sheet has no clock cutoff. It can be uploaded only on the day it is dated.

A manager can submit attendance only on that calendar day, until midnight Asia/Kolkata. The manager chooses marks and overtime, then submits them together. A submitted mark is locked for the manager. Staff left unmarked can still be submitted later that day. After midnight the day is locked for the manager. An admin can submit or change attendance for today or any past day directly. Future days cannot be marked.

## Vendors and prices

A vendor has a name, a phone, a WhatsApp destination (`GROUP` or `CHAT`), one section, and active or inactive. A direct chat requires a phone. Inactive vendors are hidden from the bill and purchase-order dropdowns. Editing a vendor keeps the same id, so prices and old bills stay attached.

An admin can add a section and rename an existing one. Several vendors can belong to the same section. Prices are admin-only: vendor, item, rate, unit, and the date the rate starts.

The catalog is seeded. Creating or editing an item in the app is not built.

## Staff

Only an admin can add, edit, and remove staff, including departments, designations, and duty timings. A manager can view staff. Remove deletes the person, their attendance, and their advances.

Fields: name, department, designation, phone, dedicated weekly-off day, hours per day, salary, joining date, stays on the premises, Aadhaar submitted, and left-on date.

Department lists the departments already used by staff. Designation lists the designations already used in that department. Both lists have Add new for typing a value that is not there yet. Staff saved before departments existed have no department until they are edited.

Each staff member follows one duty timing. Straight is 2 pm to midnight. Break duty is 11 am to 4 pm, a break until 7 pm, then 7 pm to midnight. An admin can add more duty timings from the Duty roster screen.

Aadhaar is yes or no. Do not store the number.

Left-on is not the same as remove. The Working list is people with no left-on date. The Left list is people who have one. The leaving day can still be marked.

## Attendance

Statuses: P present, A absent, W weekly off, H half day, L leave. Overtime is extra, not a sixth status. When overtime is on, the manager enters hours.

The day view is one date. The month view is the same attendance, switched from the attendance screen. It is not a separate menu item.

The roster shows hours per day and the dedicated weekly off for people still working.

The duty roster is a separate screen. It groups working staff by duty timing and shows the planned Monday to Sunday week with each person's dedicated weekly off. Duty timings do not appear on attendance and do not change it.

A week is Monday to Sunday. A weekly off on the dedicated day, and the only one that week, is blue. A weekly off on another day, or more than one weekly off in that week, is red. The weekly-off color is computed on the server. Present is green, absent is light red, half day is amber, and leave is purple.

The month view has an Anomalies tab. Each staff member should take off only on the dedicated weekly-off day. Present or half day on that day, a weekly off on another day, a half day, an absence, and leave are each counted once. The tab shows totals by kind and the dates for each staff member.

## Salary

The admin-only Salary screen shows every staff member employed in the chosen month, with counts of P, W, H, A, L, overtime hours, and unmarked days.

One day's pay is the monthly salary divided by the number of days in that month. Present pays one day and a half day pays half. One weekly off in each Monday to Sunday week pays one day: the one on the dedicated day, or otherwise the earliest. Extra weekly offs, absent, leave, and unmarked days are unpaid. Overtime pays the day's pay divided by the staff member's hours per day, for each overtime hour. The report uses the salary currently on the staff record.

Only an admin can record or remove a salary advance for a staff member. An advance has a date, an amount, and an optional note, and it is deducted from the salary of the month it was given in. If advances exceed what was earned, the payable amount is negative.

Copy shares the attendance currently on screen as text, with name, designation, and marks. WhatsApp shares the same day or month as a photo: a table with name, department, designation, marks, overtime, and totals. Neither includes phone, salary, or Aadhaar. `W!` means an invalid weekly off.

## Out of scope until asked

- Reading bills or expense sheets
- Opening WhatsApp with a vendor order (`wa.me`)
- Sales figures on the expense sheet
- Matching expense lines to bills
- Guest orders, a kitchen display, table maps, and a WhatsApp inbox
- Paying down old balances
