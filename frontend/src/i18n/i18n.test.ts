import { readFileSync } from "node:fs";
import { join } from "node:path";
import { afterEach, describe, expect, it } from "vitest";
import { i18n } from "./i18n";

describe("the unit test setup", () => {
  it("starts the tests in English", () => {
    expect(i18n.language).toBe("en");
    expect(i18n.t("common.cancel")).toBe("Cancel");

    // Storybook runs the stories as tests: its preview must start in English too.
    const preview = readFileSync(join(process.cwd(), ".storybook/preview.tsx"), "utf-8");
    expect(preview).toContain('initI18n("en")');
    expect(preview).toContain('initialGlobals: { locale: "en" }');
  });
});

describe("counts in texts", () => {
  afterEach(async () => {
    await i18n.changeLanguage("en");
  });

  it("uses the singular for one and the plural otherwise in both languages", async () => {
    expect(i18n.t("imports.importPageView.touched", { count: 1 })).toBe("1 row changed");
    expect(i18n.t("imports.importPageView.touched", { count: 3 })).toBe("3 rows changed");

    await i18n.changeLanguage("pt-BR");

    expect(i18n.t("imports.importPageView.touched", { count: 1 })).toBe("1 linha alterada");
    expect(i18n.t("imports.importPageView.touched", { count: 3 })).toBe("3 linhas alteradas");
  });

  it("counts the rows of an import result one by one", async () => {
    const counts = { created: 2, linked: 1, ignored: 0 };

    expect(i18n.t("imports.importPageView.result", counts)).toBe("2 created · 1 linked · 0 ignored");

    await i18n.changeLanguage("pt-BR");

    expect(i18n.t("imports.importPageView.result", counts)).toBe("2 criadas · 1 vinculada · 0 ignorada");
  });
});
