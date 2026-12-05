import { oauthHandlers } from "@/api/services/oauth.handlers";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { cleanup, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, describe, expect, it } from "vitest";
import { OAuthConsentPage } from "./OAuthConsentPage";

const ROUTE =
  "/oauth/consent?client_id=https%3A%2F%2Fclaude.ai%2Fclient&scope=findraco.mcp&state=state-xyz";

beforeEach(() => {
  document.cookie = "XSRF-TOKEN=csrf-123; path=/";
});

afterEach(() => {
  document.cookie = "XSRF-TOKEN=; path=/; max-age=0";
  cleanup();
});

async function decide(label: "Allow" | "Deny") {
  const user = userEvent.setup();
  const button = await screen.findByRole("button", { name: label });
  const form = button.closest("form")!;
  let decision: Record<string, FormDataEntryValue> = {};
  let scopes: FormDataEntryValue[] = [];
  form.addEventListener("submit", (event) => {
    event.preventDefault();
    const data = new FormData(form, event.submitter);
    decision = Object.fromEntries(data);
    scopes = data.getAll("scope");
  });
  await user.click(button);
  return { form, decision, scopes };
}

describe("OAuthConsentPage", () => {
  it("posts the decision to the authorization server", async () => {
    server.use(
      oauthHandlers.clientInfo({ name: "Claude", redirectHost: "claude.ai" }),
    );
    renderWithProviders(<OAuthConsentPage />, { route: ROUTE });

    const allow = await decide("Allow");
    expect(allow.form.getAttribute("action")).toBe("/oauth2/authorize");
    expect(allow.form.method).toBe("post");
    expect(allow.decision).toEqual({
      client_id: "https://claude.ai/client",
      state: "state-xyz",
      scope: "findraco.mcp",
      _csrf: "csrf-123",
      consent_action: "allow",
    });

    expect((await decide("Deny")).decision).toMatchObject({
      consent_action: "deny",
    });
  });

  it("lists what a findraco grant allows", async () => {
    server.use(
      oauthHandlers.clientInfo({ name: "Claude", redirectHost: "claude.ai" }),
    );
    renderWithProviders(<OAuthConsentPage />, { route: ROUTE });

    expect(await screen.findByText("Read your plans, categories and transactions")).toBeTruthy();
    expect(screen.getByText("Create, confirm and edit transactions")).toBeTruthy();
    expect(screen.queryByText("Read your Daruma character and your week")).toBeNull();
    expect(screen.queryByText("Record nights and mark folgas")).toBeNull();
  });

  it("lists what a Daruma grant allows", async () => {
    server.use(
      oauthHandlers.clientInfo({ name: "Claude", redirectHost: "claude.ai" }),
    );
    renderWithProviders(<OAuthConsentPage />, {
      route: ROUTE.replace("scope=findraco.mcp", "scope=daruma.read%20daruma.write"),
    });

    expect(await screen.findByText("Read your Daruma character and your week")).toBeTruthy();
    expect(screen.getByText("Record nights and mark folgas")).toBeTruthy();
    expect(screen.queryByText("Read your plans, categories and transactions")).toBeNull();
    expect(screen.queryByText("Create, confirm and edit transactions")).toBeNull();
    expect(screen.getByRole("heading", { level: 1, name: "Connect Claude to Daruma" })).toBeTruthy();
  });

  it("posts each Daruma scope as its own field", async () => {
    server.use(
      oauthHandlers.clientInfo({ name: "Claude", redirectHost: "claude.ai" }),
    );
    renderWithProviders(<OAuthConsentPage />, {
      route: ROUTE.replace("scope=findraco.mcp", "scope=daruma.read%20daruma.write"),
    });

    expect((await decide("Allow")).scopes).toEqual(["daruma.read", "daruma.write"]);
  });

  it("asks which host the pending request redirects to", async () => {
    const requests = recordRequests();
    server.use(
      oauthHandlers.clientInfo({ name: "Claude", redirectHost: "localhost" }),
    );
    renderWithProviders(<OAuthConsentPage />, { route: ROUTE });

    await screen.findByRole("button", { name: "Allow" });
    expect(new URL(requests[0].url).searchParams.get("state")).toBe(
      "state-xyz",
    );
  });

  it("offers no decision when the app is unknown", async () => {
    server.use(oauthHandlers.clientNotFound());
    renderWithProviders(<OAuthConsentPage />, { route: ROUTE });

    expect(
      await screen.findByRole("heading", {
        level: 1,
        name: "App not recognized",
      }),
    ).toBeTruthy();
    expect(screen.queryByRole("button")).toBeNull();
  });
});
