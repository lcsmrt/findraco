import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import type { ExportResponse } from "../dtos";
import { accountHandlers } from "./account.handlers";
import { useDeleteData, useExportData } from "./useAccountService";

const EXPORT: ExportResponse = {
  facts: [
    {
      night: "2026-12-02",
      result: "FIZ",
      recordedAt: "2026-12-02T23:10:00Z",
      timeZone: "America/Sao_Paulo",
      rulesVersion: 1,
      schemaVersion: 1,
      source: "PWA",
    },
  ],
  pauses: [{ firstNight: "2026-12-15", lastNight: "2026-12-29" }],
};

describe("useAccountService", () => {
  it("exports with GET /api/daruma/export and returns the facts and pauses (DARUMA-06 AC 1)", async () => {
    server.use(accountHandlers.export(EXPORT));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useExportData());
    result.current.mutate();

    await waitFor(() => expect(result.current.data).toEqual(EXPORT));
    expect(requests[0].method).toBe("GET");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/export");
  });

  it("deletes with DELETE /api/daruma/data carrying the confirmation (DARUMA-06 AC 2)", async () => {
    server.use(accountHandlers.deleteData());
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useDeleteData());
    result.current.mutate({ body: { confirmation: "APAGAR" } });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests[0].method).toBe("DELETE");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/data");
    expect(await requests[0].json()).toEqual({ confirmation: "APAGAR" });
  });
});
