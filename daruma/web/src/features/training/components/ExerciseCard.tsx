import { useState } from "react";
import { useFieldArray, useForm, useWatch, type Control } from "react-hook-form";
import type { ExercisePlanResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { SelectField } from "@/components/form/SelectField";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { suggestionLine, type WorkoutFormValues } from "../utils/workoutForm";
import { SetRow } from "./SetRow";

type ExerciseCardProps = {
  control: Control<WorkoutFormValues>;
  index: number;
  /** The plan of the listed exercise; missing for one the catalog does not know. */
  plan?: ExercisePlanResponse;
  /** Every catalog exercise, for "Trocar exercício". */
  catalog: ExercisePlanResponse[];
  onMachineChange: (machineId: number) => void;
  onOtherMachine: () => void;
  onEditMachine: () => void;
  onSwap: (code: string) => void;
  onRemove: () => void;
  /** Opens with the exercise picker showing. */
  initiallySwapping?: boolean;
};

type PickerValues = { machine: string; swap: string };

/** One listed exercise: its machine, hint, sets and the ways to change any of them. */
export function ExerciseCard({
  control,
  index,
  plan,
  catalog,
  onMachineChange,
  onOtherMachine,
  onEditMachine,
  onSwap,
  onRemove,
  initiallySwapping = false,
}: ExerciseCardProps) {
  const text = copy.training.form.exercise;
  const base = `exercises.${index}` as const;
  const name = useWatch({ control, name: `${base}.name` });
  const machineId = useWatch({ control, name: `${base}.machineId` });
  const targetReps = useWatch({ control, name: `${base}.targetReps` });
  const rows = useFieldArray({ control, name: `${base}.rows` });
  // The field array keeps each row as it was appended; the typed values live in the form.
  const rowValues = useWatch({ control, name: `${base}.rows` });
  const [swapping, setSwapping] = useState(initiallySwapping);
  const { control: picker, reset } = useForm<PickerValues>({ values: { machine: String(machineId ?? ""), swap: "" } });

  const machines = plan?.machines ?? [];
  const hasMachines = plan?.equipment !== "HALTER" && plan?.equipment !== "PESO_CORPORAL";
  const current = machines.find((machine) => machine.id === machineId);
  const routine = useWatch({ control, name: `${base}.routine` });
  const hint = suggestionLine(plan, machineId, routine) ?? (current ? current.prefill : plan?.newMachine)?.hint;

  function addSet() {
    const last = rowValues.length > 0 ? rowValues[rowValues.length - 1] : undefined;
    rows.append({ done: false, load: last?.load ?? "", reps: last?.reps ?? "", unilateral: last?.unilateral ?? plan?.perSide ?? false });
  }

  return (
    <Panel title={name}>
      {machines.length > 1 && (
        <SelectField
          control={picker}
          name="machine"
          label={text.machine}
          options={machines.map((machine) => ({ value: String(machine.id), label: machine.name }))}
          onValueChange={(value) => onMachineChange(Number(value))}
        />
      )}
      {hint && <Text variant="secondary">{hint}</Text>}
      {rows.fields.map((field, position) => (
        <SetRow
          key={field.id}
          control={control}
          base={`${base}.rows.${position}`}
          equipment={plan?.equipment ?? "MAQUINA"}
          baseKg={current?.baseKg}
          repsPlaceholder={targetReps === null ? undefined : String(targetReps)}
          onRemove={() => rows.remove(position)}
        />
      ))}
      <div className="flex flex-col gap-2">
        <Button variant="outline" onClick={addSet}>
          {text.addSet}
        </Button>
        {hasMachines && (
          <Button variant="outline" onClick={onOtherMachine}>
            {text.otherMachine}
          </Button>
        )}
        {hasMachines && machineId !== null && (
          <Button variant="outline" onClick={onEditMachine}>
            {text.editMachine}
          </Button>
        )}
        <Button variant="outline" onClick={() => setSwapping((open) => !open)}>
          {text.swap}
        </Button>
        {swapping && (
          <SelectField
            control={picker}
            name="swap"
            label={text.swapTo}
            options={[{ value: "", label: "" }, ...catalog.map((exercise) => ({ value: exercise.code, label: exercise.name }))]}
            onValueChange={(code) => {
              if (code === "") return;
              setSwapping(false);
              reset();
              onSwap(code);
            }}
          />
        )}
        <Button variant="outline" onClick={onRemove}>
          {text.remove}
        </Button>
      </div>
    </Panel>
  );
}
