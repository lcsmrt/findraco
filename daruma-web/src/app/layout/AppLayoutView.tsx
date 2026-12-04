import type { ReactNode } from "react";
import { NavLink } from "react-router-dom";
import { Heading } from "@/components/typography/Heading";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { cn } from "@/lib/mergeClasses";
import { PATHS } from "../routing/paths";

type AppLayoutViewProps = {
  version: string;
  children: ReactNode;
};

function navClass({ isActive }: { isActive: boolean }) {
  return cn("rounded-lg px-3 py-2", isActive ? "bg-muted text-accent" : "text-muted-foreground");
}

export function AppLayoutView({ version, children }: AppLayoutViewProps) {
  return (
    <div className="mx-auto flex min-h-dvh max-w-md flex-col px-4 pt-[max(1rem,env(safe-area-inset-top))] pb-[max(1rem,env(safe-area-inset-bottom))]">
      <header className="flex items-center justify-between pb-4">
        <Heading level={1} variant="title" className="text-accent">
          {copy.app.name}
        </Heading>
        <nav aria-label={copy.app.nav.label} className="flex gap-1">
          <NavLink to={PATHS.character} end className={navClass}>
            <Text variant="label">{copy.app.nav.character}</Text>
          </NavLink>
          <NavLink to={PATHS.account} className={navClass}>
            <Text variant="label">{copy.app.nav.account}</Text>
          </NavLink>
        </nav>
      </header>
      <main className="flex-1">{children}</main>
      <footer className="pt-6 text-center">
        <Text variant="caption">{copy.app.version(version)}</Text>
      </footer>
    </div>
  );
}
