import type { ReactNode } from "react";
import { cn } from "@/lib/mergeClasses";

type PanelProps = {
  /** The accessible name of the section, when the panel has a heading. */
  labelledBy?: string;
  className?: string;
  children: ReactNode;
};

/** A parchment panel with a pixel border: where every block of content sits. */
export function Panel({ labelledBy, className, children }: PanelProps) {
  return (
    <section aria-labelledby={labelledBy} className={cn("pixel-panel flex flex-col gap-3 p-4", className)}>
      {children}
    </section>
  );
}
