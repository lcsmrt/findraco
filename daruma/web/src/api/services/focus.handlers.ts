import { http, HttpResponse, type HttpHandler } from "msw";
import type { FociResponse, Problem } from "../dtos";

export const focusHandlers = {
  add(response: FociResponse): HttpHandler {
    return http.post<never, { habit: string }, FociResponse>("*/daruma/focus", () => HttpResponse.json(response));
  },
  /** Refuses the choice the way the API does while the current focus is below Estável. */
  addRefused(problem: Problem): HttpHandler {
    return http.post<never, { habit: string }, Problem>("*/daruma/focus", () =>
      HttpResponse.json(problem, { status: problem.status }),
    );
  },
  remove(response: FociResponse): HttpHandler {
    return http.delete<{ habit: string }, never, FociResponse>("*/daruma/focus/:habit", () => HttpResponse.json(response));
  },
};
