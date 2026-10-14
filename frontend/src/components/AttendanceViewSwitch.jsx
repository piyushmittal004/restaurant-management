import { useNavigate } from "react-router-dom";
import { useLanguage } from "../i18n/LanguageContext.jsx";

export default function AttendanceViewSwitch({ view }) {
  const navigate = useNavigate();
  const { t } = useLanguage();

  return (
    <div className="filters" role="group" aria-label={t("attendance")}>
      <button
        type="button"
        className={view === "day" ? "filter active" : "filter"}
        aria-pressed={view === "day"}
        onClick={() => {
          if (view !== "day") {
            navigate("/attendance");
          }
        }}
      >
        {t("dayView")}
      </button>
      <button
        type="button"
        className={view === "month" ? "filter active" : "filter"}
        aria-pressed={view === "month"}
        onClick={() => {
          if (view !== "month") {
            navigate("/attendance/month");
          }
        }}
      >
        {t("monthAttendance")}
      </button>
    </div>
  );
}
