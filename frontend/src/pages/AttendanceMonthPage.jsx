import { useEffect, useState } from "react";
import { getAttendanceRange, getStaff } from "../api/client.js";
import { monthSnapshot } from "../attendanceShare.js";
import AppShell from "../components/AppShell.jsx";
import AttendanceShare from "../components/AttendanceShare.jsx";
import AttendanceViewSwitch from "../components/AttendanceViewSwitch.jsx";
import WeeklyOffLegend from "../components/WeeklyOffLegend.jsx";
import { TableSkeleton } from "../components/ui/skeleton.jsx";
import { WEEKDAYS, coversRange, monthDays, monthKey, monthTitle, shiftMonth, today } from "../dates.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

export default function AttendanceMonthPage() {
  const { language, t, error: errorText } = useLanguage();
  const [month, setMonth] = useState(monthKey());
  const [people, setPeople] = useState([]);
  const [marks, setMarks] = useState([]);
  const [ready, setReady] = useState(false);
  const [error, setError] = useState("");
  const days = monthDays(month);
  const bounds = `${days[0]}:${days[days.length - 1]}`;

  useEffect(() => {
    let active = true;
    const [from, to] = bounds.split(":");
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
    return () => {
      active = false;
    };
  }, [bounds]);

  function cell(staffId, day) {
    return marks.find((mark) => mark.staffId === staffId && mark.businessDate === day);
  }

  const snapshot = ready
    ? monthSnapshot({
        title: `${t("attendance")} · ${monthTitle(month, language)}`,
        people,
        days,
        marks,
        t,
        empty: t("noStaff"),
      })
    : "";

  return (
    <AppShell title={t("attendance")}>
      <AttendanceViewSwitch view="month" />
      <AttendanceShare text={snapshot} />
      <div className="day-head">
        <h1>{monthTitle(month, language)}</h1>
        <div className="row-actions">
          <button type="button" className="filter" onClick={() => { setReady(false); setMonth(shiftMonth(month, -1)); }}>
            {t("previousMonth")}
          </button>
          <button type="button" className="filter" onClick={() => { setReady(false); setMonth(monthKey(today())); }}>
            {t("today")}
          </button>
          <button type="button" className="filter" onClick={() => { setReady(false); setMonth(shiftMonth(month, 1)); }}>
            {t("nextMonth")}
          </button>
        </div>
      </div>
      <p className="hint">{t("rosterRule")}</p>
      <WeeklyOffLegend />
      {error ? <p className="error">{errorText(error)}</p> : null}
      {!ready && !error ? (
        <div role="status">
          <span className="sr-only">{t("loadingDay")}</span>
          <TableSkeleton />
        </div>
      ) : null}
      {ready ? <div className="month-scroll">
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
                  const mark = cell(member.id, day);
                  const tone = mark?.weeklyOffTone === "VALID" ? "off-valid" : mark?.weeklyOffTone === "INVALID" ? "off-invalid" : "";
                  const note = mark?.overtimeHours != null ? ` +${mark.overtimeHours}` : "";
                  return (
                    <td key={day} className={tone}>
                      {mark ? `${mark.status}${note}` : ""}
                    </td>
                  );
                })}
              </tr>
            ))}
          </tbody>
        </table>
      </div> : null}
      {ready && people.length === 0 && !error ? <p className="empty">{t("noStaff")}</p> : null}
      <p className="when">
        {WEEKDAYS.map((day) => t(`weekday${day}`)).join(" · ")}
      </p>
    </AppShell>
  );
}
