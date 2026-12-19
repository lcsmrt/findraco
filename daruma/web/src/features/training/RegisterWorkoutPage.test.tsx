import { screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { Route, Routes, useLocation } from "react-router-dom";
import { beforeEach, describe, expect, it } from "vitest";
import type { ExercisePlanResponse, RegisterResponse, WorkoutSavedResponse } from "@/api/dtos";
import { trainingHandlers } from "@/api/services/training.handlers";
import { PATHS } from "@/app/routing/paths";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { buildRegister, buildTraining } from "@/test/trainingFixture";
import { TrainingPage } from "./TrainingPage";
import { RegisterWorkoutPage } from "./RegisterWorkoutPage";
import { DRAFT_KEY, saveDraft } from "./utils/workoutDraft";
import type { WorkoutFormValues } from "./utils/workoutForm";

const NONE: ExercisePlanResponse["newMachine"] = { kind: "NONE", sets: [], hint: null, suggestions: [] };

const remada: ExercisePlanResponse = {
  code: "REMADA_BAIXA",
  name: "Remada baixa",
  equipment: "CABO",
  convertible: false,
  perSide: false,
  defaultMachineId: 5,
  machines: [{ id: 5, name: "Polia", baseKg: 0, prefill: { kind: "OWN", sets: [{ addedKg: 30, reps: 10, unilateral: false }], hint: null, suggestions: [] } }],
  newMachine: NONE,
};

const rosca: ExercisePlanResponse = {
  code: "ROSCA_DIRETA",
  name: "Rosca direta",
  equipment: "HALTER",
  convertible: false,
  perSide: true,
  defaultMachineId: null,
  machines: [],
  newMachine: NONE,
};

/** The register bundle with routine B (triceps first, then bench), an empty routine C, and two more lifts in the catalog. */
/** Every load field but a dumbbell's, whatever base its machine has. */
const LOAD = /^Carga \(kg(\)|, sem| além)/;

function buildBundle(overrides: Partial<RegisterResponse> = {}): RegisterResponse {
  const base = buildRegister();
  return buildRegister({
    routines: [
      ...base.routines,
      {
        code: "B",
        name: "Costas",
        items: [
          { exercise: "Tríceps corda", targetSets: 3, targetReps: 12 },
          { exercise: "Supino reto com barra", targetSets: 4, targetReps: 8 },
        ],
      },
      { code: "C", name: "Livre", items: [] },
    ],
    exercises: [...base.exercises, remada, rosca],
    ...overrides,
  });
}

const saved: WorkoutSavedResponse = {
  session: { sessionKey: "s-3", day: "2026-12-08", gym: "Smart Fit", routine: "A", minutes: 60, effort: 7, load: 300, sets: [] },
  proposals: [],
};

/** Stands where Treino is: the real screen, and what the form left on the router. */
/** Routine A with a suggestion for the bench: last time 3×10 with 30 kg, next 32,5 kg. */
function suggestedBundle(): RegisterResponse {
  const base = buildBundle();
  const bench = base.exercises[0]!;
  const machine = bench.machines[0]!;
  const suggestion = { routine: "A", sets: [{ addedKg: 32.5, reps: 10, unilateral: false }], line: "Bateu 3×10 com 30 kg: sobe para 32,5 kg" };
  const withSuggestion = { ...bench, machines: [{ ...machine, prefill: { ...machine.prefill, sets: [{ addedKg: 30, reps: 10, unilateral: false }], suggestions: [suggestion] } }] };
  return { ...base, exercises: [withSuggestion, ...base.exercises.slice(1)] };
}

function TreinoProbe() {
  const state: unknown = useLocation().state;
  const proposals = typeof state === "object" && state !== null && "proposals" in state && Array.isArray(state.proposals) ? state.proposals.length : "none";
  return (
    <>
      <output role="status">{`proposals:${proposals}`}</output>
      <TrainingPage />
    </>
  );
}

async function renderRegister(register: RegisterResponse | null = buildBundle(), route: string = `${PATHS.registerWorkout}?rotina=A&dia=2026-12-08`) {
  if (register) server.use(trainingHandlers.getRegister(register));
  const view = renderWithProviders(
    <Routes>
      <Route path={PATHS.registerWorkout} element={<RegisterWorkoutPage />} />
      <Route path={PATHS.training} element={<TreinoProbe />} />
    </Routes>,
    { route },
  );
  await screen.findByText("Salvar treino");
  return { ...view, user: userEvent.setup() };
}

function exerciseNames() {
  return screen.queryAllByRole("heading", { level: 2 }).map((heading) => heading.textContent);
}

function lastBody(requests: Request[], method = "POST") {
  return requests.filter((request) => request.method === method).at(-1)?.json();
}

describe("RegisterWorkoutPage", () => {
  beforeEach(() => {
    server.use(trainingHandlers.get(buildTraining()));
  });

  it("labels a dumbbell load per dumbbell and a machine load without its base", async () => {
    const { user } = await renderRegister();

    expect(screen.getAllByLabelText("Carga (kg, sem os 20 kg da base)").length).toBeGreaterThan(0);
    expect(screen.queryByLabelText("Carga (kg por halter)")).toBeNull();

    await user.selectOptions(screen.getByLabelText("Adicionar exercício"), "ROSCA_DIRETA");

    expect(screen.getAllByLabelText("Carga (kg por halter, por lado)").length).toBeGreaterThan(0);
  });

  it("prefills the suggested load with its reason line", async () => {
    await renderRegister(suggestedBundle());

    expect((screen.getAllByLabelText(LOAD)[0] as HTMLInputElement).value).toBe("32,5");
    expect((screen.getAllByLabelText("Repetições")[0] as HTMLInputElement).value).toBe("10");
    expect(screen.getByText("Bateu 3×10 com 30 kg: sobe para 32,5 kg")).toBeTruthy();
    expect((screen.getAllByRole("button", { name: "Feita" })[0] as HTMLButtonElement).getAttribute("aria-pressed")).not.toBe("true");
  });

  it("a suggested load is only a prefill until the sets are confirmed", async () => {
    const requests = recordRequests();
    server.use(trainingHandlers.recordWorkout(saved));
    const { user } = await renderRegister(suggestedBundle());

    const load = screen.getAllByLabelText(LOAD)[0] as HTMLInputElement;
    await user.clear(load);
    await user.type(load, "31");
    expect(load.value).toBe("31");
    expect(requests.filter((request) => request.method !== "GET")).toHaveLength(0);

    await user.click(screen.getAllByRole("button", { name: "Feita" })[0]);
    await user.type(screen.getByLabelText("Minutos"), "60");
    await user.click(screen.getByRole("radio", { name: "7" }));
    await user.click(screen.getByRole("button", { name: "Salvar treino" }));

    expect(await screen.findByText("proposals:0")).toBeTruthy();
    expect(await lastBody(requests)).toMatchObject({ sets: [{ exercise: "SUPINO_RETO_BARRA", addedKg: 31, reps: 10 }] });
  });

  it("opens from Treino with today and the gym of the last workout", async () => {
    await renderRegister(buildBundle(), PATHS.registerWorkout);

    expect((screen.getByLabelText("Dia") as HTMLInputElement).value).toBe("2026-12-08");
    expect((screen.getByLabelText("Academia") as HTMLSelectElement).value).toBe("Smart Fit");
    expect((screen.getByLabelText("Rotina") as HTMLSelectElement).value).toBe("");
  });

  it("opens with the routine and day of the link", async () => {
    await renderRegister(buildBundle(), `${PATHS.registerWorkout}?rotina=B&dia=2026-12-07`);

    expect((screen.getByLabelText("Rotina") as HTMLSelectElement).value).toBe("B");
    expect((screen.getByLabelText("Dia") as HTMLInputElement).value).toBe("2026-12-07");
    expect(exerciseNames()).toEqual(["Tríceps corda", "Supino reto com barra"]);
  });

  it("a stored draft of another routine or day gives way to the link", async () => {
    const first = await renderRegister(buildBundle(), `${PATHS.registerWorkout}?rotina=A&dia=2026-12-08`);
    await first.user.type(screen.getByLabelText("Minutos"), "45");
    first.unmount();

    await renderRegister(buildBundle(), `${PATHS.registerWorkout}?rotina=B&dia=2026-12-07`);

    expect((screen.getByLabelText("Rotina") as HTMLSelectElement).value).toBe("B");
    expect((screen.getByLabelText("Dia") as HTMLInputElement).value).toBe("2026-12-07");
    expect((screen.getByLabelText("Minutos") as HTMLInputElement).value).toBe("");
    expect(exerciseNames()).toEqual(["Tríceps corda", "Supino reto com barra"]);
  });

  it("a stored draft of the same routine and day as the link keeps what was typed", async () => {
    const first = await renderRegister(buildBundle(), `${PATHS.registerWorkout}?rotina=B&dia=2026-12-07`);
    await first.user.type(screen.getByLabelText("Minutos"), "45");
    first.unmount();

    await renderRegister(buildBundle(), `${PATHS.registerWorkout}?rotina=B&dia=2026-12-07`);

    expect((screen.getByLabelText("Rotina") as HTMLSelectElement).value).toBe("B");
    expect((screen.getByLabelText("Minutos") as HTMLInputElement).value).toBe("45");
  });

  it("lists the routine exercises in order with their sets", async () => {
    const { user } = await renderRegister(buildBundle(), PATHS.registerWorkout);
    expect(exerciseNames()).toEqual([]);

    await user.selectOptions(screen.getByLabelText("Rotina"), "B");

    expect(exerciseNames()).toEqual(["Tríceps corda", "Supino reto com barra"]);
    // Triceps was never recorded: the routine's 3 empty sets; the bench has its one prefilled set.
    expect(screen.getAllByRole("button", { name: "Feita" })).toHaveLength(4);
    expect((screen.getAllByLabelText("Repetições")[0] as HTMLInputElement).placeholder).toBe("12");
    expect((screen.getAllByLabelText("Repetições")[3] as HTMLInputElement).value).toBe("8");
  });

  it("asks the register of the gym chosen and keeps what was typed", async () => {
    const other = buildBundle({ gym: "Bulk Fit", gyms: [...buildBundle().gyms, { name: "Bulk Fit", machines: [] }] });
    server.use(
      http.get("*/daruma/training/register", ({ request }) =>
        HttpResponse.json(new URL(request.url).searchParams.get("gym") === "Bulk Fit" ? other : buildBundle({ gyms: other.gyms })),
      ),
    );
    const { user } = await renderRegister(null);
    await user.type(screen.getByLabelText("Minutos"), "50");

    await user.selectOptions(screen.getByLabelText("Academia"), "Bulk Fit");

    await waitFor(() => expect((screen.getByLabelText("Academia") as HTMLSelectElement).value).toBe("Bulk Fit"));
    expect((screen.getByLabelText("Minutos") as HTMLInputElement).value).toBe("50");
    expect(exerciseNames()).toEqual(["Supino reto com barra", "Tríceps corda"]);
  });

  it("swaps an exercise for this workout only with its own prefill", async () => {
    const { user } = await renderRegister();

    await user.click(screen.getAllByRole("button", { name: "Trocar exercício" })[0]);
    await user.selectOptions(screen.getByLabelText("Trocar por"), "REMADA_BAIXA");

    expect(exerciseNames()).toEqual(["Remada baixa", "Tríceps corda"]);
    expect((screen.getAllByLabelText(LOAD)[0] as HTMLInputElement).value).toBe("30");
    expect((screen.getAllByLabelText("Repetições")[0] as HTMLInputElement).value).toBe("10");
    expect((screen.getByLabelText("Rotina") as HTMLSelectElement).value).toBe("A");
  });

  it("switching machine prefills again from the one chosen", async () => {
    const base = buildBundle();
    const bench = base.exercises[0];
    const twoMachines = {
      ...bench,
      machines: [
        ...bench.machines,
        { id: 2, name: "Smith", baseKg: 15, prefill: { kind: "CHAIN" as const, sets: [{ addedKg: 30, reps: 10, unilateral: false }], hint: null, suggestions: [] } },
      ],
    };
    const { user } = await renderRegister(buildBundle({ exercises: [twoMachines, ...base.exercises.slice(1)] }));
    expect((screen.getAllByLabelText(LOAD)[0] as HTMLInputElement).value).toBe("40");

    await user.selectOptions(screen.getByLabelText("Máquina"), "2");

    expect((screen.getAllByLabelText(LOAD)[0] as HTMLInputElement).value).toBe("30");
    expect((screen.getAllByLabelText("Repetições")[0] as HTMLInputElement).value).toBe("10");
  });

  it("Outra máquina creates the machine and uses it", async () => {
    server.use(trainingHandlers.createMachine({ id: 9, gym: "Smart Fit", exercise: "Supino reto com barra", equipment: "BARRA_LIVRE", name: "Smith", baseKg: 15 }), trainingHandlers.recordWorkout(saved));
    const requests = recordRequests();
    const { user } = await renderRegister();

    await user.click(screen.getAllByRole("button", { name: "Outra máquina" })[0]);
    await user.type(screen.getByLabelText("Nome da máquina"), "Smith");
    await user.type(screen.getByLabelText("Peso base (kg)"), "15");
    await user.click(screen.getByRole("button", { name: "Criar máquina" }));

    await waitFor(() => expect(screen.queryByLabelText("Nome da máquina")).toBeNull());
    expect(await lastBody(requests)).toEqual({ gym: "Smart Fit", exercise: "SUPINO_RETO_BARRA", name: "Smith", baseKg: 15 });
    // A new machine starts from its own prefill (none): the routine's empty sets.
    await user.click(screen.getAllByRole("button", { name: "Feita" })[0]);
    await user.type(screen.getAllByLabelText(LOAD)[0], "30");
    await user.type(screen.getAllByLabelText("Repetições")[0], "8");
    await user.type(screen.getByLabelText("Minutos"), "60");
    await user.click(screen.getByRole("radio", { name: "7" }));
    await user.click(screen.getByRole("button", { name: "Salvar treino" }));

    await screen.findByText("proposals:0");
    const body = await lastBody(requests.filter((request) => request.url.endsWith("/workouts")));
    expect(body.sets).toEqual([{ exercise: "SUPINO_RETO_BARRA", machineId: 9, addedKg: 30, sets: 1, reps: 8, unilateral: false, warmup: false }]);
  });

  it("Adicionar exercício appends any catalog exercise", async () => {
    const { user } = await renderRegister();

    await user.selectOptions(screen.getByLabelText("Adicionar exercício"), "REMADA_BAIXA");

    expect(exerciseNames()).toEqual(["Supino reto com barra", "Tríceps corda", "Remada baixa"]);
    expect((screen.getByLabelText("Adicionar exercício") as HTMLSelectElement).value).toBe("");
  });

  it("removing an exercise and a set leaves them out of the request", async () => {
    server.use(trainingHandlers.recordWorkout(saved));
    const requests = recordRequests();
    const base = buildBundle();
    const bench = { ...base.exercises[0] };
    bench.machines = [
      { id: 1, name: "Barra olímpica", baseKg: 20, prefill: { kind: "OWN", sets: [{ addedKg: 40, reps: 8, unilateral: false }, { addedKg: 42.5, reps: 8, unilateral: false }], hint: null, suggestions: [] } },
    ];
    const { user } = await renderRegister(buildBundle({ exercises: [bench, ...base.exercises.slice(1)] }));
    await user.type(screen.getByLabelText("Minutos"), "60");
    await user.click(screen.getByRole("radio", { name: "5" }));
    const done = screen.getAllByRole("button", { name: "Feita" });
    await user.click(done[0]);
    await user.click(done[1]);
    await user.click(done[2]);
    await user.type(screen.getAllByLabelText(LOAD)[2], "20");
    await user.type(screen.getAllByLabelText("Repetições")[2], "12");

    await user.click(screen.getAllByRole("button", { name: "Remover série" })[1]);
    await user.click(screen.getAllByRole("button", { name: "Remover" })[1]);
    await user.click(screen.getByRole("button", { name: "Salvar treino" }));

    await screen.findByText("proposals:0");
    const body = await lastBody(requests);
    expect(body.sets).toEqual([{ exercise: "SUPINO_RETO_BARRA", machineId: 1, addedKg: 40, sets: 1, reps: 8, unilateral: false, warmup: false }]);
  });

  it("offers Aquecimento on each set, off by default", async () => {
    await renderRegister();

    const warmups = screen.getAllByRole("button", { name: "Aquecimento" });
    expect(warmups).toHaveLength(screen.getAllByRole("button", { name: "Feita" }).length);
    expect(warmups.every((toggle) => toggle.getAttribute("aria-pressed") === "false")).toBe(true);
  });

  it("sends a set marked Aquecimento as a warm-up", async () => {
    server.use(trainingHandlers.recordWorkout(saved));
    const requests = recordRequests();
    const base = buildBundle();
    const bench = { ...base.exercises[0] };
    bench.machines = [
      { id: 1, name: "Barra olímpica", baseKg: 20, prefill: { kind: "OWN", sets: [{ addedKg: 0, reps: 15, unilateral: false }, { addedKg: 40, reps: 8, unilateral: false }], hint: null, suggestions: [] } },
    ];
    const { user } = await renderRegister(buildBundle({ exercises: [bench, ...base.exercises.slice(1)] }));
    await user.type(screen.getByLabelText("Minutos"), "60");
    await user.click(screen.getByRole("radio", { name: "5" }));
    const done = screen.getAllByRole("button", { name: "Feita" });
    await user.click(done[0]);
    await user.click(done[1]);
    const warmup = screen.getAllByRole("button", { name: "Aquecimento" })[0];
    await user.click(warmup);
    expect(warmup.getAttribute("aria-pressed")).toBe("true");

    await user.click(screen.getByRole("button", { name: "Salvar treino" }));

    await screen.findByText("proposals:0");
    const body = await lastBody(requests);
    expect(body.sets).toEqual([
      { exercise: "SUPINO_RETO_BARRA", machineId: 1, addedKg: 0, sets: 1, reps: 15, unilateral: false, warmup: true },
      { exercise: "SUPINO_RETO_BARRA", machineId: 1, addedKg: 40, sets: 1, reps: 8, unilateral: false, warmup: false },
    ]);
  });

  it("saves the workout and shows Treino with it on top", async () => {
    server.use(trainingHandlers.recordWorkout(saved));
    const training = buildTraining();
    server.use(trainingHandlers.get({ ...training, sessions: [{ ...training.sessions[0], sessionKey: "s-3", day: "2026-12-08", minutes: 60 }, ...training.sessions] }));
    const requests = recordRequests();
    const { user, queryClient } = await renderRegister();

    await user.click(screen.getAllByRole("button", { name: "Feita" })[0]);
    await user.type(screen.getByLabelText("Minutos"), "60");
    await user.click(screen.getByRole("radio", { name: "7" }));
    await user.click(screen.getByRole("button", { name: "Salvar treino" }));

    expect(await screen.findByText("proposals:0")).toBeTruthy();
    const body = await lastBody(requests);
    expect(body).toMatchObject({
      day: "2026-12-08",
      gym: "Smart Fit",
      routine: "A",
      minutes: 60,
      effort: 7,
      sets: [{ exercise: "SUPINO_RETO_BARRA", machineId: 1, addedKg: 40, sets: 1, reps: 8, unilateral: false }],
    });
    const sessions = await screen.findByRole("region", { name: "Sessões recentes" });
    expect(sessions.querySelector("h3")?.textContent).toBe("08/12 · Smart Fit · rotina A");
    // Saving invalidates Treino; its refetch must land before the handlers reset.
    await waitFor(() => expect(queryClient.isFetching()).toBe(0));
  });

  it("marks each out-of-bounds field and sends nothing", async () => {
    const values: WorkoutFormValues = {
      day: "2026-12-08",
      gym: "Smart Fit",
      routine: "A",
      minutes: "0",
      effort: "11",
      exercises: [
        {
          exercise: "SUPINO_RETO_BARRA",
          name: "Supino reto com barra",
          machineId: 1,
          targetReps: 8,
          rows: [{ done: true, load: "", reps: "101", unilateral: false }],
        },
      ],
    };
    saveDraft(values);
    const requests = recordRequests();
    const { user } = await renderRegister();

    await user.click(screen.getByRole("button", { name: "Salvar treino" }));

    expect(await screen.findByText("Informe os minutos, de 1 a 600.")).toBeTruthy();
    expect(screen.getByText("Informe o esforço, de 0 a 10.")).toBeTruthy();
    expect(screen.getByText("Informe a carga, de 0 a 500 kg.")).toBeTruthy();
    expect(screen.getByText("Informe as repetições, de 1 a 100.")).toBeTruthy();
    expect(requests.filter((request) => request.method === "POST")).toHaveLength(0);
  });

  it("keeps everything typed and offers Tentar de novo when saving fails", async () => {
    server.use(trainingHandlers.recordWorkoutUnreachable());
    const { user } = await renderRegister();
    await user.click(screen.getAllByRole("button", { name: "Feita" })[0]);
    await user.type(screen.getByLabelText("Minutos"), "60");
    await user.click(screen.getByRole("radio", { name: "7" }));

    await user.click(screen.getByRole("button", { name: "Salvar treino" }));

    expect((await screen.findByRole("alert")).textContent).toContain("Sem conexão — nada foi registrado.");
    expect(screen.getByRole("button", { name: "Tentar de novo" })).toBeTruthy();
    expect((screen.getByLabelText("Minutos") as HTMLInputElement).value).toBe("60");
    expect(screen.getByRole("radio", { name: "7" })).toHaveProperty("checked", true);
    expect(screen.getAllByRole("button", { name: "Feita" })[0].getAttribute("aria-pressed")).toBe("true");
  });

  it("a second save sends the same key", async () => {
    server.use(trainingHandlers.recordWorkoutUnreachable());
    const requests = recordRequests();
    const { user } = await renderRegister();
    await user.click(screen.getAllByRole("button", { name: "Feita" })[0]);
    await user.type(screen.getByLabelText("Minutos"), "60");
    await user.click(screen.getByRole("radio", { name: "7" }));
    await user.click(screen.getByRole("button", { name: "Salvar treino" }));
    await user.click(await screen.findByRole("button", { name: "Tentar de novo" }));

    await waitFor(() => expect(requests.filter((request) => request.method === "POST")).toHaveLength(2));
    const [first, second] = await Promise.all(requests.filter((request) => request.method === "POST").map((request) => request.json()));
    expect(first.idempotencyKey).toBeTruthy();
    expect(second.idempotencyKey).toBe(first.idempotencyKey);
  });

  it("restores the draft until saved or discarded", async () => {
    server.use(trainingHandlers.recordWorkout(saved));
    const first = await renderRegister();
    await first.user.type(screen.getByLabelText("Minutos"), "45");
    first.unmount();

    const second = await renderRegister();
    expect((screen.getByLabelText("Minutos") as HTMLInputElement).value).toBe("45");

    await second.user.click(screen.getByRole("button", { name: "Descartar" }));

    await waitFor(() => expect((screen.getByLabelText("Minutos") as HTMLInputElement).value).toBe(""));
    expect(localStorage.getItem(DRAFT_KEY)).toBeNull();
    second.unmount();

    const third = await renderRegister();
    await third.user.click(screen.getAllByRole("button", { name: "Feita" })[0]);
    await third.user.type(screen.getByLabelText("Minutos"), "30");
    await third.user.click(screen.getByRole("radio", { name: "6" }));
    expect(localStorage.getItem(DRAFT_KEY)).not.toBeNull();
    await third.user.click(screen.getByRole("button", { name: "Salvar treino" }));

    await screen.findByText("proposals:0");
    expect(localStorage.getItem(DRAFT_KEY)).toBeNull();
  });

  it("Nova academia creates the gym and chooses it", async () => {
    const requests = recordRequests();
    server.use(
      trainingHandlers.createGym({ name: "Bulk Fit", machines: [] }),
      http.get("*/daruma/training/register", ({ request }) => {
        const asked = new URL(request.url).searchParams.get("gym");
        const gyms = [...buildBundle().gyms, ...(asked ? [{ name: asked, machines: [] }] : [])];
        return HttpResponse.json(buildBundle({ gym: asked ?? "Smart Fit", gyms }));
      }),
    );
    const { user } = await renderRegister(null);

    await user.click(screen.getByRole("button", { name: "Nova academia" }));
    await user.type(screen.getByLabelText("Nome da academia"), "Bulk Fit");
    await user.click(screen.getByRole("button", { name: "Criar" }));

    await waitFor(() => expect((screen.getByLabelText("Academia") as HTMLSelectElement).value).toBe("Bulk Fit"));
    const created = requests.find((request) => request.method === "POST" && request.url.endsWith("/gyms"));
    expect(await created?.json()).toEqual({ name: "Bulk Fit" });
  });

  it("an empty routine shows Adicionar exercício", async () => {
    await renderRegister(buildBundle(), `${PATHS.registerWorkout}?rotina=C`);

    expect(screen.getByLabelText("Adicionar exercício")).toBeTruthy();
    expect(screen.queryAllByRole("button", { name: "Feita" })).toHaveLength(0);
    expect(exerciseNames()).toEqual([]);
  });

  it("Editar máquina renames the machine and sets its base", async () => {
    server.use(trainingHandlers.updateMachine({ id: 1, gym: "Smart Fit", exercise: "Supino reto com barra", equipment: "BARRA_LIVRE", name: "Barra livre", baseKg: 22.5 }));
    const requests = recordRequests();
    const { user } = await renderRegister();

    await user.click(screen.getAllByRole("button", { name: "Editar máquina" })[0]);
    const name = screen.getByLabelText("Nome da máquina") as HTMLInputElement;
    expect(name.value).toBe("Barra olímpica");
    expect((screen.getByLabelText("Peso base (kg)") as HTMLInputElement).value).toBe("20");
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
});
