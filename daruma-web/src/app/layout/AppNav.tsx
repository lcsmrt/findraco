import { NavLink } from "react-router-dom";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { cn } from "@/lib/mergeClasses";
import { PATHS } from "../routing/paths";

function navClass({ isActive }: { isActive: boolean }) {
  return cn("flex min-h-11 items-center rounded-lg px-3", isActive ? "bg-muted text-accent" : "text-muted-foreground");
}

export function AppNav() {
  return (
    <nav aria-label={copy.app.nav.label} className="flex gap-1">
      <NavLink to={PATHS.character} end className={navClass}>
        <Text variant="label">{copy.app.nav.character}</Text>
      </NavLink>
      <NavLink to={PATHS.account} className={navClass}>
        <Text variant="label">{copy.app.nav.account}</Text>
      </NavLink>
    </nav>
  );
}
