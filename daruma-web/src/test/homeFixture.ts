import type { HomeResponse } from "@/api/dtos";

/** Início as the API answers it on a day with one good night, one habit under way and nothing else to say. */
export function buildHome(overrides: Partial<HomeResponse> = {}): HomeResponse {
  return {
    rulesVersion: 3,
    companion: { animal: "cat", mood: "normal" },
    energia: { value: 74, band: "alta", reason: "Dormiu bem nas últimas noites." },
    saude: { value: 88 },
    fadiga: null,
    estresse: null,
    notice: null,
    conditions: [],
    stillQuestions: [],
    today: { night: { night: "2026-12-06", points: 3, good: true }, checkin: false, workouts: 0, pages: 0 },
    habits: [
      { habit: "sleep", label: "Sono", done: 4, target: 5, good: false, folgas: 1, folgaUsed: 0, folgaEarned: 0 },
      { habit: "training", label: "Treino", done: 3, target: 3, good: true, folgas: 0, folgaUsed: 0, folgaEarned: 1 },
      { habit: "reading", label: "Leitura", done: 0, target: 4, good: false, folgas: 0, folgaUsed: 0, folgaEarned: 0 },
    ],
    achievements: [],
    ...overrides,
  };
}
