import type { HomeResponse } from "@/api/dtos";

/** Início as the API answers it on a day with one good night, one habit under way and nothing else to say. */
export function buildHome(overrides: Partial<HomeResponse> = {}): HomeResponse {
  return {
    rulesVersion: 4,
    gameDay: "2026-12-07",
    companion: { animal: "cat", mood: "normal", reason: null },
    energia: { value: 74, band: "alta", reason: "Dormiu bem nas últimas noites." },
    fadiga: null,
    estresse: null,
    notice: null,
    conditions: [],
    stillQuestions: [],
    questions: [],
    today: {
      expectedNight: "2026-12-06",
      anyNight: true,
      night: { night: "2026-12-06", points: 3, good: true, sleptAt: "23:10", wokeAt: "06:50", wakeFeeling: 4 },
      checkin: null,
      wakeTarget: "07:00",
      lastSleptAt: "23:10",
      routine: null,
      workouts: 0,
      pages: 0,
    },
    habits: [
      { habit: "sleep", label: "Sono", name: "Sono", done: 4, target: 5, good: false, folgas: 1, folgaUsed: 0, folgaEarned: 0 },
      { habit: "training", label: "Treino", name: "Treino", done: 3, target: 3, good: true, folgas: 0, folgaUsed: 0, folgaEarned: 1 },
      { habit: "reading", label: "Leitura", name: "Leitura", done: 0, target: 4, good: false, folgas: 0, folgaUsed: 0, folgaEarned: 0 },
    ],
    achievements: [],
    maturity: [
      { habit: "sleep", name: "Sono", stage: "Em formação", score: 14, pointsToNext: 16, nextStage: "Estável", focus: false },
      { habit: "training", name: "Treino", stage: "Novo", score: 3, pointsToNext: 7, nextStage: "Em formação", focus: false },
      { habit: "reading", name: "Leitura", stage: "Consolidado", score: 70, pointsToNext: null, nextStage: null, focus: false },
    ],
    canAddFocus: true,
    ...overrides,
  };
}
