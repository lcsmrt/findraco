import { describe, expect, it } from "vitest";
import { changePasswordSchema, resetPasswordSchema, signInSchema, signUpSchema } from "./accountForms";

function messages(result: { success: boolean; error?: { issues: { message: string }[] } }) {
  return result.success ? [] : (result.error?.issues.map((issue) => issue.message) ?? []);
}

describe("accountForms", () => {
  it("asks for an e-mail and a password to sign in, without the new-password policy", () => {
    expect(messages(signInSchema.safeParse({ email: "", password: "" }))).toEqual([
      "forms.pleaseEnterYourEmail",
      "forms.invalidEmail",
      "forms.pleaseEnterYourPassword",
    ]);
    expect(signInSchema.safeParse({ email: "ana@example.com", password: "short" }).success).toBe(true);
  });

  it("holds a new account's password to the policy", () => {
    expect(messages(signUpSchema.safeParse({ name: " ", email: "ana@example.com", password: "short" }))).toEqual([
      "forms.pleaseEnterYourName",
      "auth.password.length",
    ]);
  });

  it("refuses a confirmation that differs from the new password", () => {
    expect(
      messages(resetPasswordSchema.safeParse({ password: "a good password", confirmPassword: "another one" })),
    ).toEqual(["forms.passwordsDoNotMatch"]);
    expect(
      messages(
        changePasswordSchema.safeParse({
          currentPassword: "",
          password: "a good password",
          confirmPassword: "a good password",
        }),
      ),
    ).toEqual(["forms.pleaseEnterYourCurrentPassword"]);
  });
});
