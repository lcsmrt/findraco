import { useMutation, useQuery } from "@tanstack/react-query";
import { accountApi } from "../clients/accountApi";
import type {
  ChangePasswordRequest,
  ClientResponse,
  ForgotPasswordRequest,
  PasswordResetTokenValidationResponse,
  ResetPasswordRequest,
  SessionResponse,
  SignInRequest,
  SignInResponse,
  SignUpRequest,
} from "../dtos";

export const sessionQueryKey = ["session"] as const;

/** This browser's account session: who is signed in (null when nobody) and its CSRF token. */
export async function getSession(): Promise<SessionResponse> {
  const { data } = await accountApi.get<SessionResponse>("/session");
  return data;
}

export function useSession() {
  return useQuery({ queryKey: sessionQueryKey, queryFn: getSession });
}

/** The app or connector a page names; a missing or unknown client resolves to null. */
export async function getClient(clientId: string, state?: string): Promise<ClientResponse> {
  const { data } = await accountApi.get<ClientResponse>("/client", {
    params: { client_id: clientId, state },
  });
  return data;
}

export function useClient(clientId: string | null, state?: string) {
  return useQuery({
    queryKey: ["client", clientId, state],
    queryFn: () => getClient(clientId ?? "", state),
    enabled: clientId !== null,
    retry: false,
  });
}

export async function signIn(body: SignInRequest): Promise<SignInResponse> {
  const { data } = await accountApi.post<SignInResponse>("/sign-in", body);
  return data;
}

export function useSignIn() {
  return useMutation({ mutationFn: signIn });
}

export async function signUp(body: SignUpRequest): Promise<SignInResponse> {
  const { data } = await accountApi.post<SignInResponse>("/sign-up", body);
  return data;
}

export function useSignUp() {
  return useMutation({ mutationFn: signUp });
}

export async function forgotPassword(body: ForgotPasswordRequest): Promise<void> {
  await accountApi.post("/forgot-password", body);
}

export function useForgotPassword() {
  return useMutation({ mutationFn: forgotPassword });
}

export async function validateResetToken(token: string): Promise<PasswordResetTokenValidationResponse> {
  const { data } = await accountApi.get<PasswordResetTokenValidationResponse>("/reset-password/validate", {
    params: { token },
  });
  return data;
}

export function useValidateResetToken(token: string | null) {
  return useQuery({
    queryKey: ["resetToken", token],
    queryFn: () => validateResetToken(token ?? ""),
    enabled: token !== null,
  });
}

export async function resetPassword(body: ResetPasswordRequest): Promise<void> {
  await accountApi.post("/reset-password", body);
}

export function useResetPassword() {
  return useMutation({ mutationFn: resetPassword });
}

export async function changePassword(body: ChangePasswordRequest): Promise<void> {
  await accountApi.post("/password", body);
}

export function useChangePassword() {
  return useMutation({ mutationFn: changePassword });
}

export async function signOut(): Promise<void> {
  await accountApi.post("/sign-out");
}

export function useSignOut() {
  return useMutation({ mutationFn: signOut });
}
