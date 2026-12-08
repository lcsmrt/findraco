import type { Meta, StoryObj } from "@storybook/react-vite";
import { Sparkline } from "./Sparkline";

function kg(value: number): string {
  return `${value} kg`;
}

const meta = {
  title: "Chart/Sparkline",
  component: Sparkline,
  args: { label: "Evolução da carga de Supino", format: kg },
  decorators: [
    (Story) => (
      <div className="pixel-panel p-4">
        <Story />
      </div>
    ),
  ],
} satisfies Meta<typeof Sparkline>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Rising: Story = {
  args: {
    points: [
      { label: "jul", value: 108 },
      { label: "ago", value: 110 },
      { label: "set", value: 115 },
      { label: "out", value: 114 },
      { label: "nov", value: 120 },
    ],
  },
};
export const Flat: Story = {
  args: {
    points: [
      { label: "jul", value: 100 },
      { label: "ago", value: 100 },
    ],
  },
};
export const OnePoint: Story = { args: { points: [{ label: "nov", value: 120 }] } };
export const Empty: Story = { args: { points: [] } };
