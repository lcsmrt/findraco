import type { Meta, StoryObj } from "@storybook/react-vite";
import { MemoryRouter } from "react-router-dom";
import { PageHeader } from "./PageHeader";

const meta = {
  title: "Navigation/PageHeader",
  component: PageHeader,
  args: { title: "Ficha" },
  decorators: [
    (Story) => (
      <MemoryRouter>
        <Story />
      </MemoryRouter>
    ),
  ],
} satisfies Meta<typeof PageHeader>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Tab: Story = {};
export const WithBack: Story = { args: { title: "Registrar a noite", back: { to: "/", label: "Início" } } };
