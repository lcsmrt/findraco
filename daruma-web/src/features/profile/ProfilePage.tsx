import { useGetProfile } from "@/api/services/useProfileService";
import { LoadFailedView } from "@/components/feedback/LoadFailedView";
import { LoadingState } from "@/components/feedback/LoadingState";
import { ProfileView } from "./ProfileView";
import { useProfileSections } from "./useProfileSections";

export function ProfilePage() {
  const { data: profile, isPending, refetch } = useGetProfile();
  const sections = useProfileSections();

  if (isPending) return <LoadingState />;
  if (!profile) return <LoadFailedView onRetry={() => void refetch()} />;
  return <ProfileView profile={profile} {...sections} />;
}
