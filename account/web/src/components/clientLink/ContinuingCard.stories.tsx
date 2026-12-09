import type { Meta, StoryObj } from "@storybook/react-vite";
import { expect, within } from "storybook/test";
import { ContinuingCard } from "./ContinuingCard";

const meta = {
  component: ContinuingCard,
  args: { destination: "/oauth2/authorize?client_id=daruma" },
} satisfies Meta<typeof ContinuingCard>;

export default meta;
type Story = StoryObj<typeof meta>;

export const ToAnApp: Story = {
  args: { appName: "Daruma" },
  play: async ({ canvasElement }) => {
    await expect(within(canvasElement).getByText("Signed in. Taking you to Daruma…")).toBeVisible();
  },
};

export const ToTheAccount: Story = {};
