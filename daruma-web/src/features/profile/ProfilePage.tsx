import { useGetProfile } from "@/api/services/useProfileService";
import { LoadFailedView, LoadingView } from "@/components/feedback/LoadStates";
import { ProfileView } from "./ProfileView";
import { useProfileSections } from "./useProfileSections";

export function ProfilePage() {
  const { data: profile, isPending, refetch } = useGetProfile();
  const sections = useProfileSections();

  if (isPending) return <LoadingView />;
  if (!profile) return <LoadFailedView onRetry={() => void refetch()} />;
  return <ProfileView profile={profile} {...sections} />;
}
