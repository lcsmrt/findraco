import { useLocation } from "react-router-dom";
import { useGetHome } from "@/api/services/useHomeService";
import { LoadFailedView, LoadingView } from "@/components/feedback/LoadStates";
import { recordedNoticeOf } from "@/lib/recordedNotice";
import { HomeView } from "./components/HomeView";

export function HomePage() {
  const { data: home, isPending, refetch } = useGetHome();
  const recorded = recordedNoticeOf(useLocation().state);

  if (isPending) return <LoadingView />;
  if (!home) return <LoadFailedView onRetry={() => void refetch()} />;
  return <HomeView home={home} recorded={recorded} />;
}
