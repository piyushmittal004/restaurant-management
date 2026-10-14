import { useLanguage } from "../i18n/LanguageContext.jsx";

export default function WeeklyOffLegend() {
  const { t } = useLanguage();
  return (
    <ul className="legend">
      <li>
        <span className="swatch ok" aria-hidden="true" />
        {t("weeklyOffOk")}
      </li>
      <li>
        <span className="swatch bad" aria-hidden="true" />
        {t("weeklyOffBad")}
      </li>
    </ul>
  );
}
