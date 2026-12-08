import { afterEach, describe, expect, it, vi } from "vitest";
import { clearDraft, DRAFT_KEY, loadDraft, saveDraft } from "./workoutDraft";
import type { WorkoutFormValues } from "./workoutForm";

const values: WorkoutFormValues = {
  day: "2026-12-08",
  gym: "Smart Fit",
  routine: "A",
  minutes: "60",
  effort: "7",
  exercises: [
    {
      exercise: "SUPINO_RETO_BARRA",
      name: "Supino reto com barra",
      machineId: 1,
      targetReps: 8,
      rows: [{ done: true, load: "40", reps: "8", unilateral: false }],
    },
  ],
};

afterEach(() => {
  vi.restoreAllMocks();
  window.localStorage.clear();
});

describe("workoutDraft", () => {
  it("reads back what was saved", () => {
    const key = saveDraft(values);
    expect(loadDraft()).toEqual({ idempotencyKey: key, values });
  });

  it("keeps the idempotency key while the draft lives and makes a new one after clear", () => {
    const first = saveDraft(values);
    expect(saveDraft({ ...values, minutes: "70" })).toBe(first);
    expect(loadDraft()?.values.minutes).toBe("70");
    clearDraft();
    expect(loadDraft()).toBeNull();
    expect(saveDraft(values)).not.toBe(first);
  });

  it("reads a malformed draft as none", () => {
    window.localStorage.setItem(DRAFT_KEY, "{not json");
    expect(loadDraft()).toBeNull();
    window.localStorage.setItem(DRAFT_KEY, JSON.stringify({ idempotencyKey: "k", values: { day: 1 } }));
    expect(loadDraft()).toBeNull();
  });

  it("does not throw when the storage does", () => {
    vi.spyOn(Storage.prototype, "getItem").mockImplementation(() => {
      throw new Error("blocked");
    });
    vi.spyOn(Storage.prototype, "setItem").mockImplementation(() => {
      throw new Error("blocked");
    });
    vi.spyOn(Storage.prototype, "removeItem").mockImplementation(() => {
      throw new Error("blocked");
    });
    expect(loadDraft()).toBeNull();
    expect(saveDraft(values)).toEqual(expect.any(String));
    expect(() => clearDraft()).not.toThrow();
  });
});
