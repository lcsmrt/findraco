import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, renderHook } from "@testing-library/react";
import type { ReactElement, ReactNode } from "react";
import { MemoryRouter, type InitialEntry } from "react-router-dom";
import { AuthContext, type AuthContextValue } from "@/app/providers/useAuth";

/** The context values a test relies on; a context left out is not provided at all. */
export type ProviderValues = {
  /** The starting location. */
  route?: InitialEntry;
  auth?: AuthContextValue;
};

function createTestQueryClient() {
  return new QueryClient({
    // A retry would turn every error-path test into a slow, repeated request.
    defaultOptions: { queries: { retry: false }, mutations: { retry: false } },
  });
}

function createProviders(values: ProviderValues, queryClient: QueryClient) {
  return function Providers({ children }: { children: ReactNode }) {
    const tree = values.auth ? <AuthContext.Provider value={values.auth}>{children}</AuthContext.Provider> : children;
    return (
      <QueryClientProvider client={queryClient}>
        <MemoryRouter initialEntries={[values.route ?? "/"]}>{tree}</MemoryRouter>
      </QueryClientProvider>
    );
  };
}

/**
 * Renders a tree inside a fresh query client and a memory router. Returns the query client so a
 * test can read or seed the cache.
 */
export function renderWithProviders(ui: ReactElement, values: ProviderValues = {}) {
  const queryClient = createTestQueryClient();
  const result = render(ui, { wrapper: createProviders(values, queryClient) });
  return { ...result, queryClient };
}

/** `renderWithProviders` for a hook. */
export function renderHookWithProviders<Result>(hook: () => Result, values: ProviderValues = {}) {
  const queryClient = createTestQueryClient();
  const result = renderHook(hook, { wrapper: createProviders(values, queryClient) });
  return { ...result, queryClient };
}
