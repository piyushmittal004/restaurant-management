const KNOWN = {
  Straight: "dutyStraight",
  "Break duty": "dutyBreak",
};

export function dutyName(duty, t) {
  const key = KNOWN[duty.name];
  return key ? t(key) : duty.name;
}

export function clock(value, language) {
  const [hour, minute] = value.split(":").map(Number);
  return new Date(2000, 0, 1, hour, minute).toLocaleTimeString(language === "hi" ? "hi-IN" : "en-IN", {
    hour: "numeric",
    minute: minute ? "2-digit" : undefined,
    hour12: true,
  });
}

export function span(from, to, language) {
  return `${clock(from, language)} – ${clock(to, language)}`;
}

export function dutyPeriods(duty) {
  const periods = [];
  duty.slots.forEach((slot, index) => {
    if (index > 0) {
      periods.push({ from: duty.slots[index - 1].endsAt, to: slot.startsAt, rest: true });
    }
    periods.push({ from: slot.startsAt, to: slot.endsAt, rest: false });
  });
  return periods;
}

export function dutySummary(duty, language, t) {
  return dutyPeriods(duty)
    .map((period) => (period.rest ? `${t("breakTime")} ${span(period.from, period.to, language)}` : span(period.from, period.to, language)))
    .join(", ");
}
