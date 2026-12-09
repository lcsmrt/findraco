import { useClient, useSignIn } from "@/api/services/useAccountService";
import { problemMessage } from "@/api/utils/problems";
import { PATHS } from "@/app/routing/paths";
import { accountLink, readClientId, readContinuePath } from "@/utils/accountParams";
import type { SignInFormOutput } from "@/utils/accountForms";
import { useLeaveTo } from "@/hooks/useLeaveTo";
import { useNavigate, useSearchParams } from "react-router-dom";
import { SignInView } from "./SignInView";

export function SignInPage() {
  const [params] = useSearchParams();
  const clientId = readClientId(params);
  const continuePath = readContinuePath(params);
  const { data: client } = useClient(clientId);
  const { mutateAsync: signIn, isPending, error } = useSignIn();
  const navigate = useNavigate();
  const [leavingTo, leaveTo] = useLeaveTo();

  async function handleSubmit(credentials: SignInFormOutput) {
    const answer = await signIn(credentials).catch(() => null);
    if (!answer) return;
    const destination = answer.next ?? client?.homeUri;
    if (destination) {
      leaveTo(destination);
      return;
    }
    navigate(continuePath ?? PATHS.home, { replace: true });
  }

  return (
    <SignInView
      appName={client?.name}
      isSubmitting={isPending}
      error={error ? problemMessage(error) : undefined}
      continuingTo={leavingTo}
      forgotPasswordHref={accountLink(PATHS.forgotPassword, clientId)}
      signUpHref={accountLink(PATHS.signUp, clientId, continuePath ?? undefined)}
      onSubmit={handleSubmit}
    />
  );
}
