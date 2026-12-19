import type { Meta, StoryObj } from "@storybook/react-vite";
import { useForm } from "react-hook-form";
import type { WorkoutFormValues, WorkoutSetRow } from "../utils/workoutForm";
import { SetRow } from "./SetRow";

type Props = {
  row: WorkoutSetRow;
  equipment?: "BARRA_LIVRE" | "HALTER";
  placeholder?: string;
  errors?: boolean;
};

function Harness({ row, equipment = "BARRA_LIVRE", placeholder, errors }: Props) {
  const { control } = useForm<WorkoutFormValues>({
    defaultValues: {
      day: "2026-12-08",
      gym: "Smart Fit",
      routine: "A",
      minutes: "",
      effort: "",
      exercises: [{ exercise: "SUPINO_RETO_BARRA", name: "Supino reto com barra", machineId: 1, targetReps: 8, rows: [row] }],
    },
    errors: errors
      ? {
          exercises: [
            { rows: [{ load: { type: "custom", message: "Informe a carga, de 0 a 500 kg." }, reps: { type: "custom", message: "Informe as repetições, de 1 a 100." } }] },
          ],
        }
      : undefined,
  });
  return (
    <div className="pixel-panel p-4">
      <SetRow control={control} base="exercises.0.rows.0" equipment={equipment} repsPlaceholder={placeholder} onRemove={() => undefined} />
    </div>
  );
}

const meta = { title: "Training/SetRow", component: Harness } satisfies Meta<typeof Harness>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Prefilled: Story = { args: { row: { done: false, load: "40", reps: "8", unilateral: false } } };
export const EmptyWithPlaceholder: Story = { args: { row: { done: false, load: "", reps: "", unilateral: false }, placeholder: "12" } };
export const Unilateral: Story = { args: { row: { done: true, load: "40", reps: "8", unilateral: true } } };
export const Dumbbell: Story = { args: { row: { done: false, load: "17,5", reps: "10", unilateral: false }, equipment: "HALTER" } };
export const WithErrors: Story = { args: { row: { done: true, load: "", reps: "", unilateral: false }, errors: true } };
export const WarmUp: Story = { args: { row: { done: true, load: "0", reps: "15", unilateral: false, warmup: true } } };
