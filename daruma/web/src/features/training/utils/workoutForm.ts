import { z } from "zod";
import type { ExercisePlanResponse, PrefillResponse, RecordSetRequest, RecordWorkoutRequest, RegisterResponse, RoutineResponse } from "@/api/dtos";
import { copy } from "@/copy/pt-BR";

const validation = copy.training.form.validation;

/** A number typed with a comma or a point; NaN when it is not one. */
export function parseKg(text: string): number {
  const trimmed = text.trim().replace(",", ".");
  return trimmed === "" ? Number.NaN : Number(trimmed);
}

function bounded(text: string, min: number, max: number, integer: boolean): boolean {
  const value = parseKg(text);
  return Number.isFinite(value) && value >= min && value <= max && (!integer || Number.isInteger(value));
}

/** `warmup` is missing in a draft stored before warm-ups were marked: read as a working set. */
const setRowShape = z.object({ done: z.boolean(), load: z.string(), reps: z.string(), unilateral: z.boolean(), warmup: z.boolean().optional() });

const setRowSchema = setRowShape.superRefine((row, ctx) => {
  if (!row.done) return;
  if (!bounded(row.load, 0, 500, false)) ctx.addIssue({ code: "custom", path: ["load"], message: validation.load });
  if (!bounded(row.reps, 1, 100, true)) ctx.addIssue({ code: "custom", path: ["reps"], message: validation.reps });
});

const entryShape = z.object({
  /** The catalog code, or the typed name of an exercise the catalog lacks. */
  exercise: z.string(),
  name: z.string(),
  machineId: z.number().nullable(),
  /** The routine's target reps, shown as the placeholder of an empty reps field. */
  targetReps: z.number().nullable(),
  /** The routine it was listed from; missing in a draft stored before suggestions. */
  routine: z.string().nullable().optional(),
  rows: z.array(setRowShape),
});

const baseShape = {
  day: z.string(),
  gym: z.string(),
  routine: z.string(),
  minutes: z.string(),
  effort: z.string(),
};

/** The loose shape of the values, with no bounds: what a draft must hold to be read back. */
export const workoutValuesShape = z.object({ ...baseShape, exercises: z.array(entryShape) });

export const workoutFormSchema = z.object({
  ...baseShape,
  minutes: z.string().refine((text) => bounded(text, 1, 600, true), validation.minutes),
  effort: z.string().refine((text) => bounded(text, 0, 10, true), validation.effort),
  exercises: z.array(entryShape.extend({ rows: z.array(setRowSchema) })),
});

export type WorkoutSetRow = z.infer<typeof setRowShape>;
export type WorkoutExerciseEntry = z.infer<typeof entryShape>;
export type WorkoutFormValues = z.infer<typeof workoutValuesShape>;

export type RoutineTarget = { sets: number; reps: number };

/** A row with nothing typed, per side or not as the exercise defaults. */
function emptyRow(perSide: boolean): WorkoutSetRow {
  return { done: false, load: "", reps: "", unilateral: perSide, warmup: false };
}

function kgText(kg: number): string {
  return String(kg).replace(".", ",");
}

function suggestionOf(prefill: PrefillResponse, routine: string | null) {
  return routine === null ? undefined : prefill.suggestions.find((suggestion) => suggestion.routine === routine);
}

function rowsOf(prefill: PrefillResponse, target: RoutineTarget | null, routine: string | null, perSide: boolean): WorkoutSetRow[] {
  const sets = suggestionOf(prefill, routine)?.sets ?? prefill.sets;
  if (sets.length === 0) return Array.from({ length: Math.max(target?.sets ?? 1, 1) }, () => emptyRow(perSide));
  const hinted = prefill.kind === "HINT";
  return sets.map((set) => ({
    done: false,
    load: hinted || set.addedKg == null ? "" : kgText(set.addedKg),
    reps: String(set.reps),
    unilateral: set.unilateral,
    warmup: false,
  }));
}

