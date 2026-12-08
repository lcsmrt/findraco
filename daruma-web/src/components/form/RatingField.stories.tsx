import type { Meta, StoryObj } from "@storybook/react-vite";
import { useForm } from "react-hook-form";
import { RatingField } from "./RatingField";

type Values = { feeling: number | undefined };

function Harness({ initial, goodEnd }: { initial?: number; goodEnd: "min" | "max" }) {
  const { control } = useForm<Values>({ defaultValues: { feeling: initial } });
  return (
    <div className="pixel-panel p-4">
      <RatingField control={control} name="feeling" label="Como você acordou?" max={5} anchors={{ min: "péssimo", max: "ótimo" }} goodEnd={goodEnd} />
    </div>
  );
}

const meta = { title: "Form/RatingField", component: Harness } satisfies Meta<typeof Harness>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Empty: Story = { args: { goodEnd: "max" } };
export const Selected: Story = { args: { goodEnd: "max", initial: 4 } };
export const GoodEndIsLow: Story = { args: { goodEnd: "min", initial: 2 } };
