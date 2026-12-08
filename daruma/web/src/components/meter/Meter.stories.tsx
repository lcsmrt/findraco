import type { Meta, StoryObj } from "@storybook/react-vite";
import { Meter } from "./Meter";

const meta = {
  title: "Meter/Meter",
  component: Meter,
  args: { label: "Energia", caption: "62 / 100", value: 62, tone: "energy" },
  decorators: [
    (Story) => (
      <div className="pixel-panel p-4">
        <Story />
      </div>
    ),
  ],
} satisfies Meta<typeof Meter>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Energy: Story = {};
export const Health: Story = { args: { label: "Saúde", tone: "health", value: 80, caption: "80 / 100" } };
export const Bad: Story = { args: { label: "Fadiga", tone: "bad", value: 40, caption: "40 / 100" } };
export const Habit: Story = { args: { label: "Treino", tone: "habit", value: 2, max: 3, caption: "2 de 3" } };
export const HabitReached: Story = { args: { label: "Treino", tone: "habit", value: 3, max: 3, caption: "3 de 3" } };
export const NoValue: Story = { args: { value: null, caption: "sem dados" } };
