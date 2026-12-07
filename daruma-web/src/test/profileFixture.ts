import type { ProfileDetailResponse } from "@/api/dtos";

/** The profile as the API answers it for a player with everything set: Cooper VO2max, a weight and two wake times. */
export function buildProfile(overrides: Partial<ProfileDetailResponse> = {}): ProfileDetailResponse {
  return {
    birthDate: "1990-05-03",
    sex: "M",
    companion: "cat",
    targets: {
      effectiveFrom: "2026-11-30",
      trainingPerWeek: 4,
      readingDaysPerWeek: 3,
      wake: { MONDAY: "06:30", SUNDAY: "08:00" },
    },
    weight: { day: "2026-12-06", kg: 82.5 },
    vo2max: { day: "2026-12-01", value: 51.3, source: "cooper", cooperDistanceMeters: 2800 },
    ...overrides,
  };
}

/** A player nobody wrote for yet: the defaults of the targets and nothing else. */
export function buildEmptyProfile(): ProfileDetailResponse {
  return {
    birthDate: null,
    sex: null,
    companion: "cat",
    targets: { effectiveFrom: null, trainingPerWeek: 3, readingDaysPerWeek: 5, wake: {} },
    weight: null,
    vo2max: null,
  };
}
