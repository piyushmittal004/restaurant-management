import { cn } from "@/lib/utils";

const tones = {
  saved: "border-emerald-200 bg-emerald-50 text-emerald-800",
  missing: "border-amber-200 bg-amber-50 text-amber-800",
  closed: "border-slate-200 bg-slate-100 text-slate-500",
};

export function Badge({ tone = "closed", className, children }) {
  return (
    <span
      className={cn(
        "inline-flex min-h-7 items-center rounded-full border px-2.5 text-xs font-semibold whitespace-nowrap",
        tones[tone] || tones.closed,
        className,
      )}
    >
      {children}
    </span>
  );
}
