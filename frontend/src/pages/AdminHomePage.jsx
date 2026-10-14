import { useEffect, useState } from "react";
import { toast } from "sonner";
import {
  assignSection,
  createVendor,
  getItems,
  getRates,
  getSections,
  getSettings,
  getVendors,
  reopenDay,
  saveCutoffs,
  setRate,
  updateVendor,
} from "../api/client.js";
import AppShell from "../components/AppShell.jsx";
import { TableSkeleton } from "../components/ui/skeleton.jsx";
import { useLanguage } from "../i18n/LanguageContext.jsx";
import { translateSection } from "../i18n/messages.js";

function today() {
  const now = new Date();
  const offset = now.getTimezoneOffset() * 60000;
  return new Date(now.getTime() - offset).toISOString().slice(0, 10);
}

function formatDate(value, language) {
  return new Date(`${value}T00:00:00`).toLocaleDateString(language === "hi" ? "hi-IN" : "en-IN", {
    day: "numeric",
    month: "short",
    year: "numeric",
  });
}

const screenTitle = {
  prices: "rawMaterialPrice",
  vendors: "vendorHeading",
  sections: "sectionOwner",
  cutoffs: "dailyCutoffs",
};

export default function AdminHomePage({ screen }) {
  const { language, t, error: errorText } = useLanguage();
  const [settings, setSettings] = useState({ poCutoff: "", billCutoff: "" });
  const [vendors, setVendors] = useState([]);
  const [sections, setSections] = useState([]);
  const [items, setItems] = useState([]);
  const [rates, setRates] = useState([]);
  const [vendorForm, setVendorForm] = useState({ id: null, name: "", phone: "", destination: "GROUP", active: true });
  const [sectionId, setSectionId] = useState("");
  const [sectionVendorId, setSectionVendorId] = useState("");
  const [rateForm, setRateForm] = useState({
    vendorId: "",
    itemId: "",
    rate: "",
    unit: "kg",
    effectiveOn: today(),
  });
  const [reopen, setReopen] = useState({
    date: today(),
    scope: "PURCHASE_ORDER",
    until: "",
  });
  const [ready, setReady] = useState(false);
  const [error, setError] = useState("");

  async function load() {
    const [setting, vendorList, sectionList, itemList] = await Promise.all([
      getSettings(),
      getVendors(),
      getSections(),
      getItems(),
    ]);
    setSettings({
      poCutoff: setting.poCutoff ? setting.poCutoff.slice(0, 5) : "",
      billCutoff: setting.billCutoff ? setting.billCutoff.slice(0, 5) : "",
    });
    setVendors(vendorList);
    setSections(sectionList);
    setItems(itemList);
    setRateForm((current) => ({
      ...current,
      vendorId: current.vendorId || (vendorList[0] ? String(vendorList[0].id) : ""),
      itemId: current.itemId || (itemList[0] ? String(itemList[0].id) : ""),
      unit: current.unit || itemList[0]?.unit || "kg",
    }));
    setReady(true);
  }

  useEffect(() => {
    load().catch((caught) => setError(caught.message));
  }, []);

  useEffect(() => {
    if (!rateForm.vendorId) {
      return;
    }
    getRates(rateForm.vendorId, rateForm.effectiveOn)
      .then(setRates)
      .catch((caught) => setError(caught.message));
  }, [rateForm.vendorId, rateForm.effectiveOn]);

  async function onCutoffs(event) {
    event.preventDefault();
    setError("");
    try {
      await saveCutoffs({
        poCutoff: settings.poCutoff || null,
        billCutoff: settings.billCutoff || null,
      });
      toast.success(t("cutoffSaved"));
    } catch (caught) {
      setError(caught.message);
    }
  }

  async function onVendor(event) {
    event.preventDefault();
    setError("");
    try {
      if (vendorForm.id) {
        await updateVendor(vendorForm.id, {
          name: vendorForm.name,
          phone: vendorForm.phone,
          destination: vendorForm.destination,
          active: vendorForm.active,
        });
      } else {
        await createVendor({
          name: vendorForm.name,
          phone: vendorForm.phone,
          destination: vendorForm.destination,
        });
      }
      setVendorForm({ id: null, name: "", phone: "", destination: "GROUP", active: true });
      await load();
      toast.success(t(vendorForm.id ? "vendorUpdated" : "vendorSaved"));
    } catch (caught) {
      setError(caught.message);
    }
  }

  async function onAssign(event) {
    event.preventDefault();
    setError("");
    try {
      await assignSection(sectionId, sectionVendorId ? Number(sectionVendorId) : null);
      await load();
      toast.success(t("sectionSaved"));
    } catch (caught) {
      setError(caught.message);
    }
  }

  async function onRate(event) {
    event.preventDefault();
    setError("");
    try {
      await setRate({
        vendorId: Number(rateForm.vendorId),
        itemId: Number(rateForm.itemId),
        rate: Number(rateForm.rate),
        unit: rateForm.unit,
        effectiveOn: rateForm.effectiveOn,
      });
      setRates(await getRates(rateForm.vendorId, rateForm.effectiveOn));
      toast.success(t("priceSaved"));
    } catch (caught) {
      setError(caught.message);
    }
  }

  async function onReopen(event) {
    event.preventDefault();
    setError("");
    try {
      await reopenDay(reopen.date, reopen.scope, reopen.until);
      toast.success(t("dayReopened"));
    } catch (caught) {
      setError(caught.message);
    }
  }

  return (
    <AppShell title={t(screenTitle[screen])}>
      {error ? <p className="error">{errorText(error)}</p> : null}
      {!ready && !error ? (
        <div role="status">
          <span className="sr-only">{t("loadingDay")}</span>
          <TableSkeleton />
        </div>
      ) : null}

      {ready && screen === "cutoffs" ? (
      <div className="pair">
      <form onSubmit={onCutoffs} className="panel">
        <h2>{t("dailyCutoffs")}</h2>
        <p>{t("cutoffHint")}</p>
        <label>
          {t("purchaseOrder")}
          <input
            type="time"
            value={settings.poCutoff}
            onChange={(event) => setSettings({ ...settings, poCutoff: event.target.value })}
          />
        </label>
        <label>
          {t("vendorBills")}
          <input
            type="time"
            value={settings.billCutoff}
            onChange={(event) => setSettings({ ...settings, billCutoff: event.target.value })}
          />
        </label>
        <button type="submit">{t("saveCutoffs")}</button>
      </form>

      <form onSubmit={onReopen} className="panel">
        <h2>{t("openMissedDay")}</h2>
        <label>
          {t("date")}
          <input type="date" value={reopen.date} onChange={(event) => setReopen({ ...reopen, date: event.target.value })} />
        </label>
        <label>
          {t("window")}
          <select value={reopen.scope} onChange={(event) => setReopen({ ...reopen, scope: event.target.value })}>
            <option value="PURCHASE_ORDER">{t("purchaseOrder")}</option>
            <option value="BILL">{t("vendorBills")}</option>
            <option value="ATTENDANCE">{t("attendance")}</option>
          </select>
        </label>
        <label>
          {t("openUntil")}
          <input
            type="datetime-local"
            value={reopen.until}
            onChange={(event) => setReopen({ ...reopen, until: event.target.value })}
            required
          />
        </label>
        <button type="submit">{t("openAgain")}</button>
      </form>
      </div>
      ) : null}

      {ready && screen === "vendors" ? (
      <div className="split">
      <form onSubmit={onVendor} className="panel">
        <h2>{vendorForm.id ? t("editVendor") : t("vendorHeading")}</h2>
        <label>
          {t("name")}
          <input value={vendorForm.name} onChange={(event) => setVendorForm({ ...vendorForm, name: event.target.value })} required />
        </label>
        <label>
          {t("mobile")}
          <input value={vendorForm.phone} onChange={(event) => setVendorForm({ ...vendorForm, phone: event.target.value })} />
        </label>
        <label>
          {t("whatsapp")}
          <select
            value={vendorForm.destination}
            onChange={(event) => setVendorForm({ ...vendorForm, destination: event.target.value })}
          >
            <option value="GROUP">{t("groupCopy")}</option>
            <option value="CHAT">{t("directChat")}</option>
          </select>
        </label>
        {vendorForm.id ? (
          <label className="check">
            <span>{t("active")}</span>
            <input
              type="checkbox"
              checked={vendorForm.active}
              onChange={(event) => setVendorForm({ ...vendorForm, active: event.target.checked })}
            />
          </label>
        ) : null}
        <button type="submit">{vendorForm.id ? t("saveVendor") : t("addVendor")}</button>
        {vendorForm.id ? (
          <button
            type="button"
            className="linkish"
            onClick={() => setVendorForm({ id: null, name: "", phone: "", destination: "GROUP", active: true })}
          >
            {t("cancel")}
          </button>
        ) : null}
      </form>

      {vendors.length > 0 ? (
        <table>
          <thead>
            <tr>
              <th>{t("vendor")}</th>
              <th>{t("mobile")}</th>
              <th>{t("whatsapp")}</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {vendors.map((vendor) => (
              <tr key={vendor.id}>
                <td>
                  {vendor.name}
                  {vendor.active ? "" : ` (${t("inactive")})`}
                </td>
                <td>{vendor.phone || ""}</td>
                <td>{vendor.destination === "CHAT" ? t("directChat") : t("group")}</td>
                <td>
                  <button
                    type="button"
                    className="linkish"
                    onClick={() =>
                      setVendorForm({
                        id: vendor.id,
                        name: vendor.name,
                        phone: vendor.phone || "",
                        destination: vendor.destination,
                        active: vendor.active,
                      })
                    }
                  >
                    {t("edit")}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      ) : null}
      </div>
      ) : null}

      {ready && screen === "sections" ? (
      <form onSubmit={onAssign} className="panel">
        <h2>{t("sectionOwner")}</h2>
        <label>
          {t("section")}
          <select value={sectionId} onChange={(event) => setSectionId(event.target.value)} required>
            <option value="">{t("chooseSection")}</option>
            {sections.map((section) => (
              <option key={section.id} value={section.id}>
                {translateSection(language, section.name)}
                {section.vendorName ? ` — ${section.vendorName}` : ""}
              </option>
            ))}
          </select>
        </label>
        <label>
          {t("vendor")}
          <select value={sectionVendorId} onChange={(event) => setSectionVendorId(event.target.value)}>
            <option value="">{t("noVendor")}</option>
            {vendors.map((vendor) => (
              <option key={vendor.id} value={vendor.id}>
                {vendor.name}
              </option>
            ))}
          </select>
        </label>
        <button type="submit">{t("assign")}</button>
      </form>
      ) : null}

      {ready && screen === "prices" ? (
      <div className="split">
      <form onSubmit={onRate} className="panel">
        <h2>{t("rawMaterialPrice")}</h2>
        <label>
          {t("vendor")}
          <select
            value={rateForm.vendorId}
            onChange={(event) => setRateForm({ ...rateForm, vendorId: event.target.value })}
            required
          >
            <option value="">{t("chooseVendor")}</option>
            {vendors.map((vendor) => (
              <option key={vendor.id} value={vendor.id}>
                {vendor.name}
              </option>
            ))}
          </select>
        </label>
        <label>
          {t("item")}
          <select
            value={rateForm.itemId}
            onChange={(event) => {
              const item = items.find((candidate) => String(candidate.id) === event.target.value);
              setRateForm({ ...rateForm, itemId: event.target.value, unit: item?.unit || rateForm.unit });
            }}
            required
          >
            <option value="">{t("chooseItem")}</option>
            {items.map((item) => (
              <option key={item.id} value={item.id}>
                {translateSection(language, item.sectionName)} — {item.name}
              </option>
            ))}
          </select>
        </label>
        <label>
          {t("rate")}
          <input
            inputMode="decimal"
            value={rateForm.rate}
            onChange={(event) => setRateForm({ ...rateForm, rate: event.target.value })}
            required
          />
        </label>
        <label>
          {t("unit")}
          <input value={rateForm.unit} onChange={(event) => setRateForm({ ...rateForm, unit: event.target.value })} required />
        </label>
        <label>
          {t("startsOn")}
          <input
            type="date"
            value={rateForm.effectiveOn}
            onChange={(event) => setRateForm({ ...rateForm, effectiveOn: event.target.value })}
            required
          />
        </label>
        <button type="submit">{t("savePrice")}</button>
      </form>

      {rates.length > 0 ? (
        <table>
          <thead>
            <tr>
              <th>{t("item")}</th>
              <th>{t("priceOn", { date: formatDate(rateForm.effectiveOn, language) })}</th>
            </tr>
          </thead>
          <tbody>
            {rates
              .filter((row) => row.rate != null)
              .map((row) => (
                <tr key={row.itemId}>
                  <td>
                    {translateSection(language, row.sectionName)} — {row.itemName}
                  </td>
                  <td>
                    {t("priceFrom", {
                      rate: row.rate,
                      unit: row.rateUnit,
                      date: formatDate(String(row.effectiveOn).slice(0, 10), language),
                    })}
                  </td>
                </tr>
              ))}
          </tbody>
        </table>
      ) : null}
      </div>
      ) : null}
    </AppShell>
  );
}
