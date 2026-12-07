import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import type { SleepRecordedResponse } from "../dtos";
import { DARUMA_KEY } from "../queryKeys";
import { sleepHandlers } from "./sleep.handlers";
import { useRecordSleep } from "./useSleepService";

const NIGHT = { night: "2026-12-06", slept: "23:10", woke: "06:50", wakeFeeling: 4 };

function recorded(): SleepRecordedResponse {
  return {
    night: "2026-12-06",
    durationMinutes: 460,
    points: { duration: true, timing: true, regularity: false, total: 2 },
    good: true,
    shortfallMinutes: 0,
  };
}

describe("useSleepService", () => {
  it("records a night with POST /api/daruma/sleep and refreshes what the character shows", async () => {
    server.use(sleepHandlers.record(recorded()));
    const requests = recordRequests();
    const { result, queryClient } = renderHookWithProviders(() => useRecordSleep());
    queryClient.setQueryData([...DARUMA_KEY, "home"], { stale: true });

    result.current.mutate(NIGHT);

    await waitFor(() => expect(result.current.data).toEqual(recorded()));
    expect(requests[0].method).toBe("POST");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/sleep");
    expect(await requests[0].json()).toMatchObject(NIGHT);
    expect(queryClient.getQueryState([...DARUMA_KEY, "home"])?.isInvalidated).toBe(true);
  });

  it("reuses the idempotency key while the same night has not succeeded, then issues a new one", async () => {
    const requests = recordRequests();
    const { result } = renderHookWithProviders(() => useRecordSleep());

    server.use(sleepHandlers.recordUnreachable());
    result.current.mutate(NIGHT);
    await waitFor(() => expect(result.current.isError).toBe(true));
    result.current.mutate(NIGHT);
    await waitFor(() => expect(requests).toHaveLength(2));
    await waitFor(() => expect(result.current.isError).toBe(true));

    server.use(sleepHandlers.record(recorded()));
    result.current.mutate(NIGHT);
    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    result.current.mutate(NIGHT);
    await waitFor(() => expect(requests).toHaveLength(4));

    const keys = await Promise.all(requests.map(async (request) => (await request.json()).idempotencyKey));
    expect(keys[0]).toBeTruthy();
    expect(keys[1]).toBe(keys[0]);
    expect(keys[2]).toBe(keys[0]);
    expect(keys[3]).not.toBe(keys[0]);
  });
});
