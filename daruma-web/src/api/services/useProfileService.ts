import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { darumaApi } from "../clients/darumaApi";
import type {
  ProfileDetailResponse,
  ProfileResponse,
  RecordVo2maxRequest,
  RecordWeightRequest,
  TargetsResponse,
  UpdateCompanionRequest,
  UpdateProfileRequest,
  UpdateTargetsRequest,
  Vo2maxResponse,
  WeightResponse,
} from "../dtos";
import { DARUMA_KEY, PROFILE_KEY } from "../queryKeys";

async function chooseCompanion(payload: UpdateCompanionRequest): Promise<ProfileResponse> {
  const { data } = await darumaApi.put<ProfileResponse>("/daruma/profile/companion", payload.body);
  return data;
}

async function getProfile(): Promise<ProfileDetailResponse> {
  const { data } = await darumaApi.get<ProfileDetailResponse>("/daruma/profile");
  return data;
}

async function saveProfile(body: UpdateProfileRequest["body"]): Promise<ProfileResponse> {
  const { data } = await darumaApi.put<ProfileResponse>("/daruma/profile", body);
  return data;
}

async function saveTargets(body: UpdateTargetsRequest["body"]): Promise<TargetsResponse> {
  const { data } = await darumaApi.put<TargetsResponse>("/daruma/profile/targets", body);
  return data;
}

async function recordWeight(body: RecordWeightRequest["body"]): Promise<WeightResponse> {
  const { data } = await darumaApi.post<WeightResponse>("/daruma/profile/weight", body);
  return data;
}

async function recordVo2max(body: RecordVo2maxRequest["body"]): Promise<Vo2maxResponse> {
  const { data } = await darumaApi.post<Vo2maxResponse>("/daruma/profile/vo2max", body);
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

/** Perfil: who the player is, the targets in force and the latest weight and VO2max. */
export function useGetProfile() {
  return useQuery({ queryKey: PROFILE_KEY, queryFn: getProfile });
}

/** A write of the profile screen: it refreshes everything the character shows, Perfil included. */
function useProfileWrite<Input, Output>(send: (input: Input) => Promise<Output>) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: send,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: DARUMA_KEY }),
  });
}

export function useSaveProfile() {
  return useProfileWrite(saveProfile);
}

export function useSaveTargets() {
  return useProfileWrite(saveTargets);
}

export function useRecordWeight() {
  return useProfileWrite(recordWeight);
}

export function useRecordVo2max() {
  return useProfileWrite(recordVo2max);
}
