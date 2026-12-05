import { useQueryClient } from "@tanstack/react-query";
import { useCallback, useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { setAccessToken } from "@/api/clients/accessToken";
import { renewSession, setSessionExpiredHandler } from "@/api/clients/darumaApi";
import { logout } from "@/api/services/useSessionService";
import { PATHS } from "@/app/routing/paths";
import type { AuthContextValue, AuthStatus } from "./useAuth";
import { hasSessionHint, setSessionHint } from "./sessionHint";

/**
 * The session behind `AuthProvider`: resumes it at start-up when the device remembers one, signs in
 * and out, and ends it when the API reports it expired.
 */
export function useAuthSession(): AuthContextValue {
  const queryClient = useQueryClient();
  const navigate = useNavigate();
  const [status, setStatusState] = useState<AuthStatus>(() => (hasSessionHint() ? "loading" : "anonymous"));
  const statusRef = useRef(status);

  const setStatus = useCallback((next: AuthStatus) => {
    statusRef.current = next;
    setStatusState(next);
  }, []);

  const endSession = useCallback(() => {
    setAccessToken(null);
    setSessionHint(false);
    queryClient.clear();
    setStatus("anonymous");
  }, [queryClient, setStatus]);

  useEffect(() => {
    setSessionExpiredHandler(() => {
      endSession();
      navigate(PATHS.login, { replace: true });
    });
  }, [endSession, navigate]);

  const resumeSession = useCallback(async () => {
    setStatus("loading");
    try {
      await renewSession();
      setStatus("authenticated");
    } catch {
      // An expired session already went through the handler (anonymous); anything else means the
      // API could not be reached.
      if (statusRef.current === "loading") setStatus("unreachable");
    }
  }, [setStatus]);

  useEffect(() => {
    // Start-up only; later sessions begin through signIn.
    if (statusRef.current === "loading") void resumeSession();
  }, [resumeSession]);

  const signIn = useCallback(
    (token: string) => {
      setAccessToken(token);
      setSessionHint(true);
      setStatus("authenticated");
    },
    [setStatus],
  );

  const signOut = useCallback(async () => {
    try {
      await logout();
    } catch {
      // Signing out must work offline too; the cookie then expires on its own.
    }
    endSession();
    navigate(PATHS.login, { replace: true });
  }, [endSession, navigate]);

  const retry = useCallback(() => {
    void resumeSession();
  }, [resumeSession]);

  return { status, signIn, signOut, retry };
}
