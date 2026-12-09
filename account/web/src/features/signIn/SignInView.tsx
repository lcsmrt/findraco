import { AuthCard } from "@/components/authCard/AuthCard";
import { ContinuingCard } from "@/components/clientLink/ContinuingCard";
import { Button } from "@/components/button/base/Button";
import { buttonVariants } from "@/components/button/base/buttonVariants";
import { FormField } from "@/components/form/FormField";
import { Input } from "@/components/input/base/Input";
import { PageShell } from "@/components/pageShell/PageShell";
import { PasswordInput } from "@/components/passwordInput/PasswordInput";
import { Text } from "@/components/typography/base/Text";
import { signInSchema, type SignInFormOutput, type SignInFormValues } from "@/utils/accountForms";
import { zodResolver } from "@hookform/resolvers/zod";
import type { ParseKeys } from "i18next";
import { useForm } from "react-hook-form";
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";

type SignInViewProps = {
  /** The app that sent the user here; the page names it. */
  appName?: string;
  isSubmitting: boolean;
  error?: ParseKeys;
  /** Set once signed in: where the browser is going now. */
  continuingTo?: string;
  forgotPasswordHref: string;
  signUpHref: string;
  onSubmit: (credentials: SignInFormOutput) => Promise<void>;
};

export function SignInView({
  appName,
  isSubmitting,
  error,
  continuingTo,
  forgotPasswordHref,
  signUpHref,
  onSubmit,
}: SignInViewProps) {
  const { t } = useTranslation();
  const { control, handleSubmit } = useForm<SignInFormValues, unknown, SignInFormOutput>({
    resolver: zodResolver(signInSchema),
    defaultValues: { email: "", password: "" },
  });
  const description = appName ? t("client.continueTo", { app: appName }) : undefined;

  if (continuingTo) {
    return <ContinuingCard appName={appName} destination={continuingTo} />;
  }

  return (
    <PageShell>
      <AuthCard title={t("signIn.title")} description={description}>
        <form className="flex flex-col gap-5" onSubmit={handleSubmit(onSubmit)} noValidate>
          <div className="flex flex-col gap-3">
            <FormField control={control} name="email" label={t("common.email")}>
              {(field) => (
                <Input {...field} type="email" autoComplete="username" placeholder={t("common.youExampleCom")} />
              )}
            </FormField>
            <FormField control={control} name="password" label={t("common.password")}>
              {(field) => <PasswordInput {...field} autoComplete="current-password" />}
            </FormField>
            <Link to={forgotPasswordHref} className={buttonVariants({ variant: "link", className: "h-fit self-end p-0" })}>
              {t("signIn.forgotPassword")}
            </Link>
          </div>
          {error && (
            <Text as="p" role="alert" className="text-destructive">
              {t(error)}
            </Text>
          )}
          <Button type="submit" className="w-full" isLoading={isSubmitting}>
            {t("signIn.submit")}
          </Button>
          <div className="flex flex-col items-center">
            <Text as="p" variant="secondary">
              {t("signIn.noAccount")}
            </Text>
            <Link to={signUpHref} className={buttonVariants({ variant: "link", className: "h-fit p-0" })}>
              {t("signIn.createAccount")}
            </Link>
          </div>
        </form>
      </AuthCard>
    </PageShell>
  );
}
