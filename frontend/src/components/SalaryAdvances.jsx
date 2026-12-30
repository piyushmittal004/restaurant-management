import { useState } from "react";
import { toast } from "sonner";
import { addAdvance, removeAdvance } from "../api/client.js";
import { formatDate, monthDays, today } from "../dates.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

export default function SalaryAdvances({ month, rows, staffId, onStaffChange, onSaved, money, formRef }) {
  const { language, t, error: errorText } = useLanguage();
  const days = monthDays(month);
  const first = days[0];
  const last = days[days.length - 1] > today() ? today() : days[days.length - 1];
  const [givenOn, setGivenOn] = useState(last);
  const [amount, setAmount] = useState("");
  const [note, setNote] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const entries = rows
    .flatMap((row) => row.advances.map((advance) => ({ ...advance, name: row.name })))
    .sort((a, b) => b.givenOn.localeCompare(a.givenOn) || b.id - a.id);

  async function onSubmit(event) {
    event.preventDefault();
    const value = amount.trim();
    if (!/^\d+(\.\d{1,2})?$/.test(value) || Number(value) <= 0) {
      setError("Enter a valid advance amount");
      return;
    }
    setBusy(true);
    setError("");
    try {
      await addAdvance({ staffId: Number(staffId), givenOn, amount: value, note });
      setAmount("");
      setNote("");
      toast.success(t("advanceSaved"));
      await onSaved();
    } catch (caught) {
      setError(caught.message);
    } finally {
      setBusy(false);
    }
  }

  async function onRemove(entry) {
    if (!window.confirm(t("confirmRemoveAdvance", { amount: money(entry.amount), name: entry.name }))) {
      return;
    }
    setError("");
    try {
      await removeAdvance(entry.id);
      toast.success(t("advanceRemoved"));
      await onSaved();
    } catch (caught) {
      setError(caught.message);
    }
  }

  return (
    <section className="duty-group">
      <h2>{t("advances")}</h2>
      <p className="hint">{t("advanceHint")}</p>
      {error ? <p className="error">{errorText(error)}</p> : null}
      <div className="split">
        {first <= today() ? (
          <form ref={formRef} onSubmit={onSubmit} className="panel">
            <h2>{t("addAdvance")}</h2>
            <label>
              {t("staff")}
              <select value={staffId} onChange={(event) => onStaffChange(event.target.value)} required>
                <option value="">{t("chooseStaff")}</option>
                {rows.map((row) => (
                  <option key={row.staffId} value={row.staffId}>
                    {row.name}
                  </option>
                ))}
              </select>
            </label>
            <label>
              {t("date")}
              <input type="date" min={first} max={last} value={givenOn} onChange={(event) => setGivenOn(event.target.value)} required />
            </label>
            <label>
              {t("advanceAmount")}
              <input inputMode="decimal" value={amount} onChange={(event) => setAmount(event.target.value)} required />
            </label>
            <label>
              {t("advanceNote")}
              <input value={note} maxLength={200} onChange={(event) => setNote(event.target.value)} />
            </label>
            <button type="submit" disabled={busy}>
              {t("addAdvance")}
            </button>
          </form>
        ) : null}
        <div>
          {entries.length === 0 ? <p className="empty">{t("noAdvances")}</p> : null}
          <ul className="cards">
            {entries.map((entry) => (
              <li key={entry.id} className="card">
                <strong>
                  {entry.name} · {money(entry.amount)}
                </strong>
                <p className="when">{formatDate(entry.givenOn, language)}</p>
                {entry.note ? <p>{entry.note}</p> : null}
                <div className="row-actions">
                  <button type="button" className="linkish danger" onClick={() => onRemove(entry)}>
                    {t("removeAdvance")}
                  </button>
                </div>
              </li>
            ))}
          </ul>
        </div>
      </div>
    </section>
  );
}
