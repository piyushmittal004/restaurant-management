import { monthKey, monthTitle, shiftMonth, today } from "../dates.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

export default function MonthPicker({ month, onChange }) {
  const { language, t } = useLanguage();

  function go(next) {
    if (next !== month) {
      onChange(next);
    }
  }

  return (
    <div className="day-head">
      <h1>{monthTitle(month, language)}</h1>
      <div className="row-actions">
        <button type="button" className="filter" onClick={() => go(shiftMonth(month, -1))}>
          {t("previousMonth")}
        </button>
        <button type="button" className="filter" onClick={() => go(monthKey(today()))}>
          {t("today")}
        </button>
        <button type="button" className="filter" onClick={() => go(shiftMonth(month, 1))}>
          {t("nextMonth")}
        </button>
      </div>
    </div>
  );
}
