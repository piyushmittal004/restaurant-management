import { BrowserRouter } from "react-router-dom";
import { Toaster } from "./components/ui/sonner.jsx";
import { LanguageProvider } from "./i18n/LanguageContext.jsx";
import AppRoutes from "./routes/AppRoutes.jsx";

export default function App() {
  return (
    <BrowserRouter>
      <LanguageProvider>
        <AppRoutes />
        <Toaster />
      </LanguageProvider>
    </BrowserRouter>
  );
}
