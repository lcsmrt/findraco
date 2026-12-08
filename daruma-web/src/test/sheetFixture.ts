import type { SheetResponse } from "@/api/dtos";

const MONTHS = [
  "2026-01", "2026-02", "2026-03", "2026-04", "2026-05", "2026-06",
  "2026-07", "2026-08", "2026-09", "2026-10", "2026-11", "2026-12",
];

/**
 * The Ficha as the API answers it for a player with a profile, a squat and a Cooper test. Força `overall` is the
 * mean tier position (0 to 5; 3.3 is a third of the way from Intermediário to Avançado), `ratio` the lift over bodyweight.
 */
export function buildSheet(overrides: Partial<SheetResponse> = {}): SheetResponse {
  return {
    rulesVersion: 3,
    profile: { animal: "cat", sex: "M", age: 36, bodyweight: 80 },
    profileMissing: false,
    vigor: { value: 72.4, nights: 40, tier: "Bom", nextTier: "Ótimo", progressPercent: 45, change30d: 3.2 },
    forca: {
      overall: 3.3,
      tier: "Intermediário",
      nextTier: "Avançado",
      progressPercent: 30,
      change30d: -1,
      lifts: [
        {
          exercise: "SUPINO_RETO_BARRA",
          name: "Supino reto com barra",
          setKg: 25,
          setReps: 10,
          bodyweight: false,
          needsShortSet: false,
          ratio: 0.54,
          tier: "Intermediário",
          nextTier: "Avançado",
          progressPercent: 55,
          lastSetOn: "2026-12-05",
          change30d: 2,
        },
      ],
    },
    resistencia: {
      vo2max: 42.5,
      source: "cooper",
      measuredOn: "2026-10-03",
      stale: true,
      tier: "Médio",
      nextTier: "Bom",
      progressPercent: 20,
      change30d: null,
    },
    sabedoria: { totalPages: 640, booksFinished: 2, byArea: [{ area: "FILOSOFIA", name: "Filosofia", pages: 400 }] },
    records: [{ kind: "HEAVIEST_SET", label: "Panturrilha em pé", value: 60, unit: "kg", reps: 12, date: "2026-12-05" }],
    series: {
      months: MONTHS,
      vigor: [null, null, null, null, null, null, null, null, 50, 55, 60, 72.4],
      forca: [null, null, null, null, null, null, null, null, null, null, 3.2, 3.3],
      resistencia: [null, null, null, null, null, null, null, null, null, 42.5, 42.5, 42.5],
    },
    ...overrides,
  };
}
