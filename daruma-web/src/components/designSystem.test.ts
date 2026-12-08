import { readdirSync, readFileSync } from "node:fs";
import path from "node:path";
import { describe, expect, it } from "vitest";
import { ICONS } from "./icon/icons";
import { ROLES } from "./typography/typeScale";

const COMPONENTS_DIR = path.resolve(__dirname);

function componentFiles(dir: string): string[] {
  return readdirSync(dir, { withFileTypes: true }).flatMap((entry) => {
    const entryPath = path.join(dir, entry.name);
    if (entry.isDirectory()) return componentFiles(entryPath);
    const isComponent = entry.name.endsWith(".tsx") && !/\.(stories|test)\.tsx$/.test(entry.name);
    return isComponent ? [path.relative(COMPONENTS_DIR, entryPath).split(path.sep).join("/")] : [];
  });
}

function withStory(file: string): boolean {
  const siblings = readdirSync(path.dirname(path.join(COMPONENTS_DIR, file)));
  return siblings.includes(path.basename(file).replace(/\.tsx$/, ".stories.tsx"));
}

describe("design system files", () => {
  const all = componentFiles(COMPONENTS_DIR);

  it("every component under src/components has a sibling story", () => {
    const missing = all.filter((file) => !withStory(file));
    expect(missing).toEqual([]);
  });

  it("the README names every token group, type role and component", () => {
    const readme = readFileSync(path.join(COMPONENTS_DIR, "README.md"), "utf-8");
    const css = readFileSync(path.resolve(COMPONENTS_DIR, "../index.css"), "utf-8");
    const tokens = Array.from(css.matchAll(/--color-([a-z-]+): var\(--/g), (match) => match[1]);
    const components = all.map((file) => path.basename(file, ".tsx"));
    const groups = ["## Colour tokens", "## Type roles", "## Spacing", "## The pixel unit and elevation", "## Icons", "## Components", "## Rules"];

    const named = [
      ...groups,
      ...tokens.map((token) => `\`${token}\``),
      ...ROLES.map((role) => `\`${role}\``),
      ...Object.keys(ICONS).map((icon) => `\`${icon}\``),
      ...components.map((component) => `\`${component}\``),
      "`--px`",
    ];
    expect(tokens.length).toBeGreaterThan(15);
    expect(named.filter((name) => !readme.includes(name))).toEqual([]);
  });
});
