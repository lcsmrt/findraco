import { http, HttpResponse, type HttpHandler } from "msw";
import type { TrainingResponse } from "../dtos";

export const trainingHandlers = {
  get(training: TrainingResponse): HttpHandler {
    return http.get<never, never, TrainingResponse>("*/daruma/training", () => HttpResponse.json(training));
  },
  getUnreachable(): HttpHandler {
    return http.get("*/daruma/training", () => HttpResponse.error());
  },
};
