import type { Meta, StoryObj } from "@storybook/react-vite";
import type { EvolutionLineResponse, EvolutionViewResponse } from "@/api/dtos";
import { EvolutionView } from "./EvolutionView";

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

const supino: EvolutionLineResponse = {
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
};

const meta = { title: "Training/EvolutionView", component: EvolutionView } satisfies Meta<typeof EvolutionView>;
export default meta;

type Story = StoryObj<typeof meta>;

export const WithLines: Story = { args: { evolution: [supino], recentRecords: [] } };
export const Empty: Story = { args: { evolution: [], recentRecords: [] } };
