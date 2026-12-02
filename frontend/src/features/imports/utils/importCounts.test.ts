import { describe, expect, it } from "vitest";
import type { ImportAction } from "@/api/dtos";
import { importCounts } from "./importCounts";

function rows(...actions: ImportAction[]) {
  return actions.map((action) => ({ action }));
}

describe("importCounts", () => {
  it("counts import and link rows as N and the rest as M", () => {
    const counts = importCounts(rows("IMPORT", "IMPORT", "LINK", "IGNORE", "ALREADY_IMPORTED", "ALREADY_IMPORTED"));

    expect(counts).toEqual({ toImport: 3, toIgnore: 3, canCommit: true });
  });

  it("disables the commit when nothing is importable", () => {
    const counts = importCounts(rows("ALREADY_IMPORTED", "ALREADY_IMPORTED", "IGNORE"));

    expect(counts).toEqual({ toImport: 0, toIgnore: 3, canCommit: false });
  });
});
