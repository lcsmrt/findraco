import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { App } from "./app/App";
import { initI18n } from "./i18n/i18n";
import { resolveDeviceLanguage } from "./i18n/utils/resolveDeviceLanguage";
import "./index.css";

// The account has no saved language: it follows the device.
initI18n(resolveDeviceLanguage(navigator.languages));

const root = document.getElementById("root");
if (!root) throw new Error("root element not found.");

createRoot(root).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
