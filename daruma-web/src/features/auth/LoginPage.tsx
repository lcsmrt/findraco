import { Navigate } from "react-router-dom";
import { useLogin } from "@/api/services/useSessionService";
import { useAuth } from "@/app/providers/useAuth";
import { PATHS } from "@/app/routing/paths";
import { LoginView } from "./LoginView";
import { loginErrorMessage } from "./utils/loginError";

export function LoginPage() {
  const { status, signIn } = useAuth();
  const { mutate: login, isPending, error } = useLogin();

  // A resumed or fresh session leaves the sign-in behind without a navigation of its own.
  if (status === "authenticated") return <Navigate to={PATHS.character} replace />;

  return (
    <LoginView
      isSubmitting={isPending}
      errorMessage={loginErrorMessage(error)}
      onSubmit={(values) => login({ body: values }, { onSuccess: ({ token }) => signIn(token) })}
    />
  );
}
