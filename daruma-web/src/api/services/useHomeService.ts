import { useQuery } from "@tanstack/react-query";
import { darumaApi } from "../clients/darumaApi";
import type { HomeResponse } from "../dtos";
import { HOME_KEY } from "../queryKeys";

async function getHome(): Promise<HomeResponse> {
  const { data } = await darumaApi.get<HomeResponse>("/daruma/home");
  return data;
}

export function useGetHome() {
  return useQuery({ queryKey: HOME_KEY, queryFn: getHome });
}
