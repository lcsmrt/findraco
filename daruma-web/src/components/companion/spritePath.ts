import type { Animal, Mood } from "@/api/dtos";

/** Where the sprite of an animal in a mood lives: `/sprites/<animal>-<mood>.svg`. The mood may arrive as its enum name (`ORGULHOSO`). */
export function spritePath(animal: Animal, mood: Mood | Uppercase<Mood>): string {
  return `/sprites/${animal}-${mood.toLowerCase()}.svg`;
}
