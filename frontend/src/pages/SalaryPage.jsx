import { useEffect, useRef, useState } from "react";
import { getSalary } from "../api/client.js";
import { markClass } from "../attendanceColors.js";
import AppShell from "../components/AppShell.jsx";
import MonthPicker from "../components/MonthPicker.jsx";
import SalaryAdvances from "../components/SalaryAdvances.jsx";
import { TableSkeleton } from "../components/ui/skeleton.jsx";
import { monthKey, today } from "../dates.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

const COUNTS = [
  ["P", "present", "present"],
  ["W", "weeklyOff", "weeklyOff"],
  ["H", "halfDay", "halfDay"],
  ["A", "absent", "absent"],
  ["L", "leave", "leave"],
];

function money(value) {
  return Number(value).toLocaleString("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 2 });
}

function number(value) {
  return String(Math.round(Number(value) * 10) / 10);
}

export default function SalaryPage() {
  const { t, error: errorText } = useLanguage();
  const [month, setMonth] = useState(monthKey());
  const [report, setReport] = useState(null);
  const [error, setError] = useState("");
  const [advanceFor, setAdvanceFor] = useState("");
  const advanceForm = useRef(null);
  const shownMonth = useRef(month);

  useEffect(() => {
    let active = true;
    getSalary(month)
      .then((next) => {
        if (active) {
          setReport(next);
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
  }, [month]);

  function changeMonth(next) {
    setReport(null);
    setError("");
    setAdvanceFor("");
    shownMonth.current = next;
    setMonth(next);
  }

  async function reload() {
    const next = await getSalary(month);
    if (shownMonth.current === month) {
      setReport(next);
    }
  }

  function startAdvance(staffId) {
    setAdvanceFor(String(staffId));
    advanceForm.current?.scrollIntoView({ behavior: "smooth", block: "center" });
    advanceForm.current?.querySelector('input[inputmode="decimal"]')?.focus({ preventScroll: true });
  }

  const rows = report?.staff || [];
  const sum = (pick) => rows.reduce((total, row) => total + Number(pick(row)), 0);

  return (
    <AppShell title={t("salary")}>
      <MonthPicker month={month} onChange={changeMonth} />
      {error ? <p className="error">{errorText(error)}</p> : null}
      {!report && !error ? (
        <div role="status">
          <span className="sr-only">{t("loadingDay")}</span>
          <TableSkeleton />
        </div>
      ) : null}
      {report ? (
        <>
          <p className="hint">{t("salaryRule", { days: report.daysInMonth })}</p>
          <ul className="report-summary">
            <li>
              <strong>{money(report.totalPay)}</strong>
              <span className="when">{t("totalPayable")}</span>
            </li>
            <li>
              <strong>{money(sum((row) => row.pay.overtimePay))}</strong>
              <span className="when">{t("overtimePay")}</span>
            </li>
            <li>
              <strong>{money(report.totalAdvance)}</strong>
              <span className="when">{t("advanceDeducted")}</span>
            </li>
            <li>
              <strong>{rows.length}</strong>
              <span className="when">{t("staff")}</span>
            </li>
          </ul>
        </>
      ) : null}
      {report && rows.length === 0 ? <p className="empty">{t("noStaff")}</p> : null}
      {rows.length ? (
        <div className="month-scroll">
          <table className="report">
            <thead>
              <tr>
                <th>{t("staff")}</th>
                <th>{t("monthlySalary")}</th>
                {COUNTS.map(([code, key]) => (
                  <th key={code} className={`count ${markClass(code)}`} title={t(key)} aria-label={t(key)}>
                    {code}
                  </th>
                ))}
                <th className={`count ${markClass("OT")}`} title={t("overtimeHours")} aria-label={t("overtimeHours")}>
                  OT
                </th>
                <th>{t("notMarked")}</th>
                <th>{t("paidDays")}</th>
                <th>{t("basePay")}</th>
                <th>{t("overtimePay")}</th>
                <th>{t("advance")}</th>
                <th>{t("payable")}</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((row) => (
                <tr key={row.staffId}>
                  <th scope="row">
                    {row.name}
                    <span className="when">{[row.department, row.designation].filter(Boolean).join(" · ")}</span>
                    <span className={Number(row.payable) < 0 ? "payable-inline negative" : "payable-inline"}>{t("payable")}: {money(row.payable)}</span>
                    {month <= monthKey(today()) ? (
                      <button type="button" className="linkish" onClick={() => startAdvance(row.staffId)}>
                        {t("addAdvance")}
                      </button>
                    ) : null}
                  </th>
                  <td>
                    {money(row.salary)}
                    <span className="when">{t("perDay", { amount: money(row.pay.dailyRate) })}</span>
                  </td>
                  {COUNTS.map(([code, , field]) => (
                    <td key={code} className="count">
                      {row.pay[field]}
                      {code === "W" && row.pay.weeklyOff > row.pay.paidWeeklyOff ? (
                        <span className="when">{t("paidCount", { count: row.pay.paidWeeklyOff })}</span>
                      ) : null}
                    </td>
                  ))}
                  <td className="count">{number(row.pay.overtimeHours)}</td>
                  <td>{row.notMarked}</td>
                  <td>{number(row.pay.paidDays)}</td>
                  <td>{money(row.pay.basePay)}</td>
                  <td>
                    {money(row.pay.overtimePay)}
                    <span className="when">{t("perHour", { amount: money(row.pay.hourlyRate) })}</span>
                  </td>
                  <td>{money(row.advance)}</td>
                  <td className={Number(row.payable) < 0 ? "payable negative" : "payable"}>
                    {money(row.payable)}
                    {Number(row.advance) > 0 ? <span className="when">{t("earnedAmount", { amount: money(row.pay.totalPay) })}</span> : null}
                  </td>
                </tr>
              ))}
            </tbody>
            <tfoot>
              <tr>
                <th scope="row">{t("total")}</th>
                <td>{money(sum((row) => row.salary))}</td>
                {COUNTS.map(([code, , field]) => (
                  <td key={code} className="count">{sum((row) => row.pay[field])}</td>
                ))}
                <td className="count">{number(sum((row) => row.pay.overtimeHours))}</td>
                <td>{sum((row) => row.notMarked)}</td>
                <td>{number(sum((row) => row.pay.paidDays))}</td>
                <td>{money(sum((row) => row.pay.basePay))}</td>
                <td>{money(sum((row) => row.pay.overtimePay))}</td>
                <td>{money(report.totalAdvance)}</td>
                <td>{money(report.totalPay)}</td>
              </tr>
            </tfoot>
          </table>
        </div>
      ) : null}
      {rows.length ? (
        <ul className="legend">
          {COUNTS.map(([code, key]) => (
            <li key={code}>
              <span className={markClass(code)} aria-hidden="true">{code}</span>
              {t(key)}
            </li>
          ))}
          <li>
            <span className={markClass("OT")} aria-hidden="true">OT</span>
            {t("overtimeHours")}
          </li>
        </ul>
      ) : null}
      {rows.length ? (
        <SalaryAdvances
          key={month}
          month={month}
          rows={rows}
          staffId={advanceFor}
          onStaffChange={setAdvanceFor}
          onSaved={reload}
          money={money}
          formRef={advanceForm}
        />
      ) : null}
    </AppShell>
  );
}
