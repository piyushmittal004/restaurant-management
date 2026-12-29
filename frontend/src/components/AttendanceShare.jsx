import { Copy, Download, MessageCircle } from "lucide-react";
import { useEffect, useRef, useState } from "react";
import { toast } from "sonner";
import { useLanguage } from "../i18n/LanguageContext.jsx";

function PhotoDialog({ photo, onClose }) {
  const { t } = useLanguage();
  const dialog = useRef(null);
  const [status, setStatus] = useState("");

  useEffect(() => {
    const node = dialog.current;
    node.showModal();
    return () => node.close();
  }, []);

  async function copyPhoto() {
    try {
      await navigator.clipboard.write([new ClipboardItem({ "image/png": photo.file })]);
      setStatus(t("photoCopied"));
    } catch {
      setStatus(t("copyFailed"));
    }
  }

  return (
    <dialog
      ref={dialog}
      className="share-dialog"
      aria-labelledby="share-dialog-title"
      onCancel={onClose}
      onKeyDown={(event) => {
        if (event.key === "Escape") {
          onClose();
        }
      }}
    >
      <h2 id="share-dialog-title">{t("attendancePhoto")}</h2>
      <p className="hint">{t("attendancePhotoHint")}</p>
      <img src={photo.url} alt={t("attendancePhoto")} />
      <div className="row-actions">
        <button type="button" className="filter" onClick={copyPhoto}>
          <Copy size={18} aria-hidden="true" />
          {t("copyPhoto")}
        </button>
        <a className="filter" href={photo.url} download={photo.file.name}>
          <Download size={18} aria-hidden="true" />
          {t("downloadPhoto")}
        </a>
        <a className="filter" href="https://web.whatsapp.com/" target="_blank" rel="noopener noreferrer">
          <MessageCircle size={18} aria-hidden="true" />
          {t("openWhatsApp")}
        </a>
        <button type="button" className="linkish" onClick={onClose}>
          {t("close")}
        </button>
      </div>
      {status ? <p className="hint" role="status">{status}</p> : null}
    </dialog>
  );
}

export default function AttendanceShare({ text, makePhoto }) {
  const { t } = useLanguage();
  const [photo, setPhoto] = useState(null);
  const ready = Boolean(text);

  useEffect(() => {
    if (!photo) {
      return undefined;
    }
    return () => URL.revokeObjectURL(photo.url);
  }, [photo]);

  function showPhoto(file) {
    setPhoto({ file, url: URL.createObjectURL(file) });
  }

  async function sharePhoto() {
    let file;
    try {
      file = makePhoto();
    } catch {
      toast.error(t("photoFailed"));
      return;
    }
    if (!navigator.canShare?.({ files: [file] })) {
      showPhoto(file);
      return;
    }
    try {
      await navigator.share({ files: [file] });
    } catch (caught) {
      if (caught?.name !== "AbortError") {
        showPhoto(file);
      }
    }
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
      <button type="button" className="filter" disabled={!ready} onClick={sharePhoto}>
        <MessageCircle size={18} aria-hidden="true" />
        {t("shareWhatsApp")}
      </button>
      <button type="button" className="filter" disabled={!ready} onClick={copy}>
        <Copy size={18} aria-hidden="true" />
        {t("copySnapshot")}
      </button>
      {photo ? <PhotoDialog photo={photo} onClose={() => setPhoto(null)} /> : null}
    </div>
  );
}
