import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { Route, Routes } from "react-router-dom";
import { describe, expect, it } from "vitest";
import { weekHandlers } from "@/api/services/week.handlers";
import { PATHS } from "@/app/routing/paths";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { buildWeek } from "@/test/weekFixture";
import { WeekPage } from "./WeekPage";

async function renderWeek(week = buildWeek(), route: string = PATHS.week) {
  server.use(weekHandlers.get(week));
  renderWithProviders(
    <Routes>
      <Route path={PATHS.week} element={<WeekPage />} />
    </Routes>,
    { route },
  );
  await screen.findByRole("region", { name: "Agenda" });
}

describe("WeekPage", () => {
  it("shows agenda, habit progress, suggestions and summary", async () => {
    await renderWeek();

    const agenda = screen.getByRole("region", { name: "Agenda" });
    expect(within(agenda).getAllByRole("listitem")).toHaveLength(7);
    expect(
      within(agenda).getByText("rotina A · acordar 06:30 · noite: 3 pontos · 12 min depois do alvo · check-in · 1 treino"),
    ).toBeTruthy();
    expect(within(agenda).getByText("acordar 06:30 · registro antigo: falhei")).toBeTruthy();
    expect(within(agenda).getByText("rotina B · 25 páginas · folga de sono")).toBeTruthy();
    expect(within(agenda).getAllByText("nada planejado")).toHaveLength(4);

    const habits = screen.getByRole("region", { name: "Hábitos da semana" });
    expect(within(habits).getByRole("progressbar", { name: "Sono" }).getAttribute("value")).toBe("1");
    expect(within(habits).getByRole("progressbar", { name: "Sono" }).getAttribute("max")).toBe("5");
    expect(within(habits).getByText("1 / 5")).toBeTruthy();

    expect(within(screen.getByRole("region", { name: "Sugestões" })).getByText(/rotina B/)).toBeTruthy();

    const summary = screen.getByRole("region", { name: "Resumo da semana fechada" });
    expect(within(summary).getByText("Semana de 23/11")).toBeTruthy();
    expect(within(summary).getByText("Saúde +5")).toBeTruthy();
    expect(within(summary).getByText("Sono: 4 semanas boas seguidas")).toBeTruthy();
    expect(screen.queryByText("Segunda começa uma semana nova.")).toBeNull();
  });

  it("leads with the ending week on Sunday", async () => {
    const week = buildWeek();
    await renderWeek({
      ...week,
      isSunday: true,
      sundayNote: "Segunda começa uma semana nova.",
      summary: week.summary && { ...week.summary, closed: false, weekStart: "2026-11-30" },
    });

    const summary = screen.getByRole("region", { name: "Resumo da semana que termina" });
    expect(screen.getByText("Segunda começa uma semana nova.")).toBeTruthy();
    const regions = screen.getAllByRole("region").map((region) => region.getAttribute("aria-labelledby"));
    expect(regions[0]).toBe(summary.getAttribute("aria-labelledby"));
  });

  it("opens the previous and the next week from the arrows", async () => {
    await renderWeek();
    const requests = recordRequests();
    server.use(weekHandlers.get(buildWeek({ start: "2026-11-23" })));

    expect(screen.getByRole("heading", { name: "30/11 a 06/12" })).toBeTruthy();
    expect(screen.getByRole("link", { name: "Próxima semana" }).getAttribute("href")).toBe("/semana?start=2026-12-07");
    await userEvent.setup().click(screen.getByRole("link", { name: "Semana anterior" }));

    expect(await screen.findByRole("heading", { name: "23/11 a 29/11" })).toBeTruthy();
    expect(new URL(requests[0].url).searchParams.get("start")).toBe("2026-11-23");
  });

  it("offers a retry when Semana cannot be loaded", async () => {
    server.use(weekHandlers.getUnreachable());
    renderWithProviders(<WeekPage />);

    expect((await screen.findByRole("alert")).textContent).toBe("Não deu para carregar. Verifique a conexão.");
  });
});
