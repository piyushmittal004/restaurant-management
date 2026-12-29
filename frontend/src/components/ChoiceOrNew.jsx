import { useLanguage } from "../i18n/LanguageContext.jsx";

const ADD_NEW = "new";

export default function ChoiceOrNew({ label, placeholder, newLabel, options, value, adding, disabled = false, onChange }) {
  const { t } = useLanguage();
  const choices = disabled ? [] : !adding && value && !options.includes(value) ? [...options, value] : options;
  const typing = !disabled && (adding || choices.length === 0);
  const selected = disabled ? "" : typing ? ADD_NEW : value ? `v:${value}` : "";

  function onSelect(event) {
    const next = event.target.value;
    if (next === ADD_NEW) {
      onChange({ value: "", adding: true });
      return;
    }
    onChange({ value: next.slice(2), adding: false });
  }

  return (
    <>
      <label>
        {label}
        <select value={selected} onChange={onSelect} disabled={disabled} required>
          {disabled || choices.length > 0 ? <option value="">{placeholder}</option> : null}
          {choices.map((option) => (
            <option key={option} value={`v:${option}`}>
              {option}
            </option>
          ))}
          {disabled ? null : <option value={ADD_NEW}>{t("addNew")}</option>}
        </select>
      </label>
      {typing ? (
        <label>
          {newLabel}
          <input
            value={value}
            maxLength={120}
            onChange={(event) => onChange({ value: event.target.value, adding: true })}
            required
          />
        </label>
      ) : null}
    </>
  );
}
