import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { describe, expect, it } from "vitest";
import { NavBar } from "./NavBar";

const TABS = [
  { to: "/", label: "Início" },
  { to: "/ficha", label: "Ficha" },
];

describe("NavBar", () => {
  it("is fixed, full width and opaque at the bottom with safe-area padding", () => {
    render(
      <MemoryRouter>
        <NavBar tabs={TABS} activeTo="/ficha" />
      </MemoryRouter>,
    );
    const bar = screen.getByRole("navigation");
    for (const cls of ["fixed", "bottom-0", "inset-x-0", "w-full", "bg-background", "border-border-on-night"]) {
      expect(bar.classList.contains(cls), cls).toBe(true);
    }
    expect(bar.className).toContain("pb-[env(safe-area-inset-bottom)]");

    expect(screen.getByRole("link", { name: "Ficha" }).getAttribute("aria-current")).toBe("page");
    expect(screen.getByRole("link", { name: "Ficha" }).classList.contains("bg-accent")).toBe(true);
    expect(screen.getByRole("link", { name: "Início" }).getAttribute("aria-current")).toBeNull();
  });
});
