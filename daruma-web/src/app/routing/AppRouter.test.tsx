import { screen, waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { homeHandlers } from "@/api/services/home.handlers";
import { profileHandlers } from "@/api/services/profile.handlers";
import { sheetHandlers } from "@/api/services/sheet.handlers";
import { trainingHandlers } from "@/api/services/training.handlers";
import { weekHandlers } from "@/api/services/week.handlers";
import { copy } from "@/copy/pt-BR";
import { buildHome } from "@/test/homeFixture";
import { buildProfile } from "@/test/profileFixture";
import { buildSheet } from "@/test/sheetFixture";
import { buildRegister, buildTraining } from "@/test/trainingFixture";
import { buildWeek } from "@/test/weekFixture";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import type { AuthContextValue } from "../providers/useAuth";
import { AppRouter } from "./AppRouter";
import { PATHS } from "./paths";

const anonymous: AuthContextValue = { status: "anonymous", signIn: () => {}, signOut: async () => {}, retry: () => {} };
const signedIn: AuthContextValue = { ...anonymous, status: "authenticated" };

function serveEveryScreen() {
  server.use(
    homeHandlers.get(buildHome()),
    sheetHandlers.get(buildSheet()),
    weekHandlers.get(buildWeek()),
    trainingHandlers.get(buildTraining()),
    trainingHandlers.getRegister(buildRegister()),
    profileHandlers.get(buildProfile()),
  );
}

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

  it("shows each screen's title in its header", async () => {
    const titles = [
      [PATHS.home, "Início"],
      [PATHS.sheet, "Ficha"],
      [PATHS.week, "Semana"],
      [PATHS.account, "Conta"],
      [PATHS.training, "Treino"],
      [PATHS.profile, "Perfil"],
      [PATHS.registerWorkout, "Registrar treino"],
      [PATHS.night, "Registrar a noite"],
      [PATHS.checkin, "Check-in"],
    ];
    for (const [route, title] of titles) {
      serveEveryScreen();
      const { unmount } = renderWithProviders(<AppRouter />, { auth: signedIn, route });

      expect(await screen.findByRole("heading", { level: 1, name: title })).toBeTruthy();
      expect(screen.getAllByRole("heading", { level: 1 })).toHaveLength(1);
      unmount();
    }
  });

  it("gives every signed-in screen at most one primary button", async () => {
    let screensWithAPrimary = 0;
    for (const route of Object.values(PATHS).filter((path) => path !== PATHS.login)) {
      serveEveryScreen();
      const { container, unmount } = renderWithProviders(<AppRouter />, { auth: signedIn, route });
      await screen.findByRole("heading", { level: 1 });
      await waitFor(() => expect(screen.queryByRole("status")?.textContent ?? "").not.toContain(copy.app.loading));

      const primaries = Array.from(container.querySelectorAll("button, a")).filter((el) => el.classList.contains("bg-action"));
      expect(primaries.length, route).toBeLessThanOrEqual(1);
      screensWithAPrimary += primaries.length;
      unmount();
    }
    expect(screensWithAPrimary).toBeGreaterThan(0);
  });

  it("links secondary screens back to their parent", async () => {
    const backs = [
      [PATHS.night, "Voltar para Início", PATHS.home],
      [PATHS.checkin, "Voltar para Início", PATHS.home],
      [PATHS.training, "Voltar para Ficha", PATHS.sheet],
      [PATHS.registerWorkout, "Voltar para Treino", PATHS.training],
      [PATHS.profile, "Voltar para Conta", PATHS.account],
    ];
    for (const [route, name, parent] of backs) {
      serveEveryScreen();
      const { unmount } = renderWithProviders(<AppRouter />, { auth: signedIn, route });

      expect((await screen.findByRole("link", { name })).getAttribute("href")).toBe(parent);
      unmount();
    }

    serveEveryScreen();
    renderWithProviders(<AppRouter />, { auth: signedIn, route: PATHS.sheet });
    await screen.findByRole("heading", { level: 1, name: "Ficha" });
    expect(screen.queryByRole("link", { name: /^Voltar/ })).toBeNull();
  });

  it("shows the Daruma brand only on the login screen", async () => {
    const login = renderWithProviders(<AppRouter />, { auth: anonymous, route: PATHS.login });
    const brand = await screen.findByRole("heading", { level: 1, name: "Daruma" });
    expect(brand.classList.contains("text-display")).toBe(true);
    login.unmount();

    serveEveryScreen();
    renderWithProviders(<AppRouter />, { auth: signedIn, route: PATHS.home });
    await screen.findByRole("heading", { level: 1, name: "Início" });
    expect(screen.queryByText("Daruma")).toBeNull();
  });
});
