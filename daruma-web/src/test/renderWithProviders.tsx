import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render } from "@testing-library/react";
import type { ReactElement, ReactNode } from "react";
import { MemoryRouter, type InitialEntry } from "react-router-dom";

/** The context values a test relies on; a context left out is not provided at all. */
export type ProviderValues = {
  /** The starting location. */
  route?: InitialEntry;
};

function createTestQueryClient() {
  return new QueryClient({
    // A retry would turn every error-path test into a slow, repeated request.
    defaultOptions: { queries: { retry: false }, mutations: { retry: false } },
  });
}

function createProviders(values: ProviderValues, queryClient: QueryClient) {
  return function Providers({ children }: { children: ReactNode }) {
    return (
      <QueryClientProvider client={queryClient}>
        <MemoryRouter initialEntries={[values.route ?? "/"]}>{children}</MemoryRouter>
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
