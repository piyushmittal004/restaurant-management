import { MARK_COLORS, markCode as code } from "./attendanceColors.js";
import { ATTENDANCE } from "./dates.js";

const FONT = '"Plus Jakarta Sans", "Noto Sans Devanagari", "Nirmala UI", sans-serif';
const INK = "#0f172a";
const MUTED = "#64748b";
const LINE = "#cbd5e1";
const BAND = "#f1f5f9";
const STRIPE = "#f8fafc";
const STATUS_KEY = Object.fromEntries(ATTENDANCE);
const PAD = 32;

function hours(value) {
  const number = Number(value);
  return Number.isFinite(number) ? String(Math.round(number * 10) / 10) : String(value);
}

function role(member) {
  return [member.department, member.designation].filter(Boolean).join(" · ");
}

function tone(mark) {
  return mark ? MARK_COLORS[code(mark)] || null : null;
}

function surface(width, height) {
  const canvas = document.createElement("canvas");
  // Stay inside the canvas area limit of mobile browsers.
  const scale = Math.min(2, Math.sqrt(16_000_000 / (width * height)));
  canvas.width = Math.ceil(width * scale);
  canvas.height = Math.ceil(height * scale);
  const ctx = canvas.getContext("2d");
  ctx.scale(scale, scale);
  ctx.fillStyle = "#ffffff";
  ctx.fillRect(0, 0, width, height);
  ctx.textBaseline = "middle";
  return { canvas, ctx };
}

function font(ctx, size, weight = 500) {
  ctx.font = `${weight} ${size}px ${FONT}`;
}

function text(ctx, value, x, y, { size = 18, weight = 500, color = INK, align = "left", max } = {}) {
  font(ctx, size, weight);
  ctx.fillStyle = color;
  ctx.textAlign = align;
  let shown = String(value);
  if (max && ctx.measureText(shown).width > max) {
    const chars = Array.from(shown);
    while (chars.length > 1 && ctx.measureText(`${chars.join("")}…`).width > max) {
      chars.pop();
    }
    shown = `${chars.join("").trimEnd()}…`;
  }
  ctx.fillText(shown, x, y);
}

function box(ctx, x, y, w, h, fill) {
  if (fill) {
    ctx.fillStyle = fill;
    ctx.fillRect(x, y, w, h);
  }
  ctx.strokeStyle = LINE;
  ctx.lineWidth = 1;
  ctx.strokeRect(x + 0.5, y + 0.5, w - 1, h - 1);
}

function header(ctx, title, subtitle) {
  text(ctx, title, PAD, PAD + 18, { size: 30, weight: 700 });
  text(ctx, subtitle, PAD, PAD + 56, { size: 18, color: MUTED });
  return PAD + 84;
}

function person(ctx, member, x, y, w, h) {
  const detail = role(member);
  text(ctx, member.name, x + 14, y + h / 2 - (detail ? 11 : 0), { size: 19, weight: 650, max: w - 28 });
  if (detail) {
    text(ctx, detail, x + 14, y + h / 2 + 13, { size: 14, color: MUTED, max: w - 28 });
  }
}

function legendItems(t, withOvertime) {
  const items = ATTENDANCE.map(([status, key]) => ({
    label: `${status}  ${t(status === "W" ? "weeklyOffOk" : key)}`,
    swatch: MARK_COLORS[status].solid,
    status,
  }));
  items.push({ label: `W!  ${t("weeklyOffBad")}`, swatch: MARK_COLORS["W!"].solid, status: "W" });
  if (withOvertime) {
    items.push({ label: `+2  ${t("overtimeHours")}` });
  }
  return items;
}

function layoutLegend(ctx, items, width) {
  font(ctx, 16);
  let x = 0;
  let row = 0;
  const placed = items.map((item) => {
    const size = (item.swatch ? 26 : 0) + ctx.measureText(item.label).width;
    if (x > 0 && x + size > width) {
      x = 0;
      row += 1;
    }
    const spot = { ...item, x, row };
    x += size + 28;
    return spot;
  });
  return { placed, height: (row + 1) * 30 };
}

