import { describe, expect, it } from "vitest";
import { copy } from "./pt-BR";

describe("copy", () => {
  it("writes 1 página and 1.234 páginas", () => {
    expect(copy.sheet.sabedoria.pages(1)).toBe("1 página");
    expect(copy.sheet.sabedoria.pages(1234)).toBe("1.234 páginas");
    expect(copy.week.day.pages(1)).toBe("1 página");
    expect(copy.week.day.pages(30)).toBe("30 páginas");
    expect(copy.home.today.pages(1234)).toBe("1.234 páginas lidas hoje");
  });
});
