import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, renderHook } from "@testing-library/react";
import type { ReactElement, ReactNode } from "react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { CurrentPath } from "./CurrentPath";

function createTestQueryClient() {
  return new QueryClient({
    // A retry would turn every error-path test into a slow, repeated request.
    defaultOptions: { queries: { retry: false }, mutations: { retry: false } },
  });
}

/**
 * Renders a page at `route` inside a fresh query client and a memory router. Other paths render
 * their path as text, so a test sees where the page navigated to.
 */
export function renderWithProviders(ui: ReactElement, route = "/") {
  const queryClient = createTestQueryClient();
  const path = route.split("?")[0];
  const result = render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter initialEntries={[route]}>
        <Routes>
          <Route path={path} element={ui} />
          <Route path="*" element={<CurrentPath />} />
        </Routes>
      </MemoryRouter>
    </QueryClientProvider>,
  );
  return { ...result, queryClient };
}

/** A hook inside a fresh query client. */
export function renderHookWithProviders<Result>(hook: () => Result) {
  const queryClient = createTestQueryClient();
  function Providers({ children }: { children: ReactNode }) {
    return <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>;
  }
  return { ...renderHook(hook, { wrapper: Providers }), queryClient };
}
