import { useEffect, useState } from "react";
import {
  getBills,
  getDay,
  getExpenseSheet,
  getPurchaseOrder,
  getVendors,
  loadImage,
  uploadBill,
  uploadExpenseSheet,
  uploadPurchaseOrder,
} from "../api/client.js";
import { toast } from "sonner";
import AppShell from "../components/AppShell.jsx";
import { Badge } from "../components/ui/badge.jsx";
import { DaySkeleton } from "../components/ui/skeleton.jsx";
import { useLanguage } from "../i18n/LanguageContext.jsx";

const DATE_KEY = "restaurant.date";

function today() {
  const now = new Date();
  const offset = now.getTimezoneOffset() * 60000;
  return new Date(now.getTime() - offset).toISOString().slice(0, 10);
}

function initialDate() {
  return sessionStorage.getItem(DATE_KEY) || today();
}

const screenTitle = {
  order: "purchaseOrder",
  bill: "vendorBills",
  sheet: "expenseSheet",
};

function formatDate(value, language) {
  return new Date(`${value}T00:00:00`).toLocaleDateString(language === "hi" ? "hi-IN" : "en-IN", {
    day: "numeric",
    month: "short",
    year: "numeric",
  });
}

function Photo({ imageId, alt, compact }) {
  const [url, setUrl] = useState("");
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    let cancelled = false;
    let objectUrl = "";
    loadImage(imageId)
      .then((blob) => {
        const next = URL.createObjectURL(blob);
        if (cancelled) {
          URL.revokeObjectURL(next);
          return;
        }
        objectUrl = next;
        setUrl(next);
      })
      .catch(() => {
        if (!cancelled) {
          setFailed(true);
        }
      });
    return () => {
      cancelled = true;
      if (objectUrl) {
        URL.revokeObjectURL(objectUrl);
      }
    };
  }, [imageId]);

  if (failed) {
    return null;
  }
  if (!url) {
    return <div className={compact ? "thumb skeleton" : "paper-skeleton skeleton"} aria-hidden="true" />;
  }
  return <img className={compact ? "thumb" : "paper"} src={url} alt={alt} />;
}

function CameraButton({ busy, onFile }) {
  const { t } = useLanguage();
  return (
    <label className="camera">
      <input
        type="file"
        accept="image/*"
        capture="environment"
        disabled={busy}
        onChange={(event) => {
          const file = event.target.files?.[0];
          event.target.value = "";
          if (file) {
            onFile(file);
          }
        }}
      />
      <span>{busy ? t("savingPhoto") : t("takePhoto")}</span>
    </label>
  );
}

