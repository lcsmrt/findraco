import { darumaApi } from "../clients/darumaApi";
import type { CheckinResponse, RecordCheckinRequest } from "../dtos";
import { useRecordMutation } from "./useRecordMutation";

async function recordCheckin(body: RecordCheckinRequest["body"]): Promise<CheckinResponse> {
  const { data } = await darumaApi.post<CheckinResponse>("/daruma/checkin", body);
  return data;
}

export function useRecordCheckin() {
  return useRecordMutation((input: RecordCheckinRequest["body"], idempotencyKey) =>
    recordCheckin({ ...input, idempotencyKey }),
  );
}
