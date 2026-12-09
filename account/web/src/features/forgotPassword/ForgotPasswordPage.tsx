import { useForgotPassword } from "@/api/services/useAccountService";
import { problemMessage } from "@/api/utils/problems";
import { PATHS } from "@/app/routing/paths";
import { accountLink, readClientId } from "@/utils/accountParams";
import type { ForgotPasswordFormOutput } from "@/utils/accountForms";
import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useSearchParams } from "react-router-dom";
import { ForgotPasswordView } from "./ForgotPasswordView";

export function ForgotPasswordPage() {
  const [params] = useSearchParams();
  const clientId = readClientId(params);
  const { i18n } = useTranslation();
  const { mutateAsync: requestReset, isPending, error } = useForgotPassword();
  const [sentTo, setSentTo] = useState<string>();

  async function handleSubmit({ email }: ForgotPasswordFormOutput) {
    // The e-mail is written in this page's language, and its link names the app the user came from.
    const sent = await requestReset({ email, language: i18n.language, clientId: clientId ?? undefined })
      .then(() => true)
      .catch(() => false);
    if (sent) setSentTo(email);
  }

  return (
    <ForgotPasswordView
      isSubmitting={isPending}
      error={error ? problemMessage(error) : undefined}
      sentTo={sentTo}
      signInHref={accountLink(PATHS.signIn, clientId)}
      onSubmit={handleSubmit}
    />
  );
}
