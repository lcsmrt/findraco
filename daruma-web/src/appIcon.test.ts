import { readFileSync } from "node:fs";
import path from "node:path";
import { describe, expect, it } from "vitest";

const root = path.resolve(__dirname, "..");
function read(file: string): string {
  return readFileSync(path.join(root, file), "utf-8");
}

/** The value of `--background` in index.css, following its one `var(--pal-*)` step. */
function backgroundToken(): string {
  const css = read("src/index.css");
  const pal = /--background:\s*var\((--pal-[a-z-]+)\)/.exec(css)?.[1] ?? "";
  const value = new RegExp(`${pal}:\\s*(#[0-9a-fA-F]{6})`).exec(css)?.[1];
  return (value ?? "").toLowerCase();
}

describe("app icon", () => {
  it("is 32 by 32 rects on the background colour and the theme colour matches", () => {
    const background = backgroundToken();
    expect(background).toMatch(/^#[0-9a-f]{6}$/);

    const svg = read("public/daruma-icon.svg");
    expect(svg).toContain("viewBox='0 0 32 32'");
    const shapes = [...svg.matchAll(/<(\w+)[\s>]/g)].map((match) => match[1]).filter((tag) => tag !== "svg");
    expect(shapes.length).toBeGreaterThan(1);
    expect(new Set(shapes)).toEqual(new Set(["rect"]));
    expect(svg).toContain(`<rect width='32' height='32' fill='${background}'/>`);

    const vite = read("vite.config.ts");
    expect(vite).toContain(`const BACKGROUND = "${background}"`);
    expect(vite).toContain("background_color: BACKGROUND");
    expect(vite).toContain("theme_color: BACKGROUND");
    expect(read("pwa-assets.config.ts")).toContain(`background: "${background}"`);
    expect(read("index.html")).toContain(`<meta name="theme-color" content="${background}" />`);
  });
});
