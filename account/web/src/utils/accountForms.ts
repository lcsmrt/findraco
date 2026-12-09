import { z } from "zod";
import { newPasswordSchema } from "./passwordSchema";

// Sign in, sign up and the reset request all ask for the account e-mail, so they share one rule.
const emailField = z.string().min(1, "forms.pleaseEnterYourEmail").email("forms.invalidEmail");

export const signInSchema = z.object({
  email: emailField,
  password: z.string().min(1, "forms.pleaseEnterYourPassword"),
});

export type SignInFormValues = z.input<typeof signInSchema>;
export type SignInFormOutput = z.output<typeof signInSchema>;

export const signUpSchema = z.object({
  name: z.string().trim().min(1, "forms.pleaseEnterYourName"),
  email: emailField,
  password: newPasswordSchema("forms.pleaseEnterYourPassword"),
});

export type SignUpFormValues = z.input<typeof signUpSchema>;
export type SignUpFormOutput = z.output<typeof signUpSchema>;

export const forgotPasswordSchema = z.object({ email: emailField });

export type ForgotPasswordFormValues = z.input<typeof forgotPasswordSchema>;
export type ForgotPasswordFormOutput = z.output<typeof forgotPasswordSchema>;

const newPasswordPair = {
  password: newPasswordSchema("forms.pleaseEnterANewPassword"),
  confirmPassword: z.string().min(1, "forms.pleaseConfirmTheNewPassword"),
};

function samePassword(values: { password: string; confirmPassword: string }) {
  return values.password === values.confirmPassword;
}

const mismatch = { message: "forms.passwordsDoNotMatch", path: ["confirmPassword"] };

export const resetPasswordSchema = z.object(newPasswordPair).refine(samePassword, mismatch);

export type ResetPasswordFormValues = z.input<typeof resetPasswordSchema>;
export type ResetPasswordFormOutput = z.output<typeof resetPasswordSchema>;

export const changePasswordSchema = z
  .object({ currentPassword: z.string().min(1, "forms.pleaseEnterYourCurrentPassword"), ...newPasswordPair })
  .refine(samePassword, mismatch);

export type ChangePasswordFormValues = z.input<typeof changePasswordSchema>;
export type ChangePasswordFormOutput = z.output<typeof changePasswordSchema>;
