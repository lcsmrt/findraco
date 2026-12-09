import axios from "axios";
import { setCsrfToken } from "@/api/clients/csrfToken";
import { User } from "@/api/dtos/user";
import { getSession, getUserProfile, signOut as signOutOfAccount } from "@/api/services/useAuthService";
import { clearSessionStorage } from "@/lib/storage";
import { useQueryClient } from "@tanstack/react-query";
import { useCallback, useEffect, useRef, useState } from "react";
import { i18n } from "@/i18n/i18n";
import type { AuthContextValue, AuthStatus } from "./useAuth";

// Written by versions that kept a token or a session hint in the browser; the session is now a cookie.
const LEGACY_KEYS = ["accessToken", "hasSession"];

/**
 * The session behind `AuthProvider`: reads it at start-up (the account signed the browser in through
 * the API), and signs out of everything. A missing session leaves the status anonymous, and the
 * route guard sends the user to sign in.
 */
export function useAuthSession(): AuthContextValue {
  const queryClient = useQueryClient();

  const [user, setUser] = useState<User | null>(null);
  const [status, setStatusState] = useState<AuthStatus>("loading");
  const [accountUrl, setAccountUrl] = useState<string | null>(null);
  const csrfTokenRef = useRef<string | null>(null);

  const loadSession = useCallback(async () => {
    setStatusState("loading");
    try {
      const session = await getSession();
      csrfTokenRef.current = session.csrfToken;
      setCsrfToken(session.csrfToken);
      setAccountUrl(session.accountUrl);
      const profile = await queryClient.fetchQuery({
        queryKey: ["profile"],
        queryFn: getUserProfile,
      });
      // The saved language wins over the device's from the first screen.
      if (profile.language) await i18n.changeLanguage(profile.language);
      setUser(profile);
      setStatusState("authenticated");
    } catch (error: unknown) {
      const noSession = axios.isAxiosError(error) && error.response?.status === 401;
      setStatusState(noSession ? "anonymous" : "unreachable");
    }
  }, [queryClient]);

  useEffect(() => {
    LEGACY_KEYS.forEach((key) => localStorage.removeItem(key));
    loadSession();
  }, [loadSession]);

  const signOut = useCallback(() => {
    queryClient.clear();
    clearSessionStorage();
    if (csrfTokenRef.current) {
      signOutOfAccount(csrfTokenRef.current);
    }
  }, [queryClient]);

  return { user, setUser, status, accountUrl, signOut, retry: loadSession };
}
