import type { Meta, StoryObj } from "@storybook/react-vite";
import { MemoryRouter } from "react-router-dom";
import { expect, fn, userEvent, within } from "storybook/test";
import { SignInView } from "./SignInView";

const meta = {
  component: SignInView,
  args: {
    isSubmitting: false,
    forgotPasswordHref: "/forgot-password",
    signUpHref: "/sign-up",
    onSubmit: fn(async () => {}),
  },
  decorators: [
    (Story) => (
      <MemoryRouter>
        <Story />
      </MemoryRouter>
    ),
  ],
} satisfies Meta<typeof SignInView>;

export default meta;
type Story = StoryObj<typeof meta>;

export const Direct: Story = {};

export const ForAnApp: Story = {
  args: { appName: "Daruma" },
  play: async ({ canvasElement }) => {
    await expect(within(canvasElement).getByText("to continue to Daruma")).toBeVisible();
  },
};

export const WrongCredentials: Story = {
  args: { appName: "findraco", error: "problems.invalid-credentials" },
  play: async ({ canvasElement }) => {
    await expect(within(canvasElement).getByRole("alert")).toHaveTextContent("Wrong e-mail or password.");
  },
};

export const EmptyForm: Story = {
  play: async ({ canvasElement, args }) => {
    const canvas = within(canvasElement);
    await userEvent.click(canvas.getByRole("button", { name: "Sign in" }));
    await expect(await canvas.findByText("Enter your e-mail.")).toBeVisible();
    await expect(args.onSubmit).not.toHaveBeenCalled();
  },
};

export const Continuing: Story = {
  args: { appName: "Daruma", continuingTo: "/oauth2/authorize?client_id=daruma" },
  play: async ({ canvasElement }) => {
    const link = within(canvasElement).getByRole("link", { name: "Return to Daruma" });
    await expect(link).toHaveAttribute("href", "/oauth2/authorize?client_id=daruma");
  },
};
