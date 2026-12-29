import { useEffect, useState } from "react";
import { toast } from "sonner";
import { getDutyTypes, getSession, getStaff, removeStaff, saveStaff } from "../api/client.js";
import AppShell from "../components/AppShell.jsx";
import ChoiceOrNew from "../components/ChoiceOrNew.jsx";
import { CardSkeleton } from "../components/ui/skeleton.jsx";
import { WEEKDAYS, formatDate, today } from "../dates.js";
import { dutyName, dutySummary } from "../duty.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

function emptyForm() {
  return {
    id: null,
    name: "",
    department: "",
    newDepartment: false,
    designation: "",
    newDesignation: false,
    legacyDesignation: "",
    phone: "",
    weeklyOff: "MONDAY",
    dutyTypeId: "",
    dailyHours: "",
    salary: "",
    joinedOn: today(),
    staysOnPremises: false,
    aadhaarSubmitted: false,
    leftOn: "",
  };
}

function same(a, b) {
  return (a || "").trim().toLowerCase() === (b || "").trim().toLowerCase();
}

function unique(values) {
  const seen = new Map();
  for (const value of values) {
    const key = (value || "").trim().toLowerCase();
    if (key && !seen.has(key)) {
      seen.set(key, value);
    }
  }
  return [...seen.values()].sort((a, b) => a.localeCompare(b));
}

function match(options, value) {
  return options.find((option) => same(option, value));
}

function designationsIn(staff, department) {
  if (!department.trim()) {
    return [];
  }
  return unique(staff.filter((member) => member.department && same(member.department, department)).map((member) => member.designation));
}

export default function StaffPage() {
  const { language, t, error: errorText } = useLanguage();
  const admin = getSession()?.role === "ADMIN";
  const [filter, setFilter] = useState("active");
  const [everyone, setEveryone] = useState([]);
  const [duties, setDuties] = useState([]);
  const [ready, setReady] = useState(false);
  const [form, setForm] = useState(emptyForm);
  const [error, setError] = useState("");

  const people = everyone.filter((member) => (filter === "left" ? member.leftOn : !member.leftOn));
  const departments = unique(everyone.map((member) => member.department));
  const designations = designationsIn(everyone, form.department);

  const chosenDuty = duties.find((row) => String(row.id) === form.dutyTypeId);

  function dutyLabel(id) {
    const duty = duties.find((row) => row.id === id);
    return duty ? dutyName(duty, t) : t("noDuty");
  }

  function load() {
    return getStaff("all").then(setEveryone);
  }

  useEffect(() => {
    let active = true;
    Promise.all([getStaff("all"), getDutyTypes()])
      .then(([rows, types]) => {
        if (active) {
          setEveryone(rows);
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

  function changeDepartment({ value, adding }) {
    const next = { ...form, department: value, newDepartment: adding };
    const keepTyped = adding && form.newDepartment && form.newDesignation;
    if (form.legacyDesignation) {
      const known = match(designationsIn(everyone, value), form.legacyDesignation);
      next.designation = known || form.legacyDesignation;
      next.newDesignation = !known;
    } else if (!keepTyped && !same(value, form.department)) {
      next.designation = "";
      next.newDesignation = false;
    }
    setForm(next);
  }

  function changeDesignation({ value, adding }) {
    setForm({ ...form, designation: value, newDesignation: adding, legacyDesignation: "" });
  }

  function edit(member) {
    const department = member.department ? match(departments, member.department) || member.department : "";
    const designation = department
      ? match(designationsIn(everyone, department), member.designation) || member.designation
      : member.designation;
    setForm({
      id: member.id,
      name: member.name,
      department,
      newDepartment: false,
      designation,
      newDesignation: false,
      legacyDesignation: department ? "" : member.designation,
      phone: member.phone,
      weeklyOff: member.weeklyOff,
      dutyTypeId: member.dutyTypeId ? String(member.dutyTypeId) : "",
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
      department: form.department.trim(),
      designation: form.designation.trim(),
      phone: form.phone,
      weeklyOff: form.weeklyOff,
      dutyTypeId: Number(form.dutyTypeId),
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
          onClick={() => setFilter("active")}
        >
          {t("activeStaff")}
        </button>
        <button
          type="button"
          className={filter === "left" ? "filter active" : "filter"}
          onClick={() => setFilter("left")}
        >
          {t("leftStaff")}
        </button>
      </div>
      {error ? <p className="error">{errorText(error)}</p> : null}

      <div className={admin ? "split" : undefined}>
      {admin ? <form onSubmit={onSubmit} className="panel">
        <h2>{form.id ? t("editStaff") : t("addStaff")}</h2>
        <label>
          {t("name")}
          <input value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} required />
        </label>
        <ChoiceOrNew
          label={t("department")}
          placeholder={t("chooseDepartment")}
          newLabel={t("newDepartment")}
          options={departments}
          value={form.department}
          adding={form.newDepartment}
          disabled={!ready}
          onChange={changeDepartment}
        />
        <ChoiceOrNew
          label={t("designation")}
          placeholder={form.department.trim() ? t("chooseDesignation") : t("chooseDepartmentFirst")}
          newLabel={t("newDesignation")}
          options={designations}
          value={form.designation}
          adding={form.newDesignation}
          disabled={!form.department.trim()}
          onChange={changeDesignation}
        />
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
          {t("dutyTiming")}
          <select value={form.dutyTypeId} onChange={(event) => setForm({ ...form, dutyTypeId: event.target.value })} required>
            <option value="">{t("chooseDuty")}</option>
            {duties.map((duty) => (
              <option key={duty.id} value={duty.id}>
                {dutyName(duty, t)}
              </option>
            ))}
          </select>
          {chosenDuty ? <span className="when">{dutySummary(chosenDuty, language, t)}</span> : null}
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
      </form> : null}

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
              {[member.department, member.designation, member.phone].filter(Boolean).join(" · ")}
            </p>
            <p>
              {t("weeklyOff")}: {t(`weekday${member.weeklyOff}`)} · {t("dailyHours")}: {member.dailyHours}
            </p>
            <p>
              {t("dutyTiming")}: {dutyLabel(member.dutyTypeId)}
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
            {admin ? (
              <div className="row-actions">
                <button type="button" className="linkish" onClick={() => edit(member)}>
                  {t("edit")}
                </button>
                <button type="button" className="linkish danger" onClick={() => onRemove(member)}>
                  {t("removeStaff")}
                </button>
              </div>
            ) : null}
          </li>
        ))}
      </ul>
      </div>
      </div>
    </AppShell>
  );
}
