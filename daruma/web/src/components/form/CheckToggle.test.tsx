import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { useState } from "react";
import { describe, expect, it } from "vitest";
import { CheckToggle } from "./CheckToggle";

function Harness() {
  const [checked, setChecked] = useState(false);
  return <CheckToggle label="Feita" checked={checked} onChange={setChecked} />;
}

describe("CheckToggle", () => {
  it("toggles aria-pressed on each use", async () => {
    render(<Harness />);
    const toggle = screen.getByRole("button", { name: "Feita" });
    expect(toggle.getAttribute("aria-pressed")).toBe("false");
    await userEvent.click(toggle);
    expect(toggle.getAttribute("aria-pressed")).toBe("true");
    await userEvent.click(toggle);
    expect(toggle.getAttribute("aria-pressed")).toBe("false");
  });
});
