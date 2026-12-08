import type { Meta, StoryObj } from "@storybook/react-vite";
import { MemoryRouter } from "react-router-dom";
import { EmptyState } from "./EmptyState";

const meta = {
  title: "Feedback/EmptyState",
  component: EmptyState,
  args: { message: "Nenhuma noite registrada ainda." },
  decorators: [
    (Story) => (
      <MemoryRouter>
        <div className="pixel-panel p-4">
          <Story />
        </div>
      </MemoryRouter>
    ),
  ],
} satisfies Meta<typeof EmptyState>;
export default meta;

type Story = StoryObj<typeof meta>;

export const WithAction: Story = { args: { action: { to: "/noite", label: "Registrar a noite" } } };
export const MessageOnly: Story = {};
