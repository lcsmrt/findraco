import {
  useMutation,
  useQuery,
  useQueryClient,
  UseQueryOptions,
} from "@tanstack/react-query";
import { findracoApi } from "../clients/findracoApi";
import type { SessionResponse } from "../dtos/auth";
import { UpdateLanguageRequest, UpdateTimeZoneRequest, User } from "../dtos/user";
import { MutationOptions } from "../types/mutationOptions";
import { buildMutationOptions } from "../utils/buildMutationOptions";

const SIGN_OUT_PATH = "/api/findraco/sign-out";

/**
 * Reads the browser's session: its CSRF token and the account's origin. Answers 401 when there is
 * no session.
 * @returns The session.
 */
export async function getSession(): Promise<SessionResponse> {
  const { data } = await findracoApi.get<SessionResponse>("/session");
  return data;
}

/**
 * Signs out of everything in this browser: the API ends the app session and sends the browser to
 * the account's sign-out, which ends the account session and every app session opened from it. A
 * form post, so the browser follows those redirects as a navigation.
 * @param csrfToken The session's CSRF token.
 */
export function signOut(csrfToken: string): void {
  const form = document.createElement("form");
  form.method = "POST";
  form.action = SIGN_OUT_PATH;
  const token = document.createElement("input");
  token.type = "hidden";
  token.name = "_csrf";
  token.value = csrfToken;
  form.append(token);
  document.body.append(form);
  form.requestSubmit();
}

/**
 * Fetches the authenticated user's profile.
 * @returns User data.
 */
export async function getUserProfile(): Promise<User> {
  const { data } = await findracoApi.get("/user/me");
  return data;
}

/**
 * Hook for the authenticated user's profile, shared with the session through the "profile" key.
 */
export function useGetUserProfile(
  options?: Omit<UseQueryOptions<User>, "queryKey">,
) {
  return useQuery({
    queryFn: getUserProfile,
    queryKey: ["profile"],
    ...options,
  });
}

/**
 * Pins a time zone, or hands the zone back to the device.
 * @param params New mode and, to pin, the IANA zone id.
 * @returns The updated user.
 */
async function updateTimeZone(params: UpdateTimeZoneRequest): Promise<User> {
  const { body } = params;
  const { data } = await findracoApi.patch("/user/me/time-zone", body);
  return data;
}

/**
 * Hook for choosing how the user's time zone is set.
 */
export function useUpdateTimeZone(
  options?: MutationOptions<User, UpdateTimeZoneRequest>,
) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: updateTimeZone,
    ...buildMutationOptions(
      { successMessage: "api.toast.timeZoneSaved" },
      {
        ...options,
        onSuccess: (data, variables) => {
          queryClient.setQueryData(["profile"], data);
          options?.onSuccess?.(data, variables);
        },
      },
    ),
  });
}

/**
 * Saves the language the user picked, so it applies at every sign-in on any device.
 * @param params The picked language.
 * @returns The updated user.
 */
async function updateLanguage(params: UpdateLanguageRequest): Promise<User> {
  const { body } = params;
  const { data } = await findracoApi.patch("/user/me/language", body);
  return data;
}

/**
 * Hook for saving the user's language. The screen already switched when the pick was made, so a
 * success toast would say nothing new; a failure shows the problem copy.
 */
export function useUpdateLanguage(
  options?: MutationOptions<User, UpdateLanguageRequest>,
) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: updateLanguage,
    ...buildMutationOptions(
      { showSuccessToast: false },
      {
        ...options,
        onSuccess: (data, variables) => {
          queryClient.setQueryData(["profile"], data);
          options?.onSuccess?.(data, variables);
        },
      },
    ),
  });
}
