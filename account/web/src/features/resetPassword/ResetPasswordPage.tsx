import { useClient, useResetPassword, useValidateResetToken } from "@/api/services/useAccountService";
import { problemMessage } from "@/api/utils/problems";
import { PATHS } from "@/app/routing/paths";
import { accountLink, readClientId } from "@/utils/accountParams";
import type { ResetPasswordFormOutput } from "@/utils/accountForms";
import { useState } from "react";
import { useSearchParams } from "react-router-dom";
import { ResetPasswordView, type ResetPasswordState } from "./ResetPasswordView";

export function ResetPasswordPage() {
  const [params] = useSearchParams();
  const token = params.get("token");
  const clientId = readClientId(params);
  const { data: client } = useClient(clientId);
  const validation = useValidateResetToken(token);
  const { mutateAsync: reset, isPending, error } = useResetPassword();
  const [done, setDone] = useState(false);

  async function handleSubmit({ password }: ResetPasswordFormOutput) {
    const changed = await reset({ token: token ?? "", password })
      .then(() => true)
      .catch(() => false);
    if (changed) setDone(true);
  }

  return (
    <ResetPasswordView
      state={resetState(token, validation.isPending, validation.data?.valid, done)}
      app={client}
      isSubmitting={isPending}
      error={error ? problemMessage(error) : undefined}
      forgotPasswordHref={accountLink(PATHS.forgotPassword, clientId)}
      onSubmit={handleSubmit}
    />
  );
}

function resetState(
  token: string | null,
  isChecking: boolean,
  isValid: boolean | undefined,
  done: boolean,
): ResetPasswordState {
  if (done) return "done";
  if (!token) return "invalid";
  if (isChecking) return "checking";
  return isValid ? "form" : "invalid";
}
