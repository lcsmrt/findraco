import type { Meta, StoryObj } from "@storybook/react-vite";
import { useState } from "react";
import { CheckToggle } from "./CheckToggle";

function Harness({ initial, disabled }: { initial: boolean; disabled?: boolean }) {
  const [checked, setChecked] = useState(initial);
  return (
    <div className="pixel-panel p-4">
      <CheckToggle label="Feita" checked={checked} onChange={setChecked} disabled={disabled} />
    </div>
  );
}

const meta = { title: "Form/CheckToggle", component: Harness } satisfies Meta<typeof Harness>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Off: Story = { args: { initial: false } };
export const On: Story = { args: { initial: true } };
export const Disabled: Story = { args: { initial: false, disabled: true } };
