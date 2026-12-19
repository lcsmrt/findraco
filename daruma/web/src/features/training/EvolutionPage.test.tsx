import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import type { EvolutionLineResponse, EvolutionViewResponse, TrainingResponse } from "@/api/dtos";
import { trainingHandlers } from "@/api/services/training.handlers";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { buildEvolutionLine, buildTraining } from "@/test/trainingFixture";
import { EvolutionPage } from "./EvolutionPage";

const WARNING =
  "Séries com mais de 10 repetições medem também resistência, não só força máxima. A estimativa fica menos precisa: a margem vai de ±7% em 10 reps a ±10% em 30.";

/** Panturrilha with three sets of 12 only: nothing up to 10 reps, one point with every set. */
function calves(): EvolutionLineResponse {
  const all: EvolutionViewResponse = {
    points: [{ day: "2026-12-05", estimateKg: 84, lowKg: 77.3, highKg: 91.3, lineKg: 84, kg: 60, reps: 12 }],
    headline: { day: "2026-12-05", estimateKg: 84, marginPercent: 8, kg: 60, reps: 12, bodyweightKg: null },
    stale: false,
    changeKg: null,
    hiddenSets: 0,
  };
  return buildEvolutionLine({
    exercise: "PANTURRILHA_EM_PE",
    name: "Panturrilha em pé",
    machine: "Panturrilha em pé",
    gym: "Bernal",
    rulerLift: false,
    upToTen: { points: [], headline: null, stale: false, changeKg: null, hiddenSets: 3 },
    all,
    records: [{ reps: 12, kg: 60, day: "2026-12-05" }],
  });
}

/** Barra fixa: +5 kg × 8 on a 62 kg body, 84,9 kg estimated. */
function pullUp(): EvolutionLineResponse {
  const view: EvolutionViewResponse = {
    points: [{ day: "2026-12-03", estimateKg: 84.87, lowKg: 79.5, highKg: 91.6, lineKg: 84.87, kg: 5, reps: 8 }],
    headline: { day: "2026-12-03", estimateKg: 84.87, marginPercent: 7, kg: 5, reps: 8, bodyweightKg: 62 },
    stale: false,
    changeKg: null,
    hiddenSets: 0,
  };
  return buildEvolutionLine({
    exercise: "BARRA_FIXA",
    name: "Barra fixa",
    bodyweight: true,
    upToTen: view,
    all: view,
    records: [
      { reps: 8, kg: 5, day: "2026-12-03" },
      { reps: 10, kg: 0, day: "2026-12-01" },
    ],
  });
}

async function renderEvolution(overrides: Partial<TrainingResponse> = {}) {
  server.use(trainingHandlers.get(buildTraining(overrides)));
  renderWithProviders(<EvolutionPage />);
  await screen.findByRole("button", { name: "Força" });
  return userEvent.setup();
}

function card(name: string): HTMLElement {
  const heading = screen.getByRole("heading", { name });
  const section = heading.closest("section");
  if (!section) throw new Error(`no card for ${name}`);
  return section;
}

