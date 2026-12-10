import { describe, expect, it } from "vitest";
import { copy } from "@/copy/pt-BR";
import type { SeriesPoint } from "@/api/dtos";
import { seriesView } from "./seriesView";

const MONTHS = [
  "2026-01", "2026-02", "2026-03", "2026-04", "2026-05", "2026-06",
  "2026-07", "2026-08", "2026-09", "2026-10", "2026-11", "2026-12",
];

function sparse(entries: Record<number, SeriesPoint>): (SeriesPoint | null)[] {
  return MONTHS.map((_, index) => entries[index] ?? null);
}

describe("seriesView", () => {
  it("fewer than three months read as text", () => {
    const two = seriesView(MONTHS, sparse({ 10: { position: 36, name: "Praticante II" }, 11: { position: 51, name: "Intermediário IV" } }));
    expect(two.kind).toBe("text");
    if (two.kind === "text") expect(copy.sheet.chart.text(two.points)).toBe("nov Praticante II → dez Intermediário IV");

    const one = seriesView(MONTHS, sparse({ 11: { position: 36, name: "Praticante II" } }));
    expect(one.kind).toBe("text");
    if (one.kind === "text") expect(copy.sheet.chart.text(one.points)).toBe("dez Praticante II");
  });

  it("the same division in every month reads stable", () => {
    const stable = seriesView(MONTHS, sparse({ 10: { position: 36, name: "Praticante II" }, 11: { position: 38, name: "Praticante II" } }));
    expect(stable).toEqual({ kind: "stable", name: "Praticante II", since: "nov" });
    expect(seriesView(MONTHS, sparse({}))).toEqual({ kind: "none" });
  });

  it("each column keeps its month's slot and its position as height", () => {
    const view = seriesView(
      MONTHS,
      sparse({ 9: { position: 68.4, name: "Experiente IV" }, 10: { position: 70, name: "Experiente III" }, 11: { position: 71.8, name: "Experiente III" } }),
    );
    expect(view.kind).toBe("chart");
    if (view.kind === "chart") {
      expect(view.columns.map((column) => [column.slot, column.height])).toEqual([[9, 68.4], [10, 70], [11, 71.8]]);
    }
  });
});
