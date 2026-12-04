import { Navigate, Route, Routes } from "react-router-dom";
import { AccountPage } from "@/features/account/AccountPage";
import { CharacterPage } from "@/features/character/CharacterPage";
import { LoginPage } from "@/features/auth/LoginPage";
import { AppLayout } from "../layout/AppLayout";
import { AuthLayout } from "../layout/AuthLayout";
import { PATHS } from "./paths";
import { RequireSession } from "./RequireSession";

export function AppRouter() {
  return (
    <Routes>
      <Route element={<AuthLayout />}>
        <Route path={PATHS.login} element={<LoginPage />} />
      </Route>
      <Route element={<RequireSession />}>
        <Route element={<AppLayout />}>
          <Route path={PATHS.character} element={<CharacterPage />} />
          <Route path={PATHS.account} element={<AccountPage />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to={PATHS.character} replace />} />
    </Routes>
  );
}
