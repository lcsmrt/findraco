import axios from "axios";
import { useQueryClient } from "@tanstack/react-query";
import { useCallback, useEffect, useRef, useState } from "react";
import { setCsrfToken } from "@/api/clients/csrfToken";
import { getSession, signOut as signOutOfAccount } from "@/api/services/useSessionService";
import type { AuthContextValue, AuthStatus } from "./useAuth";

// Written by versions that kept a session hint in the browser; the session is now a cookie of the API.
const LEGACY_KEYS = ["daruma-has-session"];

/**
 * The session behind `AuthProvider`: reads it at start-up (the account signed the browser in through the API) and
 * signs out of everything. A missing session leaves the status anonymous, and the route guard sends the player to sign
 * in.
 */
export function useAuthSession(): AuthContextValue {
  const queryClient = useQueryClient();
  const [status, setStatus] = useState<AuthStatus>("loading");
  const [accountUrl, setAccountUrl] = useState<string | null>(null);
  const csrfTokenRef = useRef<string | null>(null);

  const loadSession = useCallback(async () => {
    setStatus("loading");
    try {
      const session = await getSession();
      csrfTokenRef.current = session.csrfToken;
      setCsrfToken(session.csrfToken);
      setAccountUrl(session.accountUrl);
      setStatus("authenticated");
    } catch (error: unknown) {
      const noSession = axios.isAxiosError(error) && error.response?.status === 401;
      setStatus(noSession ? "anonymous" : "unreachable");
    }
  }, []);

  useEffect(() => {
    try {
      LEGACY_KEYS.forEach((key) => localStorage.removeItem(key));
    } catch {
      // Storage can be blocked (private windows, site data off); there is nothing to clean then.
    }
    void loadSession();
  }, [loadSession]);

  const signOut = useCallback(() => {
    queryClient.clear();
    if (csrfTokenRef.current) signOutOfAccount(csrfTokenRef.current);
  }, [queryClient]);

  const retry = useCallback(() => {
    void loadSession();
  }, [loadSession]);

  return { status, accountUrl, signOut, retry };
}
