import { goToSignIn } from "@/api/clients/findracoApi";
import { useAuth } from "@/app/providers/useAuth";
import { useEffect } from "react";
import { Outlet, useLocation } from "react-router-dom";
import { SessionStatusView } from "./SessionStatusView";

export function PrivateRoute() {
  const { status, retry } = useAuth();
  const { pathname, search, hash } = useLocation();

  useEffect(() => {
    // No session: the account signs the user in and the API brings them back to this page.
    if (status === "anonymous") goToSignIn(`${pathname}${search}${hash}`);
  }, [status, pathname, search, hash]);

  if (status === "authenticated") {
    return <Outlet />;
  }

  return <SessionStatusView status={status === "unreachable" ? "unreachable" : "loading"} onRetry={retry} />;
}
