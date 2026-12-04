import type { ReactNode } from "react";
import type { NightState } from "@/api/dtos";
import { cn } from "@/lib/mergeClasses";

type NightMarkProps = {
  state: NightState;
  className?: string;
};

// Each state is a shape, not a colour: a night left unrecorded or missed is never coded red, and the
// marks read the same without colour. The motif is the doll's eye, painted once a night is kept.
const MARKS: Record<NightState, { tone: string; shape: ReactNode }> = {
  FIZ: {
    tone: "text-accent",
    shape: (
      <>
        <ellipse cx="14" cy="14" rx="11" ry="8" fill="currentColor" opacity="0.18" stroke="currentColor" strokeWidth="2" />
        <circle cx="14" cy="14" r="4.5" fill="currentColor" />
      </>
    ),
  },
  FALHEI: {
    tone: "text-muted-foreground",
    shape: <path d="M3 13 Q14 22 25 13" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" />,
  },
  FOLGA: {
    tone: "text-foreground",
    shape: <path d="M5 18 A9 9 0 0 1 23 18 Z" fill="currentColor" opacity="0.85" />,
  },
  PAUSA: {
    tone: "text-muted-foreground",
    shape: (
      <>
        <rect x="8" y="6" width="4" height="16" rx="1.5" fill="currentColor" />
        <rect x="16" y="6" width="4" height="16" rx="1.5" fill="currentColor" />
      </>
    ),
  },
  SEM_REGISTRO: {
    tone: "text-muted-foreground",
    shape: <ellipse cx="14" cy="14" rx="11" ry="8" fill="none" stroke="currentColor" strokeWidth="2" strokeDasharray="3 3" />,
  },
};

export function NightMark({ state, className }: NightMarkProps) {
  const { tone, shape } = MARKS[state];
  return (
    <svg viewBox="0 0 28 28" aria-hidden="true" className={cn("size-7", tone, className)}>
      {shape}
    </svg>
  );
}
