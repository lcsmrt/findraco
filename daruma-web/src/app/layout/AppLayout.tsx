import { Outlet } from "react-router-dom";
import { Heading } from "@/components/typography/Heading";
import { copy } from "@/copy/pt-BR";
import { AppNav } from "./AppNav";
import { VersionFooter } from "./VersionFooter";

export function AppLayout() {
  return (
    <div className="mx-auto flex min-h-dvh max-w-md flex-col px-4 pt-[max(1rem,env(safe-area-inset-top))] pb-[max(1rem,env(safe-area-inset-bottom))]">
      <header className="flex items-center justify-between pb-4">
        <Heading level={1} variant="title" className="text-accent">
          {copy.app.name}
        </Heading>
        <AppNav />
      </header>
      <main className="flex-1">
        <Outlet />
      </main>
      <VersionFooter />
    </div>
  );
}
