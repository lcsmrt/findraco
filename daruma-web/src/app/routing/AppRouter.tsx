import { Route, Routes } from "react-router-dom";
import { AppLayout } from "../layout/AppLayout";
import { PagePlaceholder } from "./PagePlaceholder";
import { PATHS } from "./paths";

export function AppRouter() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route path={PATHS.login} element={<PagePlaceholder />} />
        <Route path={PATHS.character} element={<PagePlaceholder />} />
        <Route path={PATHS.account} element={<PagePlaceholder />} />
      </Route>
    </Routes>
  );
}
