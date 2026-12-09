import type { Meta, StoryObj } from "@storybook/react-vite";
import { fn } from "storybook/test";
import { LoadFailedView } from "./LoadFailedView";

const meta = { title: "Feedback/LoadFailedView", component: LoadFailedView, args: { onRetry: fn() } } satisfies Meta<typeof LoadFailedView>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Default: Story = {};
