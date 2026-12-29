import { useEffect, useState } from "react";
import { toast } from "sonner";
import { createDutyType, getDutyTypes, getSession, getStaff } from "../api/client.js";
import AppShell from "../components/AppShell.jsx";
import { TableSkeleton } from "../components/ui/skeleton.jsx";
import { WEEKDAYS } from "../dates.js";
import { dutyName, dutyPeriods, span } from "../duty.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

const MAX_PERIODS = 4;

function blankPeriod() {
  return { startsAt: "", endsAt: "" };
}

function DutyForm({ onSaved }) {
  const { t, error: errorText } = useLanguage();
  const [error, setError] = useState("");
  const [name, setName] = useState("");
  const [periods, setPeriods] = useState([blankPeriod()]);

  function change(index, field, value) {
    setPeriods(periods.map((period, at) => (at === index ? { ...period, [field]: value } : period)));
  }

  async function onSubmit(event) {
    event.preventDefault();
    setError("");
    try {
      await createDutyType({ name, slots: periods });
      setName("");
      setPeriods([blankPeriod()]);
      await onSaved();
      toast.success(t("dutySaved"));
    } catch (caught) {
      setError(caught.message);
    }
  }

  return (
    <form onSubmit={onSubmit} className="panel duty-form">
      <h2>{t("addDuty")}</h2>
      <p className="hint">{t("addDutyHint")}</p>
      {error ? <p className="error">{errorText(error)}</p> : null}
      <label>
        {t("dutyName")}
        <input value={name} maxLength={120} onChange={(event) => setName(event.target.value)} required />
      </label>
      {periods.map((period, index) => (
        <div key={index} className="duty-period">
          <label>
            {t("dutyFrom")}
            <input type="time" value={period.startsAt} onChange={(event) => change(index, "startsAt", event.target.value)} required />
          </label>
          <label>
            {t("dutyTo")}
            <input type="time" value={period.endsAt} onChange={(event) => change(index, "endsAt", event.target.value)} required />
          </label>
        </div>
      ))}
      <div className="row-actions">
        {periods.length < MAX_PERIODS ? (
          <button type="button" className="filter" onClick={() => setPeriods([...periods, blankPeriod()])}>
            {t("addPeriod")}
          </button>
        ) : null}
        {periods.length > 1 ? (
          <button type="button" className="linkish danger" onClick={() => setPeriods(periods.slice(0, -1))}>
            {t("removePeriod")}
          </button>
        ) : null}
        <button type="submit">{t("saveDuty")}</button>
      </div>
    </form>
  );
}

export default function DutyRosterPage() {
  const { language, t, error: errorText } = useLanguage();
  const admin = getSession()?.role === "ADMIN";
  const [people, setPeople] = useState([]);
  const [duties, setDuties] = useState([]);
  const [ready, setReady] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    Promise.all([getStaff("active"), getDutyTypes()])
      .then(([staff, types]) => {
        if (active) {
          setPeople(staff);
          setDuties(types);
          setReady(true);
        }
      })
      .catch((caught) => {
        if (active) {
          setError(caught.message);
        }
      });
    return () => {
      active = false;
    };
  }, []);

  const unassigned = people.filter((member) => !duties.some((duty) => duty.id === member.dutyTypeId));

  return (
    <AppShell title={t("dutyRoster")}>
      <p className="hint">{t("dutyRosterHint")}</p>
      {error ? <p className="error">{errorText(error)}</p> : null}
      {!ready && !error ? (
        <div role="status">
          <span className="sr-only">{t("loadingDay")}</span>
          <TableSkeleton />
        </div>
      ) : null}
      {ready
        ? duties.map((duty) => {
            const crew = people.filter((member) => member.dutyTypeId === duty.id);
            return (
              <section key={duty.id} className="duty-group">
                <h2>
                  {dutyName(duty, t)} <span className="when">{t("staffCount", { count: crew.length })}</span>
                </h2>
                <ul className="duty-times">
                  {dutyPeriods(duty).map((period) => (
                    <li key={`${period.from}-${period.to}`} className={period.rest ? "rest" : undefined}>
                      {period.rest ? `${t("breakTime")} ` : ""}
                      {span(period.from, period.to, language)}
                    </li>
                  ))}
                </ul>
                {crew.length === 0 ? (
                  <p className="empty">{t("noStaff")}</p>
                ) : (
                  <div className="month-scroll">
                    <table className="month duty-table">
                      <thead>
                        <tr>
                          <th>{t("staff")}</th>
                          {WEEKDAYS.map((day) => (
                            <th key={day}>{t(`weekday${day}`)}</th>
                          ))}
                        </tr>
                      </thead>
                      <tbody>
                        {crew.map((member) => (
                          <tr key={member.id}>
                            <th>
                              {member.name}
                              <span className="when">{[member.department, member.designation].filter(Boolean).join(" · ")}</span>
                            </th>
                            {WEEKDAYS.map((day) => (
                              <td key={day} className={member.weeklyOff === day ? "duty-off" : undefined}>
                                {member.weeklyOff === day ? t("weeklyOff") : t("onDuty")}
                              </td>
                            ))}
                          </tr>
                        ))}
                      </tbody>
                      <tfoot>
                        <tr>
                          <th>{t("onDutyCount")}</th>
                          {WEEKDAYS.map((day) => (
                            <td key={day}>{crew.filter((member) => member.weeklyOff !== day).length}</td>
                          ))}
                        </tr>
                      </tfoot>
                    </table>
                  </div>
                )}
              </section>
            );
          })
        : null}
      {ready && unassigned.length ? (
        <section className="duty-group">
          <h2>{t("noDuty")}</h2>
          <p className="hint">{admin ? t("noDutyHint") : t("noDutyAdminHint")}</p>
          <p>{unassigned.map((member) => member.name).join(", ")}</p>
        </section>
      ) : null}
      {ready && admin ? <DutyForm onSaved={() => getDutyTypes().then(setDuties)} /> : null}
    </AppShell>
  );
}
