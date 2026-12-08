import type { Meta, StoryObj } from "@storybook/react-vite";
import { userEvent, within } from "storybook/test";
import type { GymResponse } from "@/api/dtos";
import { MachinesPanel } from "./MachinesPanel";

const gyms: GymResponse[] = [
  {
    name: "Bernal Espaço Fitness",
    machines: [
      { id: 1, gym: "Bernal Espaço Fitness", exercise: "Cadeira extensora", name: "Cadeira extensora", baseKg: 0 },
      { id: 2, gym: "Bernal Espaço Fitness", exercise: "Supino reto com barra", name: "Barra olímpica", baseKg: 20 },
    ],
  },
  { name: "Bulk Fit", machines: [{ id: 3, gym: "Bulk Fit", exercise: "Cadeira extensora", name: "Extensora Bulk", baseKg: 2.5 }] },
];

function none() {
  return undefined;
}

const meta = { title: "Training/MachinesPanel", component: MachinesPanel, args: { gyms, onUpdate: none } } satisfies Meta<typeof MachinesPanel>;
export default meta;

type Story = StoryObj<typeof meta>;

async function openFirst(canvasElement: HTMLElement) {
  await userEvent.click(within(canvasElement).getAllByRole("button", { name: "Editar" })[0]);
}

export const GymsWithMachines: Story = {};
export const Editing: Story = { play: ({ canvasElement }) => openFirst(canvasElement) };
export const NameTaken: Story = {
  args: { errorMessage: "Já existe uma máquina com esse nome nessa academia." },
  play: ({ canvasElement }) => openFirst(canvasElement),
};
