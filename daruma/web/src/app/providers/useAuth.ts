import { createContext, useContext } from "react";

export type AuthStatus = "loading" | "authenticated" | "anonymous" | "unreachable";

export type AuthContextValue = {
  status: AuthStatus;
  /** The account's origin, for what it owns (the password); null before the session was read. */
  accountUrl: string | null;
  /** Signs out of everything in this browser, through the account. */
  signOut: () => void;
  /** Reads the session again after the API could not be reached at start-up. */
  retry: () => void;
};

export const AuthContext = createContext<AuthContextValue | null>(null);

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error("useAuth must be used within an AuthProvider");
  return context;
}
