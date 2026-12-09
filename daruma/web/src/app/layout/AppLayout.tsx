import { Outlet, useLocation } from "react-router-dom";
import { PageHeader } from "@/components/navigation/PageHeader";
import { screenHeader } from "../routing/screenHeader";
import { AppNav } from "./AppNav";

export function AppLayout() {
  const { title, back } = screenHeader(useLocation().pathname);
  return (
    <div className="mx-auto flex min-h-dvh max-w-md flex-col gap-4 px-4 pt-[max(1rem,env(safe-area-inset-top))]">
      <PageHeader title={title} back={back} />
      <main className="flex-1 pb-[calc(5rem+env(safe-area-inset-bottom))]">
        <Outlet />
      </main>
      <AppNav />
    </div>
  );
}
