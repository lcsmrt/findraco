import type { Meta, StoryObj } from "@storybook/react-vite";
import { Notice } from "./Notice";

const meta = { title: "Feedback/Notice", component: Notice, args: { title: "Noite registrada: 5 pontos" } } satisfies Meta<typeof Notice>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Success: Story = { args: { tone: "success", detail: "Energia 62 → 71." } };
export const Error: Story = { args: { tone: "error", title: "Não deu para registrar agora." } };
export const TitleOnly: Story = { args: { tone: "success" } };
