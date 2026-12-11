import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { DARUMA_KEY } from "../queryKeys";
import { readingHandlers } from "./reading.handlers";
import { useRecordReading } from "./useReadingService";

describe("useReadingService", () => {
  it("records a reading with POST /api/daruma/readings and refreshes what the character shows", async () => {
    server.use(readingHandlers.record({ bookId: 1, title: "O Engenheiro", pages: 4, day: "2026-12-10" }));
    const requests = recordRequests();
    const { result, queryClient } = renderHookWithProviders(() => useRecordReading());
    queryClient.setQueryData([...DARUMA_KEY, "home"], { stale: true });

    result.current.mutate({ bookId: 1, pages: 4, day: "2026-12-10" });

    await waitFor(() => expect(result.current.data?.pages).toBe(4));
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/readings");
    expect(await requests[0].json()).toMatchObject({ bookId: 1, pages: 4, day: "2026-12-10" });
    expect(queryClient.getQueryState([...DARUMA_KEY, "home"])?.isInvalidated).toBe(true);
  });
});
