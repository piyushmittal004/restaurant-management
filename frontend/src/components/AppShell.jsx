import { useEffect, useState } from "react";
import {
  AlarmClock,
  CalendarCheck,
  CalendarDays,
  ClipboardList,
  Clock,
  FileSpreadsheet,
  IndianRupee,
  Layers,
  LogOut,
  Menu,
  Receipt,
  Store,
  Users,
  Wallet,
  X,
} from "lucide-react";
import { AnimatePresence, motion, useReducedMotion } from "framer-motion";
import { NavLink, useNavigate } from "react-router-dom";
import { clearSession, getSession } from "../api/client.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

const icons = {
  purchaseOrder: ClipboardList,
  vendorBills: Receipt,
  expenseSheet: FileSpreadsheet,
  staff: Users,
  attendance: CalendarCheck,
  roster: CalendarDays,
  dutyRoster: AlarmClock,
  salary: Wallet,
  rawMaterialPrice: IndianRupee,
  vendorHeading: Store,
  sectionsHeading: Layers,
  dailyCutoffs: Clock,
};

const managerGroups = [
  {
    label: "navPapers",
    items: [
      { to: "/", key: "purchaseOrder", end: true },
      { to: "/bills", key: "vendorBills" },
      { to: "/expense-sheet", key: "expenseSheet" },
    ],
  },
  {
    label: "navPeople",
    items: [
      { to: "/staff", key: "staff" },
      { to: "/attendance", key: "attendance" },
      { to: "/roster", key: "roster" },
      { to: "/duty-roster", key: "dutyRoster" },
      { to: "/salary", key: "salary", adminOnly: true },
    ],
  },
];

const adminGroup = {
  label: "navSetup",
  items: [
    { to: "/prices", key: "rawMaterialPrice" },
    { to: "/vendors", key: "vendorHeading" },
    { to: "/sections", key: "sectionsHeading" },
    { to: "/cutoffs", key: "dailyCutoffs" },
  ],
};

export default function AppShell({ children, title }) {
  const navigate = useNavigate();
  const session = getSession();
  const { language, toggle, t } = useLanguage();
  const reduce = useReducedMotion();
  const [open, setOpen] = useState(false);
  const admin = session?.role === "ADMIN";
  const groups = session
    ? [
        ...managerGroups.map((group) => ({ ...group, items: group.items.filter((item) => admin || !item.adminOnly) })),
        ...(admin ? [adminGroup] : []),
      ]
    : [];

  useEffect(() => {
    document.body.style.overflow = open ? "hidden" : "";
    if (!open) {
      return () => {
        document.body.style.overflow = "";
      };
    }
    function onKey(event) {
      if (event.key === "Escape") {
        setOpen(false);
      }
    }
    document.addEventListener("keydown", onKey);
    return () => {
      document.body.style.overflow = "";
      document.removeEventListener("keydown", onKey);
    };
  }, [open]);

  function signOut() {
    setOpen(false);
    clearSession();
    navigate("/login");
  }

  return (
    <div className="shell">
      <header className="topbar">
        <div className="top-left">
          {session ? (
            <button
              type="button"
              className="menu-button"
              aria-expanded={open}
              aria-controls="app-menu"
              aria-label={open ? t("closeMenu") : t("openMenu")}
              onClick={() => setOpen((current) => !current)}
            >
              {open ? <X size={22} /> : <Menu size={22} />}
            </button>
          ) : null}
          <span className="brand">{title || t("appName")}</span>
        </div>
        <button type="button" className="lang-switch" onClick={toggle} aria-label={t("switchLabel")}>
          {language === "en" ? t("switchToHindi") : t("switchToEnglish")}
        </button>
      </header>
      <AnimatePresence>
        {open ? (
          <>
            <motion.button
              type="button"
              className="backdrop"
              aria-label={t("closeMenu")}
              onClick={() => setOpen(false)}
              initial={reduce ? false : { opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={reduce ? undefined : { opacity: 0 }}
            />
            <motion.nav
              id="app-menu"
              className="menu"
              initial={reduce ? false : { x: -28 }}
              animate={{ x: 0 }}
              exit={reduce ? undefined : { x: -28 }}
              transition={{ duration: 0.2, ease: "easeOut" }}
            >
              {groups.map((group) => (
                <div key={group.label}>
                  <div className="menu-label">{t(group.label)}</div>
                  {group.items.map((item) => {
                    const Icon = icons[item.key];
                    return (
                      <NavLink
                        key={item.to}
                        to={item.to}
                        end={item.end}
                        className={({ isActive }) => (isActive ? "menu-item active" : "menu-item")}
                        onClick={() => setOpen(false)}
                      >
                        <Icon size={18} aria-hidden="true" />
                        {t(item.key)}
                      </NavLink>
                    );
                  })}
                </div>
              ))}
              <button type="button" className="menu-item menu-signout" onClick={signOut}>
                <LogOut size={18} aria-hidden="true" />
                {t("signOut")}
              </button>
            </motion.nav>
          </>
        ) : null}
      </AnimatePresence>
      <motion.main
        initial={reduce ? false : { opacity: 0, y: 8 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.18, ease: "easeOut" }}
      >
        {children}
      </motion.main>
    </div>
  );
}
