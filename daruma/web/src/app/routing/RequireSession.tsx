import { useEffect } from "react";
import { Outlet, useLocation } from "react-router-dom";
import { goToSignIn } from "@/api/clients/darumaApi";
import { useAuth } from "../providers/useAuth";
import { SessionStatusView } from "./SessionStatusView";

/**
 * Holds every screen that shows data: nothing under it mounts, so nothing requests, before a session exists. With no
 * session the account signs the player in and the API brings them back to this page.
 */
export function RequireSession() {
  const { status, retry } = useAuth();
  const { pathname, search, hash } = useLocation();

  useEffect(() => {
    if (status === "anonymous") goToSignIn(`${pathname}${search}${hash}`);
  }, [status, pathname, search, hash]);

  if (status === "authenticated") return <Outlet />;
  return <SessionStatusView status={status === "unreachable" ? "unreachable" : "loading"} onRetry={retry} />;
}
