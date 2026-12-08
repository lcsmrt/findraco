import { readFileSync } from "node:fs";
import path from "node:path";
import { describe, expect, it } from "vitest";
import { ROLES, TYPE_SCALE } from "./typeScale";

const css = readFileSync(path.resolve(__dirname, "../../index.css"), "utf-8");

const SPEC: Record<string, [number, number, number]> = {
  display: [48, 48, 400],
  headline: [32, 36, 400],
  title: [24, 28, 400],
  stat: [24, 24, 400],
  label: [15, 20, 700],
  body: [16, 24, 400],
  secondary: [14, 20, 400],
  caption: [12, 16, 400],
  tab: [13, 16, 700],
  option: [18, 24, 800],
};

describe("type scale", () => {
  it("defines size, line height and weight per role as the spec lists", () => {
    expect([...ROLES].sort()).toEqual(Object.keys(SPEC).sort());
    for (const [role, [size, leading, weight]] of Object.entries(SPEC)) {
      const spec = TYPE_SCALE[role as keyof typeof TYPE_SCALE];
      expect([spec.size, spec.leading, spec.weight], `${role} in typeScale.ts`).toEqual([size, leading, weight]);
      expect(css, `${role} size in index.css`).toContain(`--text-${role}: ${size}px;`);
      expect(css, `${role} line height in index.css`).toContain(`--text-${role}--line-height: ${leading}px;`);
      expect(css, `${role} weight in index.css`).toContain(`--text-${role}--font-weight: ${weight};`);
    }
  });

  it("pixel font has ligatures and synthetic bold off and loads only weight 400", () => {
    const utility = css.slice(css.indexOf("@utility font-pixel"));
    expect(utility).toContain("font-variant-ligatures: none;");
    expect(utility).toContain("font-synthesis: none;");
    expect(css.match(/@import "@fontsource\/pixelify-sans\/[^"]+"/g)).toEqual(['@import "@fontsource/pixelify-sans/400.css"']);
    for (const spec of Object.values(TYPE_SCALE).filter((role) => role.family === "pixel")) {
      expect(spec.weight).toBe(400);
      expect(spec.size).toBeGreaterThanOrEqual(24);
    }
  });
});
