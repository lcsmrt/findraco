import type { Meta, StoryObj } from "@storybook/react-vite";
import { fn } from "storybook/test";
import { AgendaWeek } from "./AgendaWeek";
import { agenda, block, week } from "./agendaStoryData";

const WORKDAY = agenda([block("Trabalho", "Trabalho", 540, 1080), block("Treino B", "Treino", 1110, 1180), block("Leitura", "Leitura", 1320, 1350)], 640);
const EMPTY = agenda([], 0);
const OVERLOADED = agenda([block("Trabalho", "Trabalho", 420, 1440)], 1080);

const meta = {
  title: "Week/AgendaWeek",
  component: AgendaWeek,
  args: { gameDay: "2026-12-02", onOpenDay: fn() },
} satisfies Meta<typeof AgendaWeek>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Normal: Story = {
  args: { days: week([EMPTY, WORKDAY, WORKDAY, WORKDAY, WORKDAY, WORKDAY, EMPTY]) },
};

export const Overloaded: Story = {
  args: { days: week([EMPTY, WORKDAY, WORKDAY, WORKDAY, OVERLOADED, WORKDAY, EMPTY]) },
};

export const EmptyWeek: Story = {
  args: { days: week([EMPTY, EMPTY, EMPTY, EMPTY, EMPTY, EMPTY, EMPTY]) },
};
