import { useEffect, useState } from "react";
import {
  confirmPurchaseOrder,
  deletePurchaseOrder,
  getBills,
  getDay,
  getExpenseSheet,
  getPurchaseOrders,
  getSections,
  getSession,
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
import { translateSection } from "../i18n/messages.js";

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

function CameraButton({ busy, busyLabel, onFile }) {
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
      <span>{busy ? busyLabel || t("savingPhoto") : t("takePhoto")}</span>
    </label>
  );
}

function OrderCard({ order, open, admin, language, busy, onConfirm, onRemove }) {
  const { t, error: errorText } = useLanguage();
  const confirmed = order.status === "CONFIRMED";
  const [text, setText] = useState(order.orderText || order.aiText || "");
  const [localError, setLocalError] = useState("");
  const canEdit = open && (!confirmed || admin);

  useEffect(() => {
    setText(order.orderText || order.aiText || "");
  }, [order.id, order.orderText, order.aiText]);

  async function copy() {
    setLocalError("");
    try {
      await navigator.clipboard.writeText(order.orderText);
      toast.success(t("orderCopied"));
      return;
    } catch {
      // The embedded browser can block the clipboard API. Fall back to a selected field.
    }
    const field = document.createElement("textarea");
    field.value = order.orderText;
    field.setAttribute("readonly", "");
    field.style.position = "fixed";
    field.style.left = "-9999px";
    document.body.appendChild(field);
    field.select();
    const copied = document.execCommand("copy");
    field.remove();
    if (copied) {
      toast.success(t("orderCopied"));
    } else {
      setLocalError("Could not copy the order");
    }
  }

  return (
    <article className="order-card">
      <div className="job-head">
        <div>
          <p className="when">{translateSection(language, order.sectionName)}</p>
          <h3>{order.vendorName}</h3>
        </div>
        <Badge tone={confirmed ? "saved" : "missing"}>{confirmed ? t("confirmed") : t("needsConfirm")}</Badge>
      </div>
      {order.imageId ? <Photo imageId={order.imageId} alt={t("purchaseOrderPhoto")} /> : null}
      {order.readError && !confirmed ? <p className="hint">{t("readFailed")}</p> : null}
      {confirmed && !canEdit ? <pre className="order-text">{order.orderText}</pre> : null}
      {canEdit ? (
        <label>
          {t("orderText")}
          <textarea
            rows={6}
            value={text}
            onChange={(event) => setText(event.target.value)}
            placeholder={t("orderTextHint")}
          />
        </label>
      ) : null}
      {localError ? <p className="error">{errorText(localError)}</p> : null}
      <div className="row-actions">
        {canEdit ? (
          <button type="button" disabled={busy} onClick={() => onConfirm(order.id, text)}>
            {t("confirmOrder")}
          </button>
        ) : null}
        {confirmed ? (
          <button type="button" className="secondary" onClick={copy}>
            {t("copyOrder")}
          </button>
        ) : null}
        {open && (!confirmed || admin) ? (
          <button type="button" className="linkish danger" disabled={busy} onClick={() => onRemove(order.id)}>
            {t("removePhoto")}
          </button>
        ) : null}
      </div>
    </article>
  );
}

