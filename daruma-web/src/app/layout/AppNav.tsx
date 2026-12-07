import { NavLink } from "react-router-dom";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { cn } from "@/lib/mergeClasses";
import { PATHS } from "../routing/paths";

function navClass({ isActive }: { isActive: boolean }) {
  return cn(
    "flex min-h-12 flex-1 items-center justify-center px-2 text-center",
    isActive ? "bg-accent text-accent-foreground" : "text-card-foreground",
  );
}

const LINKS = [
  { to: PATHS.home, label: copy.app.nav.home, end: true },
  { to: PATHS.sheet, label: copy.app.nav.sheet, end: false },
  { to: PATHS.week, label: copy.app.nav.week, end: false },
  { to: PATHS.account, label: copy.app.nav.account, end: false },
];

/** The tabs Início, Ficha and Semana, and the link to Conta. */
export function AppNav() {
  return (
    <nav aria-label={copy.app.nav.label} className="pixel-panel flex">
      {LINKS.map(({ to, label, end }) => (
        <NavLink key={to} to={to} end={end} className={navClass}>
          <Text variant="tab">
            {label}
          </Text>
        </NavLink>
      ))}
    </nav>
  );
}
