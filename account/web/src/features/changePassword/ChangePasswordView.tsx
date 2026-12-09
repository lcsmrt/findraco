import { AuthCard } from "@/components/authCard/AuthCard";
import { Button } from "@/components/button/base/Button";
import { ReturnLink } from "@/components/clientLink/ReturnLink";
import { FormField } from "@/components/form/FormField";
import { PageShell } from "@/components/pageShell/PageShell";
import { PasswordInput } from "@/components/passwordInput/PasswordInput";
import { Spinner } from "@/components/spinner/base/Spinner";
import { Text } from "@/components/typography/base/Text";
import {
  changePasswordSchema,
  type ChangePasswordFormOutput,
  type ChangePasswordFormValues,
} from "@/utils/accountForms";
import { zodResolver } from "@hookform/resolvers/zod";
import type { ParseKeys } from "i18next";
import { useForm } from "react-hook-form";
import { useTranslation } from "react-i18next";

export type ChangePasswordStep = "loading" | "form" | "confirm" | "done";

type ChangePasswordViewProps = {
  step: ChangePasswordStep;
  app?: { name: string; homeUri?: string | null };
  isSubmitting: boolean;
  error?: ParseKeys;
  /** The form is valid: the page asks for the confirmation next. */
  onSubmit: (passwords: ChangePasswordFormOutput) => void;
  onConfirm: () => void;
  onCancel: () => void;
};

/**
 * Changing the password signs out every other session, app and connector, so the page says it
 * disconnects Claude and asks once more before changing anything.
 */
export function ChangePasswordView({
  step,
  app,
  isSubmitting,
  error,
  onSubmit,
  onConfirm,
  onCancel,
}: ChangePasswordViewProps) {
  const { t } = useTranslation();
  const { control, handleSubmit } = useForm<ChangePasswordFormValues, unknown, ChangePasswordFormOutput>({
    resolver: zodResolver(changePasswordSchema),
    defaultValues: { currentPassword: "", password: "", confirmPassword: "" },
  });
  const description = app ? t("client.continueTo", { app: app.name }) : undefined;

  if (step === "loading") {
    return (
      <PageShell>
        <AuthCard title={t("changePassword.title")}>
          <Spinner className="mx-auto" />
        </AuthCard>
      </PageShell>
    );
  }

  if (step === "done") {
    return (
      <PageShell>
        <AuthCard title={t("changePassword.doneTitle")} description={t("changePassword.doneDescription")}>
          <ReturnLink app={app} />
        </AuthCard>
      </PageShell>
    );
  }

  if (step === "confirm") {
    return (
      <PageShell>
        <AuthCard title={t("changePassword.warningTitle")} description={description}>
          <div className="flex flex-col gap-5">
            <Text as="p" role="alert" className="text-warning">
              {t("changePassword.warning")}
            </Text>
            {error && (
              <Text as="p" className="text-destructive">
                {t(error)}
              </Text>
            )}
            <div className="flex flex-col gap-3 sm:flex-row">
              <Button type="button" variant="outline" className="flex-1" onClick={onCancel}>
                {t("changePassword.cancel")}
              </Button>
              <Button type="button" className="flex-1" isLoading={isSubmitting} onClick={onConfirm}>
                {t("changePassword.confirm")}
              </Button>
            </div>
          </div>
        </AuthCard>
      </PageShell>
    );
  }

  return (
    <PageShell>
      <AuthCard title={t("changePassword.title")} description={description}>
        <form className="flex flex-col gap-5" onSubmit={handleSubmit(onSubmit)} noValidate>
          <div className="flex flex-col gap-3">
            <FormField control={control} name="currentPassword" label={t("changePassword.currentPassword")}>
              {(field) => <PasswordInput {...field} autoComplete="current-password" />}
            </FormField>
            <FormField control={control} name="password" label={t("changePassword.newPassword")}>
              {(field) => <PasswordInput {...field} autoComplete="new-password" />}
            </FormField>
            <FormField control={control} name="confirmPassword" label={t("changePassword.confirmPassword")}>
              {(field) => <PasswordInput {...field} autoComplete="new-password" />}
            </FormField>
          </div>
          <Button type="submit" className="w-full">
            {t("changePassword.submit")}
          </Button>
        </form>
      </AuthCard>
    </PageShell>
  );
}
