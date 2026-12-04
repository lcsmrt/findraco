import type { CharacterResponse, NightState } from "@/api/dtos";

const WEEK_NIGHTS = [
  "2026-11-30",
  "2026-12-01",
  "2026-12-02",
  "2026-12-03",
  "2026-12-04",
  "2026-12-05",
  "2026-12-06",
];

/** The seven nights of the week of 30/11/2026, Monday to Sunday, with the given states. */
export function weekOf(states: NightState[]): CharacterResponse["week"]["nights"] {
  return WEEK_NIGHTS.map((night, index) => ({ night, state: states[index] }));
}

/** A character as the API answers it: level 3 in the week of 30/11/2026, with 03/12 as the night to record. */
export function buildCharacter(overrides: Partial<CharacterResponse> = {}): CharacterResponse {
  return {
    rulesVersion: 1,
    level: 3,
    xp: 170,
    xpIntoLevel: 20,
    xpForNextLevel: 150,
    hp: 85,
    focus: { habit: "sono", area: "corpo" },
    areas: [
      { area: "corpo", label: "Corpo", scored: true },
      { area: "financas", label: "Finanças", scored: false },
    ],
    week: {
      start: WEEK_NIGHTS[0],
      nights: weekOf(["FIZ", "FALHEI", "FIZ", "SEM_REGISTRO", "SEM_REGISTRO", "SEM_REGISTRO", "SEM_REGISTRO"]),
      done: 2,
      goal: 5,
    },
    openNights: [],
    defaultNight: "2026-12-03",
    defaultNightResult: null,
    ...overrides,
  };
}
