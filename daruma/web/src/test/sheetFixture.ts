import type { LevelResponse, SheetResponse } from "@/api/dtos";

const MONTHS = [
  "2026-01", "2026-02", "2026-03", "2026-04", "2026-05", "2026-06",
  "2026-07", "2026-08", "2026-09", "2026-10", "2026-11", "2026-12",
];

export const LADDER = {
  tiers: ["Iniciante", "Praticante", "Intermediário", "Experiente", "Avançado", "Mestre", "Grão-mestre", "Lenda"],
  starts: [0, 20, 50, 65, 80, 95, 99, 99.5],
};

/** A level as the API answers it: the tier and division are the two words of `name`. */
export function buildLevel(name: string, step: number, position: number, next: string | null): LevelResponse {
  const [tier, division] = name.split(" ");
  return { name, tier, division, step, position, next };
}

const NONE = MONTHS.map(() => null);

/**
 * The Ficha as the API answers it for a player with a profile, a bench set, a squat-free ruler, a Cooper test and
 * a book: Vigor Experiente III, Força Praticante I, Resistência Intermediário IV and Sabedoria Praticante III.
 */
export function buildSheet(overrides: Partial<SheetResponse> = {}): SheetResponse {
  return {
    rulesVersion: 6,
    profile: { animal: "cat", sex: "M", age: 36, bodyweight: 80 },
    ladder: LADDER,
    vigor: {
      value: 72.4,
      nights: 40,
      minNights: 7,
      level: buildLevel("Experiente III", 15, 72.4, "Experiente II"),
      nextValue: 72.5,
    },
    forca: {
      level: buildLevel("Praticante I", 8, 43.02, "Intermediário IV"),
      lifts: [
        {
          exercise: "SUPINO_RETO_BARRA",
          name: "Supino reto com barra",
          setKg: 65,
          setReps: 5,
          bodyweight: false,
          needsShortSet: false,
          ratio: 0.95,
          level: buildLevel("Praticante III", 6, 31.875, "Praticante II"),
          nextKg: 70,
          lastSetOn: "2026-12-05",
        },
      ],
      measuredCount: 1,
      rulerLiftCount: 6,
      unmeasured: [
        { exercise: "AGACHAMENTO_LIVRE", name: "Agachamento livre" },
        { exercise: "LEVANTAMENTO_TERRA", name: "Levantamento terra" },
        { exercise: "DESENVOLVIMENTO_BARRA", name: "Desenvolvimento com barra" },
        { exercise: "REMADA_CURVADA_BARRA", name: "Remada curvada com barra" },
        { exercise: "BARRA_FIXA", name: "Barra fixa" },
      ],
    },
    resistencia: {
      vo2max: 42.5,
      source: "cooper",
      measuredOn: "2026-10-03",
      stale: true,
      level: buildLevel("Intermediário IV", 9, 51.43, "Intermediário III"),
      nextVo2max: 43,
    },
    sabedoria: {
      totalPages: 640,
      pagesYear: 600,
      booksFinished: 2,
      byArea: [{ area: "FILOSOFIA", name: "Filosofia", pages: 400 }],
      level: buildLevel("Praticante III", 6, 28.4, "Praticante II"),
      nextPages: 875,
    },
    records: [{ kind: "HEAVIEST_SET", label: "Panturrilha em pé", value: 60, unit: "kg", reps: 12, bodyweight: false, date: "2026-12-05" }],
    series: {
      months: MONTHS,
      vigor: [
        ...NONE.slice(0, 8),
        { position: 50, name: "Intermediário IV" },
        { position: 55, name: "Intermediário III" },
        { position: 60, name: "Intermediário I" },
        { position: 72.4, name: "Experiente III" },
      ],
      forca: [...NONE.slice(0, 10), { position: 40, name: "Praticante II" }, { position: 43.02, name: "Praticante I" }],
      resistencia: [...NONE.slice(0, 9), ...Array(3).fill({ position: 51.43, name: "Intermediário IV" })],
      sabedoria: [...NONE.slice(0, 11), { position: 28.4, name: "Praticante III" }],
    },
    ...overrides,
  };
}
