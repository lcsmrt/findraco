import type { RegisterResponse } from "@/api/dtos";
import { listFor, type WorkoutFormValues } from "./workoutForm";

/** What the screen carries from one load of the register bundle to the next: the typed values, and whether to keep its list. */
export type Seed = { values: WorkoutFormValues | null; keepList: boolean; gym: string };

/** A screen with nothing carried over, asking the server for its default gym. */
export const FRESH_SEED: Seed = { values: null, keepList: false, gym: "" };

/**
 * The values the form starts with. The link names the routine and the day; a draft or a gym change carries what was
 * typed (and the list itself for a draft); otherwise the routine's list is prefilled for the gym of the bundle.
 */
export function initialValues(register: RegisterResponse, seed: Seed, params: URLSearchParams): WorkoutFormValues {
  const { values } = seed;
  const asked = params.get("rotina") ?? "";
  const routine = values?.routine ?? (register.routines.some((candidate) => candidate.code === asked) ? asked : "");
  return {
    day: values?.day ?? params.get("dia") ?? register.gameDay,
    gym: register.gym ?? values?.gym ?? "",
    routine,
    minutes: values?.minutes ?? "",
    effort: values?.effort ?? "",
    exercises: values && seed.keepList ? values.exercises : listFor(register.routines.find((candidate) => candidate.code === routine), register),
  };
}
