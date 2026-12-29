import { useState } from "react";
import { markClass, markCode } from "../attendanceColors.js";
import { formatDate } from "../dates.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

const KINDS = ["WORKED_ON_WEEKLY_OFF", "WRONG_WEEKLY_OFF", "HALF_DAY", "ABSENT", "LEAVE"];

export default function AttendanceAnomalies({ report, marks }) {
  const { language, t } = useLanguage();
  const [kind, setKind] = useState(null);
  const byCell = new Map(marks.map((mark) => [`${mark.staffId}:${mark.businessDate}`, mark]));
  const rows = kind
    ? report.staff.filter((row) => row.counts[kind] > 0).sort((a, b) => b.counts[kind] - a.counts[kind])
    : report.staff;

  function weekday(date) {
    return new Date(`${date}T00:00:00`).toLocaleDateString(language === "hi" ? "hi-IN" : "en-IN", { weekday: "short" });
  }

  return (
    <>
      <p className="hint">{t("anomalyHint")}</p>
      <div className="filters anomaly-filters" role="group" aria-label={t("anomalies")}>
        <button type="button" className={kind ? "filter" : "filter active"} aria-pressed={!kind} onClick={() => setKind(null)}>
          {`${t("allAnomalies")} (${report.total})`}
        </button>
        {KINDS.map((item) => (
          <button
            key={item}
            type="button"
            className={kind === item ? "filter active" : "filter"}
            aria-pressed={kind === item}
            onClick={() => setKind(item)}
          >
            {`${t(`anomaly${item}`)} (${report.counts[item]})`}
          </button>
        ))}
      </div>
      {rows.length === 0 ? <p className="empty">{t("noAnomalies")}</p> : null}
      <ul className="cards">
        {rows.map((row) => {
          const found = kind ? row.anomalies.filter((item) => item.kind === kind) : row.anomalies;
          return (
            <li key={row.staffId} className="card">
              <strong>{row.name}</strong>
              <p className="when">
                {[row.department, row.designation, `${t("dedicatedOff")}: ${t(`weekday${row.weeklyOff}`)}`].filter(Boolean).join(" · ")}
              </p>
              <p>{t("anomalyCount", { count: found.length })}</p>
              <ul className="anomaly-counts">
                {KINDS.filter((item) => (!kind || kind === item) && row.counts[item] > 0).map((item) => (
                  <li key={item}>
                    {t(`anomaly${item}`)}: {row.counts[item]}
                  </li>
                ))}
              </ul>
              <details>
                <summary>{t("showDates")}</summary>
                <ul className="anomaly-list">
                  {found.map((item) => {
                    const code = markCode(byCell.get(`${row.staffId}:${item.businessDate}`) || item);
                    return (
                      <li key={item.businessDate}>
                        <span className={markClass(code)}>{code}</span>
                        {weekday(item.businessDate)}, {formatDate(item.businessDate, language)} · {t(`anomaly${item.kind}`)}
                      </li>
                    );
                  })}
                </ul>
              </details>
            </li>
          );
        })}
      </ul>
    </>
  );
}
