import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { useForm } from "react-hook-form";
import { describe, expect, it, vi } from "vitest";
import { buildRegister } from "@/test/trainingFixture";
import { entryFor, type WorkoutFormValues } from "../utils/workoutForm";
import { ExerciseCard } from "./ExerciseCard";

const register = buildRegister();
const [bench] = register.exercises;
const twoMachines = {
  ...bench!,
  machines: [...bench!.machines, { id: 2, name: "Smith", baseKg: 15, prefill: { kind: "NONE" as const, sets: [], hint: null, suggestions: [] } }],
};

type HarnessProps = { onMachineChange: (id: number) => void; onSwap: (code: string) => void; equipment?: "HALTER" };

function Harness({ onMachineChange, onSwap, equipment }: HarnessProps) {
  const plan = equipment ? { ...twoMachines, equipment } : twoMachines;
  const { control } = useForm<WorkoutFormValues>({
    defaultValues: { day: "", gym: "", routine: "", minutes: "", effort: "", exercises: [entryFor(plan, { sets: 3, reps: 8 })] },
  });
  return (
    <ExerciseCard
      control={control}
      index={0}
      plan={plan}
      catalog={register.exercises}
      onMachineChange={onMachineChange}
      onOtherMachine={() => undefined}
      onEditMachine={() => undefined}
      onSwap={onSwap}
      onRemove={() => undefined}
    />
  );
}

describe("ExerciseCard", () => {
  it("adds and removes sets and reports a machine switch and a swap", async () => {
    const onMachineChange = vi.fn();
    const onSwap = vi.fn();
    render(<Harness onMachineChange={onMachineChange} onSwap={onSwap} />);
    expect(screen.getAllByRole("button", { name: "Remover série" })).toHaveLength(1);
    await userEvent.click(screen.getByRole("button", { name: "Adicionar série" }));
    expect(screen.getAllByRole("button", { name: "Remover série" })).toHaveLength(2);
    await userEvent.click(screen.getAllByRole("button", { name: "Remover série" })[0]!);
    expect(screen.getAllByRole("button", { name: "Remover série" })).toHaveLength(1);

    await userEvent.selectOptions(screen.getByLabelText("Máquina"), "2");
    expect(onMachineChange).toHaveBeenCalledWith(2);

    await userEvent.click(screen.getByRole("button", { name: "Trocar exercício" }));
    await userEvent.selectOptions(screen.getByLabelText("Trocar por"), "TRICEPS_CORDA");
    expect(onSwap).toHaveBeenCalledWith("TRICEPS_CORDA");
  });

  it("hides the machine buttons for a dumbbell exercise", () => {
    render(<Harness onMachineChange={vi.fn()} onSwap={vi.fn()} equipment="HALTER" />);
    expect(screen.queryByRole("button", { name: "Outra máquina" })).toBeNull();
    expect(screen.queryByRole("button", { name: "Editar máquina" })).toBeNull();
  });
});
