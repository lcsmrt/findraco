import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { Heading } from "./Heading";
import { Text } from "./Text";
import { ROLES, TYPE_SCALE } from "./typeScale";

describe("Text", () => {
  it("uses the pixel font only for display, headline, title and stat", () => {
    for (const role of ROLES) {
      render(<Text variant={role}>{role}</Text>);
      const usesPixel = screen.getByText(role).classList.contains("font-pixel");
      expect(usesPixel, role).toBe(["display", "headline", "title", "stat"].includes(role));
      expect(usesPixel, `${role} follows the scale`).toBe(TYPE_SCALE[role].family === "pixel");
    }
  });

  it("numeric adds tabular digits without changing the family", () => {
    render(
      <>
        <Text variant="body" numeric>
          nunito
        </Text>
        <Heading level={2} variant="title" numeric>
          pixel
        </Heading>
      </>,
    );
    const nunito = screen.getByText("nunito").classList;
    expect(nunito.contains("tabular-nums")).toBe(true);
    expect(nunito.contains("font-pixel")).toBe(false);
    const pixel = screen.getByText("pixel").classList;
    expect([pixel.contains("tabular-nums"), pixel.contains("font-pixel")]).toEqual([true, true]);
  });

  it("keeps a role's size when its colour class follows it", () => {
    render(<Text variant="secondary">small</Text>);
    const classes = screen.getByText("small").classList;
    expect([classes.contains("text-secondary"), classes.contains("text-muted")]).toEqual([true, true]);
  });
});
