import type { Meta, StoryObj } from "@storybook/react-vite";
import { MemoryRouter } from "react-router-dom";
import { ActionRow } from "./ActionRow";

const meta = {
  title: "List/ActionRow",
  component: ActionRow,
  args: { to: "/noite", label: "Registrar a noite", status: "todo" },
  decorators: [
    (Story) => (
      <MemoryRouter>
        <div className="pixel-panel p-4">
          <Story />
        </div>
      </MemoryRouter>
    ),
  ],
} satisfies Meta<typeof ActionRow>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Todo: Story = { args: { detail: "Última noite: 22/12" } };
export const Done: Story = { args: { status: "done", detail: "5 pontos" } };
export const WithSecondaryAction: Story = { args: { secondaryAction: { to: "/treino", label: "Ver o treino" } } };
