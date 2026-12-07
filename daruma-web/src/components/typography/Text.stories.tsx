import type { Meta, StoryObj } from "@storybook/react-vite";
import { Text } from "./Text";

const meta = { title: "Typography/Text", component: Text } satisfies Meta<typeof Text>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Body: Story = { args: { variant: "body", children: "O Daruma acompanha o seu sono." } };
export const Label: Story = { args: { variant: "label", children: "Hora de dormir" } };
export const Secondary: Story = { args: { variant: "secondary", children: "Última noite registrada" } };
export const Caption: Story = { args: { variant: "caption", children: "péssima" } };
export const Stat: Story = { args: { variant: "stat", children: "87" } };
export const Option: Story = { args: { variant: "option", children: "5" } };
export const Tab: Story = { args: { variant: "tab", children: "Semana" } };
export const Numeric: Story = { args: { variant: "body", numeric: true, children: "1.234" } };
