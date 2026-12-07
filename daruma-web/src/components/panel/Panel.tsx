import { useId, type ReactNode } from "react";
import { Heading } from "@/components/typography/Heading";
import { cn } from "@/lib/mergeClasses";

type PanelProps = {
  /** The panel's heading; it also names the section. */
  title?: string;
  className?: string;
  children: ReactNode;
};

/** A parchment panel with a pixel border: where every block of content sits. */
export function Panel({ title, className, children }: PanelProps) {
  const titleId = useId();
  return (
    <section aria-labelledby={title ? titleId : undefined} className={cn("pixel-panel flex flex-col gap-3 p-4", className)}>
      {title && (
        <Heading level={2} variant="title" id={titleId}>
          {title}
        </Heading>
      )}
      {children}
    </section>
  );
}
