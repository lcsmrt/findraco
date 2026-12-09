import { AuthCard } from "@/components/authCard/AuthCard";
import { Button } from "@/components/button/base/Button";
import { buttonVariants } from "@/components/button/base/buttonVariants";
import { ReturnLink } from "@/components/clientLink/ReturnLink";
import { FormField } from "@/components/form/FormField";
import { PageShell } from "@/components/pageShell/PageShell";
import { PasswordInput } from "@/components/passwordInput/PasswordInput";
import { Spinner } from "@/components/spinner/base/Spinner";
import { Text } from "@/components/typography/base/Text";
import {
  resetPasswordSchema,
  type ResetPasswordFormOutput,
  type ResetPasswordFormValues,
} from "@/utils/accountForms";
import { zodResolver } from "@hookform/resolvers/zod";
import type { ParseKeys } from "i18next";
import { useForm } from "react-hook-form";
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";

export type ResetPasswordState = "checking" | "invalid" | "form" | "done";

type ResetPasswordViewProps = {
  state: ResetPasswordState;
  /** The app the reset was asked from; the done page sends the user back to it. */
  app?: { name: string; homeUri?: string | null };
  isSubmitting: boolean;
  error?: ParseKeys;
  forgotPasswordHref: string;
  onSubmit: (passwords: ResetPasswordFormOutput) => Promise<void>;
};

export function ResetPasswordView({
  state,
  app,
  isSubmitting,
  error,
  forgotPasswordHref,
  onSubmit,
}: ResetPasswordViewProps) {
  const { t } = useTranslation();
  const { control, handleSubmit } = useForm<ResetPasswordFormValues, unknown, ResetPasswordFormOutput>({
    resolver: zodResolver(resetPasswordSchema),
    defaultValues: { password: "", confirmPassword: "" },
  });

  if (state === "checking") {
    return (
      <PageShell>
        <AuthCard title={t("resetPassword.checking")}>
          <Spinner className="mx-auto" />
        </AuthCard>
      </PageShell>
    );
  }

  if (state === "invalid") {
    return (
      <PageShell>
        <AuthCard title={t("resetPassword.invalidTitle")} description={t("resetPassword.invalidDescription")}>
          <Link to={forgotPasswordHref} className={buttonVariants({ className: "w-full" })}>
            {t("resetPassword.requestNew")}
          </Link>
        </AuthCard>
      </PageShell>
    );
  }

  if (state === "done") {
    return (
      <PageShell>
        <AuthCard title={t("resetPassword.doneTitle")} description={t("resetPassword.doneDescription")}>
          <ReturnLink app={app} />
        </AuthCard>
      </PageShell>
    );
  }

  return (
    <PageShell>
      <AuthCard title={t("resetPassword.title")}>
        <form className="flex flex-col gap-5" onSubmit={handleSubmit(onSubmit)} noValidate>
          <div className="flex flex-col gap-3">
            <FormField control={control} name="password" label={t("resetPassword.newPassword")}>
              {(field) => <PasswordInput {...field} autoComplete="new-password" />}
            </FormField>
            <FormField control={control} name="confirmPassword" label={t("resetPassword.confirmPassword")}>
              {(field) => <PasswordInput {...field} autoComplete="new-password" />}
            </FormField>
          </div>
          {error && (
            <Text as="p" role="alert" className="text-destructive">
              {t(error)}
            </Text>
          )}
          <Button type="submit" className="w-full" isLoading={isSubmitting}>
            {t("resetPassword.submit")}
          </Button>
        </form>
      </AuthCard>
    </PageShell>
  );
}
