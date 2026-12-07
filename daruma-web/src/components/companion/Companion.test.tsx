import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { Companion } from "./Companion";
import { spritePath } from "./spritePath";

describe("Companion", () => {
  it("falls back to the normal sprite and lower-cases the mood", () => {
    expect(spritePath("cat", "ORGULHOSO")).toBe("/sprites/cat-orgulhoso.svg");

    render(<Companion animal="dog" mood="feliz" />);
    const image = screen.getByRole("img");
    expect(image.getAttribute("src")).toBe("/sprites/dog-feliz.svg");

    fireEvent.error(image);
    expect(image.getAttribute("src")).toBe("/sprites/dog-normal.svg");

    // The normal sprite failing too must not loop: it stays where it is.
    fireEvent.error(image);
    expect(image.getAttribute("src")).toBe("/sprites/dog-normal.svg");
  });
});
