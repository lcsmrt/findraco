import { AppProvider } from "./providers/AppProvider";
import { AppRouter } from "./routing/AppRouter";

export function App() {
  return (
    <AppProvider>
      <AppRouter />
    </AppProvider>
  );
}
