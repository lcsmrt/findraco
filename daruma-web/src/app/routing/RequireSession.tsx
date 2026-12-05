import { Navigate, Outlet } from "react-router-dom";
import { useAuth } from "../providers/useAuth";
import { PATHS } from "./paths";
import { SessionStatusView } from "./SessionStatusView";

/** Holds every screen that shows data: nothing under it mounts, so nothing requests, before a session exists. */
export function RequireSession() {
  const { status, retry } = useAuth();

  if (status === "loading" || status === "unreachable") {
    return <SessionStatusView status={status} onRetry={retry} />;
  }
  if (status === "anonymous") return <Navigate to={PATHS.login} replace />;
  return <Outlet />;
}
