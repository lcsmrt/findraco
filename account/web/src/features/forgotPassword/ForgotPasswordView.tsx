import { AuthCard } from "@/components/authCard/AuthCard";
import { Button } from "@/components/button/base/Button";
import { buttonVariants } from "@/components/button/base/buttonVariants";
import { FormField } from "@/components/form/FormField";
import { Input } from "@/components/input/base/Input";
import { PageShell } from "@/components/pageShell/PageShell";
import { Text } from "@/components/typography/base/Text";
import {
  forgotPasswordSchema,
  type ForgotPasswordFormOutput,
  type ForgotPasswordFormValues,
} from "@/utils/accountForms";
import { zodResolver } from "@hookform/resolvers/zod";
import type { ParseKeys } from "i18next";
import { useForm } from "react-hook-form";
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";

type ForgotPasswordViewProps = {
  isSubmitting: boolean;
  error?: ParseKeys;
  /** Set once the request went out: the address the link was sent to, if it has an account. */
  sentTo?: string;
  signInHref: string;
  onSubmit: (request: ForgotPasswordFormOutput) => Promise<void>;
};

export function ForgotPasswordView({ isSubmitting, error, sentTo, signInHref, onSubmit }: ForgotPasswordViewProps) {
  const { t } = useTranslation();
  const { control, handleSubmit } = useForm<ForgotPasswordFormValues, unknown, ForgotPasswordFormOutput>({
    resolver: zodResolver(forgotPasswordSchema),
    defaultValues: { email: "" },
  });
  const backToSignIn = (
    <Link to={signInHref} className={buttonVariants({ variant: "link", className: "h-fit self-center p-0" })}>
      {t("forgotPassword.backToSignIn")}
    </Link>
  );

  if (sentTo) {
    return (
      <PageShell>
        <AuthCard title={t("forgotPassword.sentTitle")} description={t("forgotPassword.sentDescription", { email: sentTo })}>
          <div className="flex flex-col">{backToSignIn}</div>
        </AuthCard>
      </PageShell>
    );
  }

  return (
    <PageShell>
      <AuthCard title={t("forgotPassword.title")} description={t("forgotPassword.description")}>
        <form className="flex flex-col gap-5" onSubmit={handleSubmit(onSubmit)} noValidate>
          <FormField control={control} name="email" label={t("common.email")}>
            {(field) => (
              <Input {...field} type="email" autoComplete="email" placeholder={t("common.youExampleCom")} />
            )}
          </FormField>
          {error && (
            <Text as="p" role="alert" className="text-destructive">
              {t(error)}
            </Text>
          )}
          <Button type="submit" className="w-full" isLoading={isSubmitting}>
            {t("forgotPassword.submit")}
          </Button>
          {backToSignIn}
        </form>
      </AuthCard>
    </PageShell>
  );
}
