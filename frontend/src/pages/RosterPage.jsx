import { useEffect, useState } from "react";
import { getAttendanceRange, getStaff } from "../api/client.js";
import AppShell from "../components/AppShell.jsx";
import WeeklyOffLegend from "../components/WeeklyOffLegend.jsx";
import { TableSkeleton } from "../components/ui/skeleton.jsx";
import { coversRange, today, weekDates } from "../dates.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

export default function RosterPage() {
  const { t, error: errorText } = useLanguage();
  const days = weekDates(today());
  const bounds = `${days[0]}:${days[6]}`;
  const [people, setPeople] = useState([]);
  const [marks, setMarks] = useState([]);
  const [ready, setReady] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    const [from, to] = bounds.split(":");
    Promise.all([getStaff("active"), getAttendanceRange(from, to)])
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

  return (
    <AppShell title={t("roster")}>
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
              <th>{t("dedicatedOff")}</th>
              <th>{t("dailyHours")}</th>
              {days.map((day) => (
                <th key={day}>{t(`weekday${["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"][days.indexOf(day)]}`).slice(0, 3)}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {people.map((member) => (
              <tr key={member.id}>
                <th>{member.name}</th>
                <td>{t(`weekday${member.weeklyOff}`)}</td>
                <td>{member.dailyHours}</td>
                {days.map((day) => {
                  const mark = cell(member.id, day);
                  const tone = mark?.weeklyOffTone === "VALID" ? "off-valid" : mark?.weeklyOffTone === "INVALID" ? "off-invalid" : "";
                  return (
                    <td key={day} className={tone}>
                      {mark?.status || ""}
                    </td>
                  );
                })}
              </tr>
            ))}
          </tbody>
        </table>
      </div> : null}
      {ready && people.length === 0 && !error ? <p className="empty">{t("noStaff")}</p> : null}
    </AppShell>
  );
}
