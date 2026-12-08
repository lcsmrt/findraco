import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { darumaApi } from "../clients/darumaApi";
import type {
  CreateGymRequest,
  CreateMachineRequest,
  EquivalenceResponse,
  GymResponse,
  MachineResponse,
  RecordWorkoutRequest,
  RegisterResponse,
  SaveEquivalenceRequest,
  TrainingResponse,
  UpdateMachineRequest,
  WorkoutSavedResponse,
} from "../dtos";
import { DARUMA_KEY, REGISTER_KEY, TRAINING_KEY } from "../queryKeys";
import { useRecordMutation } from "./useRecordMutation";

async function getTraining(): Promise<TrainingResponse> {
  const { data } = await darumaApi.get<TrainingResponse>("/daruma/training");
  return data;
}

export function useGetTraining() {
  return useQuery({ queryKey: TRAINING_KEY, queryFn: getTraining });
}

async function getRegister(gym?: string): Promise<RegisterResponse> {
  const { data } = await darumaApi.get<RegisterResponse>("/daruma/training/register", {
    params: gym ? { gym } : undefined,
  });
  return data;
}

/** What the register screen needs for a gym; with none asked, the server picks the gym of the last workout. */
export function useGetRegister(gym?: string) {
  return useQuery({ queryKey: [...REGISTER_KEY, gym ?? null], queryFn: () => getRegister(gym) });
}

async function recordWorkout(body: RecordWorkoutRequest["body"]): Promise<WorkoutSavedResponse> {
  const { data } = await darumaApi.post<WorkoutSavedResponse>("/daruma/training/workouts", body);
  return data;
}

/** Saves a workout. The idempotency key comes from the input (the draft keeps it); with none, the hook picks one. */
export function useRecordWorkout() {
  return useRecordMutation((input: RecordWorkoutRequest["body"], generatedKey) =>
    recordWorkout({ ...input, idempotencyKey: input.idempotencyKey ?? generatedKey }),
  );
}

function useTrainingMutation<Input, Output>(send: (input: Input) => Promise<Output>) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: send,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: DARUMA_KEY }),
  });
}

export function useCreateGym() {
  return useTrainingMutation(async (body: CreateGymRequest["body"]) => {
    const { data } = await darumaApi.post<GymResponse>("/daruma/training/gyms", body);
    return data;
  });
}

export function useCreateMachine() {
  return useTrainingMutation(async (body: CreateMachineRequest["body"]) => {
    const { data } = await darumaApi.post<MachineResponse>("/daruma/training/machines", body);
    return data;
  });
}

export function useUpdateMachine() {
  return useTrainingMutation(async ({ id, body }: UpdateMachineRequest) => {
    const { data } = await darumaApi.patch<MachineResponse>(`/daruma/training/machines/${id}`, body);
    return data;
  });
}

export function useSaveEquivalence() {
  return useTrainingMutation(async (body: SaveEquivalenceRequest["body"]) => {
    const { data } = await darumaApi.put<EquivalenceResponse>("/daruma/training/equivalences", body);
    return data;
  });
}
