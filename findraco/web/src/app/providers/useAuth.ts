import { User } from "@/api/dtos/user";
import { createContext, Dispatch, SetStateAction, useContext } from "react";

export type AuthStatus =
  "loading" | "authenticated" | "anonymous" | "unreachable";

export type AuthContextValue = {
  user: User | null;
  setUser: Dispatch<SetStateAction<User | null>>;
  status: AuthStatus;
  /** The account's origin, once the session is read; it owns the password. */
  accountUrl: string | null;
  signOut: () => void;
  retry: () => void;
};

export const AuthContext = createContext<AuthContextValue | null>(null);

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error("useAuth must be used within an AuthProvider");
  return context;
}
