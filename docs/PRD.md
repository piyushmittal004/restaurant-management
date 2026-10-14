# Product

A restaurant manager runs the raw-material day on paper and WhatsApp. This app replaces that paper for the manager and the admin. The kitchen does not log in. Vendors do not log in.

Language is English or Hindi, switched from the top right. The choice is kept in the browser. Item names and vendor names stay as stored, because those are the names on the printed forms. Section names translate.

Timezone for every business day is Asia/Kolkata.

## Roles

| Role | Can do |
| --- | --- |
| Admin | Everything the manager can do, plus prices, vendor create and edit, section owner, daily cutoffs, and reopening a closed day |
| Manager | Purchase order, vendor bills, expense sheet, staff, attendance, roster |
| Kitchen | No account |
| Vendor | No account. They stay on WhatsApp |

## A working day

1. At night the manager photographs the handwritten daily purchase order. One photo per business date.
2. During the day the manager photographs each vendor bill and chooses the vendor. Many bills per day.
3. On the same calendar day the manager photographs the expense sheet. One sheet per business date. Sales boxes on that sheet are not read.
4. The app stores each photo. It does not read the handwriting yet.
5. Later, reading will fill lines, the manager will confirm them, and the app will split the order by vendor. That step is not built.
6. Tax and GST are ignored. A price is the rate the admin set, and it carries forward from its effective date until a newer rate.

## Windows

Purchase-order upload and bill upload each have a daily cutoff. An empty cutoff means the window stays open. After the cutoff, only an admin can reopen that date until a chosen time.

The expense sheet has no clock cutoff. It can be uploaded only on the day it is dated.

Attendance can be marked only on that calendar day. A forgotten day is reopened by an admin from Daily cutoffs, scope Attendance, until a chosen time. There is no attendance clock cutoff.

## Vendors and prices

A vendor has a name, a phone, a WhatsApp destination (`GROUP` or `CHAT`), and active or inactive. A direct chat requires a phone. Inactive vendors are hidden from the bill dropdown. Editing a vendor keeps the same id, so prices and old bills stay attached.

Each catalog section has one vendor owner. Prices are admin-only: vendor, item, rate, unit, and the date the rate starts.

The catalog is seeded. Creating or editing an item in the app is not built.

## Staff

Both roles can add, edit, and remove staff. Remove deletes the person and their attendance.

Fields: name, designation, phone, dedicated weekly-off day, hours per day, salary, joining date, stays on the premises, Aadhaar submitted, and left-on date.

Aadhaar is yes or no. Do not store the number.

Left-on is not the same as remove. The Working list is people with no left-on date. The Left list is people who have one. The leaving day can still be marked.

## Attendance

Statuses: P present, A absent, W weekly off, H half day, L leave. Overtime is extra, not a sixth status. When overtime is on, the manager enters hours.

The day view is one date. The month view is the same attendance, switched from the attendance screen. It is not a separate menu item.

The roster shows hours per day and the dedicated weekly off for people still working.

A week is Monday to Sunday. A weekly off on the dedicated day, and the only one that week, is blue. A weekly off on another day, or more than one weekly off in that week, is red. Other statuses stay uncolored. The color is computed on the server.

WhatsApp and Copy share the attendance currently on screen as text. The message includes name, designation, and marks. It does not include phone, salary, or Aadhaar. On the month text, `W!` means an invalid weekly off.

## Out of scope until asked

- Reading purchase orders, bills, or expense sheets
- Manager confirmation of extracted lines
- Vendor WhatsApp order text and `wa.me` to a vendor
- Sales figures on the expense sheet
- Matching expense lines to bills
- Guest orders, a kitchen display, table maps, and a WhatsApp inbox
- Paying down old balances
