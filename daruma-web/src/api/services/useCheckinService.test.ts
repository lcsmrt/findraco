import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import type { CheckinResponse } from "../dtos";
import { DARUMA_KEY } from "../queryKeys";
import { checkinHandlers } from "./checkin.handlers";
import { useRecordCheckin } from "./useCheckinService";

const CHECKIN = {
  sleepQuality: 3,
  stress: 2,
  fatigue: 4,
  soreness: 5,
  answers: [{ condition: "DOR_MUSCULAR" as const, muscleGroup: "PEITO" as const, still: false }],
};

const RECORDED: CheckinResponse = { day: "2026-12-07", sleepQuality: 3, stress: 2, fatigue: 4, soreness: 5 };

describe("useCheckinService", () => {
  it("records the check-in with POST /api/daruma/checkin and refreshes what the character shows", async () => {
    server.use(checkinHandlers.record(RECORDED));
    const requests = recordRequests();
    const { result, queryClient } = renderHookWithProviders(() => useRecordCheckin());
    queryClient.setQueryData([...DARUMA_KEY, "home"], { stale: true });

    result.current.mutate(CHECKIN);

    await waitFor(() => expect(result.current.data).toEqual(RECORDED));
    expect(requests[0].method).toBe("POST");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/checkin");
    expect(await requests[0].json()).toMatchObject(CHECKIN);
    expect(queryClient.getQueryState([...DARUMA_KEY, "home"])?.isInvalidated).toBe(true);
  });
});
