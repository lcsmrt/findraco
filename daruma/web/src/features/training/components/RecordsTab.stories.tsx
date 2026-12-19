import type { Meta, StoryObj } from "@storybook/react-vite";
import { userEvent, within } from "storybook/test";
import type { EvolutionLineResponse, EvolutionViewResponse } from "@/api/dtos";
import { RecordsTab } from "./RecordsTab";

const empty: EvolutionViewResponse = { points: [], headline: null, stale: false, changeKg: null, hiddenSets: 0 };

const supino: EvolutionLineResponse = {
  exercise: "SUPINO_RETO_BARRA",
  name: "Supino reto com barra",
  machine: null,
  gym: null,
  unilateral: false,
  bodyweight: false,
  rulerLift: true,
  bodyweightMissing: false,
  upToTen: empty,
  all: empty,
  records: [
    { reps: 6, kg: 32.5, day: "2026-12-05" },
    { reps: 10, kg: 30, day: "2026-11-28" },
  ],
};

const barra: EvolutionLineResponse = {
  ...supino,
  exercise: "BARRA_FIXA",
  name: "Barra fixa",
  bodyweight: true,
  rulerLift: false,
  records: [
    { reps: 8, kg: 5, day: "2026-12-03" },
    { reps: 10, kg: 0, day: "2026-12-01" },
  ],
};

const meta = {
  title: "Training/RecordsTab",
  component: RecordsTab,
  args: {
    evolution: [supino, barra],
    recentRecords: [
      { name: "Supino reto com barra", machine: null, gym: null, unilateral: false, rulerLift: true, bodyweight: false, reps: 6, kg: 32.5, day: "2026-12-05" },
      { name: "Barra fixa", machine: null, gym: null, unilateral: false, rulerLift: false, bodyweight: true, reps: 8, kg: 5, day: "2026-12-03" },
    ],
  },
} satisfies Meta<typeof RecordsTab>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Closed: Story = {};

export const BodyweightTableOpen: Story = {
  play: async ({ canvasElement }) => {
    await userEvent.click(within(canvasElement).getByRole("button", { name: /Barra fixa/ }));
  },
};
