import { describe, expect, it } from "vitest";
import { dayMonth, weekdayDay } from "./dates";

describe("dates", () => {
  it("writes a day as dd/mm", () => {
    expect(dayMonth("2026-12-02")).toBe("02/12");
  });

  it("writes a day as weekday and day, read from the API's text and not shifted by the device's zone", () => {
    expect(weekdayDay("2026-12-11")).toBe("sex 11");
    expect(weekdayDay("2026-12-12")).toBe("sáb 12");
  });
});
