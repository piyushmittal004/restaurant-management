import { useEffect, useState } from "react";
import { getAnomalies, getAttendanceRange, getStaff } from "../api/client.js";
import { markClass, markCode } from "../attendanceColors.js";
import { monthImage } from "../attendanceImage.js";
import { monthSnapshot } from "../attendanceShare.js";
import AppShell from "../components/AppShell.jsx";
import AttendanceAnomalies from "../components/AttendanceAnomalies.jsx";
import AttendanceShare from "../components/AttendanceShare.jsx";
import AttendanceViewSwitch from "../components/AttendanceViewSwitch.jsx";
import MonthPicker from "../components/MonthPicker.jsx";
import AttendanceLegend from "../components/AttendanceLegend.jsx";
import { TableSkeleton } from "../components/ui/skeleton.jsx";
import { WEEKDAYS, coversRange, monthDays, monthKey, monthTitle } from "../dates.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

export default function AttendanceMonthPage() {
  const { language, t, error: errorText } = useLanguage();
  const [month, setMonth] = useState(monthKey());
  const [tab, setTab] = useState("grid");
  const [people, setPeople] = useState([]);
  const [marks, setMarks] = useState([]);
  const [anomalies, setAnomalies] = useState(null);
  const [anomalyError, setAnomalyError] = useState("");
  const [ready, setReady] = useState(false);
  const [error, setError] = useState("");
  const days = monthDays(month);

  useEffect(() => {
    let active = true;
    const range = monthDays(month);
    const from = range[0];
    const to = range[range.length - 1];
    Promise.all([getStaff("all"), getAttendanceRange(from, to)])
      .then(([staff, rows]) => {
        if (!active) {
          return;
        }
        setPeople(staff.filter((member) => coversRange(member, from, to)));
        setMarks(rows);
        setReady(true);
      })
      .catch((caught) => {
        if (active) {
          setError(caught.message);
        }
      });
    getAnomalies(month)
      .then((report) => {
        if (active) {
          setAnomalies(report);
        }
      })
      .catch((caught) => {
        if (active) {
          setAnomalyError(caught.message);
        }
      });
    return () => {
      active = false;
    };
  }, [month]);

  function changeMonth(next) {
    setReady(false);
    setError("");
    setAnomalies(null);
    setAnomalyError("");
    setMonth(next);
  }

  const byCell = new Map(marks.map((mark) => [`${mark.staffId}:${mark.businessDate}`, mark]));

  const view = ready
    ? {
        title: `${t("attendance")} · ${monthTitle(month, language)}`,
        people,
        days,
        marks,
        t,
        empty: t("noStaff"),
      }
    : null;
  const snapshot = view ? monthSnapshot(view) : "";

  function makePhoto() {
    return monthImage({
      ...view,
      month,
      language,
      subtitle: `${t("staffCount", { count: people.length })} · ${t("monthTotals")}`,
    });
  }

  const shownError = tab === "grid" ? error : anomalyError;
  const loading = tab === "grid" ? !ready : !anomalies;

  return (
    <AppShell title={t("attendance")}>
      <AttendanceViewSwitch view="month" />
      <AttendanceShare text={snapshot} makePhoto={makePhoto} />
      <MonthPicker month={month} onChange={changeMonth} />
      <div className="filters month-tabs" role="group" aria-label={t("monthAttendance")}>
        <button type="button" className={tab === "grid" ? "filter active" : "filter"} aria-pressed={tab === "grid"} onClick={() => setTab("grid")}>
          {t("attendanceGrid")}
        </button>
        <button
          type="button"
          className={tab === "anomalies" ? "filter active" : "filter"}
          aria-pressed={tab === "anomalies"}
          onClick={() => setTab("anomalies")}
        >
          {anomalies ? `${t("anomalies")} (${anomalies.total})` : t("anomalies")}
        </button>
      </div>
      {tab === "grid" ? (
        <>
          <p className="hint">{t("rosterRule")}</p>
          <AttendanceLegend />
        </>
      ) : null}
      {shownError ? <p className="error">{errorText(shownError)}</p> : null}
      {loading && !shownError ? (
        <div role="status">
          <span className="sr-only">{t("loadingDay")}</span>
          <TableSkeleton />
        </div>
      ) : null}
      {tab === "anomalies" && anomalies ? <AttendanceAnomalies report={anomalies} marks={ready ? marks : []} /> : null}
      {tab === "grid" && ready ? <div className="month-scroll">
        <table className="month">
          <thead>
            <tr>
              <th>{t("staff")}</th>
              {days.map((day) => (
                <th key={day}>{Number(day.slice(8))}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {people.map((member) => (
              <tr key={member.id}>
                <th>{member.name}</th>
                {days.map((day) => {
                  const mark = byCell.get(`${member.id}:${day}`);
                  const code = markCode(mark);
                  const note = mark?.overtimeHours != null ? ` +${mark.overtimeHours}` : "";
                  return (
                    <td key={day} className={markClass(code)}>
                      {`${code}${note}`}
                    </td>
                  );
                })}
              </tr>
            ))}
          </tbody>
        </table>
      </div> : null}
      {tab === "grid" && ready && people.length === 0 && !error ? <p className="empty">{t("noStaff")}</p> : null}
      {tab === "grid" ? (
        <p className="when">
          {WEEKDAYS.map((day) => t(`weekday${day}`)).join(" · ")}
        </p>
      ) : null}
    </AppShell>
  );
}
