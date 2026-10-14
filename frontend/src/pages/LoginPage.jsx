import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { login, saveSession } from "../api/client.js";
import AppShell from "../components/AppShell.jsx";
import { Button } from "../components/ui/button.jsx";
import { useLanguage } from "../i18n/LanguageContext.jsx";

export default function LoginPage() {
  const navigate = useNavigate();
  const { t, error: errorText } = useLanguage();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");

  async function onSubmit(event) {
    event.preventDefault();
    setError("");
    try {
      const session = await login(email, password);
      saveSession(session);
      navigate(session.role === "ADMIN" ? "/prices" : "/");
    } catch (caught) {
      setError(caught.message);
    }
  }

  return (
    <AppShell>
      <h1>{t("signIn")}</h1>
      <form onSubmit={onSubmit} className="panel login-card">
        <label>
          {t("email")}
          <input value={email} onChange={(event) => setEmail(event.target.value)} autoComplete="username" />
        </label>
        <label>
          {t("password")}
          <input
            type="password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            autoComplete="current-password"
          />
        </label>
        {error ? <p className="error">{errorText(error)}</p> : null}
        <Button type="submit">{t("signIn")}</Button>
      </form>
    </AppShell>
  );
}
