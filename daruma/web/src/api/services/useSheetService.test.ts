import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { buildSheet } from "@/test/sheetFixture";
import { sheetHandlers } from "./sheet.handlers";
import { useGetSheet } from "./useSheetService";

describe("useSheetService", () => {
  it("reads the Ficha with GET /api/daruma/sheet", async () => {
    const sheet = buildSheet();
    server.use(sheetHandlers.get(sheet));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useGetSheet());

    await waitFor(() => expect(result.current.data).toEqual(sheet));
    expect(requests[0].method).toBe("GET");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/sheet");
  });
});
