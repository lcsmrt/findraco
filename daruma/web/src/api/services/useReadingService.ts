import { darumaApi } from "../clients/darumaApi";
import type { ReadingRecordedResponse, RecordReadingRequest } from "../dtos";
import { useRecordMutation } from "./useRecordMutation";

async function recordReading(body: RecordReadingRequest["body"]): Promise<ReadingRecordedResponse> {
  const { data } = await darumaApi.post<ReadingRecordedResponse>("/daruma/readings", body);
  return data;
}

export function useRecordReading() {
  return useRecordMutation((input: RecordReadingRequest["body"], idempotencyKey) =>
    recordReading({ ...input, key: idempotencyKey }),
  );
}
