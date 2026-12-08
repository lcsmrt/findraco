import type { Meta, StoryObj } from "@storybook/react-vite";
import { MachineForm } from "./MachineForm";

const meta = {
  title: "Training/MachineForm",
  component: MachineForm,
  args: { onSubmit: () => undefined, onCancel: () => undefined },
} satisfies Meta<typeof MachineForm>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Create: Story = { args: { mode: "create" } };
export const Edit: Story = { args: { mode: "edit", initial: { name: "Smith", baseKg: 15 } } };
export const NameTaken: Story = {
  args: { mode: "create", initial: { name: "Smith", baseKg: 15 }, errorMessage: "Já existe uma máquina com esse nome nesta academia." },
};
