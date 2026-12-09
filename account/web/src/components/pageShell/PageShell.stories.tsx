import type { Meta, StoryObj } from "@storybook/react-vite";
import { AuthCard } from "@/components/authCard/AuthCard";
import { PageShell } from "./PageShell";

const meta = {
  component: PageShell,
  args: { children: <AuthCard title="Sign in" description="to continue to Daruma" /> },
} satisfies Meta<typeof PageShell>;

export default meta;
type Story = StoryObj<typeof meta>;

export const WithACard: Story = {};
