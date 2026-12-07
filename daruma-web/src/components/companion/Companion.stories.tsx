import type { Meta, StoryObj } from "@storybook/react-vite";
import { Companion } from "./Companion";

const meta = { title: "Companion/Companion", component: Companion, args: { animal: "cat", mood: "normal" } } satisfies Meta<typeof Companion>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Cat: Story = {};
export const DogProud: Story = { args: { animal: "dog", mood: "orgulhoso" } };
export const Tired: Story = { args: { mood: "cansado" } };
export const Small: Story = { args: { scale: 2 } };
