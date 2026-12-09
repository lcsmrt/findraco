import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { ChangePasswordPage } from "@/features/changePassword/ChangePasswordPage";
import { ConsentPage } from "@/features/consent/ConsentPage";
import { ForgotPasswordPage } from "@/features/forgotPassword/ForgotPasswordPage";
import { AccountHomePage } from "@/features/home/AccountHomePage";
import { ResetPasswordPage } from "@/features/resetPassword/ResetPasswordPage";
import { SignedOutPage } from "@/features/signedOut/SignedOutPage";
import { SignInPage } from "@/features/signIn/SignInPage";
import { SignUpPage } from "@/features/signUp/SignUpPage";
import { PATHS } from "./routing/paths";

const queryClient = new QueryClient({
  defaultOptions: { queries: { refetchOnWindowFocus: false } },
});

export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <Routes>
          <Route path={PATHS.home} element={<AccountHomePage />} />
          <Route path={PATHS.signIn} element={<SignInPage />} />
          <Route path={PATHS.signUp} element={<SignUpPage />} />
          <Route path={PATHS.forgotPassword} element={<ForgotPasswordPage />} />
          <Route path={PATHS.resetPassword} element={<ResetPasswordPage />} />
          <Route path={PATHS.changePassword} element={<ChangePasswordPage />} />
          <Route path={PATHS.signedOut} element={<SignedOutPage />} />
          <Route path={PATHS.consent} element={<ConsentPage />} />
          <Route path="*" element={<Navigate to={PATHS.home} replace />} />
        </Routes>
      </BrowserRouter>
    </QueryClientProvider>
  );
}
