import { darumaApi } from "../clients/darumaApi";
import type { RecordSleepRequest, SleepRecordedResponse } from "../dtos";
import { useRecordMutation } from "./useRecordMutation";

async function recordSleep(body: RecordSleepRequest["body"]): Promise<SleepRecordedResponse> {
  const { data } = await darumaApi.post<SleepRecordedResponse>("/daruma/sleep", body);
  return data;
}

export function useRecordSleep() {
  return useRecordMutation((input: RecordSleepRequest["body"], idempotencyKey) =>
    recordSleep({ ...input, idempotencyKey }),
  );
}
