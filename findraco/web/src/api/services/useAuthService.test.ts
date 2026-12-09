import { waitFor } from "@testing-library/react";
import { toast } from "sonner";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import type { User } from "@/api/dtos";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { authHandlers } from "./auth.handlers";
import {
  getSession,
  getUserProfile,
  signOut,
  useUpdateLanguage,
  useUpdateTimeZone,
} from "./useAuthService";

const user: User = {
  id: 3,
  name: "Ana",
  email: "ana@example.com",
  timeZone: "America/Sao_Paulo",
  timeZoneMode: "AUTOMATIC",
  language: null,
};

// The toast is the user-visible outcome of a mutation; sonner is a third-party module.
beforeEach(() => {
  vi.spyOn(toast, "success");
});

afterEach(() => {
  vi.restoreAllMocks();
});

describe("getSession", () => {
  it("GETs /session and resolves with the CSRF token and the account's origin", async () => {
    const session = { csrfToken: "csrf-1", csrfHeader: "X-CSRF-TOKEN", accountUrl: "https://account.example" };
    server.use(authHandlers.session(session));
    const requests = recordRequests();

    await expect(getSession()).resolves.toEqual(session);

    expect(requests.map((request) => [request.method, new URL(request.url).pathname])).toEqual([
      ["GET", "/api/findraco/session"],
    ]);
  });
});

describe("signOut", () => {
  it("posts a form with the CSRF token to the API's sign-out, so the browser follows it to the account", () => {
    let posted: { action: string; method: string; fields: Record<string, FormDataEntryValue> } | null = null;
    function capture(event: SubmitEvent) {
      event.preventDefault();
      const form = event.target as HTMLFormElement;
      posted = { action: new URL(form.action).pathname, method: form.method, fields: Object.fromEntries(new FormData(form)) };
    }
    document.addEventListener("submit", capture);

    signOut("csrf-1");

    document.removeEventListener("submit", capture);
    expect(posted).toEqual({ action: "/api/findraco/sign-out", method: "post", fields: { _csrf: "csrf-1" } });
  });
});

describe("getUserProfile", () => {
  it("GETs /user/me and resolves with the user", async () => {
    server.use(authHandlers.me(user));
    const requests = recordRequests();

    await expect(getUserProfile()).resolves.toEqual(user);

    expect(requests).toHaveLength(1);
    expect(requests[0].method).toBe("GET");
    expect(new URL(requests[0].url).pathname).toBe("/api/findraco/user/me");
  });
});

describe("useUpdateLanguage", () => {
  it("PATCHes the language to /user/me/language, keeps the profile cache current and shows no toast", async () => {
    const saved = { ...user, language: "pt-BR" as const };
    server.use(authHandlers.updateLanguage(saved));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useUpdateLanguage());
    result.current.mutate({ body: { language: "pt-BR" } });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests[0].method).toBe("PATCH");
    expect(new URL(requests[0].url).pathname).toBe("/api/findraco/user/me/language");
    expect(await requests[0].json()).toEqual({ language: "pt-BR" });
    expect(result.current.data).toEqual(saved);
    expect(toast.success).not.toHaveBeenCalled();
  });
});

describe("useUpdateTimeZone", () => {
  it("PATCHes the mode and zone to /user/me/time-zone and keeps the profile cache current (BST-11 AC 5)", async () => {
    const pinned = {
      ...user,
      timeZone: "Europe/Lisbon",
      timeZoneMode: "PINNED" as const,
    };
    server.use(authHandlers.updateTimeZone(pinned));
    const requests = recordRequests();

    const { result } = renderHookWithProviders(() => useUpdateTimeZone());
    result.current.mutate({ body: { mode: "PINNED", zone: "Europe/Lisbon" } });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests[0].method).toBe("PATCH");
    expect(new URL(requests[0].url).pathname).toBe(
      "/api/findraco/user/me/time-zone",
    );
    expect(await requests[0].json()).toEqual({
      mode: "PINNED",
      zone: "Europe/Lisbon",
    });
    expect(result.current.data).toEqual(pinned);
    expect(toast.success).toHaveBeenCalledWith("Time zone saved.");
  });
});
