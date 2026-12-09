import type { Meta, StoryObj } from "@storybook/react-vite";
import { MemoryRouter } from "react-router-dom";
import { expect, within } from "storybook/test";
import { SignedOutView } from "./SignedOutView";

const meta = {
  component: SignedOutView,
  args: { signInHref: "/sign-in" },
  decorators: [
    (Story) => (
      <MemoryRouter>
        <Story />
      </MemoryRouter>
    ),
  ],
} satisfies Meta<typeof SignedOutView>;

export default meta;
type Story = StoryObj<typeof meta>;

export const FromAnApp: Story = {
  args: { app: { name: "Daruma", homeUri: "https://daruma.lcsmrt.com/" }, signInHref: "/sign-in?client_id=daruma" },
  play: async ({ canvasElement }) => {
    const canvas = within(canvasElement);
    await expect(canvas.getByRole("link", { name: "Return to Daruma" })).toHaveAttribute(
      "href",
      "https://daruma.lcsmrt.com/",
    );
  },
};

export const FromTheAccount: Story = {};
