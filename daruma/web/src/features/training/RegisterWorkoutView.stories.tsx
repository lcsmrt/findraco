import type { Meta, StoryObj } from "@storybook/react-vite";
import { userEvent, within } from "storybook/test";
import type { ExercisePlanResponse, RegisterResponse } from "@/api/dtos";
import { listFor, type WorkoutFormValues } from "./utils/workoutForm";
import { RegisterWorkoutView } from "./RegisterWorkoutView";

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

const register: RegisterResponse = {
  gameDay: "2026-12-08",
  gym: "Smart Fit",
  gyms: [{ name: "Smart Fit", machines: [{ id: 1, gym: "Smart Fit", exercise: "Supino reto com barra", equipment: "BARRA_LIVRE", name: "Barra olímpica", baseKg: 20 }] }],
  routines: [
    {
      code: "A",
      name: "Peito e tríceps",
      items: [
        { exercise: "Supino reto com barra", targetSets: 4, targetReps: 8 },
        { exercise: "Tríceps corda", targetSets: 3, targetReps: 12 },
      ],
    },
    { code: "B", name: "Vazia", items: [] },
  ],
  exercises: [bench, triceps],
};

function initial(routine: string): WorkoutFormValues {
  return {
    day: "2026-12-08",
    gym: "Smart Fit",
    routine,
    minutes: "",
    effort: "",
    exercises: listFor(register.routines.find((candidate) => candidate.code === routine), register),
  };
}

function none() {
  return undefined;
}

const meta = {
  title: "Training/RegisterWorkoutView",
  component: RegisterWorkoutView,
  args: {
    register,
    initial: initial("A"),
    onValues: none,
    onGymChange: none,
    onCreateGym: none,
    onCreateMachine: none,
    onUpdateMachine: none,
    onSubmit: none,
    onDiscard: none,
    isSubmitting: false,
    errorMessage: null,
  },
} satisfies Meta<typeof RegisterWorkoutView>;
export default meta;

type Story = StoryObj<typeof meta>;

export const PrefilledRoutine: Story = {};
export const EmptyRoutine: Story = { args: { initial: initial("B") } };
export const WithErrors: Story = {
  play: async ({ canvasElement }) => {
    await userEvent.click(within(canvasElement).getByRole("button", { name: "Salvar treino" }));
  },
};
export const FailedSave: Story = { args: { errorMessage: "Sem conexão — nada foi registrado." } };
