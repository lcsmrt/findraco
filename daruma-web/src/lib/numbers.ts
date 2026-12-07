const PLAIN = new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 1 });
const SIGNED = new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 1, signDisplay: "exceptZero" });

/** A number the way the player reads it: "62,5". */
export function formatNumber(value: number): string {
  return PLAIN.format(value);
}

/** A change with its sign: "+3,2", "-1", "0". */
export function formatChange(value: number): string {
  return SIGNED.format(value);
}
