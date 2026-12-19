import { describe, expect, it } from "vitest";
import { buildRegister } from "@/test/trainingFixture";
import {
  addExercise,
  exerciseRows,
  listFor,
  suggestionLine,
  swapExercise,
  toRequest,
  workoutFormSchema,
  type WorkoutFormValues,
} from "./workoutForm";

function row(load: string, reps: string, done: boolean, unilateral = false, warmup = false) {
  return { done, load, reps, unilateral, warmup };
}

function values(overrides: Partial<WorkoutFormValues> = {}): WorkoutFormValues {
  return {
    day: "2026-12-08",
    gym: "Smart Fit",
    routine: "A",
    minutes: "60",
    effort: "7",
    exercises: [],
    ...overrides,
  };
}

function entry(rows: ReturnType<typeof row>[], machineId: number | null = 1) {
  return { exercise: "SUPINO_RETO_BARRA", name: "Supino reto com barra", machineId, targetReps: 8, rows };
}

describe("workoutForm", () => {
  it("a new row starts with the exercise's per-side default", () => {
    const [bench, triceps] = buildRegister().exercises;
    const dumbbell = { ...triceps!, equipment: "HALTER" as const, perSide: true };
    expect(exerciseRows(dumbbell, null, { sets: 2, reps: 10 }).map((r) => r.unilateral)).toEqual([true, true]);
    expect(exerciseRows(triceps!, null, { sets: 2, reps: 10 }).map((r) => r.unilateral)).toEqual([false, false]);
    expect(exerciseRows(bench!, null, null).map((r) => r.unilateral)).toEqual([false]);
  });

  it("sends only the checked sets merging equal neighbours", () => {
    const body = toRequest(
      values({
        exercises: [entry([row("40", "8", true), row("40", "8", true), row("42,5", "6", true), row("50", "5", false), row("42,5", "6", true, true)])],
      }),
    );
    expect(body.sets).toEqual([
      { exercise: "SUPINO_RETO_BARRA", machineId: 1, addedKg: 40, sets: 2, reps: 8, unilateral: false, warmup: false },
      { exercise: "SUPINO_RETO_BARRA", machineId: 1, addedKg: 42.5, sets: 1, reps: 6, unilateral: false, warmup: false },
      { exercise: "SUPINO_RETO_BARRA", machineId: 1, addedKg: 42.5, sets: 1, reps: 6, unilateral: true, warmup: false },
    ]);
    expect(body).toMatchObject({ day: "2026-12-08", gym: "Smart Fit", routine: "A", minutes: 60, effort: 7 });
  });

  it("keeps a warm-up apart from an equal working set", () => {
    const body = toRequest(values({ exercises: [entry([row("20", "10", true, false, true), row("20", "10", true), row("20", "10", true)])] }));
    expect(body.sets).toEqual([
      { exercise: "SUPINO_RETO_BARRA", machineId: 1, addedKg: 20, sets: 1, reps: 10, unilateral: false, warmup: true },
      { exercise: "SUPINO_RETO_BARRA", machineId: 1, addedKg: 20, sets: 2, reps: 10, unilateral: false, warmup: false },
    ]);
  });

  it("leaves an exercise with no checked set out of the request", () => {
    const body = toRequest(values({ exercises: [entry([row("40", "8", false)])], routine: "" }));
    expect(body.sets).toEqual([]);
    expect(body.routine).toBeNull();
  });

  it("leaves a never recorded exercise empty with the target as placeholder", () => {
    const register = buildRegister();
    const [, triceps] = listFor(register.routines[0], register);
    expect(triceps?.rows).toHaveLength(3);
    expect(triceps?.rows.every((r) => r.load === "" && r.reps === "" && !r.done)).toBe(true);
    expect(triceps?.targetReps).toBe(12);
  });

  it("prefills each set of the machine's last session, one row per set", () => {
    const register = buildRegister();
    const plan = register.exercises[0]!;
    expect(exerciseRows(plan, 1, null)).toEqual([{ done: false, load: "40", reps: "8", unilateral: false, warmup: false }]);
    expect(exerciseRows(plan, null, { sets: 2, reps: 8 })).toHaveLength(2);
  });

  it("a routine entry takes its routine's suggestion and an added one does not", () => {
    const register = buildRegister();
    const bench = register.exercises[0]!;
    const machine = bench.machines[0]!;
    const suggestion = { routine: "A", sets: [{ addedKg: 42.5, reps: 8, unilateral: false }], line: "Bateu 4×8 com 40 kg: sobe para 42,5 kg" };
    const plan = { ...bench, machines: [{ ...machine, prefill: { ...machine.prefill, suggestions: [suggestion] } }] };
    const withPlan = { ...register, exercises: [plan, ...register.exercises.slice(1)] };

    const [listed] = listFor(register.routines[0], withPlan);
    expect(listed?.rows).toEqual([{ done: false, load: "42,5", reps: "8", unilateral: false, warmup: false }]);
    expect(listed?.routine).toBe("A");
    expect(suggestionLine(plan, 1, listed?.routine)).toBe("Bateu 4×8 com 40 kg: sobe para 42,5 kg");

    expect(addExercise([], plan)[0]?.rows[0]?.load).toBe("40");
    expect(suggestionLine(plan, 1, addExercise([], plan)[0]?.routine)).toBeNull();
    expect(swapExercise(listFor(register.routines[0], withPlan), 1, plan)[1]?.rows[0]?.load).toBe("40");
  });

  it("lists an exercise the routine repeats twice with the same prefill", () => {
    const register = buildRegister();
    const routine = { code: "A", name: "Peito", items: [
      { exercise: "Supino reto com barra", targetSets: 4, targetReps: 8 },
      { exercise: "Supino reto com barra", targetSets: 4, targetReps: 8 },
    ] };
    const listed = listFor(routine, register);
    expect(listed).toHaveLength(2);
    expect(listed[0]?.rows).toEqual(listed[1]?.rows);
    expect(listed[0]?.rows[0]?.load).toBe("40");
  });

  it("swaps one exercise and adds another from its own plan", () => {
    const register = buildRegister();
    const listed = listFor(register.routines[0], register);
    const swapped = swapExercise(listed, 0, register.exercises[1]!);
    expect(swapped[0]?.exercise).toBe("TRICEPS_CORDA");
    expect(swapped[1]).toBe(listed[1]);
    expect(addExercise(listed, register.exercises[0]!)).toHaveLength(3);
  });

  it("marks each wrong field of a checked set on its own path and ignores unchecked ones", () => {
    const result = workoutFormSchema.safeParse(
      values({ minutes: "0", effort: "11", exercises: [entry([row("600", "0", true), row("", "", false), row("17,5", "8", true)])] }),
    );
    expect(result.success).toBe(false);
    const paths = result.success ? [] : result.error.issues.map((issue) => issue.path.join("."));
    expect(paths).toEqual(
      expect.arrayContaining(["minutes", "effort", "exercises.0.rows.0.load", "exercises.0.rows.0.reps"]),
    );
    expect(paths.some((path) => path.startsWith("exercises.0.rows.1") || path.startsWith("exercises.0.rows.2"))).toBe(false);
  });

  it("accepts the bounds and a load typed with a comma", () => {
    const ok = workoutFormSchema.safeParse(
      values({ minutes: "600", effort: "0", exercises: [entry([row("0", "1", true), row("500", "100", true), row("17,5", "8", true)])] }),
    );
    expect(ok.success).toBe(true);
  });
});
