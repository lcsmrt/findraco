import { useGetTraining } from "@/api/services/useTrainingService";
import { LoadFailedView, LoadingView } from "@/components/feedback/LoadStates";
import { TrainingView } from "./TrainingView";

export function TrainingPage() {
  const { data: training, isPending, refetch } = useGetTraining();

  if (isPending) return <LoadingView />;
  if (!training) return <LoadFailedView onRetry={() => void refetch()} />;
  return <TrainingView training={training} />;
}
