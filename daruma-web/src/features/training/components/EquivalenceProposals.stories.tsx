import type { Meta, StoryObj } from "@storybook/react-vite";
import { userEvent, within } from "storybook/test";
import type { EquivalenceProposalResponse } from "@/api/dtos";
import { EquivalenceProposals } from "./EquivalenceProposals";

const extensora: EquivalenceProposalResponse = {
  exercise: "Cadeira extensora",
  fromMachineId: 1,
  fromMachine: "Cadeira extensora",
  fromGym: "Bernal Espaço Fitness",
  loadA: 20,
  repsA: 10,
  toMachineId: 2,
  toMachine: "Extensora Bulk",
  loadB: 15,
  repsB: 10,
};

const flexora: EquivalenceProposalResponse = {
  exercise: "Cadeira flexora",
  fromMachineId: 3,
  fromMachine: "Mesa flexora",
  fromGym: "Bernal Espaço Fitness",
  loadA: 32.5,
  repsA: 12,
  toMachineId: 4,
  toMachine: "Flexora Bulk",
  loadB: 27.5,
  repsB: 12,
};

function none() {
  return undefined;
}

const meta = {
  title: "Training/EquivalenceProposals",
  component: EquivalenceProposals,
  args: { proposals: [extensora], onSave: none, onDismiss: none },
} satisfies Meta<typeof EquivalenceProposals>;
export default meta;

type Story = StoryObj<typeof meta>;

export const One: Story = {};
export const Two: Story = { args: { proposals: [extensora, flexora] } };
export const Refused: Story = {
  play: async ({ canvasElement }) => {
    const canvas = within(canvasElement);
    await userEvent.clear(canvas.getByLabelText("Carga aqui (kg)"));
    await userEvent.click(canvas.getByRole("button", { name: "Salvar" }));
  },
};
