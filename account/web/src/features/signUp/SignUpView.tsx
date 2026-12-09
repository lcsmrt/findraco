import { AuthCard } from "@/components/authCard/AuthCard";
import { ContinuingCard } from "@/components/clientLink/ContinuingCard";
import { Button } from "@/components/button/base/Button";
import { buttonVariants } from "@/components/button/base/buttonVariants";
import { FormField } from "@/components/form/FormField";
import { Input } from "@/components/input/base/Input";
import { PageShell } from "@/components/pageShell/PageShell";
import { PasswordInput } from "@/components/passwordInput/PasswordInput";
import { Text } from "@/components/typography/base/Text";
import { signUpSchema, type SignUpFormOutput, type SignUpFormValues } from "@/utils/accountForms";
import { zodResolver } from "@hookform/resolvers/zod";
import type { ParseKeys } from "i18next";
import { useForm } from "react-hook-form";
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";

type SignUpViewProps = {
  appName?: string;
  isSubmitting: boolean;
  error?: ParseKeys;
  continuingTo?: string;
  signInHref: string;
  onSubmit: (account: SignUpFormOutput) => Promise<void>;
};

export function SignUpView({ appName, isSubmitting, error, continuingTo, signInHref, onSubmit }: SignUpViewProps) {
  const { t } = useTranslation();
  const { control, handleSubmit } = useForm<SignUpFormValues, unknown, SignUpFormOutput>({
    resolver: zodResolver(signUpSchema),
    defaultValues: { name: "", email: "", password: "" },
  });

  if (continuingTo) {
    return <ContinuingCard appName={appName} destination={continuingTo} />;
  }

  return (
    <PageShell>
      <AuthCard title={t("signUp.title")} description={appName ? t("client.continueTo", { app: appName }) : undefined}>
        <form className="flex flex-col gap-5" onSubmit={handleSubmit(onSubmit)} noValidate>
          <div className="flex flex-col gap-3">
            <FormField control={control} name="name" label={t("common.name")}>
              {(field) => <Input {...field} autoComplete="name" />}
            </FormField>
            <FormField control={control} name="email" label={t("common.email")}>
              {(field) => (
                <Input {...field} type="email" autoComplete="email" placeholder={t("common.youExampleCom")} />
              )}
            </FormField>
            <FormField control={control} name="password" label={t("common.password")}>
              {(field) => <PasswordInput {...field} autoComplete="new-password" />}
            </FormField>
          </div>
          {error && (
            <Text as="p" role="alert" className="text-destructive">
              {t(error)}
            </Text>
          )}
          <Button type="submit" className="w-full" isLoading={isSubmitting}>
            {t("signUp.submit")}
          </Button>
          <div className="flex flex-col items-center">
            <Text as="p" variant="secondary">
              {t("signUp.haveAccount")}
            </Text>
            <Link to={signInHref} className={buttonVariants({ variant: "link", className: "h-fit p-0" })}>
              {t("signUp.signIn")}
            </Link>
          </div>
        </form>
      </AuthCard>
    </PageShell>
  );
}
