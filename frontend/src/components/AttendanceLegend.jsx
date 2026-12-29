import { markClass } from "../attendanceColors.js";
import { ATTENDANCE } from "../dates.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

export default function AttendanceLegend() {
  const { t } = useLanguage();
  return (
    <ul className="legend">
      {ATTENDANCE.map(([code, key]) => (
        <li key={code}>
          <span className={markClass(code)} aria-hidden="true">{code}</span>
          {code === "W" ? t("weeklyOffOk") : t(key)}
        </li>
      ))}
      <li>
        <span className={markClass("W!")} aria-hidden="true">W!</span>
        {t("weeklyOffBad")}
      </li>
    </ul>
  );
}
