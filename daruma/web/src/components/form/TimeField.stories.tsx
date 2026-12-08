import type { Meta, StoryObj } from "@storybook/react-vite";
import { useForm } from "react-hook-form";
import { TimeField } from "./TimeField";

type Values = { slept: string };

type Props = { value?: string; error?: string; disabled?: boolean };

function Harness({ value = "", error, disabled }: Props) {
  const { control } = useForm<Values>({
    defaultValues: { slept: value },
    errors: error ? { slept: { type: "required", message: error } } : undefined,
  });
  return (
    <div className="pixel-panel p-4">
      <TimeField control={control} name="slept" label="Dormiu às" disabled={disabled} />
    </div>
  );
}

const meta = { title: "Form/TimeField", component: Harness } satisfies Meta<typeof Harness>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Empty: Story = {};
export const Filled: Story = { args: { value: "23:30" } };
export const WithError: Story = { args: { error: "Informe a hora." } };
export const Disabled: Story = { args: { disabled: true, value: "23:30" } };
