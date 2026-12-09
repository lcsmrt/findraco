import { useState } from "react";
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

/** The animal in its mood; a sprite that fails to load is replaced, once, by the normal one. */
export function Companion({ animal, mood, scale = 4 }: CompanionProps) {
  const size = GRID * scale;
  const wanted = spritePath(animal, mood);
  const [failed, setFailed] = useState<string | null>(null);
  const src = failed === wanted ? spritePath(animal, "normal") : wanted;
  return (
    <img
      src={src}
      alt={copy.companion.alt(animal, mood)}
      width={size}
      height={size}
      onError={() => setFailed(wanted)}
      className="[image-rendering:pixelated]"
    />
  );
}
