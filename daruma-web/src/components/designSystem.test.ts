import { readdirSync } from "node:fs";
import path from "node:path";
import { describe, expect, it } from "vitest";

const COMPONENTS_DIR = path.resolve(__dirname);

// Components that still have no story, until T12 gives each one and empties this list.
const WITHOUT_STORY = [
  "button/Button.tsx",
  "button/LinkButton.tsx",
  "chart/AreaChart.tsx",
  "companion/Companion.tsx",
  "feedback/LoadStates.tsx",
  "form/FormField.tsx",
  "form/RatingField.tsx",
  "form/SelectField.tsx",
  "form/YesNoField.tsx",
  "habits/HabitList.tsx",
  "meter/Meter.tsx",
  "panel/Panel.tsx",
];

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
    const missing = all.filter((file) => !withStory(file) && !WITHOUT_STORY.includes(file));
    expect(missing).toEqual([]);
  });

  it("the allowlist only names components that exist and still lack a story", () => {
    const stale = WITHOUT_STORY.filter((file) => !all.includes(file) || withStory(file));
    expect(stale).toEqual([]);
  });
});
