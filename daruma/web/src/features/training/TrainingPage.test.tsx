import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { Route, Routes, useLocation } from "react-router-dom";
import { describe, expect, it } from "vitest";
import type { EquivalenceProposalResponse } from "@/api/dtos";
import { trainingHandlers } from "@/api/services/training.handlers";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { buildTraining } from "@/test/trainingFixture";
import { PATHS } from "@/app/routing/paths";
import { EvolutionPage } from "./EvolutionPage";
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

  });

  it("keeps each load's unit with its number", async () => {
    server.use(trainingHandlers.get(buildTraining()));
    renderWithProviders(<TrainingPage />);

    const sessions = await screen.findByRole("region", { name: "Sessões recentes" });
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
                bodyweight: false,
                warmup: false,
              },
              { exercise: "Barra fixa", machine: "Barra fixa", baseKg: 0, addedKg: 5, totalKg: 5, sets: 3, reps: 6, unilateral: false, bodyweight: true, warmup: false },
            ],
          },
        ],
      }),
    );
    renderWithProviders(<TrainingPage />);

    expect(await screen.findByText("Panturrilha em pé: 3 × 8 com 40 kg por lado · Smith")).toBeTruthy();
    expect(screen.getByText("Barra fixa: 3 × 6 com +5 kg")).toBeTruthy();
  });

  it("marks warm-up sets in the session list", async () => {
    const training = buildTraining();
    const session = training.sessions[0];
    const working = session.sets[0];
    server.use(
      trainingHandlers.get({
        ...training,
        sessions: [{ ...session, sets: [{ ...working, addedKg: 0, totalKg: 20, sets: 1, reps: 15, warmup: true }, working] }],
      }),
    );
    renderWithProviders(<TrainingPage />);

    expect(await screen.findByText("Supino reto com barra: 1 × 15 com 20 kg · Barra olímpica · aquecimento")).toBeTruthy();
    expect(screen.getByText("Supino reto com barra: 4 × 8 com 60 kg · Barra olímpica")).toBeTruthy();
  });

  it("Evolução is offered with no sessions and opens on the empty message", async () => {
    server.use(trainingHandlers.get(buildTraining({ routines: [], sessions: [], evolution: [], recentRecords: [] })));
    renderWithProviders(
      <Routes>
        <Route path={PATHS.training} element={<TrainingPage />} />
        <Route path={PATHS.evolution} element={<EvolutionPage />} />
      </Routes>,
      { route: PATHS.training },
    );
    const user = userEvent.setup();

    await user.click(await screen.findByRole("link", { name: "Evolução" }));

    expect(await screen.findByText("Registre um treino para ver sua evolução.")).toBeTruthy();
  });

  it("Evolução opens the Evolução page on the Força tab", async () => {
    server.use(trainingHandlers.get(buildTraining()));
    renderWithProviders(
      <Routes>
        <Route path={PATHS.training} element={<TrainingPage />} />
        <Route path={PATHS.evolution} element={<EvolutionPage />} />
      </Routes>,
      { route: PATHS.training },
    );
    const user = userEvent.setup();

    await user.click(await screen.findByRole("link", { name: "Evolução" }));

    expect((await screen.findByRole("button", { name: "Força" })).getAttribute("aria-pressed")).toBe("true");
    expect(screen.getByRole("heading", { name: "Supino reto com barra" })).toBeTruthy();
  });

  it("opens the register screen from Treino, also when nothing is registered", async () => {
    server.use(trainingHandlers.get(buildTraining()));
    const { unmount } = renderWithProviders(<TrainingPage />);

    const link = await screen.findByRole("link", { name: "Registrar treino" });
    expect(link.getAttribute("href")).toBe("/treino/registrar");
    unmount();

    server.use(trainingHandlers.get(buildTraining({ gyms: [], routines: [], sessions: [], evolution: [], recentRecords: [] })));
    renderWithProviders(<TrainingPage />);
    await screen.findByText("Cadastre academia e rotina conversando com o Claude.");
    expect(screen.getByRole("link", { name: "Registrar treino" }).getAttribute("href")).toBe("/treino/registrar");
  });

  it("points to Claude when nothing is registered", async () => {
    server.use(trainingHandlers.get(buildTraining({ gyms: [], routines: [], sessions: [], evolution: [], recentRecords: [] })));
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

  const proposal: EquivalenceProposalResponse = {
    exercise: "Cadeira extensora",
    fromMachineId: 1,
    fromMachine: "Cadeira extensora",
    fromGym: "Bernal Espaço Fitness",
    loadA: 20,
    repsA: 10,
    toMachineId: 2,
    toMachine: "Extensora Bulk",
    loadB: 15,
    repsB: 10,
  };
  const stored = {
    exercise: "Cadeira extensora",
    machineAId: 1,
    machineA: "Cadeira extensora",
    gymA: "Bernal Espaço Fitness",
    loadA: 22.5,
    repsA: 10,
    machineBId: 2,
    machineB: "Extensora Bulk",
    gymB: "Bulk Fit",
    loadB: 17.5,
    repsB: 10,
  };

  function renderWithProposals() {
    server.use(trainingHandlers.get(buildTraining()), trainingHandlers.saveEquivalence(stored));
    renderWithProviders(<TrainingPage />, { route: { pathname: "/treino", state: { proposals: [proposal] } } });
    return userEvent.setup();
  }

  it("shows each proposal with both working loads", async () => {
    renderWithProposals();

    expect(await screen.findByText("20 kg x10 em Cadeira extensora (Bernal Espaço Fitness) ≈ 15 kg x10 aqui")).toBeTruthy();
    expect((screen.getByLabelText("Carga em Cadeira extensora (Bernal Espaço Fitness) (kg)") as HTMLInputElement).value).toBe("20");
    expect((screen.getByLabelText("Carga aqui (kg)") as HTMLInputElement).value).toBe("15");
  });

  it("saves the edited numbers of a proposal", async () => {
    const requests = recordRequests();
    const user = renderWithProposals();
    await screen.findByText("20 kg x10 em Cadeira extensora (Bernal Espaço Fitness) ≈ 15 kg x10 aqui");

    const loadA = screen.getByLabelText("Carga em Cadeira extensora (Bernal Espaço Fitness) (kg)");
    await user.clear(loadA);
    await user.type(loadA, "22,5");
    await user.clear(screen.getByLabelText("Carga aqui (kg)"));
    await user.type(screen.getByLabelText("Carga aqui (kg)"), "17.5");
    await user.click(screen.getByRole("button", { name: "Salvar" }));

    await waitFor(() => expect(screen.queryByLabelText("Carga aqui (kg)")).toBeNull());
    const put = requests.find((request) => request.method === "PUT");
    expect(put?.url).toMatch(/\/daruma\/training\/equivalences$/);
    expect(await put?.json()).toEqual({ machineA: 1, loadA: 22.5, repsA: 10, machineB: 2, loadB: 17.5, repsB: 10 });
  });

  it("Agora não stores nothing and drops the proposal", async () => {
    const requests = recordRequests();
    const user = renderWithProposals();
    await screen.findByText("20 kg x10 em Cadeira extensora (Bernal Espaço Fitness) ≈ 15 kg x10 aqui");

    await user.click(screen.getByRole("button", { name: "Agora não" }));

    expect(screen.queryByText("20 kg x10 em Cadeira extensora (Bernal Espaço Fitness) ≈ 15 kg x10 aqui")).toBeNull();
    expect(requests.filter((request) => request.method === "PUT")).toHaveLength(0);
  });

  it("an answered proposal does not come back when Treino is opened again", async () => {
    server.use(trainingHandlers.get(buildTraining()), trainingHandlers.saveEquivalence(stored));
    function StateProbe() {
      return <output data-testid="history-state">{JSON.stringify(useLocation().state)}</output>;
    }
    const first = renderWithProviders(
      <>
        <TrainingPage />
        <StateProbe />
      </>,
      { route: { pathname: "/treino", state: { proposals: [proposal] } } },
    );
    const user = userEvent.setup();
    await screen.findByText("20 kg x10 em Cadeira extensora (Bernal Espaço Fitness) ≈ 15 kg x10 aqui");

    await user.click(screen.getByRole("button", { name: "Agora não" }));

    const left: unknown = JSON.parse(screen.getByTestId("history-state").textContent ?? "null");
    first.unmount();
    renderWithProviders(<TrainingPage />, { route: { pathname: "/treino", state: left } });
    await screen.findByRole("region", { name: "Rotinas" });
    expect(screen.queryByText("20 kg x10 em Cadeira extensora (Bernal Espaço Fitness) ≈ 15 kg x10 aqui")).toBeNull();
  });

  it("refuses a proposal with a load of 0", async () => {
    const requests = recordRequests();
    const user = renderWithProposals();
    await screen.findByText("20 kg x10 em Cadeira extensora (Bernal Espaço Fitness) ≈ 15 kg x10 aqui");

    await user.clear(screen.getByLabelText("Carga aqui (kg)"));
    await user.type(screen.getByLabelText("Carga aqui (kg)"), "0");
    await user.click(screen.getByRole("button", { name: "Salvar" }));

    expect((await screen.findByRole("alert")).textContent).toBe("As duas cargas precisam ser maiores que 0.");
    expect(requests.filter((request) => request.method === "PUT")).toHaveLength(0);

    await user.clear(screen.getByLabelText("Carga aqui (kg)"));
    await user.click(screen.getByRole("button", { name: "Salvar" }));

    expect(screen.getByRole("alert").textContent).toBe("As duas cargas precisam ser maiores que 0.");
    expect(requests.filter((request) => request.method === "PUT")).toHaveLength(0);
    expect(screen.getByText("20 kg x10 em Cadeira extensora (Bernal Espaço Fitness) ≈ 15 kg x10 aqui")).toBeTruthy();
  });

  it("edits a machine name and base weight from Treino", async () => {
    server.use(
      trainingHandlers.get(buildTraining()),
      trainingHandlers.updateMachine({ id: 1, gym: "Smart Fit", exercise: "Supino reto com barra", equipment: "BARRA_LIVRE", name: "Barra livre", baseKg: 22.5 }),
    );
    const requests = recordRequests();
    renderWithProviders(<TrainingPage />);
    const user = userEvent.setup();

    const panel = await screen.findByRole("region", { name: "Máquinas" });
    expect(within(panel).getByRole("heading", { name: "Smart Fit" })).toBeTruthy();
    expect(within(panel).getByText("Supino reto com barra · Barra olímpica · base 20 kg")).toBeTruthy();

    await user.click(within(panel).getByRole("button", { name: "Editar" }));
    const name = screen.getByLabelText("Nome da máquina") as HTMLInputElement;
    expect(name.value).toBe("Barra olímpica");
    await user.clear(name);
    await user.type(name, "Barra livre");
    await user.clear(screen.getByLabelText("Peso base (kg)"));
    await user.type(screen.getByLabelText("Peso base (kg)"), "22,5");
    await user.click(screen.getByRole("button", { name: "Salvar máquina" }));

    await waitFor(() => expect(screen.queryByLabelText("Nome da máquina")).toBeNull());
    const patch = requests.find((request) => request.method === "PATCH");
    expect(patch?.url).toMatch(/\/daruma\/training\/machines\/1$/);
    expect(await patch?.json()).toEqual({ name: "Barra livre", baseKg: 22.5 });
  });

  it("shows the sentence of the server when the name is taken", async () => {
    server.use(
      trainingHandlers.get(buildTraining()),
      trainingHandlers.refuse("patch", "machines/1", 409, "machine-name-taken", "Já existe uma máquina com esse nome nessa academia."),
    );
    renderWithProviders(<TrainingPage />);
    const user = userEvent.setup();

    await user.click(await screen.findByRole("button", { name: "Editar" }));
    await user.click(screen.getByRole("button", { name: "Salvar máquina" }));

    expect(await screen.findByText("Já existe uma máquina com esse nome nessa academia.")).toBeTruthy();
    expect(screen.getByLabelText("Nome da máquina")).toBeTruthy();
  });
});
