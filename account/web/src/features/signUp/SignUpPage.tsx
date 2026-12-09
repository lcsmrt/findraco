import { useClient, useSignUp } from "@/api/services/useAccountService";
import { problemMessage } from "@/api/utils/problems";
import { PATHS } from "@/app/routing/paths";
import { useLeaveTo } from "@/hooks/useLeaveTo";
import { accountLink, readClientId, readContinuePath } from "@/utils/accountParams";
import type { SignUpFormOutput } from "@/utils/accountForms";
import { useNavigate, useSearchParams } from "react-router-dom";
import { SignUpView } from "./SignUpView";

export function SignUpPage() {
  const [params] = useSearchParams();
  const clientId = readClientId(params);
  const continuePath = readContinuePath(params);
  const { data: client } = useClient(clientId);
  const { mutateAsync: signUp, isPending, error } = useSignUp();
  const navigate = useNavigate();
  const [leavingTo, leaveTo] = useLeaveTo();

  async function handleSubmit(account: SignUpFormOutput) {
    const answer = await signUp(account).catch(() => null);
    if (!answer) return;
    const destination = answer.next ?? client?.homeUri;
    if (destination) {
      leaveTo(destination);
      return;
    }
    navigate(continuePath ?? PATHS.home, { replace: true });
  }

  return (
    <SignUpView
      appName={client?.name}
      isSubmitting={isPending}
      error={error ? problemMessage(error) : undefined}
      continuingTo={leavingTo}
      signInHref={accountLink(PATHS.signIn, clientId, continuePath ?? undefined)}
      onSubmit={handleSubmit}
    />
  );
}
