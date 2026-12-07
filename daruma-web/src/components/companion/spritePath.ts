import type { Animal, Mood } from "@/api/dtos";

/** Where the sprite of an animal in a mood lives: `/sprites/<animal>-<mood>.svg`. */
export function spritePath(animal: Animal, mood: Mood): string {
  return `/sprites/${animal}-${mood}.svg`;
}
