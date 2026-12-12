import type { Meta, StoryObj } from "@storybook/react-vite";
import { fn } from "storybook/test";
import { block } from "./agendaStoryData";
import { MoveSheet } from "./MoveSheet";

const meta = {
  title: "Week/MoveSheet",
  component: MoveSheet,
  args: {
    block: block("Treino B", "Treino", 1110, 1180, {
      movable: true,
      seriesId: 7,
      movableDays: ["2026-12-03", "2026-12-04", "2026-12-05"],
    }),
    onPick: fn(),
    onCancel: fn(),
    isPending: false,
  },
} satisfies Meta<typeof MoveSheet>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Days: Story = {};

export const Pending: Story = { args: { isPending: true } };

export const Refused: Story = { args: { errorMessage: "Este bloco já passou e não pode ser movido." } };
