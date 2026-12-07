import { useLocation } from "react-router-dom";
import { activeTab } from "@/components/navigation/activeTab";
import { NavBar } from "@/components/navigation/NavBar";
import { copy } from "@/copy/pt-BR";
import { PATHS } from "../routing/paths";

const TABS = [
  { to: PATHS.home, label: copy.app.nav.home },
  { to: PATHS.sheet, label: copy.app.nav.sheet },
  { to: PATHS.week, label: copy.app.nav.week },
  { to: PATHS.account, label: copy.app.nav.account },
];

/** The four tabs, with the one of the open screen (or of its parent) lit. */
export function AppNav() {
  return <NavBar tabs={TABS} activeTo={activeTab(useLocation().pathname)} />;
}
