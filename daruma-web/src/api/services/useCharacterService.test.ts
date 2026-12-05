import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { buildCharacter } from "@/test/characterFixture";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import type { RecordNightResponse } from "../dtos";
import { characterHandlers } from "./character.handlers";
import { useGetCharacter, useRecordNight } from "./useCharacterService";

function recorded(overrides: Partial<RecordNightResponse> = {}): RecordNightResponse {
  return {
    night: "2026-12-03",
    result: "FIZ",
    xpGained: 10,
    character: buildCharacter({ defaultNightResult: "FIZ" }),
    ...overrides,
  };
}

describe("useCharacterService", () => {
  it("reads the character with GET /api/daruma/character (DARUMA-02 AC 1)", async () => {
    const character = buildCharacter();
    server.use(characterHandlers.get(character));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useGetCharacter());

    await waitFor(() => expect(result.current.data).toEqual(character));
    expect(requests[0].method).toBe("GET");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/character");
  });

  it("records a night with POST /api/daruma/nights and keeps the character it answers (DARUMA-02 AC 4)", async () => {
    const response = recorded();
    server.use(characterHandlers.record(response));
    const requests = recordRequests();

    const { result, queryClient } = renderHookWithProviders(() => useRecordNight());
    result.current.mutate({ night: "2026-12-03", result: "FIZ" });

    await waitFor(() => expect(result.current.data).toEqual(response));
    expect(requests[0].method).toBe("POST");
    expect(new URL(requests[0].url).pathname).toBe("/api/daruma/nights");
    expect(await requests[0].json()).toMatchObject({ night: "2026-12-03", result: "FIZ" });
    expect(queryClient.getQueryData(["character"])).toEqual(response.character);
  });

  it("reuses the idempotency key while the same record has not succeeded, then issues a new one (DARUMA edge: idempotency)", async () => {
    const requests = recordRequests();
    const { result } = renderHookWithProviders(() => useRecordNight());

    server.use(characterHandlers.recordUnreachable());
    result.current.mutate({ night: "2026-12-03", result: "FIZ" });
    await waitFor(() => expect(result.current.isError).toBe(true));
    result.current.mutate({ night: "2026-12-03", result: "FIZ" });
    await waitFor(() => expect(requests).toHaveLength(2));
    await waitFor(() => expect(result.current.isError).toBe(true));

    server.use(characterHandlers.record(recorded()));
    result.current.mutate({ night: "2026-12-03", result: "FIZ" });
    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    result.current.mutate({ night: "2026-12-03", result: "FIZ" });
    await waitFor(() => expect(requests).toHaveLength(4));

    const keys = await Promise.all(requests.map(async (request) => (await request.json()).idempotencyKey));
    expect(keys[0]).toBeTruthy();
    expect(keys[1]).toBe(keys[0]);
    expect(keys[2]).toBe(keys[0]);
    expect(keys[3]).not.toBe(keys[0]);
  });

  it("issues another key for another result on the same night", async () => {
    const requests = recordRequests();
    const { result } = renderHookWithProviders(() => useRecordNight());

    server.use(characterHandlers.recordUnreachable());
    result.current.mutate({ night: "2026-12-03", result: "FIZ" });
    await waitFor(() => expect(result.current.isError).toBe(true));
    result.current.mutate({ night: "2026-12-03", result: "FALHEI" });
    await waitFor(() => expect(requests).toHaveLength(2));

    const keys = await Promise.all(requests.map(async (request) => (await request.json()).idempotencyKey));
    expect(keys[1]).not.toBe(keys[0]);
  });
});
