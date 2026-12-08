import { describe, expect, it } from "vitest";
import { saudeLine } from "./saudeLine";

describe("saudeLine", () => {
  it("writes no change, already at max and the signed change with the value", () => {
    expect(saudeLine(0, 92)).toBe("Saúde: sem mudança (92/100)");
    expect(saudeLine(0, 100)).toBe("Saúde: sem mudança (já no máximo)");
    expect(saudeLine(3, 100)).toBe("Saúde +3 → 100/100");
    expect(saudeLine(-8, 92)).toBe("Saúde −8 → 92/100");
  });

  it("writes nothing when the week has no Saúde change", () => {
    expect(saudeLine(null, 92)).toBeNull();
  });
});
