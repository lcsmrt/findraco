import { useState } from "react";
import { useForm } from "react-hook-form";
import type { GymResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { FormField } from "@/components/form/FormField";
import { SelectField } from "@/components/form/SelectField";
import { copy } from "@/copy/pt-BR";

type GymPickerProps = {
  gyms: GymResponse[];
  /** The chosen gym's name, or "" when none is chosen. */
  value: string;
  onChange: (gym: string) => void;
  /** Creates the gym by the name typed; the screen then chooses it. */
  onCreate: (name: string) => void;
  isCreating?: boolean;
  /** Opens with the name field showing. */
  initiallyCreating?: boolean;
};

type PickerValues = { gym: string; name: string };

/** The gyms to choose from and the way to name a new one. */
export function GymPicker({ gyms, value, onChange, onCreate, isCreating = false, initiallyCreating = false }: GymPickerProps) {
  const text = copy.training.form.gym;
  const [naming, setNaming] = useState(initiallyCreating);
  const { control, getValues, setError, reset } = useForm<PickerValues>({ values: { gym: value, name: "" } });
  const options = [...(value === "" ? [{ value: "", label: text.none }] : []), ...gyms.map((gym) => ({ value: gym.name, label: gym.name }))];

  function create() {
    const name = getValues("name").trim();
    if (name === "") {
      setError("name", { type: "required", message: copy.training.form.validation.gymName });
      return;
    }
    onCreate(name);
    setNaming(false);
    reset();
  }

  return (
    <div className="flex flex-col gap-3">
      <SelectField control={control} name="gym" label={text.label} options={options} onValueChange={onChange} />
      {naming ? (
        <div className="flex flex-col gap-2">
          <FormField control={control} name="name" label={text.name} />
          <Button variant="outline" onClick={create} disabled={isCreating}>
            {text.create}
          </Button>
        </div>
      ) : (
        <Button variant="outline" onClick={() => setNaming(true)}>
          {text.new}
        </Button>
      )}
    </div>
  );
}
