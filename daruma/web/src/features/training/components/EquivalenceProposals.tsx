import { useState } from "react";
import { useForm } from "react-hook-form";
import type { EquivalenceProposalResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { Notice } from "@/components/feedback/Notice";
import { FormField } from "@/components/form/FormField";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { formatNumber } from "@/lib/numbers";
import { parseKg } from "../utils/workoutForm";

export type ProposalLoads = { loadA: number; loadB: number };

export type EquivalenceProposalsProps = {
  proposals: EquivalenceProposalResponse[];
  onSave: (proposal: EquivalenceProposalResponse, loads: ProposalLoads) => void;
  onDismiss: (proposal: EquivalenceProposalResponse) => void;
  isSaving?: boolean;
  /** The sentence of the last refused save. */
  errorMessage?: string | null;
};

type CardValues = { loadA: string; loadB: string };

function kg(value: number): string {
  return copy.chart.kg(formatNumber(value));
}

function kgText(kg: number): string {
  return String(kg).replace(".", ",");
}

function ProposalCard({ proposal, onSave, onDismiss, isSaving }: Omit<EquivalenceProposalsProps, "proposals" | "errorMessage"> & { proposal: EquivalenceProposalResponse }) {
  const text = copy.training.proposals;
  const [invalid, setInvalid] = useState(false);
  const { control, getValues } = useForm<CardValues>({ defaultValues: { loadA: kgText(proposal.loadA), loadB: kgText(proposal.loadB) } });

  function save() {
    const loadA = parseKg(getValues("loadA"));
    const loadB = parseKg(getValues("loadB"));
    const valid = Number.isFinite(loadA) && Number.isFinite(loadB) && loadA > 0 && loadB > 0;
    setInvalid(!valid);
    if (valid) onSave(proposal, { loadA, loadB });
  }

  return (
    <Panel title={proposal.exercise}>
      <Text variant="body" as="p">
        {text.sentence(kg(proposal.loadA), proposal.repsA, proposal.fromMachine, proposal.fromGym, kg(proposal.loadB), proposal.repsB)}
      </Text>
      <FormField control={control} name="loadA" label={text.loadA(proposal.fromMachine, proposal.fromGym)} inputMode="decimal" />
      <FormField control={control} name="loadB" label={text.loadB} inputMode="decimal" />
      {invalid && (
        <div role="alert">
          <Text variant="caption" as="p" className="text-danger">
            {text.invalid}
          </Text>
        </div>
      )}
      <div className="flex flex-col gap-2">
        <Button variant="outline" onClick={save} disabled={isSaving}>
          {text.save}
        </Button>
        <Button variant="outline" onClick={() => onDismiss(proposal)}>
          {text.dismiss}
        </Button>
      </div>
    </Panel>
  );
}

/** What Treino suggests after a workout: the working loads of two machines as one pair, to confirm or adjust. */
export function EquivalenceProposals({ proposals, errorMessage, ...actions }: EquivalenceProposalsProps) {
  if (proposals.length === 0) return null;
  return (
    <div className="flex flex-col gap-3">
      {errorMessage && <Notice tone="error" title={errorMessage} />}
      {proposals.map((proposal) => (
        <ProposalCard key={`${proposal.fromMachineId}-${proposal.toMachineId}`} proposal={proposal} {...actions} />
      ))}
    </div>
  );
}
