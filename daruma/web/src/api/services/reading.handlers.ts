import { http, HttpResponse, type HttpHandler } from "msw";
import type { ReadingRecordedResponse, RecordReadingRequest } from "../dtos";

export const readingHandlers = {
  record(response: ReadingRecordedResponse): HttpHandler {
    return http.post<never, RecordReadingRequest["body"], ReadingRecordedResponse>("*/daruma/readings", () =>
      HttpResponse.json(response),
    );
  },
};
