import { Outlet } from "react-router-dom";
import { AppLayoutView } from "./AppLayoutView";

export function AppLayout() {
  return (
    <AppLayoutView version={__APP_VERSION__}>
      <Outlet />
    </AppLayoutView>
  );
}
