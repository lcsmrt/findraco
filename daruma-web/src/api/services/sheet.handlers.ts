import { http, HttpResponse, type HttpHandler } from "msw";
import type { ProfileResponse, SheetResponse, UpdateCompanionRequest } from "../dtos";

export const sheetHandlers = {
  get(sheet: SheetResponse): HttpHandler {
    return http.get<never, never, SheetResponse>("*/daruma/sheet", () => HttpResponse.json(sheet));
  },
  getUnreachable(): HttpHandler {
    return http.get("*/daruma/sheet", () => HttpResponse.error());
  },
  chooseCompanion(profile: ProfileResponse): HttpHandler {
    return http.put<never, UpdateCompanionRequest["body"], ProfileResponse>("*/daruma/profile/companion", () =>
      HttpResponse.json(profile),
    );
  },
};
