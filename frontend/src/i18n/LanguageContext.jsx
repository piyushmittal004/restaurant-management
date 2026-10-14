import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { messages, translate, translateError } from "./messages.js";

const STORAGE_KEY = "restaurant.language";
const LanguageContext = createContext(null);

function storedLanguage() {
  return localStorage.getItem(STORAGE_KEY) === "hi" ? "hi" : "en";
}

export function LanguageProvider({ children }) {
  const [language, setLanguage] = useState(storedLanguage);

  useEffect(() => {
    localStorage.setItem(STORAGE_KEY, language);
    document.documentElement.lang = language;
    document.title = messages[language].appName;
  }, [language]);

  const value = useMemo(
    () => ({
      language,
      toggle() {
        setLanguage((current) => (current === "en" ? "hi" : "en"));
      },
      t(key, vars) {
        return translate(language, key, vars);
      },
      error(message) {
        return translateError(language, message);
      },
    }),
    [language],
  );

  return <LanguageContext.Provider value={value}>{children}</LanguageContext.Provider>;
}

export function useLanguage() {
  const value = useContext(LanguageContext);
  if (!value) {
    throw new Error("LanguageProvider is missing");
  }
  return value;
}
