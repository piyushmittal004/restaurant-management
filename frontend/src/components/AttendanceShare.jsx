import { Copy, MessageCircle } from "lucide-react";
import { toast } from "sonner";
import { whatsAppUrl } from "../attendanceShare.js";
import { useLanguage } from "../i18n/LanguageContext.jsx";

export default function AttendanceShare({ text }) {
  const { t } = useLanguage();
  const ready = Boolean(text);

  function openWhatsApp() {
    window.open(whatsAppUrl(text), "_blank", "noopener,noreferrer");
  }

  async function copy() {
    try {
      await navigator.clipboard.writeText(text);
      toast.success(t("attendanceCopied"));
    } catch {
      toast.error(t("copyFailed"));
    }
  }

  return (
    <div className="row-actions share-actions">
      <button type="button" className="filter" disabled={!ready} onClick={openWhatsApp}>
        <MessageCircle size={18} aria-hidden="true" />
        {t("shareWhatsApp")}
      </button>
      <button type="button" className="filter" disabled={!ready} onClick={copy}>
        <Copy size={18} aria-hidden="true" />
        {t("copySnapshot")}
      </button>
    </div>
  );
}
