import { useGetTraining } from "@/api/services/useTrainingService";
import { LoadFailedView } from "@/components/feedback/LoadFailedView";
import { LoadingState } from "@/components/feedback/LoadingState";
import { TrainingView } from "./TrainingView";

export function TrainingPage() {
  const { data: training, isPending, refetch } = useGetTraining();

  if (isPending) return <LoadingState />;
  if (!training) return <LoadFailedView onRetry={() => void refetch()} />;
  return <TrainingView training={training} />;
}
