import type { Meta, StoryObj } from "@storybook/react-vite";
import { useForm } from "react-hook-form";
import type { ExercisePlanResponse } from "@/api/dtos";
import { entryFor, type WorkoutFormValues } from "../utils/workoutForm";
import { ExerciseCard } from "./ExerciseCard";

const bench: ExercisePlanResponse = {
  code: "SUPINO_RETO_BARRA",
  name: "Supino reto com barra",
  equipment: "BARRA_LIVRE",
  convertible: true,
  perSide: false,
  defaultMachineId: 1,
  machines: [{ id: 1, name: "Barra olímpica", baseKg: 20, prefill: { kind: "OWN", sets: [{ addedKg: 40, reps: 8, unilateral: false }], hint: null, suggestions: [] } }],
  newMachine: { kind: "NONE", sets: [], hint: null, suggestions: [] },
};

const triceps: ExercisePlanResponse = {
  code: "TRICEPS_CORDA",
  name: "Tríceps corda",
  equipment: "CABO",
  convertible: false,
  perSide: false,
  defaultMachineId: null,
  machines: [],
  newMachine: { kind: "NONE", sets: [], hint: null, suggestions: [] },
};

type Props = { plan: ExercisePlanResponse; machineId?: number | null; swapping?: boolean; routine?: string };

function Harness({ plan, machineId, swapping, routine }: Props) {
  const entry = entryFor(plan, { sets: 3, reps: 12 }, routine ?? null);
  const { control } = useForm<WorkoutFormValues>({
    defaultValues: {
      day: "2026-12-08",
      gym: "Smart Fit",
      routine: "A",
      minutes: "",
      effort: "",
      exercises: [machineId === undefined ? entry : { ...entry, machineId }],
    },
  });
  return (
    <div className="flex flex-col gap-4">
      <ExerciseCard
        control={control}
        index={0}
        plan={plan}
        catalog={[bench, triceps]}
        onMachineChange={() => undefined}
        onOtherMachine={() => undefined}
        onEditMachine={() => undefined}
        onSwap={() => undefined}
        onRemove={() => undefined}
        initiallySwapping={swapping}
      />
    </div>
  );
}


const twoMachines: ExercisePlanResponse = {
  ...bench,
  machines: [
    ...bench.machines,
    { id: 2, name: "Smith", baseKg: 15, prefill: { kind: "CHAIN", sets: [{ addedKg: 30, reps: 8, unilateral: false }], hint: null, suggestions: [] } },
  ],
};

const hinted: ExercisePlanResponse = {
  ...triceps,
  defaultMachineId: 7,
  machines: [
    {
      id: 7,
      name: "Polia",
      baseKg: 0,
      prefill: { kind: "HINT", sets: [{ addedKg: null, reps: 12, unilateral: false }], hint: "Última vez: 25 kg em Corda (Bulk Fit)", suggestions: [] },
    },
  ],
};

const suggested: ExercisePlanResponse = {
  ...bench,
  machines: [
    {
      id: 1,
      name: "Barra olímpica",
      baseKg: 20,
      prefill: {
        kind: "OWN",
        sets: [{ addedKg: 40, reps: 8, unilateral: false }],
        hint: null,
        suggestions: [{ routine: "A", sets: [{ addedKg: 42.5, reps: 8, unilateral: false }], line: "Bateu 4×8 com 40 kg: sobe para 42,5 kg" }],
      },
    },
  ],
};

const meta = { title: "Training/ExerciseCard", component: Harness } satisfies Meta<typeof Harness>;
export default meta;

type Story = StoryObj<typeof meta>;

export const OneMachineWithHistory: Story = { args: { plan: bench } };
export const TwoMachines: Story = { args: { plan: twoMachines } };
export const WithHint: Story = { args: { plan: hinted } };
export const WithSuggestion: Story = { args: { plan: suggested, routine: "A" } };
export const NeverRecorded: Story = { args: { plan: triceps } };
export const Swapping: Story = { args: { plan: bench, swapping: true } };
