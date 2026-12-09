import type { Meta, StoryObj } from "@storybook/react-vite";
import { expect, within } from "storybook/test";
import { ConsentView } from "./ConsentView";

const meta = {
  component: ConsentView,
  args: {
    isLoading: false,
    client: { name: "Claude", redirectHost: "claude.ai" },
    clientId: "https://claude.ai/oauth/mcp-oauth-client-metadata",
    scope: "daruma.read daruma.write",
    state: "consent-state",
  },
} satisfies Meta<typeof ConsentView>;

export default meta;
type Story = StoryObj<typeof meta>;

export const Loading: Story = { args: { isLoading: true } };

export const ForDaruma: Story = {
  play: async ({ canvasElement }) => {
    await expect(within(canvasElement).getByText("Record nights and mark folgas in Daruma")).toBeVisible();
  },
};

export const ForFindraco: Story = { args: { scope: "findraco.mcp" } };

export const UnknownApp: Story = { args: { client: undefined } };
