import { useGetHome } from "@/api/services/useHomeService";
import { LoadFailedView, LoadingView } from "@/components/feedback/LoadStates";
import { HomeView } from "./components/HomeView";

export function HomePage() {
  const { data: home, isPending, refetch } = useGetHome();

  if (isPending) return <LoadingView />;
  if (!home) return <LoadFailedView onRetry={() => void refetch()} />;
  return <HomeView home={home} />;
}
