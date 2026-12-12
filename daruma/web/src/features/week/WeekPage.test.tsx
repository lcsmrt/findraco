import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { Route, Routes } from "react-router-dom";
import { describe, expect, it } from "vitest";
import type { MovedResponse } from "@/api/dtos";
import { agendaHandlers } from "@/api/services/agenda.handlers";
import { weekHandlers } from "@/api/services/week.handlers";
import { PATHS } from "@/app/routing/paths";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { buildAgenda, buildBlock, buildWeek, emptyDays, WEEK_START } from "@/test/weekFixture";
import { WeekPage } from "./WeekPage";

async function renderWeek(week = buildWeek(), route: string = PATHS.week) {
  server.use(weekHandlers.get(week));
  renderWithProviders(
    <Routes>
      <Route path={PATHS.week} element={<WeekPage />} />
    </Routes>,
    { route },
  );
  await screen.findByRole("region", { name: "Dias da semana" });
}

function dayRows() {
  return within(screen.getByRole("region", { name: "Dias da semana" })).getAllByRole("button");
}

function dayRow(name: RegExp) {
  return within(screen.getByRole("region", { name: "Dias da semana" })).getByRole("button", { name });
}

describe("WeekPage", () => {
  it("shows the seven days Sunday first with today marked", async () => {
    await renderWeek();

    const rows = dayRows();
    expect(rows.map((row) => row.textContent?.slice(0, 6))).toEqual(["dom 29", "seg 30", "ter 01", "qua 02", "qui 03", "sex 04", "sáb 05"]);
    const today = rows.filter((row) => row.getAttribute("aria-current") === "date");
    expect(today.map((row) => row.textContent)).toEqual([expect.stringMatching(/^qua 02hoje/)]);
  });

  it("shows the free time per day", async () => {
    await renderWeek();

    expect(dayRow(/qua 02/).textContent).toContain("livre 13h20");
    expect(dayRow(/dom 29/).textContent).toContain("livre 24h00");
  });

  it("shows Não cabe when the plan exceeds the day", async () => {
    await renderWeek();

    const friday = dayRow(/sex 04/).textContent;
    expect(friday).toContain("Não cabe: passa 1h00");
    expect(friday).not.toContain("livre");
  });

  it("moves to the next week", async () => {
    await renderWeek();
    const requests = recordRequests();
    server.use(weekHandlers.get(buildWeek({ start: "2026-12-06", current: false, days: emptyDays("2026-12-06") })));

    expect(screen.getByRole("heading", { name: "29/11 a 05/12" })).toBeTruthy();
    expect(screen.getByRole("link", { name: "Próxima semana" }).getAttribute("href")).toBe("/semana?start=2026-12-06");
    await userEvent.setup().click(screen.getByRole("link", { name: "Próxima semana" }));

    expect(await screen.findByRole("heading", { name: "06/12 a 12/12" })).toBeTruthy();
    expect(dayRows().map((row) => row.textContent?.slice(0, 6))).toEqual(["dom 06", "seg 07", "ter 08", "qua 09", "qui 10", "sex 11", "sáb 12"]);
    expect(new URL(requests[0].url).searchParams.get("start")).toBe("2026-12-06");
  });

  it("shows the empty message", async () => {
    await renderWeek(buildWeek({ days: emptyDays(WEEK_START) }));

    expect(screen.getByText("Nada planejado. Peça ao Claude para colocar seu trabalho e seus compromissos.")).toBeTruthy();
  });

  it("shows the load error with retry", async () => {
    server.use(weekHandlers.getUnreachable());
    renderWithProviders(<WeekPage />);

    expect((await screen.findByRole("alert")).textContent).toBe("Não deu para carregar a agenda.");
    server.use(weekHandlers.get(buildWeek()));
    await userEvent.setup().click(screen.getByRole("button", { name: "Tentar de novo" }));

    expect(await screen.findByRole("region", { name: "Dias da semana" })).toBeTruthy();
    expect(screen.queryByRole("alert")).toBeNull();
  });

  it("keeps the week goals", async () => {
    await renderWeek();

    const habits = screen.getByRole("region", { name: "Hábitos da semana" });
    expect(within(habits).getByRole("progressbar", { name: "Sono" }).getAttribute("value")).toBe("1");
    expect(within(habits).getByRole("progressbar", { name: "Sono" }).getAttribute("max")).toBe("5");
    expect(within(habits).getByText("1 / 5")).toBeTruthy();
    expect(within(habits).getByText("1 folga guardada")).toBeTruthy();
    expect(within(screen.getByRole("region", { name: "Sugestões" })).getByText(/rotina B/)).toBeTruthy();
  });

  it("shows the last week's summary titled Semana passada", async () => {
    await renderWeek();

    const summary = screen.getByRole("region", { name: "Semana passada (22/11)" });
    expect(within(summary).queryByText(/Semana de/)).toBeNull();
    expect(within(summary).queryByText(/Saúde/)).toBeNull();
    expect(within(summary).getByText("Sono: 4 semanas boas seguidas")).toBeTruthy();
    expect(screen.queryByRole("heading", { name: "Resumo da semana fechada" })).toBeNull();
    expect(screen.queryByText("Domingo começa uma semana nova.")).toBeNull();
  });

  it("shows a closed week as its summary only", async () => {
    const week = buildWeek();
    await renderWeek({
      ...week,
      start: "2026-11-22",
      current: false,
      suggestions: [],
      habits: week.summary?.habits ?? [],
      summary: week.summary && { ...week.summary, weekStart: "2026-11-22" },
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
      start: "2026-11-22",
      current: false,
      suggestions: [],
      habits: [],
      summary: week.summary && {
        ...week.summary,
        weekStart: "2026-11-22",
        habits: [{ habit: "sleep", label: "Sono", name: "Sono", done: 5, target: 5, good: false, folgas: null, folgaUsed: 2, folgaEarned: 1 }],
      },
    });

    const summary = screen.getByRole("region", { name: "Resumo da semana fechada" });
    expect(within(summary).getByText("2 folgas usadas · folga ganha")).toBeTruthy();
    expect(within(summary).queryByText(/guardada/)).toBeNull();
  });

  it("leads with the ending week on the week's last day", async () => {
    const week = buildWeek();
    await renderWeek({
      ...week,
      isSunday: true,
      sundayNote: "Domingo começa uma semana nova.",
      summary: week.summary && { ...week.summary, closed: false, weekStart: "2026-11-29" },
    });

    const summary = screen.getByRole("region", { name: "Resumo da semana que termina" });
    expect(screen.getByText("Domingo começa uma semana nova.")).toBeTruthy();
    const regions = screen.getAllByRole("region").map((region) => region.getAttribute("aria-labelledby"));
    expect(regions[0]).toBe(summary.getAttribute("aria-labelledby"));
  });

  it("opens a day full screen", async () => {
    await renderWeek();

    await userEvent.setup().click(dayRow(/qua 02/));

    expect(screen.getByRole("heading", { name: "qua 02/12" })).toBeTruthy();
    expect(screen.getByRole("button", { name: "Voltar para a semana" })).toBeTruthy();
    expect(screen.getByText("planejado 10h40")).toBeTruthy();
    expect(screen.getByText("livre 13h20")).toBeTruthy();
    expect(screen.getByRole("list", { name: "Linha do tempo do dia" })).toBeTruthy();
    expect(screen.queryByRole("region", { name: "Dias da semana" })).toBeNull();
  });

  it("shows each block with its name and times", async () => {
    await renderWeek();

    await userEvent.setup().click(dayRow(/qua 02/));

    const blocks = within(screen.getByRole("list", { name: "Linha do tempo do dia" })).getAllByRole("listitem");
    expect(blocks.map((block) => block.textContent)).toEqual([
      expect.stringContaining("Trabalho09:00–18:00"),
      expect.stringContaining("Treino B18:30–19:40"),
      expect.stringContaining("Leitura22:00–22:30"),
    ]);
  });

  it("shows the records of the day", async () => {
    await renderWeek();

    await userEvent.setup().click(dayRow(/seg 30/));

    const records = screen.getByRole("region", { name: "Registrado no dia" });
    expect(within(records).getByText("noite: 3/3 · boa")).toBeTruthy();
    expect(within(records).getByText("acordou 06:42 · alvo 06:30 · 12 min depois")).toBeTruthy();
    expect(within(records).getByText("check-in feito")).toBeTruthy();
    expect(within(records).getByText("1 treino")).toBeTruthy();
    expect(within(records).getByText("12 páginas")).toBeTruthy();
  });

  it("returns to the same week", async () => {
    await renderWeek();
    server.use(weekHandlers.get(buildWeek({ start: "2026-12-06", current: false, days: emptyDays("2026-12-06") })));
    const user = userEvent.setup();
    await user.click(screen.getByRole("link", { name: "Próxima semana" }));
    await screen.findByRole("heading", { name: "06/12 a 12/12" });

    await user.click(dayRow(/ter 08/));
    expect(screen.getByRole("heading", { name: "ter 08/12" })).toBeTruthy();
    await user.click(screen.getByRole("button", { name: "Voltar para a semana" }));

    expect(screen.getByRole("heading", { name: "06/12 a 12/12" })).toBeTruthy();
    expect(dayRows()).toHaveLength(7);
  });

  it("shows the Daruma reply after a move", async () => {
    const week = buildWeek();
    const requests = recordRequests();
    await renderWeek(week);
    const [, , , wednesday, , , saturday] = week.days;
    const moved: MovedResponse = {
      title: "Treino B",
      habit: "training",
      from: wednesday.date,
      to: saturday.date,
      fromDay: buildAgenda(),
      toDay: buildAgenda(),
    };
    const afterMove = buildWeek({
      days: week.days.map((day) =>
        day.date === saturday.date
          ? { ...day, agenda: buildAgenda([buildBlock("Treino B", "Treino", day.date, 1110, 1180)], 70) }
          : day.date === wednesday.date
            ? { ...day, agenda: buildAgenda([wednesday.agenda.blocks[0]], 540) }
            : day,
      ),
    });
    server.use(agendaHandlers.move(moved), weekHandlers.get(afterMove));
    const user = userEvent.setup();

    await user.click(dayRow(/qua 02/));
    await user.click(screen.getByRole("button", { name: "Mover Treino B" }));
    await user.click(screen.getByRole("button", { name: "sáb 05" }));

    expect((await screen.findByRole("status")).textContent).toContain("Treino sáb, então. Combinado.");
    expect(dayRow(/sáb 05/).textContent).toContain("livre 22h50");
    const post = requests.find((request) => request.method === "POST");
    expect(await post?.json()).toEqual({ seriesId: 7, day: "2026-12-02", version: 0, toDay: "2026-12-05" });
  });

  it("refreshes the week after a refused move", async () => {
    const week = buildWeek();
    const requests = recordRequests();
    await renderWeek(week);
    function weekReads() {
      return requests.filter((request) => request.method === "GET" && request.url.includes("/daruma/week")).length;
    }
    const readsBefore = weekReads();
    server.use(
      agendaHandlers.moveRefused({
        type: "urn:daruma:problem:move-not-allowed",
        status: 409,
        detail: "Esse bloco já foi movido.",
      }),
    );
    const user = userEvent.setup();

    await user.click(dayRow(/qua 02/));
    await user.click(screen.getByRole("button", { name: "Mover Treino B" }));
    await user.click(screen.getByRole("button", { name: "sáb 05" }));

    expect(await screen.findByText("Esse bloco já foi movido.")).toBeTruthy();
    await waitFor(() => expect(weekReads()).toBeGreaterThan(readsBefore));
  });
});
