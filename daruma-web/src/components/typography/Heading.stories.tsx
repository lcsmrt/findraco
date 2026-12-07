import type { Meta, StoryObj } from "@storybook/react-vite";
import { Heading } from "./Heading";

const meta = { title: "Typography/Heading", component: Heading, args: { level: 1 } } satisfies Meta<typeof Heading>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Display: Story = { args: { variant: "display", children: "Daruma" } };
export const Headline: Story = { args: { variant: "headline", children: "Hoje" } };
export const Title: Story = { args: { level: 2, variant: "title", children: "Missões do dia" } };
