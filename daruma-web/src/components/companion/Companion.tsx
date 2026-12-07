import type { Animal, Mood } from "@/api/dtos";
import { copy } from "@/copy/pt-BR";
import { spritePath } from "./spritePath";

/** The sprite grid is 40 pixels wide: an integer scale keeps every pixel square. */
const GRID = 40;

type CompanionProps = {
  animal: Animal;
  mood: Mood;
  /** Whole pixels per sprite pixel. */
  scale?: number;
};

export function Companion({ animal, mood, scale = 4 }: CompanionProps) {
  const size = GRID * scale;
  return (
    <img
      src={spritePath(animal, mood)}
      alt={copy.companion.alt(animal, mood)}
      width={size}
      height={size}
      className="[image-rendering:pixelated]"
    />
  );
}
