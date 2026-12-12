import { http, HttpResponse, type HttpHandler } from "msw";
import type { MoveEventRequest, MovedResponse, Problem } from "../dtos";

export const agendaHandlers = {
  move(response: MovedResponse): HttpHandler {
    return http.post<never, MoveEventRequest, MovedResponse>("*/daruma/agenda/moves", () => HttpResponse.json(response));
  },
  /** Refuses the move the way the API does (409 `move-not-allowed`, or 404 for a block that is gone). */
  moveRefused(problem: Problem): HttpHandler {
    return http.post<never, MoveEventRequest, Problem>("*/daruma/agenda/moves", () =>
      HttpResponse.json(problem, { status: problem.status }),
    );
  },
};
