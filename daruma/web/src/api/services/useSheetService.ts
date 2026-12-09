import { useQuery } from "@tanstack/react-query";
import { darumaApi } from "../clients/darumaApi";
import type { SheetResponse } from "../dtos";
import { SHEET_KEY } from "../queryKeys";

async function getSheet(): Promise<SheetResponse> {
  const { data } = await darumaApi.get<SheetResponse>("/daruma/sheet");
  return data;
}

export function useGetSheet() {
  return useQuery({ queryKey: SHEET_KEY, queryFn: getSheet });
}
