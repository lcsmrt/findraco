import type { EvolutionLineResponse, EvolutionViewResponse, RegisterResponse, TrainingResponse } from "@/api/dtos";

/** Supino from 30 kg × 10 (40 kg) on 28/11 and 32,5 kg × 6 (39 kg) on 05/12, as the API estimates them. */
function supinoView(): EvolutionViewResponse {
  return {
    points: [
      { day: "2026-11-28", estimateKg: 40, lowKg: 37.12, highKg: 42.88, lineKg: 40, kg: 30, reps: 10 },
      { day: "2026-12-05", estimateKg: 39, lowKg: 36.98, highKg: 41.18, lineKg: 40, kg: 32.5, reps: 6 },
    ],
    headline: { day: "2026-11-28", estimateKg: 40, marginPercent: 7, kg: 30, reps: 10, bodyweightKg: null },
    stale: false,
    changeKg: -1,
    hiddenSets: 0,
  };
}

/** One Evolução line: the supino across gyms unless overridden. */
export function buildEvolutionLine(overrides: Partial<EvolutionLineResponse> = {}): EvolutionLineResponse {
  return {
    exercise: "SUPINO_RETO_BARRA",
    name: "Supino reto com barra",
    machine: null,
    gym: null,
    unilateral: false,
    bodyweight: false,
    rulerLift: true,
    bodyweightMissing: false,
    upToTen: supinoView(),
    all: supinoView(),
    records: [
      { reps: 6, kg: 32.5, day: "2026-12-05" },
      { reps: 10, kg: 30, day: "2026-11-28" },
    ],
    ...overrides,
  };
}

/** Treino as the API answers it: one gym, one routine, one session and the Evolução of its lift. */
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
            warmup: false,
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
    evolution: [buildEvolutionLine()],
    recentRecords: [
      { name: "Supino reto com barra", machine: null, gym: null, unilateral: false, rulerLift: true, bodyweight: false, reps: 6, kg: 32.5, day: "2026-12-05" },
      { name: "Supino reto com barra", machine: null, gym: null, unilateral: false, rulerLift: true, bodyweight: false, reps: 10, kg: 30, day: "2026-11-28" },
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
