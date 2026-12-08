import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { buildHome } from "@/test/homeFixture";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { homeHandlers } from "./home.handlers";
import { useGetHome } from "./useHomeService";

describe("useHomeService", () => {
  it("reads Início with GET /api/daruma/home", async () => {
    const home = buildHome();
    server.use(homeHandlers.get(home));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useGetHome());

    await waitFor(() => expect(result.current.data).toEqual(home));
    expect(requests[0].method).toBe("GET");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/home");
    expect(requests[0].headers.get("Time-Zone")).toBeTruthy();
  });
});