function legend(ctx, placed, top) {
  for (const item of placed) {
    const y = top + item.row * 30 + 15;
    let x = PAD + item.x;
    if (item.swatch) {
      ctx.fillStyle = item.swatch;
      ctx.fillRect(x, y - 9, 18, 18);
      x += 26;
    }
    text(ctx, item.label, x, y, { size: 16, color: MUTED });
  }
}

function measure() {
  return document.createElement("canvas").getContext("2d");
}

function toFile(canvas, name) {
  const data = atob(canvas.toDataURL("image/png").split(",")[1]);
  const bytes = new Uint8Array(data.length);
  for (let i = 0; i < data.length; i += 1) {
    bytes[i] = data.charCodeAt(i);
  }
  return new File([bytes], name, { type: "image/png" });
}

export function dayImage({ title, subtitle, date, people, marks, t, empty }) {
  const cols = [440, 300, 160];
  const table = cols.reduce((a, b) => a + b, 0);
  const width = table + PAD * 2;
  const rowH = 64;
  const headH = 44;
  const byStaff = new Map(marks.map((mark) => [mark.staffId, mark]));
  const summary = ATTENDANCE.map(([status, key]) => ({
    label: t(key),
    color: MARK_COLORS[status],
    count: people.filter((member) => byStaff.get(member.id)?.status === status).length,
  }));
  summary.push({ label: t("notMarked"), count: people.filter((member) => !byStaff.has(member.id)).length });
  const notes = layoutLegend(measure(), legendItems(t, false).filter((item) => item.status === "W"), table);
  const body = people.length ? 84 + headH + people.length * rowH + 20 + notes.height : 60;
  const { canvas, ctx } = surface(width, PAD + 84 + body + PAD);
  let y = header(ctx, title, subtitle);

  if (!people.length) {
    text(ctx, empty, PAD, y + 30, { size: 20, color: MUTED });
    return toFile(canvas, `attendance-${date}.png`);
  }

  const chip = table / summary.length;
  summary.forEach((item, index) => {
    const x = PAD + index * chip;
    box(ctx, x, y, chip, 68, item.color?.fill || STRIPE);
    text(ctx, item.count, x + chip / 2, y + 24, { size: 24, weight: 700, color: item.color?.ink || INK, align: "center" });
    text(ctx, item.label, x + chip / 2, y + 52, { size: 14, color: item.color?.ink || MUTED, align: "center", max: chip - 12 });
  });
  y += 84;

  const xs = [PAD, PAD + cols[0], PAD + cols[0] + cols[1]];
  [t("staff"), t("attendance"), t("overtimeHours")].forEach((label, index) => {
    box(ctx, xs[index], y, cols[index], headH, BAND);
    text(ctx, label, xs[index] + 14, y + headH / 2, { size: 16, weight: 700, max: cols[index] - 28 });
  });
  y += headH;

  people.forEach((member, index) => {
    const mark = byStaff.get(member.id);
    const fill = index % 2 ? STRIPE : "#ffffff";
    const color = tone(mark);
    box(ctx, xs[0], y, cols[0], rowH, fill);
    person(ctx, member, xs[0], y, cols[0], rowH);
    box(ctx, xs[1], y, cols[1], rowH, color?.fill || fill);
    const status = mark ? `${code(mark)}  ${t(STATUS_KEY[mark.status] || "notMarked")}` : t("notMarked");
    text(ctx, status, xs[1] + 14, y + rowH / 2, {
      size: 19,
      weight: mark ? 650 : 500,
      color: color?.ink || (mark ? INK : MUTED),
      max: cols[1] - 28,
    });
    box(ctx, xs[2], y, cols[2], rowH, fill);
    text(ctx, mark?.overtimeHours == null ? "—" : hours(mark.overtimeHours), xs[2] + 14, y + rowH / 2, {
      size: 19,
      color: mark?.overtimeHours == null ? MUTED : INK,
    });
    y += rowH;
  });

  legend(ctx, notes.placed, y + 20);
  return toFile(canvas, `attendance-${date}.png`);
}

