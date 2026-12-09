import { existsSync } from "node:fs";
import { describe, expect, it } from "vitest";
import type { Animal, Mood } from "@/api/dtos";
import { spritePath } from "./spritePath";

const MOODS: Mood[] = ["normal", "cansado", "estressado", "feliz", "orgulhoso", "descansado"];
const ANIMALS: Animal[] = ["cat", "dog"];

describe("spritePath", () => {
  it("picks the sprite of the animal and mood", () => {
    for (const animal of ANIMALS) {
      for (const mood of MOODS) {
        expect(spritePath(animal, mood)).toBe(`/sprites/${animal}-${mood}.svg`);
      }
    }
  });

  it("points at a sprite file that ships with the app", () => {
    for (const animal of ANIMALS) {
      for (const mood of MOODS) {
        expect(existsSync(`public${spritePath(animal, mood)}`)).toBe(true);
      }
    }
  });
});
