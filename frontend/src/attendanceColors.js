export const MARK_COLORS = {
  P: { fill: "#dcfce7", ink: "#166534", solid: "#15803d" },
  A: { fill: "#fee2e2", ink: "#991b1b", solid: "#dc2626" },
  W: { fill: "#1d4ed8", ink: "#ffffff", solid: "#1d4ed8" },
  "W!": { fill: "#b91c1c", ink: "#ffffff", solid: "#b91c1c" },
  H: { fill: "#fef3c7", ink: "#92400e", solid: "#b45309" },
  L: { fill: "#ede9fe", ink: "#5b21b6", solid: "#7c3aed" },
  OT: { fill: "#ccfbf1", ink: "#115e59", solid: "#0f766e" },
};

export function markCode(mark) {
  if (!mark) {
    return "";
  }
  return mark.status === "W" && mark.weeklyOffTone === "INVALID" ? "W!" : mark.status;
}

export function markClass(code) {
  if (!code) {
    return "";
  }
  return code === "W!" ? "mark mark-invalid" : `mark mark-${code.toLowerCase()}`;
}
