import { http, HttpResponse, type HttpHandler } from "msw";
import type {
  EquivalenceResponse,
  GymResponse,
  MachineResponse,
  RegisterResponse,
  TrainingResponse,
  WorkoutSavedResponse,
} from "../dtos";

export const trainingHandlers = {
  get(training: TrainingResponse): HttpHandler {
    return http.get<never, never, TrainingResponse>("*/daruma/training", () => HttpResponse.json(training));
  },
  getUnreachable(): HttpHandler {
    return http.get("*/daruma/training", () => HttpResponse.error());
  },
  getRegister(register: RegisterResponse): HttpHandler {
    return http.get<never, never, RegisterResponse>("*/daruma/training/register", () => HttpResponse.json(register));
  },
  getRegisterUnreachable(): HttpHandler {
    return http.get("*/daruma/training/register", () => HttpResponse.error());
  },
  recordWorkout(saved: WorkoutSavedResponse): HttpHandler {
    return http.post<never, never, WorkoutSavedResponse>("*/daruma/training/workouts", () => HttpResponse.json(saved));
  },
  recordWorkoutUnreachable(): HttpHandler {
    return http.post("*/daruma/training/workouts", () => HttpResponse.error());
  },
  createGym(gym: GymResponse): HttpHandler {
    return http.post<never, never, GymResponse>("*/daruma/training/gyms", () => HttpResponse.json(gym));
  },
  createMachine(machine: MachineResponse): HttpHandler {
    return http.post<never, never, MachineResponse>("*/daruma/training/machines", () =>
      HttpResponse.json(machine, { status: 201 }),
    );
  },
  updateMachine(machine: MachineResponse): HttpHandler {
    return http.patch<never, never, MachineResponse>("*/daruma/training/machines/:id", () => HttpResponse.json(machine));
  },
  saveEquivalence(equivalence: EquivalenceResponse): HttpHandler {
    return http.put<never, never, EquivalenceResponse>("*/daruma/training/equivalences", () =>
      HttpResponse.json(equivalence),
    );
  },
  /** Any of the training writes refused with a Daruma problem, as the API sends it. */
  refuse(method: "post" | "put" | "patch", path: string, status: number, slug: string, detail: string): HttpHandler {
    return http[method](`*/daruma/training/${path}`, () =>
      HttpResponse.json({ type: `urn:daruma:problem:${slug}`, status, detail }, { status }),
    );
  },
};
