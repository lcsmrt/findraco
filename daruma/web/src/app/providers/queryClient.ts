import { QueryClient } from "@tanstack/react-query";

export const queryClient = new QueryClient({
  // A write is never repeated on its own: the player taps again, and the idempotency key makes that safe.
  // One retry: an unreachable API shows its message in seconds, not after the default backoff.
  defaultOptions: { queries: { retry: 1 }, mutations: { retry: false } },
});
