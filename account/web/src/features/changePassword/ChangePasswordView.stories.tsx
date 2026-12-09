import type { Meta, StoryObj } from "@storybook/react-vite";
import { MemoryRouter } from "react-router-dom";
import { expect, fn, within } from "storybook/test";
import { ChangePasswordView } from "./ChangePasswordView";

const meta = {
  component: ChangePasswordView,
  args: {
    step: "form",
    isSubmitting: false,
    onSubmit: fn(),
    onConfirm: fn(),
    onCancel: fn(),
  },
  decorators: [
    (Story) => (
      <MemoryRouter>
        <Story />
      </MemoryRouter>
    ),
  ],
} satisfies Meta<typeof ChangePasswordView>;

export default meta;
type Story = StoryObj<typeof meta>;

export const Loading: Story = { args: { step: "loading" } };

export const Form: Story = { args: { app: { name: "findraco" } } };

export const ConfirmWarnsAboutClaude: Story = {
  args: { step: "confirm", app: { name: "findraco" } },
  play: async ({ canvasElement }) => {
    await expect(within(canvasElement).getByRole("alert")).toHaveTextContent("disconnects Claude's connectors");
  },
};

export const WrongCurrentPassword: Story = {
  args: { step: "confirm", error: "problems.current-password-wrong" },
};

export const Done: Story = {
  args: { step: "done", app: { name: "findraco", homeUri: "https://findraco.lcsmrt.com/" } },
};
