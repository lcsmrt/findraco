import { zodResolver } from "@hookform/resolvers/zod";
import { useEffect, useState } from "react";
import { useFieldArray, useForm } from "react-hook-form";
import { copy } from "@/copy/pt-BR";
import type { CreateMachineRequest, MachineResponse, RegisterResponse, UpdateMachineRequest } from "@/api/dtos";
import {
  entryFor,
  exerciseRows,
  listFor,
  swapExercise,
  workoutFormSchema,
  type WorkoutExerciseEntry,
  type WorkoutFormValues,
} from "./utils/workoutForm";

export type MachineWrites = {
  /** Creates the machine; `onDone` runs once it exists. */
  onCreateMachine: (body: CreateMachineRequest["body"], onDone: (machine: MachineResponse) => void) => void;
  /** Renames the machine and sets its base weight; `onDone` runs once it is saved. */
  onUpdateMachine: (request: UpdateMachineRequest, onDone: () => void) => void;
};

type Options = MachineWrites & {
  register: RegisterResponse;
  initial: WorkoutFormValues;
  /** Told the values after every change, for the draft. */
  onValues: (values: WorkoutFormValues) => void;
  onGymChange: (values: WorkoutFormValues, gym: string) => void;
};

export type MachineEditor = { index: number; mode: "create" | "edit" };

/** The workout form and the ways the list of exercises changes: routine, machine, swap, add, remove. */
export function useRegisterWorkoutForm({ register, initial, onValues, onGymChange, onCreateMachine, onUpdateMachine }: Options) {
  const form = useForm<WorkoutFormValues>({ resolver: zodResolver(workoutFormSchema), defaultValues: initial });
  const { control, getValues, watch } = form;
  const list = useFieldArray({ control, name: "exercises" });
  const adder = useForm<{ add: string }>({ defaultValues: { add: "" } });
  const [editor, setEditor] = useState<MachineEditor | null>(null);

  useEffect(() => {
    const subscription = watch(() => onValues(getValues()));
    return () => subscription.unsubscribe();
  }, [watch, getValues, onValues]);

  function planOf(code: string) {
    return register.exercises.find((plan) => plan.code === code);
  }

  function setMachine(index: number, machineId: number) {
    const entry = getValues(`exercises.${index}`);
    const plan = planOf(entry.exercise);
    if (!plan) return;
    const target = entry.targetReps === null ? null : { sets: entry.rows.length, reps: entry.targetReps };
    list.update(index, { ...entry, machineId, rows: exerciseRows(plan, machineId, target, entry.routine ?? null) });
  }

  function submitMachine({ name, baseKg }: { name: string; baseKg: number }) {
    if (!editor) return;
    const entry = getValues(`exercises.${editor.index}`);
    function close() {
      setEditor(null);
    }
    if (editor.mode === "edit" && entry.machineId !== null) {
      onUpdateMachine({ id: entry.machineId, body: { name, baseKg } }, close);
      return;
    }
    onCreateMachine({ gym: getValues("gym"), exercise: entry.exercise, name, baseKg }, (created) => {
      setMachine(editor.index, created.id);
      close();
    });
  }

  const editing = editor ? getValues(`exercises.${editor.index}`) : null;
  const machine = editing ? planOf(editing.exercise)?.machines.find((candidate) => candidate.id === editing.machineId) : undefined;

  return {
    form,
    routineOptions: [
      { value: "", label: copy.training.form.noRoutine },
      ...register.routines.map((routine) => ({ value: routine.code, label: `${routine.code} · ${routine.name}` })),
    ],
    catalogOptions: [{ value: "", label: "" }, ...register.exercises.map((plan) => ({ value: plan.code, label: plan.name }))],
    editorInitial: editor?.mode === "edit" && machine ? { name: machine.name, baseKg: machine.baseKg } : undefined,
    fields: list.fields,
    adder,
    editor,
    plans: register.exercises,
    planOf,
    setMachine,
    submitMachine,
    closeEditor: () => setEditor(null),
    openEditor: (index: number, mode: MachineEditor["mode"]) => setEditor({ index, mode }),
    changeGym: (gym: string) => onGymChange(getValues(), gym),
    changeRoutine: (code: string) => list.replace(listFor(register.routines.find((routine) => routine.code === code), register)),
    swap: (index: number, code: string) => {
      const plan = planOf(code);
      if (plan) list.update(index, swapExercise(getValues("exercises"), index, plan)[index] as WorkoutExerciseEntry);
    },
    add: (code: string) => {
      const plan = planOf(code);
      if (plan) list.append(entryFor(plan, null));
      adder.reset();
    },
    remove: list.remove,
  };
}
