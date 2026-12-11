import { darumaApi } from "../clients/darumaApi";
import type { AnswerQuestionRequest, DailyAnswerResponse } from "../dtos";
import { useRecordMutation } from "./useRecordMutation";

async function answerQuestion(body: AnswerQuestionRequest["body"]): Promise<DailyAnswerResponse> {
  const { data } = await darumaApi.post<DailyAnswerResponse>("/daruma/questions/answers", body);
  return data;
}

/** Closes a daily question with a negative answer ("não lembro", "não treinei", "não li"); the API refuses (409) a question that is not open. */
export function useAnswerQuestion() {
  return useRecordMutation((input: AnswerQuestionRequest["body"], idempotencyKey) =>
    answerQuestion({ ...input, idempotencyKey }),
  );
}
