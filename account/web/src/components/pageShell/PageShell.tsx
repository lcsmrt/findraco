import type { ReactNode } from "react";

type PageShellProps = {
  children: ReactNode;
};

/** Every page of the account: one card, centred, on the neutral background. */
export function PageShell({ children }: PageShellProps) {
  return <main className="flex min-h-svh items-center justify-center p-4 sm:p-8">{children}</main>;
}
