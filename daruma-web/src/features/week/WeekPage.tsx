import { useSearchParams } from "react-router-dom";
import { useGetWeek } from "@/api/services/useWeekService";
import { LoadFailedView } from "@/components/feedback/LoadFailedView";
import { LoadingState } from "@/components/feedback/LoadingState";
import { WeekView } from "./WeekView";

export function WeekPage() {
  const [params] = useSearchParams();
  const { data: week, isPending, refetch } = useGetWeek(params.get("start") ?? undefined);

  if (isPending) return <LoadingState />;
  if (!week) return <LoadFailedView onRetry={() => void refetch()} />;
  return <WeekView week={week} />;
}
