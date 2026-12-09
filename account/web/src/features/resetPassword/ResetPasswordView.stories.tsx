import type { Meta, StoryObj } from "@storybook/react-vite";
import { MemoryRouter } from "react-router-dom";
import { expect, fn, within } from "storybook/test";
import { ResetPasswordView } from "./ResetPasswordView";

const meta = {
  component: ResetPasswordView,
  args: {
    state: "form",
    isSubmitting: false,
    forgotPasswordHref: "/forgot-password",
    onSubmit: fn(async () => {}),
  },
  decorators: [
    (Story) => (
      <MemoryRouter>
        <Story />
      </MemoryRouter>
    ),
  ],
} satisfies Meta<typeof ResetPasswordView>;

export default meta;
type Story = StoryObj<typeof meta>;

export const Checking: Story = { args: { state: "checking" } };

export const Form: Story = {};

export const ExpiredLink: Story = {
  args: { state: "invalid" },
  play: async ({ canvasElement }) => {
    await expect(within(canvasElement).getByRole("link", { name: "Ask for a new link" })).toBeVisible();
  },
};

export const DoneFromAnApp: Story = {
  args: { state: "done", app: { name: "Daruma", homeUri: "https://daruma.lcsmrt.com/" } },
  play: async ({ canvasElement }) => {
    await expect(within(canvasElement).getByRole("link", { name: "Return to Daruma" })).toBeVisible();
  },
};

export const DoneWithoutAnApp: Story = { args: { state: "done" } };