export function monthImage({ title, subtitle, month, language, people, days, marks, t, empty }) {
  const nameW = 280;
  const dayW = 46;
  const totalW = 50;
  const otW = 70;
  const rowH = 60;
  const headH = 64;
  const table = nameW + days.length * dayW + ATTENDANCE.length * totalW + otW;
  const width = table + PAD * 2;
  const notes = layoutLegend(measure(), legendItems(t, true), table);
  const body = people.length ? headH + people.length * rowH + 20 + notes.height : 60;
  const { canvas, ctx } = surface(width, PAD + 84 + body + PAD);
  let y = header(ctx, title, subtitle);

  if (!people.length) {
    text(ctx, empty, PAD, y + 30, { size: 20, color: MUTED });
    return toFile(canvas, `attendance-${month}.png`);
  }

  const byCell = new Map(marks.map((mark) => [`${mark.staffId}:${mark.businessDate}`, mark]));
  const weekday = language === "hi"
    ? new Intl.DateTimeFormat("hi-IN", { weekday: "narrow" })
    : new Intl.DateTimeFormat("en-IN", { weekday: "short" });
  const dayX = (index) => PAD + nameW + index * dayW;
  const totalX = (index) => dayX(days.length) + index * totalW;
  const otX = totalX(ATTENDANCE.length);

  box(ctx, PAD, y, nameW, headH, BAND);
  text(ctx, t("staff"), PAD + 14, y + headH / 2, { size: 17, weight: 700 });
  days.forEach((day, index) => {
    const x = dayX(index);
    box(ctx, x, y, dayW, headH, BAND);
    text(ctx, Number(day.slice(8)), x + dayW / 2, y + 22, { size: 17, weight: 700, align: "center" });
    text(ctx, weekday.format(new Date(`${day}T00:00:00`)), x + dayW / 2, y + 46, {
      size: 11,
      color: MUTED,
      align: "center",
      max: dayW - 4,
    });
  });
  ATTENDANCE.forEach(([status], index) => {
    box(ctx, totalX(index), y, totalW, headH, MARK_COLORS[status].fill);
    text(ctx, status, totalX(index) + totalW / 2, y + headH / 2, { size: 18, weight: 700, color: MARK_COLORS[status].ink, align: "center" });
  });
  box(ctx, otX, y, otW, headH, MARK_COLORS.OT.fill);
  text(ctx, "OT", otX + otW / 2, y + headH / 2, { size: 18, weight: 700, color: MARK_COLORS.OT.ink, align: "center" });
  y += headH;

  people.forEach((member, row) => {
    const fill = row % 2 ? STRIPE : "#ffffff";
    box(ctx, PAD, y, nameW, rowH, fill);
    person(ctx, member, PAD, y, nameW, rowH);
    const totals = {};
    let overtime = 0;
    days.forEach((day, index) => {
      const x = dayX(index);
      const mark = byCell.get(`${member.id}:${day}`);
      const color = tone(mark);
      box(ctx, x, y, dayW, rowH, color?.fill || fill);
      if (!mark) {
        return;
      }
      totals[mark.status] = (totals[mark.status] || 0) + 1;
      const extra = mark.overtimeHours != null;
      if (extra) {
        overtime += Number(mark.overtimeHours) || 0;
      }
      const ink = color?.ink || INK;
      text(ctx, code(mark), x + dayW / 2, y + rowH / 2 - (extra ? 9 : 0), { size: 18, weight: 700, color: ink, align: "center" });
      if (extra) {
        text(ctx, `+${hours(mark.overtimeHours)}`, x + dayW / 2, y + rowH / 2 + 13, {
          size: 12,
          color: color?.ink || MUTED,
          align: "center",
          max: dayW - 4,
        });
      }
    });
    ATTENDANCE.forEach(([status], index) => {
      box(ctx, totalX(index), y, totalW, rowH, BAND);
      text(ctx, totals[status] || 0, totalX(index) + totalW / 2, y + rowH / 2, { size: 18, weight: 650, align: "center" });
    });
    box(ctx, otX, y, otW, rowH, BAND);
    text(ctx, hours(overtime), otX + otW / 2, y + rowH / 2, { size: 18, weight: 650, align: "center", max: otW - 8 });
    y += rowH;
  });

  legend(ctx, notes.placed, y + 20);
  return toFile(canvas, `attendance-${month}.png`);
}
