import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useRef } from "react";
import { darumaApi } from "../clients/darumaApi";
import type { RecordSleepRequest, SleepRecordedResponse } from "../dtos";
import { DARUMA_KEY } from "../queryKeys";

async function recordSleep(payload: RecordSleepRequest): Promise<SleepRecordedResponse> {
  const { data } = await darumaApi.post<SleepRecordedResponse>("/daruma/sleep", payload.body);
  return data;
}

type SleepInput = RecordSleepRequest["body"];

/**
 * Records a night and refreshes what the character shows. A request that failed leaves its
 * idempotency key behind: sending the same night again sends the same key, so a request that did
 * reach the server stores one fact. A success clears the key.
 */
export function useRecordSleep() {
  const queryClient = useQueryClient();
  const pending = useRef<{ signature: string; key: string } | null>(null);

  return useMutation({
    mutationFn: (input: SleepInput) => {
      const signature = JSON.stringify(input);
      const key = pending.current?.signature === signature ? pending.current.key : crypto.randomUUID();
      pending.current = { signature, key };
      return recordSleep({ body: { ...input, idempotencyKey: key } });
    },
    onSuccess: () => {
      pending.current = null;
      return queryClient.invalidateQueries({ queryKey: DARUMA_KEY });
    },
  });
}
