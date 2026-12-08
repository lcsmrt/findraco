import type { Meta, StoryObj } from "@storybook/react-vite";
import { useForm } from "react-hook-form";
import { YesNoField } from "./YesNoField";

type Values = { still: boolean | undefined };

function Harness({ initial }: { initial?: boolean }) {
  const { control } = useForm<Values>({ defaultValues: { still: initial } });
  return (
    <div className="pixel-panel p-4">
      <YesNoField control={control} name="still" label="Ainda sente dor no quadríceps?" />
    </div>
  );
}

const meta = { title: "Form/YesNoField", component: Harness } satisfies Meta<typeof Harness>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Empty: Story = {};
export const Yes: Story = { args: { initial: true } };
export const No: Story = { args: { initial: false } };
