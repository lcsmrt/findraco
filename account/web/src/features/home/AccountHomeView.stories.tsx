import type { Meta, StoryObj } from "@storybook/react-vite";
import { MemoryRouter } from "react-router-dom";
import { expect, fn, within } from "storybook/test";
import { AccountHomeView } from "./AccountHomeView";

const meta = {
  component: AccountHomeView,
  args: { changePasswordHref: "/password", isSigningOut: false, onSignOut: fn() },
  decorators: [
    (Story) => (
      <MemoryRouter>
        <Story />
      </MemoryRouter>
    ),
  ],
} satisfies Meta<typeof AccountHomeView>;

export default meta;
type Story = StoryObj<typeof meta>;

export const Loading: Story = {};

export const SignedIn: Story = {
  args: { user: { id: 7, email: "ana@example.com", name: "Ana" } },
  play: async ({ canvasElement }) => {
    await expect(within(canvasElement).getByText("Signed in as ana@example.com")).toBeVisible();
  },
};
