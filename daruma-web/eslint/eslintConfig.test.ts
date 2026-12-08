import path from "node:path";
import { fileURLToPath } from "node:url";
import { ESLint } from "eslint";
import { beforeAll, describe, expect, it } from "vitest";

const daruma = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const eslint = new ESLint({ cwd: daruma });
const componentPath = "src/components/ConfigProbe.tsx";

// The first call imports the whole plugin stack; ESLint caches the loaded config afterwards.
beforeAll(async () => {
  await eslint.calculateConfigForFile(componentPath);
}, 30_000);

async function spacingMessages(className: string) {
  const [result] = await eslint.lintText(`export const probe = "${className}";\n`, { filePath: componentPath });
  return result.messages.filter((message) => message.message.startsWith("Spacing step off the scale"));
}

describe("spacing scale", () => {
  it("refuses steps outside 0, 1, 2, 3, 4 and 6", async () => {
    for (const className of ["gap-5", "p-1.5", "mb-1.5", "gap-8", "px-12", "-mt-5", "md:space-y-5", "gap-0.5"]) {
      expect(await spacingMessages(className), className).toHaveLength(1);
    }
  });

  it("accepts the steps of the scale and arbitrary safe-area math", async () => {
    for (const className of ["gap-6", "p-4", "gap-0", "px-3", "m-1 gap-2", "gap-x-4", "mx-auto", "min-h-11", "pb-[max(1rem,env(safe-area-inset-bottom))]"]) {
      expect(await spacingMessages(className), className).toHaveLength(0);
    }
  });
});
