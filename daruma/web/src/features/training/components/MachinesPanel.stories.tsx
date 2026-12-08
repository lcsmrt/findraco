import type { Meta, StoryObj } from "@storybook/react-vite";
import { userEvent, within } from "storybook/test";
import type { GymResponse } from "@/api/dtos";
import { MachinesPanel } from "./MachinesPanel";

const gyms: GymResponse[] = [
  {
    name: "Bernal Espaço Fitness",
    machines: [
      { id: 1, gym: "Bernal Espaço Fitness", exercise: "Cadeira extensora", equipment: "MAQUINA", name: "Cadeira extensora", baseKg: 0 },
      { id: 4, gym: "Bernal Espaço Fitness", exercise: "Supino reto com halteres", equipment: "HALTER", name: "Supino reto com halteres", baseKg: 0 },
      { id: 2, gym: "Bernal Espaço Fitness", exercise: "Supino reto com barra", equipment: "BARRA_LIVRE", name: "Barra olímpica", baseKg: 20 },
    ],
  },
  { name: "Bulk Fit", machines: [{ id: 3, gym: "Bulk Fit", exercise: "Cadeira extensora", equipment: "MAQUINA", name: "Extensora Bulk", baseKg: 2.5 }] },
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

/** The dumbbell machine row stays out of the list; the extensora line omits its name when it equals the exercise. */
export const GymsWithMachines: Story = {};
export const Editing: Story = { play: ({ canvasElement }) => openFirst(canvasElement) };
export const NameTaken: Story = {
  args: { errorMessage: "Já existe uma máquina com esse nome nessa academia." },
  play: ({ canvasElement }) => openFirst(canvasElement),
};
