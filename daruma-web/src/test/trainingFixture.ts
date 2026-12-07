import type { TrainingResponse } from "@/api/dtos";

/** Treino as the API answers it: one gym, one routine, one session and the progression of its lift. */
export function buildTraining(overrides: Partial<TrainingResponse> = {}): TrainingResponse {
  return {
    rulesVersion: 3,
    gyms: [{ name: "Smart Fit", equipment: [{ exercise: "Supino reto com barra", baseKg: 20 }] }],
    routines: [
      {
        code: "A",
        name: "Peito e tríceps",
        items: [
          { exercise: "Supino reto com barra", targetSets: 4, targetReps: 8 },
          { exercise: "Tríceps corda", targetSets: 3, targetReps: 12 },
        ],
      },
    ],
    sessions: [
      {
        sessionKey: "s-2",
        day: "2026-12-05",
        gym: "Smart Fit",
        routine: "A",
        minutes: 62,
        effort: 7,
        load: 434,
        rendimentoPercent: 92,
        sets: [{ exercise: "Supino reto com barra", baseKg: 20, addedKg: 40, totalKg: 60, sets: 4, reps: 8 }],
      },
      {
        sessionKey: "s-1",
        day: "2026-12-02",
        gym: "Smart Fit",
        routine: null,
        minutes: 45,
        effort: 6,
        load: 300,
        rendimentoPercent: 80,
        sets: [],
      },
    ],
    progression: [
      {
        exercise: "SUPINO_RETO_BARRA",
        name: "Supino reto com barra",
        gym: null,
        points: [
          { day: "2026-11-28", e1rm: 70 },
          { day: "2026-12-05", e1rm: 76 },
        ],
      },
    ],
    ...overrides,
  };
}
