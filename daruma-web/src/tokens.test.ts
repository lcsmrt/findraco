import { readFileSync } from "node:fs";
import path from "node:path";
import { describe, expect, it } from "vitest";

const css = readFileSync(path.resolve(__dirname, "index.css"), "utf-8");

const SEMANTIC_TOKENS = [
  "background",
  "surface",
  "surface-sunken",
  "foreground",
  "foreground-muted",
  "ink",
  "ink-muted",
  "border",
  "border-on-night",
  "ring",
  "action",
  "action-foreground",
  "danger",
  "danger-foreground",
  "accent",
  "accent-foreground",
  "health",
  "energy",
  "habit",
  "good",
  "bad",
];

function blockOf(opener: string): string {
  const start = css.indexOf(opener);
  if (start < 0) throw new Error(`index.css has no ${opener}`);
  const open = css.indexOf("{", start);
  let depth = 0;
  for (let index = open; index < css.length; index += 1) {
    if (css[index] === "{") depth += 1;
    if (css[index] === "}") depth -= 1;
    if (depth === 0) return css.slice(open + 1, index);
  }
  throw new Error(`${opener} is not closed`);
}

function declarations(block: string): Map<string, string> {
  return new Map([...block.matchAll(/(--[\w-]+)\s*:\s*([^;]+);/g)].map((match) => [match[1], match[2].trim()]));
}

const root = declarations(blockOf(":root {"));

function resolve(name: string): string {
  const value = root.get(`--${name}`);
  if (value === undefined) throw new Error(`:root has no --${name}`);
  const reference = value.match(/^var\(--([\w-]+)\)$/);
  return reference ? resolve(reference[1]) : value.toLowerCase();
}

function luminance(hex: string): number {
  const [red, green, blue] = [1, 3, 5].map((offset) => {
    const channel = parseInt(hex.slice(offset, offset + 2), 16) / 255;
    return channel <= 0.03928 ? channel / 12.92 : ((channel + 0.055) / 1.055) ** 2.4;
  });
  return 0.2126 * red + 0.7152 * green + 0.0722 * blue;
}

function contrast(foreground: string, background: string): number {
  const [light, dark] = [luminance(resolve(foreground)), luminance(resolve(background))].sort((a, b) => b - a);
  return (light + 0.05) / (dark + 0.05);
}

describe("design tokens", () => {
  it("defines every semantic colour token with a distinct value", () => {
    const theme = declarations(blockOf("@theme inline"));
    for (const token of SEMANTIC_TOKENS) {
      expect(root.has(`--${token}`), `:root --${token}`).toBe(true);
      expect(theme.get(`--color-${token}`), `@theme --color-${token}`).toBe(`var(--${token})`);
    }
    const values = SEMANTIC_TOKENS.map(resolve);
    expect(new Set(values).size).toBe(SEMANTIC_TOKENS.length);
  });

  it("text tokens reach 4.5:1 and fills 3:1 on their surfaces", () => {
    const text: [string, string][] = [
      ["foreground", "background"],
      ["foreground-muted", "background"],
      ["ink", "surface"],
      ["ink-muted", "surface"],
      ["ink-muted", "surface-sunken"],
      ["danger", "surface"],
      ["good", "surface"],
      ["action-foreground", "action"],
      ["danger-foreground", "danger"],
      ["accent-foreground", "accent"],
    ];
    for (const [foreground, background] of text) {
      expect(contrast(foreground, background), `${foreground} on ${background}`).toBeGreaterThanOrEqual(4.5);
    }
    const fills: [string, string][] = [
      ["health", "surface-sunken"],
      ["energy", "surface-sunken"],
      ["habit", "surface-sunken"],
      ["good", "surface-sunken"],
      ["bad", "surface-sunken"],
      ["accent", "background"],
      ["border-on-night", "background"],
    ];
    for (const [fill, surface] of fills) {
      expect(contrast(fill, surface), `${fill} on ${surface}`).toBeGreaterThanOrEqual(3);
    }
  });

  it("draws pixel borders and the raised shadow from --px in solid border", () => {
    expect(root.get("--px")).toBe("2px");
    for (const utility of ["pixel-border", "pixel-raised", "pixel-pressed"]) {
      const block = blockOf(`@utility ${utility} {`);
      expect(block, utility).toContain("var(--px)");
      expect(block, utility).toContain("var(--border)");
      expect(block, `${utility} has no translucent black`).not.toMatch(/rgb\(\s*0\s+0\s+0/);
    }
    expect(blockOf("@utility pixel-raised {")).toContain("0 calc(2 * var(--px)) 0 0 var(--border)");
  });
});