export default function ManagerHomePage({ screen }) {
  const { language, t, error: errorText } = useLanguage();
  const [date, setDate] = useState(initialDate);
  const [day, setDay] = useState(null);
  const [vendors, setVendors] = useState([]);
  const [sections, setSections] = useState([]);
  const [vendorId, setVendorId] = useState("");
  const [sectionId, setSectionId] = useState("");
  const [orderVendorId, setOrderVendorId] = useState("");
  const [orders, setOrders] = useState([]);
  const [bills, setBills] = useState([]);
  const [sheet, setSheet] = useState(null);
  const [loadError, setLoadError] = useState("");
  const [rowError, setRowError] = useState({ order: "", bill: "", sheet: "" });
  const [busy, setBusy] = useState("");
  const admin = getSession()?.role === "ADMIN";

  function changeDate(value) {
    sessionStorage.setItem(DATE_KEY, value);
    setDate(value);
    setDay(null);
    setOrders([]);
    setBills([]);
    setSheet(null);
    setLoadError("");
    setRowError({ order: "", bill: "", sheet: "" });
  }

  useEffect(() => {
    let active = true;
    Promise.all([getDay(date), getVendors(), getSections(), getPurchaseOrders(date), getBills(date), getExpenseSheet(date)])
      .then(([window, vendorList, sectionList, orderList, billPhotos, sheetPhoto]) => {
        if (!active) {
          return;
        }
        setDay(window);
        setVendors(vendorList.filter((vendor) => vendor.active));
        setSections(sectionList);
        setOrders(orderList || []);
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
    const [window, orderList, billPhotos, sheetPhoto] = await Promise.all([
      getDay(date),
      getPurchaseOrders(date),
      getBills(date),
      getExpenseSheet(date),
    ]);
    setDay(window);
    setOrders(orderList || []);
    setBills(billPhotos || []);
    setSheet(sheetPhoto);
  }

  async function sendOrder(file) {
    setBusy("order");
    setRowError((current) => ({ ...current, order: "" }));
    try {
      await uploadPurchaseOrder(date, orderVendorId, file);
      setOrderVendorId("");
      await refresh();
      toast.success(t("photoRead"));
    } catch (caught) {
      setRowError((current) => ({ ...current, order: caught.message }));
    } finally {
      setBusy("");
    }
  }

  async function confirmOrder(id, text) {
    setBusy(`confirm-${id}`);
    setRowError((current) => ({ ...current, order: "" }));
    try {
      await confirmPurchaseOrder(id, text);
      await refresh();
      toast.success(t("orderConfirmed"));
    } catch (caught) {
      setRowError((current) => ({ ...current, order: caught.message }));
    } finally {
      setBusy("");
    }
  }

  async function removeOrder(id) {
    setBusy(`remove-${id}`);
    setRowError((current) => ({ ...current, order: "" }));
    try {
      await deletePurchaseOrder(id);
      await refresh();
      toast.success(t("photoRemoved"));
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

  const sheetSaved = Boolean(sheet);
  const confirmedCount = orders.filter((order) => order.status === "CONFIRMED").length;
  const pendingCount = orders.length - confirmedCount;
  const orderStatus = pendingCount > 0 ? "missing" : confirmedCount > 0 ? "saved" : day?.purchaseOrderOpen ? "missing" : "closed";
  const orderLabel = pendingCount > 0 ? t("needsConfirm") : confirmedCount > 0 ? t("countSaved", { count: confirmedCount }) : t(orderStatus);
  const orderedVendorIds = new Set(orders.map((order) => String(order.vendorId)));
  const sectionVendors = vendors.filter(
    (vendor) => String(vendor.sectionId) === sectionId && !orderedVendorIds.has(String(vendor.id)),
  );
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
          <Badge tone={orderStatus}>{orderLabel}</Badge>
        </div>
        <p className="hint">{t("purchaseOrderHint")}</p>
        {orders.length > 0 ? (
          <div className="order-list">
            {orders.map((order) => (
              <OrderCard
                key={order.id}
                order={order}
                open={Boolean(day?.purchaseOrderOpen)}
                admin={admin}
                language={language}
                busy={Boolean(busy)}
                onConfirm={confirmOrder}
                onRemove={removeOrder}
              />
            ))}
          </div>
        ) : null}
        {!day?.purchaseOrderOpen ? <p className="hint">{t("purchaseOrderClosed")}</p> : null}
        {rowError.order ? <p className="error">{errorText(rowError.order)}</p> : null}
        {day?.purchaseOrderOpen ? (
          vendors.some((vendor) => vendor.sectionId) ? (
            <>
              <label>
                {t("section")}
                <select
                  value={sectionId}
                  onChange={(event) => {
                    setSectionId(event.target.value);
                    setOrderVendorId("");
                  }}
                >
                  <option value="">{t("chooseSection")}</option>
                  {sections.map((section) => (
                    <option key={section.id} value={section.id}>
                      {translateSection(language, section.name)}
                    </option>
                  ))}
                </select>
              </label>
              {sectionId ? (
                sectionVendors.length > 0 ? (
                  <label>
                    {t("vendor")}
                    <select value={orderVendorId} onChange={(event) => setOrderVendorId(event.target.value)}>
                      <option value="">{t("chooseVendor")}</option>
                      {sectionVendors.map((vendor) => (
                        <option key={vendor.id} value={vendor.id}>
                          {vendor.name}
                        </option>
                      ))}
                    </select>
                  </label>
                ) : (
                  <p className="hint">{t("noVendorInSection")}</p>
                )
              ) : null}
              {orderVendorId ? (
                <CameraButton busy={busy === "order"} busyLabel={t("readingPhoto")} onFile={sendOrder} />
              ) : null}
            </>
          ) : (
            <p className="hint">{t("assignVendorSection")}</p>
          )
        ) : null}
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
