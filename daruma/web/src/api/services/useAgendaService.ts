import { darumaApi } from "../clients/darumaApi";
import type { MoveEventRequest, MovedResponse } from "../dtos";
import { useRecordMutation } from "./useRecordMutation";

async function moveEvent(body: MoveEventRequest): Promise<MovedResponse> {
  const { data } = await darumaApi.post<MovedResponse>("/daruma/agenda/moves", body);
  return data;
}

/** Moves a planned habit to another day of the week; the API refuses (409) a past or done block, or a stale version. */
export function useMoveEvent() {
  return useRecordMutation((input: MoveEventRequest) => moveEvent(input));
}
