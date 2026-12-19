import type { Meta, StoryObj } from "@storybook/react-vite";
import type { EvolutionLineResponse, EvolutionViewResponse } from "@/api/dtos";
import { StrengthCard } from "./StrengthCard";

const meta = { title: "Training/StrengthCard", component: StrengthCard } satisfies Meta<typeof StrengthCard>;
export default meta;

type Story = StoryObj<typeof meta>;

const view: EvolutionViewResponse = {
  points: [
    { day: "2026-11-28", estimateKg: 40, lowKg: 37.12, highKg: 42.88, lineKg: 40, kg: 30, reps: 10 },
    { day: "2026-12-05", estimateKg: 39, lowKg: 36.98, highKg: 41.18, lineKg: 40, kg: 32.5, reps: 6 },
  ],
  headline: { day: "2026-11-28", estimateKg: 40, marginPercent: 7, kg: 30, reps: 10, bodyweightKg: null },
  stale: false,
  changeKg: -1,
  hiddenSets: 0,
};

/** Supino from 30 kg × 10 (40 kg) to 32,5 kg × 6 (39 kg). */
function buildEvolutionLine(overrides: Partial<EvolutionLineResponse> = {}): EvolutionLineResponse {
  return { ...{
      exercise: "SUPINO_RETO_BARRA",
      name: "Supino reto com barra",
      machine: null,
      gym: null,
      unilateral: false,
      bodyweight: false,
      rulerLift: true,
      bodyweightMissing: false,
      upToTen: view,
      all: view,
      records: [
        { reps: 6, kg: 32.5, day: "2026-12-05" },
        { reps: 10, kg: 30, day: "2026-11-28" },
      ],
    }, ...overrides };
}

const empty = { points: [], headline: null, stale: false, changeKg: null, hiddenSets: 3 };

export const RulerLift: Story = { args: { line: buildEvolutionLine(), filter: "upToTen" } };

export const SetsLeftOut: Story = {
  args: { line: buildEvolutionLine({ upToTen: { ...buildEvolutionLine().upToTen, hiddenSets: 2 } }), filter: "upToTen" },
};

export const Stale: Story = {
  args: { line: buildEvolutionLine({ upToTen: { ...buildEvolutionLine().upToTen, stale: true } }), filter: "upToTen" },
};

export const OnlyAboveTen: Story = {
  args: { line: buildEvolutionLine({ name: "Panturrilha em pé", exercise: "PANTURRILHA_EM_PE", rulerLift: false, upToTen: empty }), filter: "upToTen" },
};

export const BodyweightMissing: Story = {
  args: {
    line: buildEvolutionLine({ name: "Barra fixa", exercise: "BARRA_FIXA", bodyweight: true, bodyweightMissing: true, upToTen: { ...empty, hiddenSets: 0 }, all: { ...empty, hiddenSets: 0 } }),
    filter: "upToTen",
  },
};
