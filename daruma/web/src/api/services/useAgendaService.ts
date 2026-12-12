import axios from "axios";
import { darumaApi } from "../clients/darumaApi";
import type { MoveEventRequest, MovedResponse } from "../dtos";
import { useRecordMutation } from "./useRecordMutation";

async function moveEvent(body: MoveEventRequest): Promise<MovedResponse> {
  const { data } = await darumaApi.post<MovedResponse>("/daruma/agenda/moves", body);
  return data;
}

/** A block already moved, changed or gone: the week on screen is out of date. */
function isStaleMove(error: unknown): boolean {
  return axios.isAxiosError(error) && (error.response?.status === 409 || error.response?.status === 404);
}

/** Moves a planned habit to another day of the week; the API refuses (409) a past or done block, or a stale version; a refusal refreshes the week. */
export function useMoveEvent() {
  return useRecordMutation((input: MoveEventRequest) => moveEvent(input), isStaleMove);
}
