import { describe, expect, it } from "vitest";
import { buildCharacter } from "@/test/characterFixture";
import { dayMonth, deadlineLabel, focusLabel, openNightGroups, registeredResult, weekdayDay } from "./nightLabels";

describe("night labels", () => {
  it("writes a night as dd/mm (DARUMA-02 AC 4)", () => {
    expect(dayMonth("2026-12-02")).toBe("02/12");
  });

  it("writes a night as weekday and day, as the spec's open-nights example does (DARUMA-02 AC 5b)", () => {
    expect(weekdayDay("2026-12-11")).toBe("sex 11");
    expect(weekdayDay("2026-12-12")).toBe("sáb 12");
  });

  it("writes the deadline as the spec's example does, without moving it to the device's zone (DARUMA-02 AC 5b)", () => {
    expect(deadlineLabel("2026-12-14T23:59:00-03:00")).toBe("seg 14/12 23h59");
    expect(deadlineLabel("2026-12-14T23:59:00+09:00")).toBe("seg 14/12 23h59");
  });

  it("joins the habit with the label of its area (DARUMA-02 AC 1)", () => {
    const { focus, areas } = buildCharacter();

    expect(focusLabel(focus, areas)).toBe("sono · Corpo");
  });

  it("reads a night without a fact, and one whose folga was removed, as not registered (DARUMA-02 AC 5)", () => {
    expect(registeredResult(buildCharacter({ defaultNightResult: null }))).toBeNull();
    expect(registeredResult(buildCharacter({ defaultNightResult: "REMOVIDA" }))).toBeNull();
    expect(registeredResult(buildCharacter({ defaultNightResult: "FIZ" }))).toBe("FIZ");
  });

  it("groups the open nights by the deadline they share (DARUMA-02 AC 5b)", () => {
    const groups = openNightGroups([
      { night: "2026-12-11", deadline: "2026-12-14T23:59:00-03:00" },
      { night: "2026-12-12", deadline: "2026-12-14T23:59:00-03:00" },
      { night: "2026-12-07", deadline: "2026-12-07T23:59:00-03:00" },
    ]);

    expect(groups).toEqual([
      { nights: "sex 11, sáb 12", deadline: "seg 14/12 23h59" },
      { nights: "seg 07", deadline: "seg 07/12 23h59" },
    ]);
  });
});
