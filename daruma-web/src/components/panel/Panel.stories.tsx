import type { Meta, StoryObj } from "@storybook/react-vite";
import { Text } from "@/components/typography/Text";
import { Panel } from "./Panel";

const meta = {
  title: "Panel/Panel",
  component: Panel,
  args: { title: "Hoje", children: <Text as="p">Nenhuma noite registrada ainda.</Text> },
} satisfies Meta<typeof Panel>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Default: Story = {};
export const Danger: Story = { args: { tone: "danger" } };
export const Success: Story = { args: { tone: "success" } };
export const Untitled: Story = { args: { title: undefined } };
