import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { Button } from "@/components/button/Button";
import { FormField } from "@/components/form/FormField";
import { Heading } from "@/components/typography/Heading";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { EMPTY_LOGIN_FORM, loginFormSchema, type LoginFormValues } from "./loginForm";

type LoginViewProps = {
  onSubmit: (values: LoginFormValues) => void;
  isSubmitting: boolean;
  /** The sentence of the last failed sign-in, if any. */
  errorMessage: string | null;
};

export function LoginView({ onSubmit, isSubmitting, errorMessage }: LoginViewProps) {
  const { control, handleSubmit } = useForm<LoginFormValues>({
    resolver: zodResolver(loginFormSchema),
    defaultValues: EMPTY_LOGIN_FORM,
  });

  return (
    <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-col gap-4">
      <Heading level={2} variant="headline">
        {copy.login.title}
      </Heading>
      <FormField control={control} name="email" label={copy.login.email} type="email" autoComplete="email" />
      <FormField
        control={control}
        name="password"
        label={copy.login.password}
        type="password"
        autoComplete="current-password"
      />
      {errorMessage && (
        <div role="alert">
          <Text as="p" variant="label" className="text-destructive">
            {errorMessage}
          </Text>
        </div>
      )}
      <Button type="submit" block disabled={isSubmitting}>
        {isSubmitting ? copy.login.submitting : copy.login.submit}
      </Button>
    </form>
  );
}
