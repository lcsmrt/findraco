import { render, screen, within } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { LoadingState } from "./LoadingState";

describe("LoadingState", () => {
  it("shows the blinking normal companion with the loading status", () => {
    render(<LoadingState />);
    const status = screen.getByRole("status");
    expect(within(status).getByText("Abrindo o Daruma…")).toBeTruthy();
    const companion = within(status).getByRole("img");
    expect(companion.getAttribute("src")).toBe("/sprites/cat-normal.svg");
    expect(companion.parentElement?.classList.contains("animate-blink")).toBe(true);
  });
});
