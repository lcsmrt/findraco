import { useMutation } from "@tanstack/react-query";
import { darumaApi } from "../clients/darumaApi";
import type { AuthenticationResponse, LoginRequest } from "../dtos";

async function login(payload: LoginRequest): Promise<AuthenticationResponse> {
  const { data } = await darumaApi.post<AuthenticationResponse>("/account/session/daruma/login", payload.body);
  return data;
}

/**
 * Ends the Daruma session on the server and clears its cookie.
 */
export async function logout(): Promise<void> {
  await darumaApi.post("/account/session/daruma/logout");
}

export function useLogin() {
  return useMutation({ mutationFn: login });
}
