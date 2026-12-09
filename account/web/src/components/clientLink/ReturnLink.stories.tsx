import type { Meta, StoryObj } from "@storybook/react-vite";
import { MemoryRouter } from "react-router-dom";
import { expect, within } from "storybook/test";
import { ReturnLink } from "./ReturnLink";

const meta = {
  component: ReturnLink,
  decorators: [
    (Story) => (
      <MemoryRouter>
        <Story />
      </MemoryRouter>
    ),
  ],
} satisfies Meta<typeof ReturnLink>;

export default meta;
type Story = StoryObj<typeof meta>;

export const ToTheApp: Story = {
  args: { app: { name: "Daruma", homeUri: "https://daruma.lcsmrt.com/" } },
  play: async ({ canvasElement }) => {
    const link = within(canvasElement).getByRole("link", { name: "Return to Daruma" });
    await expect(link).toHaveAttribute("href", "https://daruma.lcsmrt.com/");
  },
};

export const ToTheAccount: Story = {
  args: {},
  play: async ({ canvasElement }) => {
    const link = within(canvasElement).getByRole("link", { name: "Go to your account" });
    await expect(link).toHaveAttribute("href", "/");
  },
};
