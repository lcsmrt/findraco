import type { RegisterResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { Notice } from "@/components/feedback/Notice";
import { FormField } from "@/components/form/FormField";
import { RatingField } from "@/components/form/RatingField";
import { SelectField } from "@/components/form/SelectField";
import { Panel } from "@/components/panel/Panel";
import { copy } from "@/copy/pt-BR";
import { ExerciseCard } from "./components/ExerciseCard";
import { GymPicker } from "./components/GymPicker";
import { MachineForm } from "./components/MachineForm";
import { useRegisterWorkoutForm, type MachineWrites } from "./useRegisterWorkoutForm";
import type { WorkoutFormValues } from "./utils/workoutForm";

type RegisterWorkoutViewProps = MachineWrites & {
  register: RegisterResponse;
  /** The values the form starts with: the routine's list, or a draft. */
  initial: WorkoutFormValues;
  onValues: (values: WorkoutFormValues) => void;
  onGymChange: (values: WorkoutFormValues, gym: string) => void;
  onCreateGym: (values: WorkoutFormValues, name: string) => void;
  onSubmit: (values: WorkoutFormValues) => void;
  onDiscard: () => void;
  isSubmitting: boolean;
  isCreatingGym?: boolean;
  /** The sentence of the last failed save, if any. */
  errorMessage: string | null;
  gymError?: string | null;
  /** The sentence of the last refused machine, such as a name already taken. */
  machineError?: string | null;
};

/** The register screen: day, gym, routine, the exercises with their sets, minutes and effort. */
export function RegisterWorkoutView(props: RegisterWorkoutViewProps) {
  const { register, onSubmit, onDiscard, isSubmitting, errorMessage } = props;
  const text = copy.training.form;
  const state = useRegisterWorkoutForm(props);
  const { control, handleSubmit, getValues, watch } = state.form;
  const save = handleSubmit(onSubmit);

  return (
    <div className="flex flex-col gap-6">
      <form onSubmit={(event) => void save(event)} noValidate className="flex flex-col gap-4">
        <Panel>
          <FormField control={control} name="day" label={text.day} type="date" />
          <GymPicker
            gyms={register.gyms}
            value={watch("gym")}
            onChange={state.changeGym}
            onCreate={(name) => props.onCreateGym(getValues(), name)}
            isCreating={props.isCreatingGym}
          />
          {props.gymError && <Notice tone="error" title={props.gymError} />}
          <SelectField control={control} name="routine" label={text.routine} options={state.routineOptions} onValueChange={state.changeRoutine} />
        </Panel>
        {state.fields.map((field, index) => (
          <ExerciseCard
            key={field.id}
            control={control}
            index={index}
            plan={state.planOf(field.exercise)}
            catalog={state.plans}
            onMachineChange={(id) => state.setMachine(index, id)}
            onOtherMachine={() => state.openEditor(index, "create")}
            onEditMachine={() => state.openEditor(index, "edit")}
            onSwap={(code) => state.swap(index, code)}
            onRemove={() => state.remove(index)}
          />
        ))}
        <SelectField control={state.adder.control} name="add" label={text.addExercise} options={state.catalogOptions} onValueChange={(code) => code !== "" && state.add(code)} />
        <Panel>
          <FormField control={control} name="minutes" label={text.minutes} inputMode="numeric" />
          <RatingField control={control} name="effort" label={text.effort} min={0} max={10} asText anchors={text.effortAnchors} goodEnd="min" />
        </Panel>
        {errorMessage && (
          <>
            <Notice tone="error" title={errorMessage} />
            <Button variant="outline" onClick={() => void save()} disabled={isSubmitting}>
              {copy.session.retry}
            </Button>
          </>
        )}
        <Button type="submit" block disabled={isSubmitting}>
          {isSubmitting ? text.saving : text.save}
        </Button>
        <Button variant="outline" block onClick={onDiscard}>
          {text.discard}
        </Button>
      </form>
      {state.editor && (
        <MachineForm
          key={`${state.editor.index}-${state.editor.mode}`}
          mode={state.editor.mode}
          initial={state.editorInitial}
          onSubmit={state.submitMachine}
          onCancel={state.closeEditor}
          errorMessage={props.machineError}
        />
      )}
    </div>
  );
}
