import { http, HttpResponse, type HttpHandler } from "msw";
import type { Problem, RecordSleepRequest, SleepRecordedResponse } from "../dtos";

export const sleepHandlers = {
  record(response: SleepRecordedResponse): HttpHandler {
    return http.post<never, RecordSleepRequest["body"], SleepRecordedResponse>("*/daruma/sleep", () =>
      HttpResponse.json(response),
    );
  },
  recordUnreachable(): HttpHandler {
    return http.post("*/daruma/sleep", () => HttpResponse.error());
  },
  /** Refuses the record the way the API does for a broken rule. */
  recordRefused(status: number, problem: Problem): HttpHandler {
    return http.post<never, RecordSleepRequest["body"], Problem>("*/daruma/sleep", () =>
      HttpResponse.json(problem, { status }),
    );
  },
};