export default function ManagerHomePage({ screen }) {
  const { language, t, error: errorText } = useLanguage();
  const [date, setDate] = useState(initialDate);
  const [day, setDay] = useState(null);
  const [vendors, setVendors] = useState([]);
  const [vendorId, setVendorId] = useState("");
  const [order, setOrder] = useState(null);
  const [bills, setBills] = useState([]);
  const [sheet, setSheet] = useState(null);
  const [loadError, setLoadError] = useState("");
  const [rowError, setRowError] = useState({ order: "", bill: "", sheet: "" });
  const [busy, setBusy] = useState("");

  function changeDate(value) {
    sessionStorage.setItem(DATE_KEY, value);
    setDate(value);
    setDay(null);
    setOrder(null);
    setBills([]);
    setSheet(null);
    setLoadError("");
    setRowError({ order: "", bill: "", sheet: "" });
  }

  useEffect(() => {
    let active = true;
    Promise.all([getDay(date), getVendors(), getPurchaseOrder(date), getBills(date), getExpenseSheet(date)])
      .then(([window, vendorList, orderPhoto, billPhotos, sheetPhoto]) => {
        if (!active) {
          return;
        }
        setDay(window);
        setVendors(vendorList.filter((vendor) => vendor.active));
        setOrder(orderPhoto);
        setBills(billPhotos || []);
        setSheet(sheetPhoto);
      })
      .catch((caught) => {
        if (active) {
          setLoadError(caught.message);
        }
      });
    return () => {
      active = false;
    };
  }, [date]);

  async function refresh() {
    const [window, orderPhoto, billPhotos, sheetPhoto] = await Promise.all([
      getDay(date),
      getPurchaseOrder(date),
      getBills(date),
      getExpenseSheet(date),
    ]);
    setDay(window);
    setOrder(orderPhoto);
    setBills(billPhotos || []);
    setSheet(sheetPhoto);
  }

  async function sendOrder(file) {
    setBusy("order");
    setRowError((current) => ({ ...current, order: "" }));
    try {
      await uploadPurchaseOrder(date, file);
      await refresh();
      toast.success(t("photoSaved"));
    } catch (caught) {
      setRowError((current) => ({ ...current, order: caught.message }));
    } finally {
      setBusy("");
    }
  }

  async function sendBill(file) {
    setBusy("bill");
    setRowError((current) => ({ ...current, bill: "" }));
    try {
      await uploadBill(date, vendorId, file);
      setVendorId("");
      await refresh();
      toast.success(t("photoSaved"));
    } catch (caught) {
      setRowError((current) => ({ ...current, bill: caught.message }));
    } finally {
      setBusy("");
    }
  }

  async function sendSheet(file) {
    setBusy("sheet");
    setRowError((current) => ({ ...current, sheet: "" }));
    try {
      await uploadExpenseSheet(date, file);
      await refresh();
      toast.success(t("photoSaved"));
    } catch (caught) {
      setRowError((current) => ({ ...current, sheet: caught.message }));
    } finally {
      setBusy("");
    }
  }

  const orderSaved = Boolean(order);
  const sheetSaved = Boolean(sheet);
  const orderStatus = orderSaved ? "saved" : day?.purchaseOrderOpen ? "missing" : "closed";
  const billStatus = bills.length > 0 ? "saved" : day?.billOpen ? "missing" : "closed";
  const sheetStatus = sheetSaved ? "saved" : day?.expenseSheetOpen ? "missing" : "closed";
  const billLabel = bills.length > 0 ? t("countSaved", { count: bills.length }) : t(billStatus);

  return (
    <AppShell title={t(screenTitle[screen])}>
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
      {loadError ? <p className="error">{errorText(loadError)}</p> : null}
      {!day && !loadError ? (
        <div role="status">
          <span className="sr-only">{t("loadingDay")}</span>
          <DaySkeleton />
        </div>
      ) : null}

      {day && screen === "order" ? (
      <section className="job">
        <div className="job-head">
          <div>
            <p className="when">{t("night")}</p>
            <h2>{t("purchaseOrder")}</h2>
          </div>
          <Badge tone={orderStatus}>{t(orderStatus)}</Badge>
        </div>
        {order?.imageId ? <Photo imageId={order.imageId} alt={t("purchaseOrderPhoto")} /> : null}
        {orderStatus === "closed" ? <p className="hint">{t("uploadClosed")}</p> : null}
        {rowError.order ? <p className="error">{errorText(rowError.order)}</p> : null}
        {day?.purchaseOrderOpen && !orderSaved ? <CameraButton busy={busy === "order"} onFile={sendOrder} /> : null}
      </section>
      ) : null}

      {day && screen === "bill" ? (
      <section className="job">
        <div className="job-head">
          <div>
            <p className="when">{t("duringDay")}</p>
            <h2>{t("vendorBills")}</h2>
          </div>
          <Badge tone={billStatus}>{billLabel}</Badge>
        </div>
        {bills.length > 0 ? (
          <ul className="bills">
            {bills.map((bill) => (
              <li key={bill.id} className="bill">
                {bill.imageId ? <Photo imageId={bill.imageId} alt="" compact /> : <span className="thumb" />}
                <span>{bill.vendorName}</span>
              </li>
            ))}
          </ul>
        ) : null}
        {billStatus === "closed" ? <p className="hint">{t("uploadClosed")}</p> : null}
        {rowError.bill ? <p className="error">{errorText(rowError.bill)}</p> : null}
        {day?.billOpen ? (
          vendors.length > 0 ? (
            <>
              <label>
                {t("vendor")}
                <select value={vendorId} onChange={(event) => setVendorId(event.target.value)}>
                  <option value="">{t("chooseVendor")}</option>
                  {vendors.map((vendor) => (
                    <option key={vendor.id} value={vendor.id}>
                      {vendor.name}
                    </option>
                  ))}
                </select>
              </label>
              {vendorId ? <CameraButton busy={busy === "bill"} onFile={sendBill} /> : null}
            </>
          ) : (
            <p className="hint">{t("addVendorFirst")}</p>
          )
        ) : null}
      </section>
      ) : null}

      {day && screen === "sheet" ? (
      <section className="job">
        <div className="job-head">
          <div>
            <p className="when">{t("sameDay")}</p>
            <h2>{t("expenseSheet")}</h2>
          </div>
          <Badge tone={sheetStatus}>{t(sheetStatus)}</Badge>
        </div>
        {sheet?.imageId ? <Photo imageId={sheet.imageId} alt={t("expenseSheetPhoto")} /> : null}
        {sheetStatus === "closed" ? <p className="hint">{t("sheetClosed")}</p> : null}
        {rowError.sheet ? <p className="error">{errorText(rowError.sheet)}</p> : null}
        {day.expenseSheetOpen && !sheetSaved ? <CameraButton busy={busy === "sheet"} onFile={sendSheet} /> : null}
      </section>
      ) : null}
    </AppShell>
  );
}
