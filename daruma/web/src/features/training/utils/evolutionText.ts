import type { EvolutionLineResponse, EvolutionViewResponse, RepRecordResponse } from "@/api/dtos";
import { copy } from "@/copy/pt-BR";
import { formatNumber } from "@/lib/numbers";
import type { RepFilterValue } from "../components/RepFilter";

/** The set an estimate came from, as told: "30 kg", or for a bodyweight exercise "corpo + 5 kg" / "peso do corpo". */
export function sourceSetText(kg: number, bodyweight: boolean): string {
  const text = copy.evolution.set;
  if (!bodyweight) return text.kg(formatNumber(kg));
  return kg === 0 ? text.body : text.bodyPlus(formatNumber(kg));
}

/** The line's view under the chosen filter. */
export function viewOf(line: EvolutionLineResponse, filter: RepFilterValue): EvolutionViewResponse {
  return filter === "upToTen" ? line.upToTen : line.all;
}

/** The day of a line's newest record; records are never empty for a line with sets. */
export function latestRecordDay(records: RepRecordResponse[]): string {
  return records.reduce((latest, record) => (record.day > latest ? record.day : latest), records[0]?.day ?? "");
}
