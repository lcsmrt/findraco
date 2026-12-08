import { render, screen, within } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { Notice } from "./Notice";

/** The icon is decoration, so it is found by the rects its shape draws: the check and the x differ. */
function iconRects(container: HTMLElement): string {
  return Array.from(container.querySelectorAll("svg rect"))
    .map((rect) => rect.getAttribute("x") + "," + rect.getAttribute("y"))
    .join(" ");
}

describe("Notice", () => {
  it("success is a status with a check and error an alert with an x", () => {
    render(
      <>
        <Notice tone="success" title="Noite registrada" detail="Energia 62 → 71." />
        <Notice tone="error" title="Não deu para registrar" />
      </>,
    );
    const success = screen.getByRole("status");
    expect(within(success).getByText("Noite registrada")).toBeTruthy();
    expect(within(success).getByText("Energia 62 → 71.")).toBeTruthy();
    expect(iconRects(success)).toContain("6,2"); // the check's tick

    const failure = screen.getByRole("alert");
    expect(within(failure).getByText("Não deu para registrar")).toBeTruthy();
    expect(iconRects(failure)).toContain("3,3"); // the x's centre
    expect(iconRects(failure)).not.toBe(iconRects(success));
  });
});
