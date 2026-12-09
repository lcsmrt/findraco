import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { Sparkline } from "./Sparkline";
import { trimSeries } from "./trimSeries";

function kg(value: number): string {
  return `${value} kg`;
}

describe("Sparkline", () => {
  it("writes first and last values and starts at the first value", () => {
    const points = trimSeries(["jan", "fev", "mar", "abr"], [null, null, 108, 120]);
    render(<Sparkline label="Evolução da carga de Supino" points={points} format={kg} />);

    expect(screen.getByText("108 kg → 120 kg")).toBeTruthy();
    const chart = screen.getByRole("img", { name: "Evolução da carga de Supino" });
    const columns = Array.from(chart.querySelectorAll("rect"));
    expect(columns).toHaveLength(2);
    expect(columns[0].getAttribute("x")).toBe("0");
    expect(columns[0].querySelector("title")?.textContent).toBe("mar: 108 kg");
    expect(Number(columns[0].getAttribute("height"))).toBeGreaterThan(0);
    expect(Number(columns[1].getAttribute("height"))).toBeGreaterThan(Number(columns[0].getAttribute("height")));
    expect(chart.getAttribute("shape-rendering")).toBe("crispEdges");
  });

  it("shows only the value with fewer than two points", () => {
    const { container } = render(<Sparkline label="Evolução" points={[{ label: "nov", value: 120 }]} format={kg} />);

    expect(screen.getByText("120 kg")).toBeTruthy();
    expect(container.querySelector("svg")).toBeNull();
  });

  it("writes the name before the ends", () => {
    render(<Sparkline name="Vigor" label="Vigor nos últimos 12 meses" points={trimSeries(["jan", "fev"], [50, 52])} format={String} />);

    expect(screen.getByText("Vigor 50 → 52")).toBeTruthy();
  });
});
