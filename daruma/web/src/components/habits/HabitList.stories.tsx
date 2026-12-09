import type { Meta, StoryObj } from "@storybook/react-vite";
import { HabitList } from "./HabitList";

const meta = {
  title: "Habits/HabitList",
  component: HabitList,
  decorators: [
    (Story) => (
      <div className="pixel-panel flex flex-col gap-3 p-4">
        <Story />
      </div>
    ),
  ],
} satisfies Meta<typeof HabitList>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Week: Story = {
  args: {
    habits: [
      { habit: "training", label: "Treino", name: "Treino", done: 2, target: 3, good: false, folgas: 1, folgaEarned: 0, folgaUsed: 0 },
      { habit: "reading", label: "Leitura", name: "Leitura", done: 4, target: 4, good: true, folgas: 0, folgaEarned: 1, folgaUsed: 0 },
    ],
  },
};
