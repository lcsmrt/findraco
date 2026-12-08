import type { Meta, StoryObj } from "@storybook/react-vite";
import { useForm } from "react-hook-form";
import { FormField } from "./FormField";

type Values = { name: string };

type Props = { value?: string; error?: string; disabled?: boolean };

function Harness({ value = "", error, disabled }: Props) {
  const { control } = useForm<Values>({
    defaultValues: { name: value },
    errors: error ? { name: { type: "required", message: error } } : undefined,
  });
  return (
    <div className="pixel-panel p-4">
      <FormField control={control} name="name" label="Nome" disabled={disabled} />
    </div>
  );
}

const meta = { title: "Form/FormField", component: Harness } satisfies Meta<typeof Harness>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Empty: Story = {};
export const Filled: Story = { args: { value: "Lucas" } };
export const WithError: Story = { args: { error: "Informe o nome." } };
export const Disabled: Story = { args: { disabled: true, value: "Lucas" } };
