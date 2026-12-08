import type { Meta, StoryObj } from "@storybook/react-vite";
import { GymPicker } from "./GymPicker";

const gyms = [
  { name: "Smart Fit", machines: [] },
  { name: "Bulk Fit", machines: [] },
];

const meta = {
  title: "Training/GymPicker",
  component: GymPicker,
  args: { gyms, value: "Smart Fit", onChange: () => undefined, onCreate: () => undefined },
} satisfies Meta<typeof GymPicker>;
export default meta;

type Story = StoryObj<typeof meta>;

export const TwoGyms: Story = {};
export const NoGym: Story = { args: { gyms: [], value: "" } };
export const Creating: Story = { args: { initiallyCreating: true } };
