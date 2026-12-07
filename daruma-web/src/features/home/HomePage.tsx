import { useLocation } from "react-router-dom";
import { useGetHome } from "@/api/services/useHomeService";
import { LoadFailedView } from "@/components/feedback/LoadFailedView";
import { LoadingState } from "@/components/feedback/LoadingState";
import { recordedNoticeOf } from "@/lib/recordedNotice";
import { HomeView } from "./components/HomeView";

export function HomePage() {
  const { data: home, isPending, refetch } = useGetHome();
  const recorded = recordedNoticeOf(useLocation().state)?.title ?? null;

  if (isPending) return <LoadingState />;
  if (!home) return <LoadFailedView onRetry={() => void refetch()} />;
  return <HomeView home={home} recorded={recorded} />;
}
