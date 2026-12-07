import { screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import type { AuthContextValue } from "../providers/useAuth";
import { AppRouter } from "./AppRouter";
import { PATHS } from "./paths";

const anonymous: AuthContextValue = { status: "anonymous", signIn: () => {}, signOut: async () => {}, retry: () => {} };

describe("AppRouter", () => {
  it("keeps Perfil behind the session", async () => {
    const requests = recordRequests();

    renderWithProviders(<AppRouter />, { auth: anonymous, route: PATHS.profile });

    expect(await screen.findByLabelText("E-mail")).toBeTruthy();
    expect(screen.queryByRole("region", { name: "Dados" })).toBeNull();
    expect(requests).toHaveLength(0);
  });
});
