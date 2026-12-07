import { http, HttpResponse, type HttpHandler } from "msw";
import type {
  Problem,
  ProfileDetailResponse,
  ProfileResponse,
  RecordVo2maxRequest,
  RecordWeightRequest,
  TargetsResponse,
  UpdateProfileRequest,
  UpdateTargetsRequest,
  Vo2maxResponse,
  WeightResponse,
} from "../dtos";

export const profileHandlers = {
  get(profile: ProfileDetailResponse): HttpHandler {
    return http.get<never, never, ProfileDetailResponse>("*/daruma/profile", () => HttpResponse.json(profile));
  },
  getUnreachable(): HttpHandler {
    return http.get("*/daruma/profile", () => HttpResponse.error());
  },
  save(profile: ProfileResponse): HttpHandler {
    return http.put<never, UpdateProfileRequest["body"], ProfileResponse>("*/daruma/profile", () =>
      HttpResponse.json(profile),
    );
  },
  saveTargets(targets: TargetsResponse): HttpHandler {
    return http.put<never, UpdateTargetsRequest["body"], TargetsResponse>("*/daruma/profile/targets", () =>
      HttpResponse.json(targets),
    );
  },
  recordWeight(weight: WeightResponse): HttpHandler {
    return http.post<never, RecordWeightRequest["body"], WeightResponse>("*/daruma/profile/weight", () =>
      HttpResponse.json(weight),
    );
  },
  recordVo2max(vo2max: Vo2maxResponse): HttpHandler {
    return http.post<never, RecordVo2maxRequest["body"], Vo2maxResponse>("*/daruma/profile/vo2max", () =>
      HttpResponse.json(vo2max),
    );
  },
  /** Refuses a save the way the API does for a broken rule: a 422 with the rule's own text. */
  refuseWeight(problem: Problem): HttpHandler {
    return http.post<never, never, Problem>("*/daruma/profile/weight", () =>
      HttpResponse.json(problem, { status: 422 }),
    );
  },
  weightUnreachable(): HttpHandler {
    return http.post("*/daruma/profile/weight", () => HttpResponse.error());
  },
};
