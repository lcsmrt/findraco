import { http, HttpResponse, type HttpHandler } from "msw";
import type { CheckinResponse, Problem, RecordCheckinRequest } from "../dtos";

export const checkinHandlers = {
  record(response: CheckinResponse): HttpHandler {
    return http.post<never, RecordCheckinRequest["body"], CheckinResponse>("*/daruma/checkin", () =>
      HttpResponse.json(response),
    );
  },
  recordUnreachable(): HttpHandler {
    return http.post("*/daruma/checkin", () => HttpResponse.error());
  },
  recordRefused(status: number, problem: Problem): HttpHandler {
    return http.post<never, RecordCheckinRequest["body"], Problem>("*/daruma/checkin", () =>
      HttpResponse.json(problem, { status }),
    );
  },
};
