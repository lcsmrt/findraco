import { useId, type ReactNode } from "react";
import { Heading } from "@/components/typography/Heading";
import { cn } from "@/lib/mergeClasses";

/** The colour of the panel's inset line: gold by default, danger for a failure, good for a success. */
const TONE_CLASS = {
  default: "",
  danger: "[--panel-inset:var(--danger)]",
  success: "[--panel-inset:var(--good)]",
} as const;

type PanelProps = {
  /** The panel's heading; it also names the section. */
  title?: string;
  tone?: keyof typeof TONE_CLASS;
  className?: string;
  children: ReactNode;
};

/** A parchment panel with a pixel border: where every block of content sits. */
export function Panel({ title, tone = "default", className, children }: PanelProps) {
  const titleId = useId();
  return (
    <section
      aria-labelledby={title ? titleId : undefined}
      className={cn("pixel-panel flex flex-col gap-3 p-4", TONE_CLASS[tone], className)}
    >
      {title && (
        <Heading level={2} variant="title" id={titleId}>
          {title}
        </Heading>
      )}
      {children}
    </section>
  );
}
