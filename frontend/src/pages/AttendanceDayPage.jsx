import { useEffect, useState } from "react";
import { getAttendanceDay, saveAttendance } from "../api/client.js";
import { daySnapshot } from "../attendanceShare.js";
import AppShell from "../components/AppShell.jsx";
import AttendanceShare from "../components/AttendanceShare.jsx";
import AttendanceViewSwitch from "../components/AttendanceViewSwitch.jsx";
import { CardSkeleton } from "../components/ui/skeleton.jsx";
import { ATTENDANCE, formatDate, today } from "../dates.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

export default function AttendanceDayPage() {
  const { language, t, error: errorText } = useLanguage();
  const [date, setDate] = useState(today);
  const [board, setBoard] = useState(null);
  const [hours, setHours] = useState({});
  const [otFor, setOtFor] = useState({});
  const [error, setError] = useState("");
  const [rowError, setRowError] = useState({});

  function changeDate(value) {
    setDate(value);
    setBoard(null);
    setError("");
    setRowError({});
  }

  useEffect(() => {
    let active = true;
    getAttendanceDay(date)
      .then((next) => {
        if (!active) {
          return;
        }
        setBoard(next);
        const entered = {};
        const open = {};
        for (const mark of next.marks) {
          if (mark.overtimeHours != null) {
            entered[mark.staffId] = String(mark.overtimeHours);
            open[mark.staffId] = true;
          }
        }
        setHours(entered);
        setOtFor(open);
      })
      .catch((caught) => {
        if (active) {
          setError(caught.message);
        }
      });
    return () => {
      active = false;
    };
  }, [date]);

  function markFor(staffId) {
    return board?.marks.find((mark) => mark.staffId === staffId) || null;
  }

  async function record(member, status, overtimeHours) {
    setRowError((current) => ({ ...current, [member.id]: "" }));
    if (overtimeHours === "") {
      setRowError((current) => ({ ...current, [member.id]: "Enter the overtime hours" }));
      return;
    }
    const previous = markFor(member.id);
    const provisional = {
      staffId: member.id,
      businessDate: date,
      status,
      overtimeHours: overtimeHours == null ? null : Number(overtimeHours),
      weeklyOffTone: previous?.weeklyOffTone || "NONE",
    };
    setBoard((current) => ({
      ...current,
      marks: [...current.marks.filter((mark) => mark.staffId !== member.id), provisional],
    }));
    try {
      const saved = await saveAttendance({
        staffId: member.id,
        businessDate: date,
        status,
        overtimeHours: overtimeHours == null ? null : Number(overtimeHours),
      });
      setBoard((current) => ({
        ...current,
        marks: [...current.marks.filter((mark) => mark.staffId !== member.id), saved],
      }));
    } catch (caught) {
      setBoard((current) => ({
        ...current,
        marks: [
          ...current.marks.filter((mark) => mark.staffId !== member.id),
          ...(previous ? [previous] : []),
        ],
      }));
      setRowError((current) => ({ ...current, [member.id]: caught.message }));
    }
  }

  const snapshot = board
    ? daySnapshot({
        title: `${t("attendance")} · ${formatDate(date, language)}`,
        people: board.staff,
        marks: board.marks,
        t,
        empty: t("noAttendance"),
      })
    : "";

  return (
    <AppShell title={t("attendance")}>
      <AttendanceViewSwitch view="day" />
      <AttendanceShare text={snapshot} />
      <div className="day-head">
        <div>
          <h1>{formatDate(date, language)}</h1>
          {date === today() ? <p className="when">{t("today")}</p> : null}
        </div>
        <label>
          {t("date")}
          <input type="date" value={date} onChange={(event) => changeDate(event.target.value)} />
        </label>
      </div>
      {error ? <p className="error">{errorText(error)}</p> : null}
      {!board && !error ? (
        <div role="status">
          <span className="sr-only">{t("loadingDay")}</span>
          <div className="cards">
            <CardSkeleton />
            <CardSkeleton />
          </div>
        </div>
      ) : null}
      {board && !board.open ? <p className="hint">{t("attendanceClosed")}</p> : null}
      {board && board.staff.length === 0 ? <p className="empty">{t("noAttendance")}</p> : null}
      <ul className="cards">
        {board?.staff.map((member) => {
          const mark = markFor(member.id);
          const overtimeOn = Boolean(otFor[member.id]);
          return (
            <li key={member.id} className="card">
              <strong>{member.name}</strong>
              <p className="when">{member.designation}</p>
              <div className="choices">
                {ATTENDANCE.map(([code, key]) => (
                  <button
                    key={code}
                    type="button"
                    className={mark?.status === code ? "choice selected" : "choice"}
                    disabled={!board.open}
                    onClick={() => record(member, code, overtimeOn ? (hours[member.id] ?? "") : null)}
                  >
                    {code} {t(key)}
                  </button>
                ))}
              </div>
              <label className="check">
                <input
                  type="checkbox"
                  checked={overtimeOn}
                  disabled={!board.open || !mark}
                  onChange={(event) => {
                    if (!event.target.checked) {
                      setOtFor((current) => ({ ...current, [member.id]: false }));
                      setHours((current) => ({ ...current, [member.id]: "" }));
                      record(member, mark.status, null);
                      return;
                    }
                    setOtFor((current) => ({ ...current, [member.id]: true }));
                  }}
                />
                <span>{t("overtime")}</span>
              </label>
              {overtimeOn ? (
                <label>
                  {t("overtimeHours")}
                  <input
                    inputMode="decimal"
                    value={hours[member.id] ?? ""}
                    disabled={!board.open}
                    onChange={(event) => setHours((current) => ({ ...current, [member.id]: event.target.value }))}
                    onBlur={() => {
                      if (mark) {
                        record(member, mark.status, hours[member.id] ?? "");
                      }
                    }}
                  />
                </label>
              ) : null}
              {rowError[member.id] ? <p className="error">{errorText(rowError[member.id])}</p> : null}
            </li>
          );
        })}
      </ul>
    </AppShell>
  );
}
