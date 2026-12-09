import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { describe, expect, it } from "vitest";
import { EmptyState } from "./EmptyState";

describe("EmptyState", () => {
  it("shows the sentence and the next-step link", () => {
    render(
      <MemoryRouter>
        <EmptyState message="Nenhuma noite registrada ainda." action={{ to: "/noite", label: "Registrar a noite" }} />
      </MemoryRouter>,
    );
    const sentence = screen.getByText("Nenhuma noite registrada ainda.");
    expect(sentence.classList.contains("text-secondary")).toBe(true);
    expect(screen.getByRole("link", { name: "Registrar a noite" }).getAttribute("href")).toBe("/noite");
  });
});
