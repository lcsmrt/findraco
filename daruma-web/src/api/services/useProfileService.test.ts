import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { DARUMA_KEY } from "../queryKeys";
import { buildProfile } from "@/test/profileFixture";
import { profileHandlers } from "./profile.handlers";
import { sheetHandlers } from "./sheet.handlers";
import {
  useChooseCompanion,
  useGetProfile,
  useRecordVo2max,
  useRecordWeight,
  useSaveProfile,
  useSaveTargets,
} from "./useProfileService";

describe("useProfileService", () => {
  it("saves the animal with PUT /api/daruma/profile/companion and refreshes what the character shows", async () => {
    server.use(sheetHandlers.chooseCompanion({ companion: "dog" }));
    const requests = recordRequests();
    const { result, queryClient } = renderHookWithProviders(() => useChooseCompanion());
    queryClient.setQueryData([...DARUMA_KEY, "sheet"], { stale: true });

    result.current.mutate("dog");

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests[0].method).toBe("PUT");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/profile/companion");
    expect(await requests[0].json()).toEqual({ companion: "dog" });
    expect(queryClient.getQueryState([...DARUMA_KEY, "sheet"])?.isInvalidated).toBe(true);
  });

  it("reads Perfil with GET /api/daruma/profile", async () => {
    const profile = buildProfile();
    server.use(profileHandlers.get(profile));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useGetProfile());

    await waitFor(() => expect(result.current.data).toEqual(profile));
    expect(requests[0].method).toBe("GET");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/profile");
  });

  it("saves birth date and sex with PUT /api/daruma/profile and refreshes the character", async () => {
    server.use(profileHandlers.save({ birthDate: "1990-05-03", sex: "F", companion: "cat" }));
    const requests = recordRequests();
    const { result, queryClient } = renderHookWithProviders(() => useSaveProfile());
    queryClient.setQueryData([...DARUMA_KEY, "sheet"], { stale: true });

    result.current.mutate({ birthDate: "1990-05-03", sex: "F" });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests[0].method).toBe("PUT");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/profile");
    expect(await requests[0].json()).toEqual({ birthDate: "1990-05-03", sex: "F" });
    expect(queryClient.getQueryState([...DARUMA_KEY, "sheet"])?.isInvalidated).toBe(true);
  });

  it("saves the targets with PUT /api/daruma/profile/targets", async () => {
    server.use(profileHandlers.saveTargets({ effectiveFrom: "2026-12-07", trainingPerWeek: 4, readingDaysPerWeek: 3 }));
    const requests = recordRequests();
    const { result } = renderHookWithProviders(() => useSaveTargets());
    const wake = {
      MONDAY: "06:30",
      TUESDAY: null,
      WEDNESDAY: null,
      THURSDAY: null,
      FRIDAY: null,
      SATURDAY: null,
      SUNDAY: null,
    };

    result.current.mutate({ trainingPerWeek: 4, readingDaysPerWeek: 3, wake });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests[0].method).toBe("PUT");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/profile/targets");
    expect(await requests[0].json()).toEqual({ trainingPerWeek: 4, readingDaysPerWeek: 3, wake });
  });

  it("records the weight with POST /api/daruma/profile/weight", async () => {
    server.use(profileHandlers.recordWeight({ day: "2026-12-07", kg: 82.5 }));
    const requests = recordRequests();
    const { result } = renderHookWithProviders(() => useRecordWeight());

    result.current.mutate({ kg: 82.5 });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests[0].method).toBe("POST");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/profile/weight");
    expect(await requests[0].json()).toEqual({ kg: 82.5 });
  });

  it("records the VO2max with POST /api/daruma/profile/vo2max", async () => {
    server.use(
      profileHandlers.recordVo2max({ day: "2026-12-07", value: 51.3, source: "cooper", cooperDistanceMeters: 2800 }),
    );
    const requests = recordRequests();
    const { result } = renderHookWithProviders(() => useRecordVo2max());

    result.current.mutate({ source: "cooper", cooperDistanceMeters: 2800 });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests[0].method).toBe("POST");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/profile/vo2max");
    expect(await requests[0].json()).toEqual({ source: "cooper", cooperDistanceMeters: 2800 });
  });
});
