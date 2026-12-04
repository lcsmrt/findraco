import { QueryClient } from "@tanstack/react-query";

export const queryClient = new QueryClient({
  // A write is never repeated on its own: the player taps again, and the idempotency key makes that safe.
  defaultOptions: { mutations: { retry: false } },
});
