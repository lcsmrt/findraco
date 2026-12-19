import type { Meta, StoryObj } from "@storybook/react-vite";
import { RepFilter } from "./RepFilter";

const meta = { title: "Training/RepFilter", component: RepFilter, args: { onChange: () => undefined } } satisfies Meta<typeof RepFilter>;
export default meta;

type Story = StoryObj<typeof meta>;

export const UpToTen: Story = { args: { value: "upToTen" } };
export const AllWithWarning: Story = { args: { value: "all" } };
