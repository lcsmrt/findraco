import { describe, expect, it } from "vitest";
import { dayMonth, fullDate, monthName, shiftDays, weekdayDay, weekdayDayMonth } from "./dates";

describe("dates", () => {
  it("writes a day as dd/mm", () => {
    expect(dayMonth("2026-12-02")).toBe("02/12");
  });

  it("writes a day as weekday and day, read from the API's text and not shifted by the device's zone", () => {
    expect(weekdayDay("2026-12-11")).toBe("sex 11");
    expect(weekdayDay("2026-12-12")).toBe("sáb 12");
  });
});

describe("dates, weekday and date", () => {
  it("writes a day as weekday and dd/mm", () => {
    expect(weekdayDayMonth("2026-12-06")).toBe("dom 06/12");
    expect(weekdayDayMonth("2026-12-07")).toBe("seg 07/12");
  });
});

describe("dates, long forms", () => {
  it("writes a day with its year", () => {
    expect(fullDate("2026-03-09")).toBe("09/03/2026");
  });

  it("names a month from its year-month text", () => {
    expect(monthName("2026-12")).toBe("dez");
    expect(monthName("2026-01")).toBe("jan");
  });
});

describe("dates, steps", () => {
  it("steps a day by a week across a month and a year end", () => {
    expect(shiftDays("2026-12-28", 7)).toBe("2027-01-04");
    expect(shiftDays("2026-03-02", -7)).toBe("2026-02-23");
  });
});
