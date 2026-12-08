import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { Button } from "@/components/button/Button";
import { Notice } from "@/components/feedback/Notice";
import { FormField } from "@/components/form/FormField";
import { Panel } from "@/components/panel/Panel";
import { copy } from "@/copy/pt-BR";
import { machineFormSchema, type MachineFormValues } from "../utils/machineForm";
import { parseKg } from "../utils/workoutForm";

type MachineFormProps = {
  /** "create" names a new machine ("Outra máquina"); "edit" renames one and changes its base weight. */
  mode: "create" | "edit";
  initial?: { name: string; baseKg: number };
  onSubmit: (machine: { name: string; baseKg: number }) => void;
  onCancel: () => void;
  isSubmitting?: boolean;
  /** The sentence of the last refusal, such as a name already taken. */
  errorMessage?: string | null;
};

/** The name and base weight of one machine. */
export function MachineForm({ mode, initial, onSubmit, onCancel, isSubmitting = false, errorMessage }: MachineFormProps) {
  const text = copy.training.form.machine;
  const { control, handleSubmit } = useForm<MachineFormValues>({
    resolver: zodResolver(machineFormSchema),
    defaultValues: { name: initial?.name ?? "", baseKg: initial ? String(initial.baseKg).replace(".", ",") : "" },
  });
  const title = mode === "create" ? copy.training.form.exercise.otherMachine : copy.training.form.exercise.editMachine;
  return (
    <Panel title={title}>
      <form
        noValidate
        onSubmit={(event) => {
          event.stopPropagation();
          void handleSubmit((values) => onSubmit({ name: values.name.trim(), baseKg: parseKg(values.baseKg) }))(event);
        }}
        className="flex flex-col gap-4"
      >
        <FormField control={control} name="name" label={text.name} />
        <FormField control={control} name="baseKg" label={text.baseKg} inputMode="decimal" />
        {errorMessage && <Notice tone="error" title={errorMessage} />}
        <div className="flex flex-col gap-2">
          <Button type="submit" variant="outline" disabled={isSubmitting}>
            {mode === "create" ? text.create : text.save}
          </Button>
          <Button variant="outline" onClick={onCancel}>
            {text.cancel}
          </Button>
        </div>
      </form>
    </Panel>
  );
}
