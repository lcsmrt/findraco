import { i18n } from "@/i18n/i18n";
import { describe, expect, it } from "vitest";
import type { ImportAction } from "@/api/dtos";
import { importCounts } from "./importCounts";

function rows(...actions: ImportAction[]) {
  return actions.map((action) => ({ action }));
}

function control(...actions: ImportAction[]) {
  return i18n.t("imports.importReviewView.commit", importCounts(rows(...actions)));
}

describe("importCounts", () => {
  it("counts new rows as N, matched rows as M and the rest apart", () => {
    const counts = importCounts(rows("IMPORT", "IMPORT", "LINK", "IGNORE", "ALREADY_IMPORTED", "ALREADY_IMPORTED"));

    expect(counts).toEqual({ toAdd: 2, toConfirm: 1, toIgnore: 3, canCommit: true });
  });

  it("disables the commit when nothing is importable", () => {
    const counts = importCounts(rows("ALREADY_IMPORTED", "ALREADY_IMPORTED", "IGNORE"));

    expect(counts).toEqual({ toAdd: 0, toConfirm: 0, toIgnore: 3, canCommit: false });
  });

  it("words the confirm control by what happens", async () => {
    expect(control("IMPORT", "IMPORT", "LINK")).toBe("Add 2 · confirm 1");
    expect(control("IMPORT", "LINK", "IGNORE", "ALREADY_IMPORTED")).toBe("Add 1 · confirm 1 · ignore 2");
    expect(control("LINK")).toBe("Add 0 · confirm 1");

    await i18n.changeLanguage("pt-BR");
    try {
      expect(control("IMPORT", "IMPORT", "LINK")).toBe("Adicionar 2 · confirmar 1");
      expect(control("IMPORT", "LINK", "IGNORE")).toBe("Adicionar 1 · confirmar 1 · ignorar 1");
    } finally {
      await i18n.changeLanguage("en");
    }
  });
});
