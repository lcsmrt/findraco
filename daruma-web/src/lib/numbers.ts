const PLAIN = new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 1 });
const SIGNED = new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 1, signDisplay: "exceptZero" });

/** A number the way the player reads it: "62,5". */
export function formatNumber(value: number): string {
  return PLAIN.format(value);
}

const RATIO = new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 2 });

/** A ratio to bodyweight: "0,54". */
export function formatRatio(value: number): string {
  return RATIO.format(value);
}

/** A change with its sign: "+3,2", "-1", "0". */
export function formatChange(value: number): string {
  return SIGNED.format(value);
}

/**
 * A number typed on a pt-BR keyboard: comma or dot as the decimal mark.
 * @returns The number, or NaN when the text is empty or not a finite number.
 */
export function parseDecimal(text: string): number {
  const normalized = text.trim().replace(",", ".");
  if (normalized === "") return NaN;
  const value = Number(normalized);
  return Number.isFinite(value) ? value : NaN;
}
