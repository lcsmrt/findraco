import { useQuery } from "@tanstack/react-query";
import { darumaApi } from "../clients/darumaApi";
import type { TrainingResponse } from "../dtos";
import { TRAINING_KEY } from "../queryKeys";

async function getTraining(): Promise<TrainingResponse> {
  const { data } = await darumaApi.get<TrainingResponse>("/daruma/training");
  return data;
}

export function useGetTraining() {
  return useQuery({ queryKey: TRAINING_KEY, queryFn: getTraining });
}
