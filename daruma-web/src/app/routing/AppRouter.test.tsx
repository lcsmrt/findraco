import { screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { profileHandlers } from "@/api/services/profile.handlers";
import { buildProfile } from "@/test/profileFixture";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import type { AuthContextValue } from "../providers/useAuth";
import { AppRouter } from "./AppRouter";
import { PATHS } from "./paths";

const anonymous: AuthContextValue = { status: "anonymous", signIn: () => {}, signOut: async () => {}, retry: () => {} };
const signedIn: AuthContextValue = { ...anonymous, status: "authenticated" };

describe("AppRouter", () => {
  it("keeps Perfil behind the session", async () => {
    const requests = recordRequests();

    renderWithProviders(<AppRouter />, { auth: anonymous, route: PATHS.profile });

    expect(await screen.findByLabelText("E-mail")).toBeTruthy();
    expect(screen.queryByRole("region", { name: "Dados" })).toBeNull();
    expect(requests).toHaveLength(0);
  });

  it("opens Perfil at its address for a player with a session", async () => {
    server.use(profileHandlers.get(buildProfile()));

    renderWithProviders(<AppRouter />, { auth: signedIn, route: PATHS.profile });

    expect(await screen.findByRole("region", { name: "Dados" })).toBeTruthy();
  });
});
