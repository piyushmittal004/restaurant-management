const STATUS_KEY = {
  P: "present",
  A: "absent",
  W: "weeklyOff",
  H: "halfDay",
  L: "leave",
};

function hours(value) {
  const number = Number(value);
  return Number.isFinite(number) ? String(number) : String(value);
}

function person(member) {
  return member.designation ? `${member.name} (${member.designation})` : member.name;
}

function dayStatus(mark, t) {
  const label = t(STATUS_KEY[mark.status] || "notMarked");
  const overtime = mark.overtimeHours == null ? "" : `, ${t("overtime")} ${hours(mark.overtimeHours)}`;
  return `${mark.status} ${label}${overtime}`;
}

function monthCell(mark, day) {
  const wrong = mark.status === "W" && mark.weeklyOffTone === "INVALID" ? "!" : "";
  const overtime = mark.overtimeHours == null ? "" : `+${hours(mark.overtimeHours)}`;
  return `${Number(day.slice(8))}${mark.status}${wrong}${overtime}`;
}

export function daySnapshot({ title, people, marks, t, empty }) {
  if (!people.length) {
    return `${title}\n\n${empty}`;
  }
  const lines = people.map((member) => {
    const mark = marks.find((row) => row.staffId === member.id);
    return `${person(member)}: ${mark ? dayStatus(mark, t) : t("notMarked")}`;
  });
  return [title, "", ...lines].join("\n");
}

export function monthSnapshot({ title, people, days, marks, t, empty }) {
  const legend = t("shareLegend");
  if (!people.length) {
    return `${title}\n${legend}\n\n${empty}`;
  }
  const lines = people.map((member) => {
    const cells = days
      .map((day) => {
        const mark = marks.find((row) => row.staffId === member.id && row.businessDate === day);
        return mark ? monthCell(mark, day) : null;
      })
      .filter(Boolean);
    return `${person(member)}: ${cells.length ? cells.join(" ") : "—"}`;
  });
  return [title, legend, "", ...lines].join("\n");
}

export function whatsAppUrl(text) {
  return `https://wa.me/?text=${encodeURIComponent(text)}`;
}
