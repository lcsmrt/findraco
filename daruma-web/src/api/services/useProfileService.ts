import { useMutation, useQueryClient } from "@tanstack/react-query";
import { darumaApi } from "../clients/darumaApi";
import type { ProfileResponse, UpdateCompanionRequest } from "../dtos";
import { DARUMA_KEY } from "../queryKeys";

async function chooseCompanion(payload: UpdateCompanionRequest): Promise<ProfileResponse> {
  const { data } = await darumaApi.put<ProfileResponse>("/daruma/profile/companion", payload.body);
  return data;
}

/** Saves the animal and refreshes every screen that shows it. */
export function useChooseCompanion() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (companion: UpdateCompanionRequest["body"]["companion"]) => chooseCompanion({ body: { companion } }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: DARUMA_KEY }),
  });
}
