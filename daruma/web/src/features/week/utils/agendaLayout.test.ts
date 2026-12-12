import { describe, expect, it } from "vitest";
import { buildAgenda, buildBlock } from "@/test/weekFixture";
import { hourMarks, placeBlock, timelineHeight, timelineRange } from "./agendaLayout";

const DAY = "2026-12-11";

describe("agendaLayout", () => {
  it("keeps the timeline on the awake window when every block is inside it", () => {
    const agenda = buildAgenda([buildBlock("Trabalho", "Trabalho", DAY, 540, 1080)]);

    expect(timelineRange(agenda)).toEqual({ from: 420, to: 1440 });
    expect(placeBlock(agenda.blocks[0], agenda)).toMatchObject({ top: 180, height: 810 });
  });

  it("stretches the timeline to show blocks before and after the awake window", () => {
    const early = buildBlock("Treino A", "Treino", DAY, 330, 390, { done: true });
    const late = buildBlock("Leitura", "Leitura", DAY, 1455, 1485, { done: true });
    const agenda = buildAgenda([early, late]);

    expect(timelineRange(agenda)).toEqual({ from: 330, to: 1485 });
    expect(placeBlock(early, agenda)).toMatchObject({ top: 0, height: 90 });
    expect(placeBlock(late, agenda)).toMatchObject({ top: 1687.5, height: 45 });
    expect(timelineHeight(agenda)).toBe(1732.5);
    expect(hourMarks(agenda)[0]).toEqual({ label: "06:00", top: 45 });
  });
});
