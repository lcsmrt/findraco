import { useQuery } from "@tanstack/react-query";
import { darumaApi } from "../clients/darumaApi";
import type { WeekResponse } from "../dtos";
import { WEEK_KEY } from "../queryKeys";

async function getWeek(start: string | undefined): Promise<WeekResponse> {
  const { data } = await darumaApi.get<WeekResponse>("/daruma/week", { params: start ? { start } : undefined });
  return data;
}

/** @param start Any day of the week to open; left out, the week of the game day. */
export function useGetWeek(start?: string) {
  return useQuery({ queryKey: [...WEEK_KEY, start ?? "current"], queryFn: () => getWeek(start) });
}
