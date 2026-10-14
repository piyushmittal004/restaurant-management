export function today() {
  const now = new Date();
  const offset = now.getTimezoneOffset() * 60000;
  return new Date(now.getTime() - offset).toISOString().slice(0, 10);
}

export function formatDate(value, language) {
  return new Date(`${value}T00:00:00`).toLocaleDateString(language === "hi" ? "hi-IN" : "en-IN", {
    day: "numeric",
    month: "short",
    year: "numeric",
  });
}

export function monthKey(value = today()) {
  return value.slice(0, 7);
}

export function shiftMonth(key, delta) {
  const [year, month] = key.split("-").map(Number);
  const next = new Date(year, month - 1 + delta, 1);
  return `${next.getFullYear()}-${String(next.getMonth() + 1).padStart(2, "0")}`;
}

export function monthDays(key) {
  const [year, month] = key.split("-").map(Number);
  const last = new Date(year, month, 0).getDate();
  return Array.from({ length: last }, (_, index) => `${key}-${String(index + 1).padStart(2, "0")}`);
}

export function monthTitle(key, language) {
  const [year, month] = key.split("-").map(Number);
  return new Date(year, month - 1, 1).toLocaleDateString(language === "hi" ? "hi-IN" : "en-IN", {
    month: "long",
    year: "numeric",
  });
}

export function weekDates(anchor) {
  const date = new Date(`${anchor}T00:00:00`);
  const weekday = date.getDay();
  const mondayOffset = weekday === 0 ? -6 : 1 - weekday;
  const monday = new Date(date);
  monday.setDate(date.getDate() + mondayOffset);
  return Array.from({ length: 7 }, (_, index) => {
    const day = new Date(monday);
    day.setDate(monday.getDate() + index);
    const month = String(day.getMonth() + 1).padStart(2, "0");
    const dateNumber = String(day.getDate()).padStart(2, "0");
    return `${day.getFullYear()}-${month}-${dateNumber}`;
  });
}

export function coversRange(member, from, to) {
  if (member.joinedOn > to) {
    return false;
  }
  return !member.leftOn || member.leftOn >= from;
}

export const WEEKDAYS = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"];

export const ATTENDANCE = [
  ["P", "present"],
  ["A", "absent"],
  ["W", "weeklyOff"],
  ["H", "halfDay"],
  ["L", "leave"],
];
