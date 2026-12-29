# Design system

Operational UI for the restaurant app. The working screens are purchase orders, vendor bills, the expense sheet, staff, attendance (a day view and a month view), the roster, and admin setup. Guest orders, a kitchen display, a floor plan, and a WhatsApp inbox are not in the product. Their layout is specified at the end of this document and is not built.

## Audit

These are the five bottlenecks this system is meant to remove.

1. **Weak hierarchy.** The UI used the system font, similar heading sizes, and a thin bordered pill for Saved, Missing, and Closed. A manager scanning one job could not see the state of the day at a glance.
2. **Targets under a finger.** The menu button was 40px, the language switch was shorter, and text actions such as Edit and Remove had no padding. On a phone those controls are easy to miss.
3. **No waiting or empty state.** Loading was one gray sentence. An empty staff list was the same. Saves confirmed with a line of body text that scrolled away.
4. **Status had no color language.** Saved was black. Missing and Closed looked almost the same. The only strong colors were the weekly-off blue and red, with no legend next to the grid.
5. **One long column.** The menu was an ungrouped list. Staff and vendor forms sat above their lists with no side-by-side layout on a tablet or desktop, so adding a person and checking the list fought for the same vertical space.

## Typography

Plus Jakarta Sans for Latin. Devanagari falls through to Noto Sans Devanagari, then Nirmala UI, then the system font, so Hindi stays legible.

| Role | Size | Weight | Use |
| --- | --- | --- | --- |
| Display | 1.75rem | 700 | The date or month title |
| Title | 1.125rem | 650 | The job inside a card |
| Body | 1rem | 450 | Forms and cards |
| Meta | 0.8125rem | 500 | Hints, legends, menu group labels |

Line height is 1.45. Display titles use a slight negative tracking. Numbers, rates, hours, counts, and times use tabular figures so columns do not jump.

## Color

Light is the active theme. Dark values are reserved so a later theme has a contrast target. There is no theme switch in the app.

| Token | Light | Dark (reserved) | Meaning |
| --- | --- | --- | --- |
| Canvas | `#f1f5f9` | `#0b1220` | Page background |
| Surface | `#ffffff` | `#111827` | Cards, menu, fields |
| Ink | `#0f172a` | `#f8fafc` | Text and primary buttons |
| Muted | `#64748b` | `#94a3b8` | Hints and secondary text |
| Line | `#e2e8f0` | `#1e293b` | Borders |
| Focus | `#2563eb` | `#60a5fa` | Keyboard focus ring |

Operational status on the papers that exist today:

| State | Fill | Text |
| --- | --- | --- |
| Saved | `#ecfdf5` | `#047857` |
| Missing | `#fffbeb` | `#b45309` |
| Closed | `#f1f5f9` | `#64748b` |

Weekly off, already a product rule, is separate from order status:

| Mark | Color | Rule |
| --- | --- | --- |
| Blue `#1d4ed8` | Valid | The only weekly off that week, on the dedicated day |
| Red `#b91c1c` | Invalid | Weekly off on another day, or more than one weekly off that week |

Other attendance marks:

| Mark | Fill | Text |
| --- | --- | --- |
| P present | `#dcfce7` | `#166534` |
| A absent | `#fee2e2` | `#991b1b` |
| H half day | `#fef3c7` | `#92400e` |
| L leave | `#ede9fe` | `#5b21b6` |
| OT overtime | `#ccfbf1` | `#115e59` |

An invalid weekly off is written `W!` so it differs from absent. On the day view the chosen status is filled with its solid color. The same colors are in `frontend/src/attendanceColors.js` and `frontend/src/index.css`.

The letter stays in the cell. Color is not the only signal.

Reserved for surfaces that are not built yet:

| Token | Color | Use when that feature exists |
| --- | --- | --- |
| Incoming | Amber `#d97706` and electric blue `#2563eb` | A new order or a new message |
| Kitchen | `#ea580c` | In the kitchen |
| Ready | `#059669` | Ready to serve |
| Alert | `#dc2626` | Cancelled, failed send, or a late ticket |

Do not reuse weekly-off blue and red for orders. Those two colors already mean the roster rule.

## Space, radius, elevation

Spacing steps are 4, 8, 12, 16, 24, 32, and 48. Cards use 16px padding and a 14px radius. Fields and buttons use a 12px radius. Status chips are pills.

Cards sit on a 1px line with a soft shadow (`0 1px 2px rgb(15 23 42 / 6%)`). The menu and toasts use a stronger shadow. Do not add a second shadow style.

## Touch and input

Every button, menu row, field, and select is at least 44px tall. Primary actions are filled ink. Secondary actions are white with an ink border. Text actions keep 44px of height and use blue, or red when the action removes a record.

Body text on fields is 16px so a phone does not zoom the page when a field is focused. The focus ring is 2px electric blue, offset 2px.

## Motion

Page content fades and rises 8px in 180ms. The menu slides in from the left in 200ms. Skeletons shimmer instead of showing a spinner. A successful save raises a toast at the top center. For an admin, marking attendance updates the selected status immediately, then keeps the server result or restores the previous mark if the save fails. For a manager, choices stay on the screen until the sticky Submit attendance button is pressed and confirmed. Submitted cards are disabled and labelled Submitted. The staff form and its Edit and Remove actions are shown only to an admin.

If the system asks for reduced motion, these movements are skipped.

## Layout

The page column is 16px from the screen edge and caps at 1120px.

- Phone: one column. The form stays above the list.
- Tablet and desktop, from 900px: staff, vendors, and prices put the form beside the list. The two cutoff forms sit side by side. Attendance cards flow into two columns, then three.

The top bar stays pinned. The language switch stays at the top right. The menu stays at the top left and groups the jobs into Today's work, Staff, and Setup. Setup is admin only.

## Components in the app

Styled HTML carries the existing screens, using the tokens above. Shared pieces live in `frontend/src/components/ui`:

- `button.jsx` — primary action, built on Radix Slot and `class-variance-authority`
- `badge.jsx` — Saved, Missing, Closed
- `skeleton.jsx` — day, card, and table placeholders
- `sonner.jsx` — toast host

Icons are Lucide. Toasts are Sonner. Movement is Framer Motion.

## Open surfaces

These four layouts are intentionally not implemented. There is no order API, no kitchen queue, no table model, and no WhatsApp send or inbox. Do not add placeholder data or routes for them. When a feature is built, use the tokens in this document.

### Live order grid

Category tabs across the top, a search field under them, and an item grid of large tiles. A cart drawer sticks to the bottom on a phone and to the right from tablet width up. Quantity is only plus, minus, and remove, each at least 44px. New tickets use Incoming amber. This screen does not exist.

### Kitchen display

A board of columns for incoming, cooking, and ready. Each ticket is a high-contrast card. The age of a ticket is green under 10 minutes, amber from 10 to 20, and blinking alert red after 20. Bump and Done are the largest controls on the card. This screen does not exist.

### Tables and floor

A grid of tables, not a drawing tool, until a real floor plan is stored. Vacant is muted, occupied is ink, reserved is incoming blue, and bill requested is amber. Each table is a touch target, not a tiny dot. This screen does not exist.

### WhatsApp hub

Message cards with the vendor or guest name, a preview, and a delivery badge. Quick replies are 44px chips. A failed send offers resend. Incoming messages would toast with the Incoming token. Vendor phone numbers and the WhatsApp destination on a vendor record stay where they are today. There is no message thread in the app. Attendance for the day or month on screen can be copied as text, or shared to WhatsApp as a photo.
