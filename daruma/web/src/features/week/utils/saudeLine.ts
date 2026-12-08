import { copy } from "@/copy/pt-BR";
import { formatNumber } from "@/lib/numbers";

const MAX = 100;

/** The week's Saúde line: no change says where Saúde stands, a change says where it went. */
export function saudeLine(change: number | null | undefined, after: number | null | undefined): string | null {
  if (change == null) return null;
  const text = copy.week.summary;
  if (change === 0) return after != null && after >= MAX ? text.saudeMax : text.saudeSame(after);
  return text.saude(`${change > 0 ? "+" : "−"}${formatNumber(Math.abs(change))}`, after);
}
