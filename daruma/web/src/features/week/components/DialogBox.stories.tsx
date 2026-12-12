import type { Meta, StoryObj } from "@storybook/react-vite";
import { fn } from "storybook/test";
import { DialogBox } from "./DialogBox";

const meta = {
  title: "Week/DialogBox",
  component: DialogBox,
  args: { message: "Treino sáb, então. Combinado.", onClose: fn() },
} satisfies Meta<typeof DialogBox>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Reply: Story = {};
