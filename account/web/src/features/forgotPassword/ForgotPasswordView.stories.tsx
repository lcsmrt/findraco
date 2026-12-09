import type { Meta, StoryObj } from "@storybook/react-vite";
import { MemoryRouter } from "react-router-dom";
import { expect, fn, within } from "storybook/test";
import { ForgotPasswordView } from "./ForgotPasswordView";

const meta = {
  component: ForgotPasswordView,
  args: { isSubmitting: false, signInHref: "/sign-in", onSubmit: fn(async () => {}) },
  decorators: [
    (Story) => (
      <MemoryRouter>
        <Story />
      </MemoryRouter>
    ),
  ],
} satisfies Meta<typeof ForgotPasswordView>;

export default meta;
type Story = StoryObj<typeof meta>;

export const Asking: Story = {};

export const RateLimited: Story = {
  args: { error: "problems.rate-limited" },
};

export const Sent: Story = {
  args: { sentTo: "ana@example.com" },
  play: async ({ canvasElement }) => {
    await expect(within(canvasElement).getByRole("heading", { name: "Check your e-mail" })).toBeVisible();
  },
};
