import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { DARUMA_KEY } from "../queryKeys";
import { focusHandlers } from "./focus.handlers";
import { useAddFocus, useRemoveFocus } from "./useFocusService";

describe("useFocusService", () => {
  it("chooses a focus with POST /api/daruma/focus and refreshes what the character shows", async () => {
    server.use(focusHandlers.add({ foci: ["sleep"] }));
    const requests = recordRequests();
    const { result, queryClient } = renderHookWithProviders(() => useAddFocus());
    queryClient.setQueryData([...DARUMA_KEY, "home"], { stale: true });

    result.current.mutate("sleep");

    await waitFor(() => expect(result.current.data).toEqual({ foci: ["sleep"] }));
    expect(requests[0].method).toBe("POST");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/focus");
    expect(await requests[0].json()).toEqual({ habit: "sleep" });
    expect(queryClient.getQueryState([...DARUMA_KEY, "home"])?.isInvalidated).toBe(true);
  });

  it("releases a focus with DELETE /api/daruma/focus/{habit} and refreshes what the character shows", async () => {
    server.use(focusHandlers.remove({ foci: [] }));
    const requests = recordRequests();
    const { result, queryClient } = renderHookWithProviders(() => useRemoveFocus());
    queryClient.setQueryData([...DARUMA_KEY, "home"], { stale: true });

    result.current.mutate("sleep");

    await waitFor(() => expect(result.current.data).toEqual({ foci: [] }));
    expect(requests[0].method).toBe("DELETE");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/focus/sleep");
    expect(queryClient.getQueryState([...DARUMA_KEY, "home"])?.isInvalidated).toBe(true);
  });
});
