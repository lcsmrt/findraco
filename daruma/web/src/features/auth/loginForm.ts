import { z } from "zod";
import { copy } from "@/copy/pt-BR";

export const loginFormSchema = z.object({
  email: z.string().min(1, copy.login.validation.emailRequired).email(copy.login.validation.emailInvalid),
  password: z.string().min(1, copy.login.validation.passwordRequired),
});

/** What the fields hold while editing. */
export type LoginFormValues = z.input<typeof loginFormSchema>;

export const EMPTY_LOGIN_FORM: LoginFormValues = { email: "", password: "" };
