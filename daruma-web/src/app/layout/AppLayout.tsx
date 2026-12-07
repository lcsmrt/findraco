import { Outlet } from "react-router-dom";
import { Heading } from "@/components/typography/Heading";
import { copy } from "@/copy/pt-BR";
import { AppNav } from "./AppNav";
import { VersionFooter } from "./VersionFooter";

export function AppLayout() {
  return (
    <div className="mx-auto flex min-h-dvh max-w-md flex-col gap-4 px-4 pt-[max(1rem,env(safe-area-inset-top))] pb-[max(1rem,env(safe-area-inset-bottom))]">
      <header>
        <Heading level={1} variant="title" className="text-accent">
          {copy.app.name}
        </Heading>
      </header>
      <main className="flex-1">
        <Outlet />
      </main>
      <div className="sticky bottom-[max(0.5rem,env(safe-area-inset-bottom))]">
        <AppNav />
      </div>
      <VersionFooter />
    </div>
  );
}
