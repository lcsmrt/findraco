import { aUser, clientHandler, daruma, sessionHandler, unknownClientHandler } from "@/api/services/account.handlers";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { useClient, useSession } from "./useAccountService";

describe("useAccountService", () => {
  it("reads who is signed in from the session", async () => {
    server.use(sessionHandler(aUser));

    const { result } = renderHookWithProviders(() => useSession());

    await waitFor(() => expect(result.current.data?.user).toEqual(aUser));
  });

  it("names a client by its id and pending state, and asks nothing without an id", async () => {
    server.use(clientHandler());
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useClient("daruma", "st"));
    await waitFor(() => expect(result.current.data).toEqual(daruma));
    const url = new URL(requests[0].url);
    expect(url.searchParams.get("client_id")).toBe("daruma");
    expect(url.searchParams.get("state")).toBe("st");

    const none = renderHookWithProviders(() => useClient(null));
    expect(none.result.current.fetchStatus).toBe("idle");
  });

  it("leaves an unknown client unnamed", async () => {
    server.use(unknownClientHandler());

    const { result } = renderHookWithProviders(() => useClient("https://evil.example/app"));

    await waitFor(() => expect(result.current.isError).toBe(true));
    expect(result.current.data).toBeUndefined();
  });
});
