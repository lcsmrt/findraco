import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { DARUMA_KEY } from "../queryKeys";
import { sheetHandlers } from "./sheet.handlers";
import { useChooseCompanion } from "./useProfileService";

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
});
