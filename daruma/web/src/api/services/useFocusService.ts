import { darumaApi } from "../clients/darumaApi";
import type { FociResponse, HabitCode } from "../dtos";
import { useRecordMutation } from "./useRecordMutation";

async function addFocus(habit: HabitCode): Promise<FociResponse> {
  const { data } = await darumaApi.post<FociResponse>("/daruma/focus", { habit });
  return data;
}

async function removeFocus(habit: HabitCode): Promise<FociResponse> {
  const { data } = await darumaApi.delete<FociResponse>(`/daruma/focus/${habit}`);
  return data;
}

/** Chooses a habit to focus on; the API refuses (409) while a current focus is below Estável. */
export function useAddFocus() {
  return useRecordMutation((habit: HabitCode) => addFocus(habit));
}

export function useRemoveFocus() {
  return useRecordMutation((habit: HabitCode) => removeFocus(habit));
}