describe("EvolutionPage", () => {
  it("shows each line with its headline, source set, change and margin", async () => {
    await renderEvolution();

    const supino = within(card("Supino reto com barra"));
    expect(supino.getByText("40 kg")).toBeTruthy();
    expect(supino.getByText("força estimada · de 30 kg × 10 em 28/11")).toBeTruthy();
    expect(supino.getByText("-1 kg")).toBeTruthy();
    expect(supino.getByText("desde 28/11")).toBeTruthy();
    expect(supino.getByText("±7%")).toBeTruthy();
    expect(supino.getByRole("img", { name: "Força estimada de Supino reto com barra" })).toBeTruthy();
  });

  it("shows the last estimate with its date when no session in 60 days", async () => {
    const line = buildEvolutionLine();
    await renderEvolution({ evolution: [{ ...line, upToTen: { ...line.upToTen, stale: true, headline: { ...line.upToTen.headline!, day: "2026-09-01" } } }] });

    const supino = within(card("Supino reto com barra"));
    expect(supino.getByText("Sem treino nos últimos 60 dias. A última estimativa foi 40 kg em 01/09.")).toBeTruthy();
    expect(supino.queryByText("±7%")).toBeNull();
  });

  it("marks ruler lifts with Força", async () => {
    await renderEvolution({ evolution: [buildEvolutionLine(), calves()] });

    expect(within(card("Supino reto com barra")).getByText("Força")).toBeTruthy();
    expect(within(card("Panturrilha em pé (Bernal)")).queryByText("Força")).toBeNull();
  });

  it("starts on Até 10 reps", async () => {
    await renderEvolution();

    expect(screen.getByRole("button", { name: "Até 10 reps" }).getAttribute("aria-pressed")).toBe("true");
    expect(screen.getByRole("button", { name: "Todas" }).getAttribute("aria-pressed")).toBe("false");
    expect(screen.queryByText(WARNING)).toBeNull();
  });

  it("Todas shows the warning and the sets above 10 reps", async () => {
    const user = await renderEvolution({ evolution: [calves()] });

    await user.click(screen.getByRole("button", { name: "Todas" }));

    expect(screen.getByText(WARNING)).toBeTruthy();
    const panturrilha = within(card("Panturrilha em pé (Bernal)"));
    expect(panturrilha.getByRole("img", { name: "Força estimada de Panturrilha em pé (Bernal)" })).toBeTruthy();
    expect(panturrilha.getByText("força estimada · de 60 kg × 12 em 05/12")).toBeTruthy();
  });

  it("Até 10 reps again hides the warning", async () => {
    const user = await renderEvolution({ evolution: [calves()] });
    await user.click(screen.getByRole("button", { name: "Todas" }));

    await user.click(screen.getByRole("button", { name: "Até 10 reps" }));

    expect(screen.queryByText(WARNING)).toBeNull();
    expect(within(card("Panturrilha em pé (Bernal)")).queryByRole("img")).toBeNull();
  });

  it("counts the sets the filter left out", async () => {
    const line = buildEvolutionLine();
    await renderEvolution({ evolution: [{ ...line, upToTen: { ...line.upToTen, hiddenSets: 3 } }, { ...line, exercise: "AGACHAMENTO_LIVRE", name: "Agachamento livre", upToTen: { ...line.upToTen, hiddenSets: 1 } }] });

    expect(within(card("Supino reto com barra")).getByText("3 séries com mais de 10 reps ficaram de fora (filtro).")).toBeTruthy();
    expect(within(card("Agachamento livre")).getByText("1 série com mais de 10 reps ficou de fora (filtro).")).toBeTruthy();
  });

  it("a line with sets only above 10 reps shows the note and no chart", async () => {
    await renderEvolution({ evolution: [calves()] });

    const panturrilha = within(card("Panturrilha em pé (Bernal)"));
    expect(panturrilha.getByText('Nenhuma série de até 10 repetições ainda. Mude o filtro para "Todas" para ver uma estimativa menos precisa.')).toBeTruthy();
    expect(panturrilha.queryByRole("img")).toBeNull();
  });

  it("a bodyweight card shows corpo plus the added load", async () => {
    await renderEvolution({ evolution: [pullUp()] });

    const barra = within(card("Barra fixa"));
    expect(barra.getByText("84,9 kg")).toBeTruthy();
    expect(barra.getByText("força estimada · de corpo + 5 kg × 8 em 03/12")).toBeTruthy();
  });

  it("Como foi estimado names the bodyweight and its day", async () => {
    const user = await renderEvolution({ evolution: [pullUp()] });

    await user.click(screen.getByText("Como foi estimado"));

    expect(
      within(card("Barra fixa")).getByText("Peso do corpo de 62 kg registrado em 03/12, mais a carga extra. Se o seu peso mudar, a estimativa muda junto."),
    ).toBeTruthy();
  });

  it("a bodyweight card without weight asks to register it", async () => {
    const empty: EvolutionViewResponse = { points: [], headline: null, stale: false, changeKg: null, hiddenSets: 0 };
    await renderEvolution({ evolution: [{ ...pullUp(), bodyweightMissing: true, upToTen: empty, all: empty }] });

    const barra = within(card("Barra fixa"));
    expect(barra.getByText("Registre seu peso para estimar a força neste exercício.")).toBeTruthy();
    expect(barra.queryByRole("img")).toBeNull();
  });

  it("no sessions shows the empty message on both tabs", async () => {
    const user = await renderEvolution({ sessions: [], evolution: [], recentRecords: [] });

    expect(screen.getByText("Registre um treino para ver sua evolução.")).toBeTruthy();
    await user.click(screen.getByRole("button", { name: "Recordes" }));
    expect(screen.getByText("Registre um treino para ver sua evolução.")).toBeTruthy();
  });
});
