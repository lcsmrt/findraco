import { copy } from "@/copy/pt-BR";

/** A night's points as Início and Semana write them: "2/3 · boa" or "1/3 · abaixo da meta". */
export function nightPoints(points: number, good: boolean): string {
  return copy.night.points(points, good);
}
