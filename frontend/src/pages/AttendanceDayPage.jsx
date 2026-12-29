import { useEffect, useState } from "react";
import { toast } from "sonner";
import { getAttendanceDay, getSession, saveAttendance, submitAttendance } from "../api/client.js";
import { markClass, markCode } from "../attendanceColors.js";
import { dayImage } from "../attendanceImage.js";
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
  const [drafts, setDrafts] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const admin = getSession()?.role === "ADMIN";

  function changeDate(value) {
    setDate(value);
    setDrafts({});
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

  useEffect(() => {
    if (admin || !board?.open) {
      return undefined;
    }
    let active = true;
    function check() {
      getAttendanceDay(date)
        .then((next) => {
          if (active && !next.open) {
            setBoard(next);
            setDrafts({});
          }
        })
        .catch(() => {});
    }
    const timer = setInterval(check, 60000);
    window.addEventListener("focus", check);
    return () => {
      active = false;
      clearInterval(timer);
      window.removeEventListener("focus", check);
    };
  }, [admin, board?.open, date]);

  function markFor(staffId) {
    return board?.marks.find((mark) => mark.staffId === staffId) || null;
  }

  const pending = board ? board.staff.filter((member) => drafts[member.id] && !markFor(member.id)) : [];
  const unmarked = board ? board.staff.filter((member) => !markFor(member.id)) : [];

  async function submit() {
    const errors = {};
    const entries = pending.map((member) => {
      let overtimeHours = null;
      if (otFor[member.id]) {
        overtimeHours = Number(hours[member.id]);
        if (!(overtimeHours > 0 && overtimeHours <= 24)) {
          errors[member.id] = "Enter the overtime hours";
        }
      }
      return { staffId: member.id, status: drafts[member.id], overtimeHours };
    });
    setRowError(errors);
    const invalid = Object.keys(errors)[0];
    if (invalid) {
      document.getElementById(`attendance-${invalid}`)?.scrollIntoView({ block: "center" });
      return;
    }
    if (!window.confirm(t("confirmSubmitAttendance", { count: entries.length }))) {
      return;
    }
    setSubmitting(true);
    setError("");
    try {
      const marks = await submitAttendance(date, entries);
      setBoard((current) => ({ ...current, marks }));
      setDrafts({});
      toast.success(t("attendanceSubmitted"));
    } catch (caught) {
      setError(caught.message);
      getAttendanceDay(date)
        .then((next) => {
          setBoard(next);
          const savedHours = {};
          const savedOt = {};
          for (const mark of next.marks) {
            savedHours[mark.staffId] = mark.overtimeHours == null ? "" : String(mark.overtimeHours);
            savedOt[mark.staffId] = mark.overtimeHours != null;
          }
          setHours((current) => ({ ...current, ...savedHours }));
          setOtFor((current) => ({ ...current, ...savedOt }));
        })
        .catch(() => {});
    } finally {
      setSubmitting(false);
    }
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

  const view = board
    ? {
        title: `${t("attendance")} · ${formatDate(date, language)}`,
        people: board.staff,
        marks: board.marks,
        t,
        empty: t("noAttendance"),
      }
    : null;
  const snapshot = view ? daySnapshot(view) : "";

  function makePhoto() {
    const weekday = new Date(`${date}T00:00:00`).toLocaleDateString(language === "hi" ? "hi-IN" : "en-IN", { weekday: "long" });
    return dayImage({ ...view, date, subtitle: `${weekday} · ${t("staffCount", { count: view.people.length })}` });
  }

  return (
    <AppShell title={t("attendance")}>
      <AttendanceViewSwitch view="day" />
      <AttendanceShare text={snapshot} makePhoto={makePhoto} />
      <div className="day-head">
        <div>
          <h1>{formatDate(date, language)}</h1>
          {date === today() ? <p className="when">{t("today")}</p> : null}
        </div>
        <label>
          {t("date")}
          <input type="date" value={date} disabled={submitting} onChange={(event) => changeDate(event.target.value)} />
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
      {board && !board.open ? <p className="hint">{admin || date > today() ? t("attendanceFuture") : t("attendanceClosed")}</p> : null}
      {board?.open && !admin && board.staff.length ? (
        <p className="hint">{unmarked.length ? t("attendanceSubmitHint") : t("attendanceAllSubmitted")}</p>
      ) : null}
      {board && board.staff.length === 0 ? <p className="empty">{t("noAttendance")}</p> : null}
      <ul className="cards">
        {board?.staff.map((member) => {
          const mark = markFor(member.id);
          const overtimeOn = Boolean(otFor[member.id]);
          const locked = !admin && Boolean(mark);
          const editable = board.open && !locked && !submitting;
          const status = mark?.status || (admin ? null : drafts[member.id]);
          return (
            <li key={member.id} id={`attendance-${member.id}`} className="card">
              <strong>{member.name}</strong>
              <p className="when">{member.designation}</p>
              {locked ? <p className="when">{t("submittedLocked")}</p> : null}
              <div className="choices">
                {ATTENDANCE.map(([code, key]) => (
                  <button
                    key={code}
                    type="button"
                    aria-pressed={status === code}
                    className={`choice ${markClass(status === code && mark ? markCode(mark) : code)}${status === code ? " selected" : ""}`}
                    disabled={!editable}
                    onClick={() => {
                      if (admin) {
                        record(member, code, overtimeOn ? (hours[member.id] ?? "") : null);
                        return;
                      }
                      setDrafts((current) => ({ ...current, [member.id]: current[member.id] === code ? null : code }));
                    }}
                  >
                    {status === code && mark ? markCode(mark) : code} {t(key)}
                  </button>
                ))}
              </div>
              <label className="check">
                <input
                  type="checkbox"
                  checked={overtimeOn}
                  disabled={!editable || !status}
                  onChange={(event) => {
                    if (!event.target.checked) {
                      setOtFor((current) => ({ ...current, [member.id]: false }));
                      setHours((current) => ({ ...current, [member.id]: "" }));
                      if (admin) {
                        record(member, mark.status, null);
                      }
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
                    disabled={!editable}
                    onChange={(event) => setHours((current) => ({ ...current, [member.id]: event.target.value }))}
                    onBlur={() => {
                      if (admin && mark) {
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
      {board?.open && !admin && unmarked.length ? (
        <div className="submit-bar">
          <button type="button" disabled={!pending.length || submitting} onClick={submit}>
            {t("submitAttendance", { count: pending.length })}
          </button>
        </div>
      ) : null}
    </AppShell>
  );
}
