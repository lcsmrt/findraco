import type { Meta, StoryObj } from "@storybook/react-vite";
import { fn } from "storybook/test";
import { MaturityList } from "./MaturityList";

const meta = {
  title: "Habits/MaturityList",
  component: MaturityList,
  args: { canAddFocus: true, focus: { onAdd: fn(), onRemove: fn(), isPending: false } },
  decorators: [
    (Story) => (
      <div className="pixel-panel flex flex-col gap-3 p-4">
        <Story />
      </div>
    ),
  ],
} satisfies Meta<typeof MaturityList>;
export default meta;

type Story = StoryObj<typeof meta>;

export const WithFocus: Story = {
  args: {
    maturity: [
      { habit: "sleep", name: "Sono", stage: "Em formação", score: 14, pointsToNext: 16, nextStage: "Estável", focus: true },
      { habit: "training", name: "Treino", stage: "Novo", score: 3, pointsToNext: 7, nextStage: "Em formação", focus: false },
      { habit: "reading", name: "Leitura", stage: "Consolidado", score: 70, pointsToNext: null, nextStage: null, focus: false },
    ],
  },
};
