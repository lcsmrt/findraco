import { describe, expect, it } from "vitest";
import { activeTab } from "./activeTab";

describe("activeTab", () => {
  it("maps child routes to their parent tab", () => {
    expect(activeTab("/noite")).toBe("/");
    expect(activeTab("/checkin")).toBe("/");
    expect(activeTab("/treino")).toBe("/ficha");
    expect(activeTab("/treino/registrar")).toBe("/ficha");
    expect(activeTab("/perfil")).toBe("/conta");
    for (const tab of ["/", "/ficha", "/semana", "/conta"] as const) {
      expect(activeTab(tab)).toBe(tab);
    }
  });
});
