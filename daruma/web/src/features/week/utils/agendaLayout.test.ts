import { describe, expect, it } from "vitest";
import { buildAgenda, buildBlock } from "@/test/weekFixture";
import { barSegments, blockTone, hourMarks, placeBlock, timelineHeight, wholeBlockRange } from "./agendaLayout";

const DAY = "2026-12-11";

describe("agendaLayout", () => {
  it("places a block on the 24-hour bar", () => {
    const work = buildBlock("Trabalho", "Trabalho", DAY, 540, 1080);
    const sleep = buildBlock("Sono", "Sono", DAY, 0, 420);
    const late = buildBlock("Leitura", "Leitura", DAY, 1320, 1440);

    const segments = barSegments(buildAgenda([work, sleep, late]));

    expect(segments.map(({ left, width }) => ({ left, width }))).toEqual([
      { left: 37.5, width: 37.5 },
      { left: 0, width: (420 / 1440) * 100 },
      { left: (1320 / 1440) * 100, width: (120 / 1440) * 100 },
    ]);
  });

  it("draws the timeline from 00:00 to 24:00 at a fixed scale", () => {
    const marks = hourMarks();

    expect(marks[0]).toEqual({ label: "00:00", top: 0 });
    expect(marks[24]).toEqual({ label: "24:00", top: 2160 });
    expect(timelineHeight()).toBe(2160);
    expect(placeBlock(buildBlock("Treino", "Treino", DAY, 330, 390))).toMatchObject({ top: 495, height: 90 });
  });

  it("gives sleep its own colour, by type or by habit", () => {
    const byType = blockTone(buildBlock("Sono", "Sono", DAY, 0, 420));
    const byHabit = blockTone(buildBlock("Sono", "Outro", DAY, 0, 420, { habit: "sleep" }));

    expect(byType.bar).toBe("bg-sleep");
    expect(byHabit).toEqual(byType);
  });

  it("reads the whole block of a part that crosses midnight", () => {
    const part = buildBlock("Festa", "Lazer", DAY, 1320, 1440, { continuesNext: true, fullStart: "2026-12-11T22:00:00", fullEnd: "2026-12-12T02:00:00" });
    const inside = buildBlock("Trabalho", "Trabalho", DAY, 540, 1080, { fullStart: "2026-12-11T09:00:00", fullEnd: "2026-12-11T18:00:00" });

    expect(wholeBlockRange(part)).toEqual({ start: "sex 22:00", end: "sáb 02:00" });
    expect(wholeBlockRange(inside)).toBeNull();
  });
});
