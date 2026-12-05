import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it, onTestFinished, vi } from "vitest";
import type { RecordableResult, RecordNightResponse } from "@/api/dtos";
import { characterHandlers } from "@/api/services/character.handlers";
import { buildCharacter, weekOf } from "@/test/characterFixture";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { CharacterPage } from "./CharacterPage";

async function renderLoaded(character = buildCharacter()) {
  server.use(characterHandlers.get(character));
  const view = renderWithProviders(<CharacterPage />);
  await screen.findByText("Nível 3");
  return view;
}

describe("CharacterPage", () => {
  it("shows the character and the seven nights of the week", async () => {
    await renderLoaded(
      buildCharacter({
        week: {
          start: "2026-11-30",
          nights: weekOf(["FIZ", "FALHEI", "FOLGA", "PAUSA", "SEM_REGISTRO", "SEM_REGISTRO", "SEM_REGISTRO"]),
          done: 1,
          goal: 5,
        },
      }),
    );

    expect(screen.getByText("20 / 150 XP")).toBeTruthy();
    expect(screen.getByText("HP 85")).toBeTruthy();
    expect(screen.getByText("sono · Corpo")).toBeTruthy();
    const nights = [
      "seg 30: fiz",
      "ter 01: falhei",
      "qua 02: folga",
      "qui 03: pausa",
      "sex 04: sem registro",
      "sáb 05: sem registro",
      "dom 06: sem registro",
    ];
    for (const name of nights) {
      expect(screen.getByRole("listitem", { name })).toBeTruthy();
    }
  });

  it("shows week progress over 5", async () => {
    await renderLoaded();

    expect(screen.getByText("2/5")).toBeTruthy();
    expect(screen.queryByText(/m[ií]nim/i)).toBeNull();
  });

  it("shows Finanças as em breve without a score", async () => {
    await renderLoaded();

    const row = screen.getByText("Finanças").closest("li");
    expect(row?.textContent).toBe("Finançasem breve");
    expect(within(row as HTMLElement).queryByText(/\d/)).toBeNull();
  });

  it("records the default night and confirms it", async () => {
    await renderLoaded();
    server.use(
      characterHandlers.record({
        night: "2026-12-03",
        result: "FIZ",
        xpGained: 10,
        character: buildCharacter({ xp: 180, defaultNightResult: "FIZ" }),
      }),
    );
    const requests = recordRequests();

    await userEvent.setup().click(screen.getByRole("button", { name: "fiz" }));

    expect((await screen.findByRole("status")).textContent).toContain("Noite de 03/12 registrada · fiz");
    expect(screen.getByText("+10 XP")).toBeTruthy();
    const body = await requests[0].json();
    expect(body).toMatchObject({ result: "FIZ" });
    expect(body).not.toHaveProperty("night");
  });

  it("records the night the server picks at tap time, not the one loaded earlier", async () => {
    // Loaded at 19:00 on the 3rd, when the latest night that started is the 2nd; tapped at 20:05, when it is the 3rd.
    vi.useFakeTimers({ toFake: ["Date"] });
    onTestFinished(() => {
      vi.useRealTimers();
    });
    vi.setSystemTime(new Date("2026-12-03T19:00:00-03:00"));
    await renderLoaded(buildCharacter({ defaultNight: "2026-12-02" }));
    server.use(
      http.post<never, { night?: string; result: RecordableResult }, RecordNightResponse>(
        "*/daruma/nights",
        async ({ request }) => {
          const body = await request.json();
          const now = new Date();
          const night = body.night ?? (now.getHours() >= 20 ? "2026-12-03" : "2026-12-02");
          return HttpResponse.json({ night, result: body.result, xpGained: 10, character: buildCharacter({ defaultNight: night, defaultNightResult: body.result }) });
        },
      ),
    );
    vi.setSystemTime(new Date("2026-12-03T20:05:00-03:00"));

    await userEvent.setup({ advanceTimers: () => undefined }).click(screen.getByRole("button", { name: "fiz" }));

    expect((await screen.findByRole("status")).textContent).toContain("Noite de 03/12 registrada · fiz");
  });

  it("offers to change a night already registered", async () => {
    await renderLoaded(buildCharacter({ defaultNightResult: "FALHEI" }));

    expect((await screen.findByRole("status")).textContent).toContain("Noite de 03/12 registrada · falhei");
    expect(screen.queryByRole("button", { name: "fiz" })).toBeNull();

    await userEvent.setup().click(screen.getByRole("button", { name: "mudar" }));

    expect(screen.getByRole("button", { name: "fiz" })).toBeTruthy();
    expect(screen.getByRole("button", { name: "folga" })).toBeTruthy();
  });

  it("keeps the buttons enabled when the API is unreachable", async () => {
    await renderLoaded();
    server.use(characterHandlers.recordUnreachable());

    await userEvent.setup().click(screen.getByRole("button", { name: "fiz" }));

    expect((await screen.findByRole("alert")).textContent).toBe("Sem conexão — nada foi registrado.");
    for (const name of ["fiz", "falhei", "folga"]) {
      expect((screen.getByRole("button", { name }) as HTMLButtonElement).disabled).toBe(false);
    }
  });

  it("shows the nights without a record and the deadline", async () => {
    await renderLoaded(
      buildCharacter({
        openNights: [
          { night: "2026-12-03", deadline: "2026-12-07T23:59:00-03:00" },
          { night: "2026-12-04", deadline: "2026-12-07T23:59:00-03:00" },
        ],
      }),
    );

    expect(screen.getByText("qui 03, sex 04 · prazo seg 07/12 23h59")).toBeTruthy();
  });
});
