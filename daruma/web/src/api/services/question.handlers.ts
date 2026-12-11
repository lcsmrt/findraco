import { http, HttpResponse, type HttpHandler } from "msw";
import type { AnswerQuestionRequest, DailyAnswerResponse, Problem } from "../dtos";

export const questionHandlers = {
  answer(response: DailyAnswerResponse): HttpHandler {
    return http.post<never, AnswerQuestionRequest["body"], DailyAnswerResponse>("*/daruma/questions/answers", () =>
      HttpResponse.json(response),
    );
  },
  /** Refuses the answer the way the API does for a question that is not open (409 `question-not-open`). */
  answerRefused(problem: Problem): HttpHandler {
    return http.post<never, AnswerQuestionRequest["body"], Problem>("*/daruma/questions/answers", () =>
      HttpResponse.json(problem, { status: problem.status }),
    );
  },
};
