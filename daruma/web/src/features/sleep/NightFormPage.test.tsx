import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { Route, Routes, useLocation } from "react-router-dom";
import { describe, expect, it } from "vitest";
import type { HomeResponse } from "@/api/dtos";
import { homeHandlers } from "@/api/services/home.handlers";
import { sleepHandlers } from "@/api/services/sleep.handlers";
import { PATHS } from "@/app/routing/paths";
import { recordedNoticeOf } from "@/lib/recordedNotice";
import { buildHome } from "@/test/homeFixture";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { NightFormPage } from "./NightFormPage";

/** Stands where Início is: shows the screen the form went to and the sentence it left there. */
function HomeProbe() {
  const location = useLocation();
  return (
    <output role="status">
      {location.pathname} {recordedNoticeOf(location.state)?.title}
    </output>
  );
}

/** Início's answer for a day on which nothing is known yet: no night, no target, no earlier night. */
function emptyToday(): Partial<HomeResponse> {
  return { today: { ...buildHome().today, night: null, wakeTarget: null, lastSleptAt: null } };
}

async function renderNightForm(home: Partial<HomeResponse> = emptyToday()) {
  server.use(homeHandlers.get(buildHome(home)));
  renderWithProviders(
    <Routes>
      <Route path={PATHS.night} element={<NightFormPage />} />
      <Route path={PATHS.home} element={<HomeProbe />} />
    </Routes>,
    { route: PATHS.night },
  );
  await screen.findByLabelText("Dormiu");
  return userEvent.setup();
}

async function fillNight(user: ReturnType<typeof userEvent.setup>, feeling = "4") {
  await user.type(screen.getByLabelText("Dormiu"), "2310");
  await user.type(screen.getByLabelText("Acordou"), "0650");
  await user.click(screen.getByRole("radio", { name: feeling }));
}

describe("NightFormPage", () => {
  it("records the night and returns to Início with its points", async () => {
    server.use(
      sleepHandlers.record({
        night: "2026-12-06",
        durationMinutes: 460,
        points: { duration: true, timing: true, regularity: false, total: 2 },
        good: true,
        shortfallMinutes: 0,
      }),
    );
    const requests = recordRequests();
    const user = await renderNightForm();

    await fillNight(user);
    await user.click(screen.getByRole("button", { name: "Registrar" }));

    expect((await screen.findByRole("status")).textContent).toBe("/ Noite de 06/12 registrada · 2/3 · boa");
    const body = await requests.find((request) => request.method === "POST")?.json();
    expect(body).toMatchObject({ slept: "23:10", woke: "06:50", wakeFeeling: 4 });
    expect(body).not.toHaveProperty("night");
    expect(body.idempotencyKey).toBeTruthy();
  });

  it("asks for how the player woke before sending anything", async () => {
    const requests = recordRequests();
    const user = await renderNightForm();

    await user.type(screen.getByLabelText("Dormiu"), "2310");
    await user.type(screen.getByLabelText("Acordou"), "0650");
    await user.click(screen.getByRole("button", { name: "Registrar" }));

    expect(await screen.findByText("Diga como acordou.")).toBeTruthy();
    expect(requests.filter((request) => request.method === "POST")).toHaveLength(0);
  });

  it("shows the rule's own text when the API refuses the night", async () => {
    server.use(
      sleepHandlers.recordRefused(422, {
        type: "urn:daruma:problem:night-not-finished",
        status: 422,
        detail: "Essa noite ainda não terminou.",
      }),
    );
    const user = await renderNightForm();

    await fillNight(user);
    await user.click(screen.getByRole("button", { name: "Registrar" }));

    expect((await screen.findByRole("alert")).textContent).toBe("Essa noite ainda não terminou.");
  });

  it("keeps the form when the API is unreachable", async () => {
    server.use(sleepHandlers.recordUnreachable());
    const user = await renderNightForm();

    await fillNight(user, "2");
    await user.click(screen.getByRole("button", { name: "Registrar" }));

    expect((await screen.findByRole("alert")).textContent).toBe("Sem conexão — nada foi registrado.");
    expect((screen.getByLabelText("Dormiu") as HTMLInputElement).value).toBe("23:10");
    expect((screen.getByLabelText("Acordou") as HTMLInputElement).value).toBe("06:50");
    expect((screen.getByRole("radio", { name: "2" }) as HTMLInputElement).checked).toBe(true);
    expect((screen.getByRole("button", { name: "Registrar" }) as HTMLButtonElement).disabled).toBe(false);
  });

  it("labels Como acordou from péssimo to ótimo with ótimo in good", async () => {
    await renderNightForm();

    const group = screen.getByRole("group", { name: "Como acordou" });
    expect(within(group).getByText("péssimo").classList.contains("text-good")).toBe(false);
    expect(within(group).getByText("ótimo").classList.contains("text-good")).toBe(true);
    expect(within(group).getAllByRole("radio")).toHaveLength(5);
  });

  it("prefills from today's wake target and the last sleep time", async () => {
    await renderNightForm({ today: { ...emptyToday().today!, wakeTarget: "06:30", lastSleptAt: "23:20" } });

    expect((screen.getByLabelText("Acordou") as HTMLInputElement).value).toBe("06:30");
    expect((screen.getByLabelText("Dormiu") as HTMLInputElement).value).toBe("23:20");
  });

  it("leaves a time empty when nothing is known for it", async () => {
    await renderNightForm({ today: { ...emptyToday().today!, wakeTarget: "06:30" } });

    expect((screen.getByLabelText("Acordou") as HTMLInputElement).value).toBe("06:30");
    expect((screen.getByLabelText("Dormiu") as HTMLInputElement).value).toBe("");
  });

  it("names the night and reveals the date on outra noite", async () => {
    const user = await renderNightForm();

    expect(screen.getByText("Noite de dom 06/12 → seg 07/12")).toBeTruthy();
    expect(screen.queryByLabelText("Noite")).toBeNull();

    await user.click(screen.getByRole("button", { name: "outra noite" }));

    expect(screen.getByLabelText("Noite")).toBeTruthy();
    expect(screen.queryByRole("button", { name: "outra noite" })).toBeNull();
  });

  it("shows the duration while both times are filled", async () => {
    const user = await renderNightForm();

    await user.type(screen.getByLabelText("Dormiu"), "2320");
    expect(screen.queryByText("7 h 15")).toBeNull();
    await user.type(screen.getByLabelText("Acordou"), "0635");

    expect(screen.getByText("7 h 15")).toBeTruthy();
  });

  it("opens a recorded night with its values and the replace notice", async () => {
    await renderNightForm({
      today: {
        ...emptyToday().today!,
        night: { night: "2026-12-06", points: 3, good: true, sleptAt: "23:20", wokeAt: "06:35", wakeFeeling: 4 },
      },
    });

    expect((screen.getByLabelText("Dormiu") as HTMLInputElement).value).toBe("23:20");
    expect((screen.getByLabelText("Acordou") as HTMLInputElement).value).toBe("06:35");
    expect((screen.getByRole("radio", { name: "4" }) as HTMLInputElement).checked).toBe(true);
    expect(screen.getByText("Noite de 06/12 já registrada (23:20–06:35). Registrar de novo substitui.")).toBeTruthy();
    expect(screen.getByRole("button", { name: "Corrigir a noite" })).toBeTruthy();
    expect(screen.queryByRole("button", { name: "Registrar" })).toBeNull();
  });
});
