import { useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import type { EquivalenceProposalResponse } from "@/api/dtos";
import { useGetTraining, useSaveEquivalence, useUpdateMachine } from "@/api/services/useTrainingService";
import { LoadFailedView } from "@/components/feedback/LoadFailedView";
import { LoadingState } from "@/components/feedback/LoadingState";
import { recordErrorMessage } from "@/lib/recordError";
import type { ProposalLoads } from "./components/EquivalenceProposals";
import { TrainingView } from "./TrainingView";
import { proposalsOf, type ProposalsState } from "./utils/proposalsState";

export function TrainingPage() {
  const { data: training, isPending, refetch } = useGetTraining();
  const { pathname, state } = useLocation();
  const navigate = useNavigate();
  const [proposals, setProposals] = useState(() => proposalsOf(state));
  const save = useSaveEquivalence();
  const update = useUpdateMachine();

  if (isPending) return <LoadingState />;
  if (!training) return <LoadFailedView onRetry={() => void refetch()} />;

  function drop(proposal: EquivalenceProposalResponse) {
    const remaining = proposals.filter((candidate) => candidate !== proposal);
    setProposals(remaining);
    // The router state survives a reload: an answered pair must leave it too, or it comes back (TRR-05 AC4).
    const next: ProposalsState = { proposals: remaining };
    void navigate(pathname, { replace: true, state: next });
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
