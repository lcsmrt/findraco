import { render } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { Icon } from "./Icon";
import { ICONS, type IconName } from "./icons";

const NAMES = Object.keys(ICONS) as IconName[];

describe("Icon", () => {
  it("draws each icon as crisp rects on an 8 by 8 grid, hidden unless labelled", () => {
    expect(NAMES.sort()).toEqual(["arrow-left", "check", "chevron-down", "chevron-left", "chevron-right", "x"]);
    for (const name of NAMES) {
      const { container, unmount } = render(<Icon name={name} />);
      const svg = container.querySelector("svg");
      expect(svg?.getAttribute("viewBox"), name).toBe("0 0 8 8");
      expect(svg?.getAttribute("shape-rendering"), name).toBe("crispEdges");
      expect(svg?.getAttribute("aria-hidden"), `${name} is decoration`).toBe("true");
      const rects = [...container.querySelectorAll("svg > *")];
      expect(rects.length, name).toBeGreaterThan(0);
      for (const rect of rects) {
        const [x, y, width, height] = ["x", "y", "width", "height"].map((attribute) => Number(rect.getAttribute(attribute)));
        expect(rect.tagName, name).toBe("rect");
        expect([x, y, width, height].every(Number.isInteger), `${name} on whole cells`).toBe(true);
        expect(x + width <= 8 && y + height <= 8 && x >= 0 && y >= 0, `${name} inside the grid`).toBe(true);
      }
      unmount();
    }
    const { getByRole } = render(<Icon name="check" label="Feito" />);
    expect(getByRole("img", { name: "Feito" }).getAttribute("aria-hidden")).toBeNull();
  });
});
