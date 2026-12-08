import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { buildWeek } from "@/test/weekFixture";
import { weekHandlers } from "./week.handlers";
import { useGetWeek } from "./useWeekService";

describe("useWeekService", () => {
  it("reads the current week with GET /api/daruma/week and no start", async () => {
    const week = buildWeek();
    server.use(weekHandlers.get(week));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useGetWeek());

    await waitFor(() => expect(result.current.data).toEqual(week));
    const url = new URL(requests[0].url);
    expect(requests[0].method).toBe("GET");
    expect(url.pathname).toBe("/api/daruma/week");
    expect(url.searchParams.has("start")).toBe(false);
  });

  it("asks for another week with the start query", async () => {
    server.use(weekHandlers.get(buildWeek()));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useGetWeek("2026-11-23"));

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(new URL(requests[0].url).searchParams.get("start")).toBe("2026-11-23");
  });
});
