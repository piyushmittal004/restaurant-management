import { useEffect, useState } from "react";
import { toast } from "sonner";
import { getStaff, removeStaff, saveStaff } from "../api/client.js";
import AppShell from "../components/AppShell.jsx";
import { CardSkeleton } from "../components/ui/skeleton.jsx";
import { WEEKDAYS, formatDate, today } from "../dates.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

function emptyForm() {
  return {
    id: null,
    name: "",
    designation: "",
    phone: "",
    weeklyOff: "MONDAY",
    dailyHours: "",
    salary: "",
    joinedOn: today(),
    staysOnPremises: false,
    aadhaarSubmitted: false,
    leftOn: "",
  };
}

export default function StaffPage() {
  const { language, t, error: errorText } = useLanguage();
  const [filter, setFilter] = useState("active");
  const [people, setPeople] = useState([]);
  const [ready, setReady] = useState(false);
  const [form, setForm] = useState(emptyForm);
  const [error, setError] = useState("");

  function load(nextFilter = filter) {
    return getStaff(nextFilter).then(setPeople);
  }

  useEffect(() => {
    let active = true;
    getStaff(filter)
      .then((rows) => {
        if (active) {
          setPeople(rows);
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
  }, [filter]);

  function edit(member) {
    setForm({
      id: member.id,
      name: member.name,
      designation: member.designation,
      phone: member.phone,
      weeklyOff: member.weeklyOff,
      dailyHours: String(member.dailyHours),
      salary: String(member.salary),
      joinedOn: member.joinedOn,
      staysOnPremises: member.staysOnPremises,
      aadhaarSubmitted: member.aadhaarSubmitted,
      leftOn: member.leftOn || "",
    });
    setError("");
  }

  async function onSubmit(event) {
    event.preventDefault();
    setError("");
    const payload = {
      name: form.name,
      designation: form.designation,
      phone: form.phone,
      weeklyOff: form.weeklyOff,
      dailyHours: Number(form.dailyHours),
      salary: Number(form.salary),
      joinedOn: form.joinedOn,
      staysOnPremises: form.staysOnPremises,
      aadhaarSubmitted: form.aadhaarSubmitted,
      leftOn: form.leftOn || null,
    };
    try {
      await saveStaff(payload, form.id);
      setForm(emptyForm());
      await load();
      toast.success(t("staffSaved"));
    } catch (caught) {
      setError(caught.message);
    }
  }

  async function onRemove(member) {
    if (!window.confirm(t("confirmRemove"))) {
      return;
    }
    setError("");
    try {
      await removeStaff(member.id);
      if (form.id === member.id) {
        setForm(emptyForm());
      }
      await load();
      toast.success(t("staffRemoved"));
    } catch (caught) {
      setError(caught.message);
    }
  }

  return (
    <AppShell title={t("staff")}>
      <div className="filters">
        <button
          type="button"
          className={filter === "active" ? "filter active" : "filter"}
          onClick={() => {
            setReady(false);
            setFilter("active");
          }}
        >
          {t("activeStaff")}
        </button>
        <button
          type="button"
          className={filter === "left" ? "filter active" : "filter"}
          onClick={() => {
            setReady(false);
            setFilter("left");
          }}
        >
          {t("leftStaff")}
        </button>
      </div>
      {error ? <p className="error">{errorText(error)}</p> : null}

      <div className="split">
      <form onSubmit={onSubmit} className="panel">
        <h2>{form.id ? t("editStaff") : t("addStaff")}</h2>
        <label>
          {t("name")}
          <input value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} required />
        </label>
        <label>
          {t("designation")}
          <input value={form.designation} onChange={(event) => setForm({ ...form, designation: event.target.value })} required />
        </label>
        <label>
          {t("mobile")}
          <input value={form.phone} onChange={(event) => setForm({ ...form, phone: event.target.value })} required />
        </label>
        <label>
          {t("weeklyOff")}
          <select value={form.weeklyOff} onChange={(event) => setForm({ ...form, weeklyOff: event.target.value })}>
            {WEEKDAYS.map((day) => (
              <option key={day} value={day}>
                {t(`weekday${day}`)}
              </option>
            ))}
          </select>
        </label>
        <label>
          {t("dailyHours")}
          <input
            inputMode="decimal"
            value={form.dailyHours}
            onChange={(event) => setForm({ ...form, dailyHours: event.target.value })}
            required
          />
        </label>
        <label>
          {t("salary")}
          <input inputMode="decimal" value={form.salary} onChange={(event) => setForm({ ...form, salary: event.target.value })} required />
        </label>
        <label>
          {t("joiningDate")}
          <input type="date" value={form.joinedOn} onChange={(event) => setForm({ ...form, joinedOn: event.target.value })} required />
        </label>
        <label>
          {t("leftOn")}
          <input type="date" value={form.leftOn} onChange={(event) => setForm({ ...form, leftOn: event.target.value })} />
        </label>
        <label className="check">
          <input
            type="checkbox"
            checked={form.staysOnPremises}
            onChange={(event) => setForm({ ...form, staysOnPremises: event.target.checked })}
          />
          <span>{t("staysOnPremises")}</span>
        </label>
        <label className="check">
          <input
            type="checkbox"
            checked={form.aadhaarSubmitted}
            onChange={(event) => setForm({ ...form, aadhaarSubmitted: event.target.checked })}
          />
          <span>{t("aadhaarSubmitted")}</span>
        </label>
        <button type="submit">{form.id ? t("saveStaff") : t("addStaff")}</button>
        {form.id ? (
          <button type="button" className="linkish" onClick={() => setForm(emptyForm())}>
            {t("cancel")}
          </button>
        ) : null}
      </form>

      <div>
      {!ready && !error ? (
        <div role="status">
          <span className="sr-only">{t("loadingDay")}</span>
          <CardSkeleton />
        </div>
      ) : null}
      {ready && people.length === 0 ? <p className="empty">{t("noStaff")}</p> : null}
      <ul className="cards">
        {people.map((member) => (
          <li key={member.id} className="card">
            <strong>{member.name}</strong>
            <p>
              {member.designation} · {member.phone}
            </p>
            <p>
              {t("weeklyOff")}: {t(`weekday${member.weeklyOff}`)} · {t("dailyHours")}: {member.dailyHours}
            </p>
            <p>
              {t("salary")}: {member.salary} · {t("joiningDate")}: {formatDate(member.joinedOn, language)}
            </p>
            <p>
              {t("staysOnPremises")}: {member.staysOnPremises ? t("yes") : t("no")} · {t("aadhaarSubmitted")}:{" "}
              {member.aadhaarSubmitted ? t("yes") : t("no")}
            </p>
            {member.leftOn ? (
              <p>
                {t("leftOn")}: {formatDate(member.leftOn, language)}
              </p>
            ) : null}
            <div className="row-actions">
              <button type="button" className="linkish" onClick={() => edit(member)}>
                {t("edit")}
              </button>
              <button type="button" className="linkish danger" onClick={() => onRemove(member)}>
                {t("removeStaff")}
              </button>
            </div>
          </li>
        ))}
      </ul>
      </div>
      </div>
    </AppShell>
  );
}
