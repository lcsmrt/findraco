import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { buildRegister, buildTraining } from "@/test/trainingFixture";
import { trainingHandlers } from "./training.handlers";
import {
  useCreateGym,
  useCreateMachine,
  useGetRegister,
  useGetTraining,
  useRecordWorkout,
  useSaveEquivalence,
  useUpdateMachine,
} from "./useTrainingService";

describe("useTrainingService", () => {
  it("reads Treino with GET /api/daruma/training", async () => {
    const training = buildTraining();
    server.use(trainingHandlers.get(training));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useGetTraining());

    await waitFor(() => expect(result.current.data).toEqual(training));
    expect(requests[0].method).toBe("GET");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/training");
  });

  it("reads the register bundle with GET /api/daruma/training/register and the asked gym", async () => {
    const register = buildRegister();
    server.use(trainingHandlers.getRegister(register));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useGetRegister("Smart Fit"));

    await waitFor(() => expect(result.current.data).toEqual(register));
    expect(requests[0].method).toBe("GET");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/training/register");
    expect(new URL(requests[0].url).searchParams.get("gym")).toBe("Smart Fit");
  });

  it("asks for no gym when none is chosen", async () => {
    server.use(trainingHandlers.getRegister(buildRegister()));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useGetRegister());

    await waitFor(() => expect(result.current.data).toBeTruthy());
    expect(new URL(requests[0].url).searchParams.has("gym")).toBe(false);
  });

  it("records a workout with POST /api/daruma/training/workouts and the key of the input", async () => {
    const session = buildTraining().sessions[0];
    server.use(trainingHandlers.recordWorkout({ session: { ...session, routine: "A" }, proposals: [] }));
    const requests = recordRequests();
    const body = {
      day: "2026-12-08",
      gym: "Smart Fit",
      routine: "A",
      minutes: 60,
      effort: 7,
      sets: [{ exercise: "SUPINO_RETO_BARRA", machineId: 1, addedKg: 40, sets: 4, reps: 8, unilateral: false, warmup: false }],
      idempotencyKey: "draft-key",
    };

    const { result } = renderHookWithProviders(() => useRecordWorkout());
    result.current.mutate(body);

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests[0].method).toBe("POST");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/training/workouts");
    expect(await requests[0].json()).toEqual(body);
  });

  it("creates a gym with POST /api/daruma/training/gyms", async () => {
    server.use(trainingHandlers.createGym({ name: "Bodytech", machines: [] }));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useCreateGym());
    result.current.mutate({ name: "Bodytech" });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests[0].method).toBe("POST");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/training/gyms");
    expect(await requests[0].json()).toEqual({ name: "Bodytech" });
  });

  it("creates a machine with POST /api/daruma/training/machines", async () => {
    const machine = { id: 7, gym: "Smart Fit", exercise: "Cadeira flexora", equipment: "MAQUINA" as const, name: "Flexora nova", baseKg: 10 };
    server.use(trainingHandlers.createMachine(machine));
    const requests = recordRequests();
    const body = { gym: "Smart Fit", exercise: "CADEIRA_FLEXORA", name: "Flexora nova", baseKg: 10 };

    const { result } = renderHookWithProviders(() => useCreateMachine());
    result.current.mutate(body);

    await waitFor(() => expect(result.current.data).toEqual(machine));
    expect(requests[0].method).toBe("POST");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/training/machines");
    expect(await requests[0].json()).toEqual(body);
  });

  it("renames a machine with PATCH /api/daruma/training/machines/{id}", async () => {
    const machine = { id: 7, gym: "Smart Fit", exercise: "Cadeira flexora", equipment: "MAQUINA" as const, name: "Flexora 2", baseKg: 12 };
    server.use(trainingHandlers.updateMachine(machine));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useUpdateMachine());
    result.current.mutate({ id: 7, body: { name: "Flexora 2", baseKg: 12 } });

    await waitFor(() => expect(result.current.data).toEqual(machine));
    expect(requests[0].method).toBe("PATCH");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/training/machines/7");
    expect(await requests[0].json()).toEqual({ name: "Flexora 2", baseKg: 12 });
  });

  it("saves an equivalence with PUT /api/daruma/training/equivalences", async () => {
    const body = { machineA: 1, loadA: 40, repsA: 8, machineB: 2, loadB: 35, repsB: 8 };
    server.use(
      trainingHandlers.saveEquivalence({
        exercise: "Cadeira flexora",
        machineAId: 1,
        machineA: "Flexora A",
        gymA: "Smart Fit",
        loadA: 40,
        repsA: 8,
        machineBId: 2,
        machineB: "Flexora B",
        gymB: "Bodytech",
        loadB: 35,
        repsB: 8,
      }),
    );
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useSaveEquivalence());
    result.current.mutate(body);

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests[0].method).toBe("PUT");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/training/equivalences");
    expect(await requests[0].json()).toEqual(body);
  });
});
