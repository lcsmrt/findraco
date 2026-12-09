import { useChangePassword, useClient, useSession } from "@/api/services/useAccountService";
import { problemMessage } from "@/api/utils/problems";
import { PATHS } from "@/app/routing/paths";
import { accountLink, readClientId } from "@/utils/accountParams";
import type { ChangePasswordFormOutput } from "@/utils/accountForms";
import { useState } from "react";
import { Navigate, useSearchParams } from "react-router-dom";
import { ChangePasswordView, type ChangePasswordStep } from "./ChangePasswordView";

export function ChangePasswordPage() {
  const [params] = useSearchParams();
  const clientId = readClientId(params);
  const { data: client } = useClient(clientId);
  const session = useSession();
  const { mutateAsync: changePassword, isPending, error, reset } = useChangePassword();
  const [pending, setPending] = useState<ChangePasswordFormOutput>();
  const [done, setDone] = useState(false);

  if (session.data && !session.data.user) {
    // Signed out: sign in first, then come back here, still naming the app.
    const here = accountLink(PATHS.changePassword, clientId);
    return <Navigate to={accountLink(PATHS.signIn, clientId, here)} replace />;
  }

  async function handleConfirm() {
    if (!pending) return;
    const changed = await changePassword({
      currentPassword: pending.currentPassword,
      newPassword: pending.password,
    })
      .then(() => true)
      .catch(() => false);
    if (changed) setDone(true);
  }

  function handleCancel() {
    reset();
    setPending(undefined);
  }

  return (
    <ChangePasswordView
      step={changePasswordStep(session.isPending, pending, done)}
      app={client}
      isSubmitting={isPending}
      error={error ? problemMessage(error) : undefined}
      onSubmit={setPending}
      onConfirm={handleConfirm}
      onCancel={handleCancel}
    />
  );
}

function changePasswordStep(
  isLoading: boolean,
  pending: ChangePasswordFormOutput | undefined,
  done: boolean,
): ChangePasswordStep {
  if (done) return "done";
  if (isLoading) return "loading";
  return pending ? "confirm" : "form";
}
