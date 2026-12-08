import { z } from "zod";
import { workoutValuesShape, type WorkoutFormValues } from "./workoutForm";

export const DRAFT_KEY = "daruma.workoutDraft.v1";

const draftSchema = z.object({ idempotencyKey: z.string().min(1), values: workoutValuesShape });

export type WorkoutDraft = { idempotencyKey: string; values: WorkoutFormValues };

/** The draft kept on the device, or null when there is none, it is malformed or the storage cannot be read. */
export function loadDraft(): WorkoutDraft | null {
  try {
    const raw = window.localStorage.getItem(DRAFT_KEY);
    if (raw === null) return null;
    const parsed = draftSchema.safeParse(JSON.parse(raw));
    return parsed.success ? parsed.data : null;
  } catch {
    return null;
  }
}

/**
 * Keeps the values on the device with the idempotency key of this draft, made once and kept while the draft lives,
 * so a reload and a second save send the same key. Returns the key; a storage that cannot be written still gets a key.
 */
export function saveDraft(values: WorkoutFormValues): string {
  const idempotencyKey = loadDraft()?.idempotencyKey ?? crypto.randomUUID();
  try {
    window.localStorage.setItem(DRAFT_KEY, JSON.stringify({ idempotencyKey, values }));
  } catch {
    // The draft is a convenience; saving the workout does not depend on it.
  }
  return idempotencyKey;
}

export function clearDraft(): void {
  try {
    window.localStorage.removeItem(DRAFT_KEY);
  } catch {
    // Nothing kept, nothing to clear.
  }
}
