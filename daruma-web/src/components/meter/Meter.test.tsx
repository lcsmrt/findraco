import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { Meter } from "./Meter";

function fill(name: string): string {
  return screen.getByRole("progressbar", { name }).className;
}

describe("Meter", () => {
  it("fills with its tone and turns good when a habit reaches its target", () => {
    render(
      <>
        <Meter label="Energia" caption="62" value={62} tone="energy" />
        <Meter label="Saúde" caption="80" value={80} tone="health" />
        <Meter label="Fadiga" caption="40" value={40} tone="bad" />
        <Meter label="Treino" caption="2 de 3" value={2} max={3} tone="habit" />
        <Meter label="Leitura" caption="3 de 3" value={3} max={3} tone="habit" />
      </>,
    );

    expect(fill("Energia")).toContain("[&::-webkit-progress-value]:bg-energy");
    expect(fill("Saúde")).toContain("[&::-webkit-progress-value]:bg-health");
    expect(fill("Fadiga")).toContain("[&::-webkit-progress-value]:bg-bad");
    expect(fill("Treino")).toContain("[&::-webkit-progress-value]:bg-habit");
    expect(fill("Treino")).not.toContain("bg-good");
    expect(fill("Leitura")).toContain("[&::-webkit-progress-value]:bg-good");
    expect(fill("Leitura")).not.toContain("bg-habit");
    expect(fill("Energia")).toContain("[&::-webkit-progress-bar]:bg-surface-sunken");
  });
});
