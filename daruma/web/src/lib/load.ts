import { copy } from "@/copy/pt-BR";
import { formatNumber } from "./numbers";

/** A set's load: "62,5 kg", or for a bodyweight lift what was added to the body ("+5 kg", or "peso do corpo" with nothing). */
export function formatLoad(kg: number, bodyweight: boolean): string {
  if (!bodyweight) return copy.chart.kg(formatNumber(kg));
  return kg === 0 ? copy.chart.bodyOnly : copy.chart.aboveBody(formatNumber(kg));
}
