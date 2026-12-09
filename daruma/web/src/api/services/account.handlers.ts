import { http, HttpResponse, type HttpHandler } from "msw";
import type { DeleteDataRequest, ExportResponse } from "../dtos";

export const accountHandlers = {
  export(response: ExportResponse): HttpHandler {
    return http.get<never, never, ExportResponse>("*/daruma/export", () => HttpResponse.json(response));
  },
  deleteData(): HttpHandler {
    return http.delete<never, DeleteDataRequest["body"]>("*/daruma/data", () => new HttpResponse(null, { status: 204 }));
  },
  deleteUnreachable(): HttpHandler {
    return http.delete("*/daruma/data", () => HttpResponse.error());
  },
};
