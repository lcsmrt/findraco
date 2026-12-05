import { http, HttpResponse, type HttpHandler } from "msw";
import type { CharacterResponse, Problem, RecordNightRequest, RecordNightResponse } from "../dtos";

export const characterHandlers = {
  get(character: CharacterResponse): HttpHandler {
    return http.get<never, never, CharacterResponse>("*/daruma/character", () => HttpResponse.json(character));
  },
  getUnreachable(): HttpHandler {
    return http.get("*/daruma/character", () => HttpResponse.error());
  },
  record(response: RecordNightResponse): HttpHandler {
    return http.post<never, RecordNightRequest["body"], RecordNightResponse>("*/daruma/nights", () =>
      HttpResponse.json(response),
    );
  },
  recordUnreachable(): HttpHandler {
    return http.post("*/daruma/nights", () => HttpResponse.error());
  },
  /** Refuses the record the way the API does for a broken rule. */
  recordRefused(status: number, problem: Problem): HttpHandler {
    return http.post<never, RecordNightRequest["body"], Problem>("*/daruma/nights", () =>
      HttpResponse.json(problem, { status }),
    );
  },
};
