import { http, HttpResponse, type HttpHandler } from "msw";
import type { HomeResponse } from "../dtos";

export const homeHandlers = {
  get(home: HomeResponse): HttpHandler {
    return http.get<never, never, HomeResponse>("*/daruma/home", () => HttpResponse.json(home));
  },
  getUnreachable(): HttpHandler {
    return http.get("*/daruma/home", () => HttpResponse.error());
  },
};
