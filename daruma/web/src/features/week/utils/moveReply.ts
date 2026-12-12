import type { MovedResponse } from "@/api/dtos";
import { copy } from "@/copy/pt-BR";
import { weekdayShort } from "@/lib/dates";

/** The Daruma's answer to a move: "Treino sáb, então. Combinado." */
export function moveReply(moved: MovedResponse): string {
  const name = moved.habit ? copy.habits.names[moved.habit] : moved.title;
  return copy.week.move.reply(name.charAt(0).toUpperCase() + name.slice(1), weekdayShort(moved.to));
}
