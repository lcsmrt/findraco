import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useRef } from "react";
import { darumaApi } from "../clients/darumaApi";
import type { CharacterResponse, RecordableResult, RecordNightRequest, RecordNightResponse } from "../dtos";

const CHARACTER_KEY = ["character"];

async function getCharacter(): Promise<CharacterResponse> {
  const { data } = await darumaApi.get<CharacterResponse>("/daruma/character");
  return data;
}

async function recordNight(payload: RecordNightRequest): Promise<RecordNightResponse> {
  const { data } = await darumaApi.post<RecordNightResponse>("/daruma/nights", payload.body);
  return data;
}

export function useGetCharacter() {
  return useQuery({ queryKey: CHARACTER_KEY, queryFn: getCharacter });
}

type RecordInput = {
  /** Left out, the server records the night rule 2 picks at the moment the request arrives. */
  night?: string;
  result: RecordableResult;
};

type PendingKey = RecordInput & { key: string };

/**
 * Records a night and puts the character it answers in the cache. A request that failed leaves its
 * idempotency key behind: tapping the same night and result again sends the same key, so a request
 * that did reach the server stores one fact. A success clears the key.
 */
export function useRecordNight() {
  const queryClient = useQueryClient();
  const pending = useRef<PendingKey | null>(null);

  return useMutation({
    mutationFn: ({ night, result }: RecordInput) => {
      const previous = pending.current;
      const key =
        previous !== null && previous.night === night && previous.result === result
          ? previous.key
          : crypto.randomUUID();
      pending.current = { night, result, key };
      return recordNight({ body: { night, result, idempotencyKey: key } });
    },
    onSuccess: (response) => {
      pending.current = null;
      queryClient.setQueryData(CHARACTER_KEY, response.character);
    },
  });
}
