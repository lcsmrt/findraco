import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { SignInPage } from "@/features/signIn/SignInPage";
import { PATHS } from "./routing/paths";

const queryClient = new QueryClient({
  defaultOptions: { queries: { refetchOnWindowFocus: false } },
});

export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <Routes>
          <Route path={PATHS.signIn} element={<SignInPage />} />
          <Route path="*" element={<Navigate to={PATHS.signIn} replace />} />
        </Routes>
      </BrowserRouter>
    </QueryClientProvider>
  );
}
