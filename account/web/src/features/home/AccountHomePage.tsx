import { useSession, useSignOut } from "@/api/services/useAccountService";
import { PATHS } from "@/app/routing/paths";
import { accountLink } from "@/utils/accountParams";
import { Navigate, useNavigate } from "react-router-dom";
import { AccountHomeView } from "./AccountHomeView";

export function AccountHomePage() {
  const session = useSession();
  const { mutateAsync: signOut, isPending } = useSignOut();
  const navigate = useNavigate();

  if (session.data && !session.data.user) {
    return <Navigate to={accountLink(PATHS.signIn, null, PATHS.home)} replace />;
  }

  async function handleSignOut() {
    // Ends this browser's account session and every app signed in from it.
    const done = await signOut()
      .then(() => true)
      .catch(() => false);
    if (done) navigate(PATHS.signedOut, { replace: true });
  }

  return (
    <AccountHomeView
      user={session.data?.user ?? undefined}
      changePasswordHref={PATHS.changePassword}
      isSigningOut={isPending}
      onSignOut={handleSignOut}
    />
  );
}
