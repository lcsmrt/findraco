import { render, screen, within } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { describe, expect, it } from "vitest";
import { PageHeader } from "./PageHeader";

describe("PageHeader", () => {
  it("renders the title as h1 and the back link", () => {
    render(
      <MemoryRouter>
        <PageHeader title="Registrar a noite" back={{ to: "/", label: "Início" }} />
      </MemoryRouter>,
    );
    const heading = screen.getByRole("heading", { level: 1, name: "Registrar a noite" });
    expect(heading.classList.contains("text-headline")).toBe(true);

    const back = screen.getByRole("link", { name: "Voltar para Início" });
    expect(back.getAttribute("href")).toBe("/");
    expect(back.querySelector("svg")).not.toBeNull();
    expect(within(back).getByText("Voltar para Início")).toBeTruthy();
  });
});
