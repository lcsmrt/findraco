import type { Meta, StoryObj } from "@storybook/react-vite";
import { useForm } from "react-hook-form";
import { SelectField } from "./SelectField";

type Values = { kind: string };

type Props = { value?: string; error?: string; disabled?: boolean };

function Harness({ value = "a", error, disabled }: Props) {
  const { control } = useForm<Values>({
    defaultValues: { kind: value },
    errors: error ? { kind: { type: "required", message: error } } : undefined,
  });
  return (
    <div className="pixel-panel p-4">
      <SelectField
        control={control}
        name="kind"
        label="Tipo"
        disabled={disabled}
        options={[
          { value: "a", label: "Força" },
          { value: "b", label: "Resistência" },
        ]}
      />
    </div>
  );
}

const meta = { title: "Form/SelectField", component: Harness } satisfies Meta<typeof Harness>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Empty: Story = {};
export const Filled: Story = { args: { value: "b" } };
export const WithError: Story = { args: { error: "Escolha um tipo." } };
export const Disabled: Story = { args: { disabled: true } };
