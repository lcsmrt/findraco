import { useState } from "react";
import type { GymResponse, MachineResponse, UpdateMachineRequest } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { Panel } from "@/components/panel/Panel";
import { Heading } from "@/components/typography/Heading";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { formatNumber } from "@/lib/numbers";
import { MachineForm } from "./MachineForm";

export type MachinesPanelProps = {
  gyms: GymResponse[];
  /** Renames the machine and sets its base weight; `onDone` runs once it is saved. */
  onUpdate: (request: UpdateMachineRequest, onDone: () => void) => void;
  isSaving?: boolean;
  /** The sentence of the last refusal, such as a name already taken. */
  errorMessage?: string | null;
};

/** Each gym's machines with their base weight, and the way to rename one or change its base. */
export function MachinesPanel({ gyms, onUpdate, isSaving, errorMessage }: MachinesPanelProps) {
  const text = copy.training.machines;
  const [editing, setEditing] = useState<MachineResponse | null>(null);
  // A dumbbell or bodyweight exercise has a machine row for its sets but no base to edit.
  const withMachines = gyms
    .map((gym) => ({ ...gym, machines: gym.machines.filter((machine) => machine.equipment !== "HALTER" && machine.equipment !== "PESO_CORPORAL") }))
    .filter((gym) => gym.machines.length > 0);
  if (withMachines.length === 0) return null;

  return (
    <>
      <Panel title={text.title}>
        {withMachines.map((gym) => (
          <div key={gym.name} className="flex flex-col gap-3">
            <Heading level={3} variant="label">
              {gym.name}
            </Heading>
            <ul className="flex flex-col gap-3">
              {gym.machines.map((machine) => (
                <li key={machine.id} className="flex items-center justify-between gap-3">
                  <Text variant="body">{text.line(machine.exercise, machine.name, copy.chart.kg(formatNumber(machine.baseKg)))}</Text>
                  <Button variant="outline" onClick={() => setEditing(machine)}>
                    {text.edit}
                  </Button>
                </li>
              ))}
            </ul>
          </div>
        ))}
      </Panel>
      {editing && (
        <MachineForm
          key={editing.id}
          mode="edit"
          initial={{ name: editing.name, baseKg: editing.baseKg }}
          onSubmit={({ name, baseKg }) => onUpdate({ id: editing.id, body: { name, baseKg } }, () => setEditing(null))}
          onCancel={() => setEditing(null)}
          isSubmitting={isSaving}
          errorMessage={errorMessage}
        />
      )}
    </>
  );
}
