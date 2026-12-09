import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useRef } from "react";
import { DARUMA_KEY } from "../queryKeys";

/**
 * A mutation that records a fact and refreshes what the character shows. A request that failed leaves
 * its idempotency key behind: sending the same input again sends the same key, so a request that did
 * reach the server stores one fact. A success clears the key.
 * @param send Posts the input with the key the hook picked.
 */
export function useRecordMutation<Input, Output>(send: (input: Input, idempotencyKey: string) => Promise<Output>) {
  const queryClient = useQueryClient();
  const pending = useRef<{ signature: string; key: string } | null>(null);

  return useMutation({
    mutationFn: (input: Input) => {
      const signature = JSON.stringify(input);
      const key = pending.current?.signature === signature ? pending.current.key : crypto.randomUUID();
      pending.current = { signature, key };
      return send(input, key);
    },
    onSuccess: () => {
      pending.current = null;
      return queryClient.invalidateQueries({ queryKey: DARUMA_KEY });
    },
  });
}
