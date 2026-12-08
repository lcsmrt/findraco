import type { Meta, StoryObj } from "@storybook/react-vite";
import { Button } from "./Button";

const meta = { title: "Button/Button", component: Button, args: { children: "Registrar noite" } } satisfies Meta<typeof Button>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Primary: Story = { args: { variant: "primary" } };
export const Outline: Story = { args: { variant: "outline" } };
export const Danger: Story = { args: { variant: "danger", children: "Apagar tudo" } };
export const Disabled: Story = { args: { variant: "primary", disabled: true } };
export const Block: Story = { args: { block: true } };
