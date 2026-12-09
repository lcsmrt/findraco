import { http, HttpResponse, type HttpHandler } from "msw";
import type { WeekResponse } from "../dtos";

export const weekHandlers = {
  get(week: WeekResponse): HttpHandler {
    return http.get<never, never, WeekResponse>("*/daruma/week", () => HttpResponse.json(week));
  },
  getUnreachable(): HttpHandler {
    return http.get("*/daruma/week", () => HttpResponse.error());
  },
};
