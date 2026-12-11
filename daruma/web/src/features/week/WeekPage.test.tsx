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
  await screen.findByText("Agenda");
}

describe("WeekPage", () => {
  it("shows the agenda grid, habit progress, suggestions and the last week's summary", async () => {
    await renderWeek();

    const agenda = screen.getByRole("region", { name: "Agenda" });
    const monday = within(agenda).getByRole("button", { name: /seg 30/ });
    expect(monday.textContent).toBe("seg 30Noite ✓Check-in ✓Treino ✓Leitura –");
    expect(within(agenda).getByRole("button", { name: /qua 02/ }).textContent).toBe("qua 02Noite FCheck-in –Treino BLeitura ✓");
    expect(within(agenda).getAllByRole("button")).toHaveLength(7);
    const header = within(agenda).getAllByText("Check-in", { ignore: ".sr-only" })[0];
    expect(header?.className).toContain("whitespace-nowrap");
    expect(within(monday).getByText("Check-in", { selector: ".sr-only" })).toBeTruthy();

    const habits = screen.getByRole("region", { name: "Hábitos da semana" });
    expect(within(habits).getByRole("progressbar", { name: "Sono" }).getAttribute("value")).toBe("1");
    expect(within(habits).getByRole("progressbar", { name: "Sono" }).getAttribute("max")).toBe("5");
    expect(within(habits).getByText("1 / 5")).toBeTruthy();
    expect(within(habits).getByText("1 folga guardada")).toBeTruthy();

    expect(within(screen.getByRole("region", { name: "Sugestões" })).getByText(/rotina B/)).toBeTruthy();

    const summary = screen.getByRole("region", { name: "Semana passada (23/11)" });
    expect(within(summary).queryByText(/Semana de/)).toBeNull();
    expect(within(summary).getByText("Sono: 4 semanas boas seguidas")).toBeTruthy();
    expect(screen.queryByText("Segunda começa uma semana nova.")).toBeNull();
  });

  it("shows no Saúde change in the summary", async () => {
    await renderWeek();

    expect(within(screen.getByRole("region", { name: "Semana passada (23/11)" })).queryByText(/Saúde/)).toBeNull();
  });

  it("titles the current week's summary Semana passada", async () => {
    await renderWeek();

    expect(screen.getByRole("heading", { name: "Semana passada (23/11)" })).toBeTruthy();
    expect(screen.queryByRole("heading", { name: "Resumo da semana fechada" })).toBeNull();
  });

  it("shows a closed week as its summary only", async () => {
    const week = buildWeek();
    await renderWeek({
      ...week,
      start: "2026-11-23",
      current: false,
      suggestions: [],
      habits: week.summary?.habits ?? [],
      summary: week.summary && { ...week.summary, weekStart: "2026-11-23" },
    });

    const summary = screen.getByRole("region", { name: "Resumo da semana fechada" });
    expect(within(summary).getByText("Sono")).toBeTruthy();
    expect(screen.queryByRole("region", { name: "Hábitos da semana" })).toBeNull();
    expect(screen.queryByRole("region", { name: "Sugestões" })).toBeNull();
  });

  it("shows folgas used and earned, never kept, outside the current week", async () => {
    const week = buildWeek();
    await renderWeek({
      ...week,
      start: "2026-11-23",
      current: false,
      suggestions: [],
      habits: [],
      summary: week.summary && {
        ...week.summary,
        weekStart: "2026-11-23",
        habits: [{ habit: "sleep", label: "Sono", name: "Sono", done: 5, target: 5, good: false, folgas: null, folgaUsed: 2, folgaEarned: 1 }],
      },
    });

    const summary = screen.getByRole("region", { name: "Resumo da semana fechada" });
    expect(within(summary).getByText("2 folgas usadas · folga ganha")).toBeTruthy();
    expect(within(summary).queryByText(/guardada/)).toBeNull();
  });

  it("expands and collapses a day's detail", async () => {
    await renderWeek();
    const user = userEvent.setup();
    const agenda = screen.getByRole("region", { name: "Agenda" });
    const monday = within(agenda).getByRole("button", { name: /seg 30/ });

    expect(monday.getAttribute("aria-expanded")).toBe("false");
    expect(within(agenda).queryByText("acordou 06:42 · alvo 06:30 · 12 min depois")).toBeNull();

    await user.click(monday);
    expect(monday.getAttribute("aria-expanded")).toBe("true");
    expect(within(agenda).getByText("rotina A")).toBeTruthy();
    expect(within(agenda).getByText("noite: 3/3 · boa")).toBeTruthy();
    expect(within(agenda).getByText("acordou 06:42 · alvo 06:30 · 12 min depois")).toBeTruthy();

    await user.click(monday);
    expect(monday.getAttribute("aria-expanded")).toBe("false");
    expect(within(agenda).queryByText("acordou 06:42 · alvo 06:30 · 12 min depois")).toBeNull();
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
