import type { Meta, StoryObj } from "@storybook/react-vite";
import { StrengthChart } from "./StrengthChart";

const meta = { title: "Training/StrengthChart", component: StrengthChart } satisfies Meta<typeof StrengthChart>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Rising: Story = {
  args: {
    label: "Força estimada de Supino reto com barra",
    points: [
      { day: "2026-10-01", estimateKg: 33.3, lowKg: 30.9, highKg: 35.7, lineKg: 33.3, kg: 25, reps: 10 },
      { day: "2026-10-15", estimateKg: 36.7, lowKg: 34.0, highKg: 39.3, lineKg: 36.7, kg: 27.5, reps: 10 },
      { day: "2026-11-01", estimateKg: 35, lowKg: 33.5, highKg: 36.6, lineKg: 36.7, kg: 30, reps: 5 },
      { day: "2026-11-28", estimateKg: 40, lowKg: 37.1, highKg: 42.9, lineKg: 40, kg: 30, reps: 10 },
    ],
  },
};

export const SinglePoint: Story = {
  args: {
    label: "Força estimada de Agachamento livre",
    points: [{ day: "2026-12-05", estimateKg: 60, lowKg: 60, highKg: 60, lineKg: 60, kg: 60, reps: 1 }],
  },
};
