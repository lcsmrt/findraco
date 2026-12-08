import { screen, within } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { trainingHandlers } from "@/api/services/training.handlers";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { buildTraining } from "@/test/trainingFixture";
import { TrainingPage } from "./TrainingPage";

describe("TrainingPage", () => {
  it("shows routines, sessions and progression", async () => {
    server.use(trainingHandlers.get(buildTraining()));
    renderWithProviders(<TrainingPage />);

    const routines = await screen.findByRole("region", { name: "Rotinas" });
    expect(within(routines).getByRole("heading", { name: "A · Peito e tríceps" })).toBeTruthy();
    expect(within(routines).getByText("Supino reto com barra: 4 × 8")).toBeTruthy();
    expect(within(routines).getByText("Tríceps corda: 3 × 12")).toBeTruthy();

    const sessions = screen.getByRole("region", { name: "Sessões recentes" });
    const first = within(sessions).getByRole("heading", { name: "05/12 · Smart Fit · rotina A" });
    expect(first).toBeTruthy();
    expect(within(sessions).getByText("62 min · esforço 7 · carga 434 · rendimento 92%")).toBeTruthy();
    expect(within(sessions).getByText("Supino reto com barra: 4 × 8 com 60 kg · Barra olímpica")).toBeTruthy();
    expect(within(sessions).getByRole("heading", { name: "02/12 · Smart Fit" })).toBeTruthy();

    const progression = screen.getByRole("region", { name: "Evolução" });
    expect(within(progression).getByRole("heading", { name: "Supino reto com barra" })).toBeTruthy();
    const chart = within(progression).getByRole("img", { name: "Evolução do e1RM de Supino reto com barra" });
    expect(chart.textContent).toContain("05/12: 76");
    expect(chart.textContent).toContain("28/11: 70");
  });

  it("draws each progression with its first and last e1RM in kg", async () => {
    server.use(trainingHandlers.get(buildTraining()));
    renderWithProviders(<TrainingPage />);

    const progression = await screen.findByRole("region", { name: "Evolução" });
    expect(within(progression).getByText("70 kg → 76 kg")).toBeTruthy();
    // The unit never breaks away from its number.
    expect(within(progression).getByText("70 kg → 76 kg").textContent).toBe("70\u00a0kg → 76\u00a0kg");
    const sessions = screen.getByRole("region", { name: "Sessões recentes" });
    expect(within(sessions).getByText("Supino reto com barra: 4 × 8 com 60 kg · Barra olímpica").textContent).toContain("60\u00a0kg");
  });

  it("writes por lado after a unilateral load", async () => {
    const training = buildTraining();
    const session = training.sessions[0];
    server.use(
      trainingHandlers.get({
        ...training,
        sessions: [
          {
            ...session,
            sets: [
              {
                exercise: "Panturrilha em pé",
                machine: "Smith",
                baseKg: 0,
                addedKg: 40,
                totalKg: 40,
                sets: 3,
                reps: 8,
                unilateral: true,
              },
            ],
          },
        ],
      }),
    );
    renderWithProviders(<TrainingPage />);

    expect(await screen.findByText("Panturrilha em pé: 3 × 8 com 40 kg por lado · Smith")).toBeTruthy();
  });

  it("names the machine, the gym and the side of each progression line", async () => {
    const training = buildTraining();
    server.use(
      trainingHandlers.get({
        ...training,
        progression: [
          { exercise: "CADEIRA_FLEXORA", name: "Cadeira flexora", machine: "Flexora B", gym: "Smart Fit", unilateral: false, points: [{ day: "2026-12-05", e1rm: 50 }] },
          { exercise: "PANTURRILHA_EM_PE", name: "Panturrilha em pé", machine: "Smith", gym: "Smart Fit", unilateral: true, points: [{ day: "2026-12-05", e1rm: 60 }] },
          { exercise: "SUPINO_RETO_BARRA", name: "Supino reto com barra", machine: null, gym: null, unilateral: false, points: [{ day: "2026-12-05", e1rm: 76 }] },
        ],
      }),
    );
    renderWithProviders(<TrainingPage />);

    await screen.findByText("Cadeira flexora · Flexora B (Smart Fit)");
    expect(screen.getByText("Panturrilha em pé · Smith (Smart Fit) · unilateral")).toBeTruthy();
    expect(screen.getByText("Supino reto com barra")).toBeTruthy();
  });

  it("opens the register screen from Treino, also when nothing is registered", async () => {
    server.use(trainingHandlers.get(buildTraining()));
    const { unmount } = renderWithProviders(<TrainingPage />);

    const link = await screen.findByRole("link", { name: "Registrar treino" });
    expect(link.getAttribute("href")).toBe("/treino/registrar");
    unmount();

    server.use(trainingHandlers.get(buildTraining({ gyms: [], routines: [], sessions: [], progression: [] })));
    renderWithProviders(<TrainingPage />);
    await screen.findByText("Cadastre academia e rotina conversando com o Claude.");
    expect(screen.getByRole("link", { name: "Registrar treino" }).getAttribute("href")).toBe("/treino/registrar");
  });

  it("points to Claude when nothing is registered", async () => {
    server.use(trainingHandlers.get(buildTraining({ gyms: [], routines: [], sessions: [], progression: [] })));
    renderWithProviders(<TrainingPage />);

    expect(await screen.findByText("Cadastre academia e rotina conversando com o Claude.")).toBeTruthy();
    expect(screen.queryByRole("region", { name: "Rotinas" })).toBeNull();
  });

  it("offers a retry when Treino cannot be loaded", async () => {
    server.use(trainingHandlers.getUnreachable());
    renderWithProviders(<TrainingPage />);

    expect((await screen.findByRole("alert")).textContent).toBe("Não deu para carregar. Verifique a conexão.");
    expect(screen.getByRole("button", { name: "Tentar de novo" })).toBeTruthy();
  });
});