/**
 * One row per set of an exercise on a machine. A machine of the plan prefills from its own plan; a null machine is a
 * new one. A never recorded exercise has no sets, so it gets the routine's target number of empty rows.
 */
export function exerciseRows(plan: ExercisePlanResponse, machineId: number | null, target: RoutineTarget | null, routine: string | null = null): WorkoutSetRow[] {
  return rowsOf(prefillOf(plan, machineId), target, routine, plan.perSide);
}

function prefillOf(plan: ExercisePlanResponse, machineId: number | null): PrefillResponse {
  const machine = machineId === null ? undefined : plan.machines.find((candidate) => candidate.id === machineId);
  return machine ? machine.prefill : plan.newMachine;
}

/** The reason line of the routine's suggestion for this exercise on this machine, or null when there is none. */
export function suggestionLine(plan: ExercisePlanResponse | undefined, machineId: number | null, routine: string | null | undefined): string | null {
  if (!plan || !routine) return null;
  return suggestionOf(prefillOf(plan, machineId), routine)?.line ?? null;
}

/** An exercise of the catalog listed with its default machine and prefill. */
export function entryFor(plan: ExercisePlanResponse, target: RoutineTarget | null, routine: string | null = null): WorkoutExerciseEntry {
  const machineId = plan.defaultMachineId ?? null;
  return {
    exercise: plan.code,
    name: plan.name,
    machineId,
    targetReps: target?.reps ?? null,
    routine,
    rows: exerciseRows(plan, machineId, target, routine),
  };
}

/** The exercises of a routine in order; one the routine repeats is listed each time. */
export function listFor(routine: RoutineResponse | undefined, register: RegisterResponse): WorkoutExerciseEntry[] {
  if (!routine) return [];
  return routine.items.map((item) => {
    const target = { sets: item.targetSets, reps: item.targetReps };
    const plan = register.exercises.find((candidate) => candidate.name === item.exercise);
    if (plan) return entryFor(plan, target, routine.code);
    return { exercise: item.exercise, name: item.exercise, machineId: null, targetReps: target.reps, routine: routine.code, rows: rowsOf({ kind: "NONE", sets: [], suggestions: [] }, target, null, false) };
  });
}

/** Replaces one exercise for this workout only, prefilled from the new exercise's own history. */
export function swapExercise(entries: WorkoutExerciseEntry[], index: number, plan: ExercisePlanResponse): WorkoutExerciseEntry[] {
  const old = entries[index];
  const target = old ? { sets: old.rows.length, reps: old.targetReps ?? 0 } : null;
  const next = entryFor(plan, target && target.reps > 0 ? target : null);
  return entries.map((entry, position) => (position === index ? next : entry));
}

/** Adds any catalog exercise after the listed ones. */
export function addExercise(entries: WorkoutExerciseEntry[], plan: ExercisePlanResponse): WorkoutExerciseEntry[] {
  return [...entries, entryFor(plan, null)];
}

/**
 * The request body: only the checked rows, each exercise on its machine; consecutive equal rows (same load, reps,
 * side and warm-up mark) become one entry with `sets = n`. An exercise with no checked row is left out.
 */
export function toRequest(values: WorkoutFormValues): RecordWorkoutRequest["body"] {
  const sets: RecordSetRequest[] = [];
  for (const entry of values.exercises) {
    let last: RecordSetRequest | null = null;
    for (const row of entry.rows.filter((candidate) => candidate.done)) {
      const addedKg = parseKg(row.load);
      const reps = parseKg(row.reps);
      const warmup = row.warmup ?? false;
      if (last && last.addedKg === addedKg && last.reps === reps && last.unilateral === row.unilateral && last.warmup === warmup) {
        last.sets += 1;
        continue;
      }
      last = { exercise: entry.exercise, machineId: entry.machineId, addedKg, sets: 1, reps, unilateral: row.unilateral, warmup };
      sets.push(last);
    }
  }
  return {
    day: values.day,
    gym: values.gym,
    routine: values.routine === "" ? null : values.routine,
    minutes: parseKg(values.minutes),
    effort: parseKg(values.effort),
    sets,
  };
}
