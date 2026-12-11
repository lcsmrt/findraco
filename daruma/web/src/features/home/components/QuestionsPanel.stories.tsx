import type { Meta, StoryObj } from "@storybook/react-vite";
import { MemoryRouter } from "react-router-dom";
import { fn } from "storybook/test";
import { QuestionsPanel } from "./QuestionsPanel";

const meta = {
  title: "Home/QuestionsPanel",
  component: QuestionsPanel,
  args: {
    actions: { onSleep: fn(), onReading: fn(), onDecline: fn(), isPending: false },
  },
  decorators: [
    (Story) => (
      <MemoryRouter>
        <Story />
      </MemoryRouter>
    ),
  ],
} satisfies Meta<typeof QuestionsPanel>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Sleep: Story = {
  args: { questions: [{ habit: "sleep", day: "2026-12-10", when: "ontem", books: [], slept: "23:10", woke: "06:30" }] },
};

export const Reading: Story = {
  args: {
    questions: [
      {
        habit: "reading",
        day: "2026-12-10",
        when: "ontem",
        books: [
          { id: 1, title: "O Engenheiro Eficaz" },
          { id: 2, title: "Hábitos Atômicos" },
        ],
      },
    ],
  },
};

export const Training: Story = {
  args: {
    questions: [{ habit: "training", day: "2026-12-11", when: "hoje", routine: { code: "A", name: "Peito e tríceps" }, books: [] }],
  },
};

export const FailedAnswer: Story = {
  args: {
    questions: [{ habit: "training", day: "2026-12-11", when: "hoje", routine: { code: "A", name: "Peito e tríceps" }, books: [] }],
    actions: { onSleep: fn(), onReading: fn(), onDecline: fn(), isPending: false, errorMessage: "Sem conexão — nada foi registrado." },
  },
};
