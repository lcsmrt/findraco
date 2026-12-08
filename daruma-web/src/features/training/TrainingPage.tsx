import { useState } from "react";
import { useLocation } from "react-router-dom";
import type { EquivalenceProposalResponse } from "@/api/dtos";
import { useGetTraining, useSaveEquivalence, useUpdateMachine } from "@/api/services/useTrainingService";
import { LoadFailedView } from "@/components/feedback/LoadFailedView";
import { LoadingState } from "@/components/feedback/LoadingState";
import { recordErrorMessage } from "@/lib/recordError";
import type { ProposalLoads } from "./components/EquivalenceProposals";
import { TrainingView } from "./TrainingView";
import { proposalsOf } from "./utils/proposalsState";

export function TrainingPage() {
  const { data: training, isPending, refetch } = useGetTraining();
  const { state } = useLocation();
  const [proposals, setProposals] = useState(() => proposalsOf(state));
  const save = useSaveEquivalence();
  const update = useUpdateMachine();

  if (isPending) return <LoadingState />;
  if (!training) return <LoadFailedView onRetry={() => void refetch()} />;

  function drop(proposal: EquivalenceProposalResponse) {
    setProposals((current) => current.filter((candidate) => candidate !== proposal));
  }

  function confirm(proposal: EquivalenceProposalResponse, { loadA, loadB }: ProposalLoads) {
    const body = { machineA: proposal.fromMachineId, loadA, repsA: proposal.repsA, machineB: proposal.toMachineId, loadB, repsB: proposal.repsB };
    save.mutate(body, { onSuccess: () => drop(proposal) });
  }

  return (
    <TrainingView
      training={training}
      proposals={{ proposals, onSave: confirm, onDismiss: drop, isSaving: save.isPending, errorMessage: recordErrorMessage(save.error) }}
      machines={{ onUpdate: (request, onDone) => update.mutate(request, { onSuccess: onDone }), isSaving: update.isPending, errorMessage: recordErrorMessage(update.error) }}
    />
  );
}
