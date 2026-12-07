import { useSearchParams } from "react-router-dom";
import { useGetWeek } from "@/api/services/useWeekService";
import { LoadFailedView, LoadingView } from "@/components/feedback/LoadStates";
import { WeekView } from "./WeekView";

export function WeekPage() {
  const [params] = useSearchParams();
  const { data: week, isPending, refetch } = useGetWeek(params.get("start") ?? undefined);

  if (isPending) return <LoadingView />;
  if (!week) return <LoadFailedView onRetry={() => void refetch()} />;
  return <WeekView week={week} />;
}
