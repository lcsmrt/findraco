import { Outlet } from "react-router-dom";
import { Heading } from "@/components/typography/Heading";
import { copy } from "@/copy/pt-BR";
import { VersionFooter } from "./VersionFooter";

export function AuthLayout() {
  return (
    <div className="mx-auto flex min-h-dvh max-w-md flex-col px-4 pt-[max(1.5rem,env(safe-area-inset-top))] pb-[max(1rem,env(safe-area-inset-bottom))]">
      <div className="flex flex-1 flex-col justify-center gap-8">
        <div className="flex flex-col items-center gap-3">
          <img src="/daruma-icon.svg" alt="" className="size-24 rounded-xl" />
          <Heading level={1} variant="display" className="text-accent">
            {copy.app.name}
          </Heading>
        </div>
        <Outlet />
      </div>
      <VersionFooter />
    </div>
  );
}
