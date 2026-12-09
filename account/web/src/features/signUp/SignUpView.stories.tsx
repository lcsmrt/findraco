import type { Meta, StoryObj } from "@storybook/react-vite";
import { MemoryRouter } from "react-router-dom";
import { expect, fn, userEvent, within } from "storybook/test";
import { SignUpView } from "./SignUpView";

const meta = {
  component: SignUpView,
  args: { isSubmitting: false, signInHref: "/sign-in", onSubmit: fn(async () => {}) },
  decorators: [
    (Story) => (
      <MemoryRouter>
        <Story />
      </MemoryRouter>
    ),
  ],
} satisfies Meta<typeof SignUpView>;

export default meta;
type Story = StoryObj<typeof meta>;

export const ForAnApp: Story = {
  args: { appName: "findraco" },
  play: async ({ canvasElement }) => {
    await expect(within(canvasElement).getByText("to continue to findraco")).toBeVisible();
  },
};

export const EmailTaken: Story = {
  args: { error: "problems.email-taken" },
};

export const ShortPassword: Story = {
  play: async ({ canvasElement, args }) => {
    const canvas = within(canvasElement);
    await userEvent.type(canvas.getByLabelText("Name"), "Ana");
    await userEvent.type(canvas.getByLabelText("E-mail"), "ana@example.com");
    await userEvent.type(canvas.getByLabelText("Password"), "short");
    await userEvent.click(canvas.getByRole("button", { name: "Create account" }));
    await expect(await canvas.findByText("The password must have 8 to 128 characters.")).toBeVisible();
    await expect(args.onSubmit).not.toHaveBeenCalled();
  },
};

export const Continuing: Story = {
  args: { appName: "findraco", continuingTo: "/oauth2/authorize?client_id=findraco" },
};
