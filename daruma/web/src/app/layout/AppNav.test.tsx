import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { Route, Routes } from "react-router-dom";
import { describe, expect, it } from "vitest";
import { renderWithProviders } from "@/test/renderWithProviders";
import { PATHS } from "../routing/paths";
import { AppNav } from "./AppNav";

function renderNav(route: string = PATHS.home) {
  return renderWithProviders(
    <Routes>
      <Route path="*" element={<AppNav />} />
    </Routes>,
    { route },
  );
}

describe("AppNav", () => {
  it("shows the Início, Ficha and Agenda tabs and the Conta link", () => {
    renderNav();

    const links = screen.getAllByRole("link").map((link) => [link.textContent, link.getAttribute("href")]);
    expect(links).toEqual([
      ["Início", "/"],
      ["Ficha", "/ficha"],
      ["Agenda", "/semana"],
      ["Conta", "/conta"],
    ]);
  });

  it("marks the open screen as the current one and follows a tap to another", async () => {
    renderNav(PATHS.sheet);

    expect(screen.getByRole("link", { name: "Ficha" }).getAttribute("aria-current")).toBe("page");
    expect(screen.getByRole("link", { name: "Início" }).getAttribute("aria-current")).toBeNull();

    await userEvent.setup().click(screen.getByRole("link", { name: "Agenda" }));

    expect(screen.getByRole("link", { name: "Agenda" }).getAttribute("aria-current")).toBe("page");
  });
});
