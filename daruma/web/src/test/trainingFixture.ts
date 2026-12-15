import type { RegisterResponse, TrainingResponse } from "@/api/dtos";

/** Treino as the API answers it: one gym, one routine, one session and the progression of its lift. */
export function buildTraining(overrides: Partial<TrainingResponse> = {}): TrainingResponse {
  return {
    rulesVersion: 3,
    gyms: [
      {
        name: "Smart Fit",
        machines: [{ id: 1, gym: "Smart Fit", exercise: "Supino reto com barra", equipment: "BARRA_LIVRE", name: "Barra olímpica", baseKg: 20 }],
      },
    ],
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
        sets: [
          {
            exercise: "Supino reto com barra",
            machine: "Barra olímpica",
            baseKg: 20,
            addedKg: 40,
            totalKg: 60,
            sets: 4,
            reps: 8,
            unilateral: false,
            bodyweight: false,
          },
        ],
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
        machine: null,
        gym: null,
        unilateral: false,
        bodyweight: false,
        points: [
          { day: "2026-11-28", kg: 70 },
          { day: "2026-12-05", kg: 76 },
        ],
      },
    ],
    equivalences: [],
    ...overrides,
  };
}

/** The register bundle on 2026-12-08: Smart Fit chosen, routine A, and the two lifts of A with one machine each. */
export function buildRegister(overrides: Partial<RegisterResponse> = {}): RegisterResponse {
  const training = buildTraining();
  return {
    gameDay: "2026-12-08",
    gym: "Smart Fit",
    gyms: training.gyms,
    routines: training.routines,
    exercises: [
      {
        code: "SUPINO_RETO_BARRA",
        name: "Supino reto com barra",
        equipment: "BARRA_LIVRE",
        convertible: true,
        perSide: false,
        defaultMachineId: 1,
        machines: [
          {
            id: 1,
            name: "Barra olímpica",
            baseKg: 20,
            prefill: { kind: "OWN", sets: [{ addedKg: 40, reps: 8, unilateral: false }], hint: null, suggestions: [] },
          },
        ],
        newMachine: { kind: "NONE", sets: [], hint: null, suggestions: [] },
      },
      {
        code: "TRICEPS_CORDA",
        name: "Tríceps corda",
        equipment: "CABO",
        convertible: false,
        perSide: false,
        defaultMachineId: null,
        machines: [],
        newMachine: { kind: "NONE", sets: [], hint: null, suggestions: [] },
      },
    ],
    ...overrides,
  };
}
