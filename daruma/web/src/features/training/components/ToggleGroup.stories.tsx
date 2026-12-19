import type { Meta, StoryObj } from "@storybook/react-vite";
import { ToggleGroup } from "./ToggleGroup";

const meta = {
  title: "Training/ToggleGroup",
  component: ToggleGroup,
  args: {
    label: "Evolução",
    options: [
      { value: "forca", label: "Força" },
      { value: "records", label: "Recordes" },
    ],
    value: "forca",
    onChange: () => undefined,
  },
} satisfies Meta<typeof ToggleGroup>;
export default meta;

type Story = StoryObj<typeof meta>;

export const FirstPressed: Story = {};
export const SecondPressed: Story = { args: { value: "records" } };
