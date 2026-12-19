import { useGetTraining } from "@/api/services/useTrainingService";
import { LoadFailedView } from "@/components/feedback/LoadFailedView";
import { LoadingState } from "@/components/feedback/LoadingState";
import { EvolutionView } from "./EvolutionView";

export function EvolutionPage() {
  const { data: training, isPending, refetch } = useGetTraining();

  if (isPending) return <LoadingState />;
  if (!training) return <LoadFailedView onRetry={() => void refetch()} />;
  return <EvolutionView evolution={training.evolution} recentRecords={training.recentRecords} />;
}
