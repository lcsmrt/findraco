import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { Route, Routes, useLocation } from "react-router-dom";
import { describe, expect, it } from "vitest";
import { sleepHandlers } from "@/api/services/sleep.handlers";
import { PATHS } from "@/app/routing/paths";
import { recordedNoticeOf } from "@/lib/recordedNotice";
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

function renderNightForm() {
  renderWithProviders(
    <Routes>
      <Route path={PATHS.night} element={<NightFormPage />} />
      <Route path={PATHS.home} element={<HomeProbe />} />
    </Routes>,
    { route: PATHS.night },
  );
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
    const user = renderNightForm();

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
    const user = renderNightForm();

    await user.type(screen.getByLabelText("Dormiu"), "2310");
    await user.type(screen.getByLabelText("Acordou"), "0650");
    await user.click(screen.getByRole("button", { name: "Registrar" }));

    expect(await screen.findByText("Diga como acordou.")).toBeTruthy();
    expect(requests).toHaveLength(0);
  });

  it("shows the rule's own text when the API refuses the night", async () => {
    server.use(
      sleepHandlers.recordRefused(422, {
        type: "urn:daruma:problem:night-not-finished",
        status: 422,
        detail: "Essa noite ainda não terminou.",
      }),
    );
    const user = renderNightForm();

    await fillNight(user);
    await user.click(screen.getByRole("button", { name: "Registrar" }));

    expect((await screen.findByRole("alert")).textContent).toBe("Essa noite ainda não terminou.");
  });

  it("keeps the form when the API is unreachable", async () => {
    server.use(sleepHandlers.recordUnreachable());
    const user = renderNightForm();

    await fillNight(user, "2");
    await user.click(screen.getByRole("button", { name: "Registrar" }));

    expect((await screen.findByRole("alert")).textContent).toBe("Sem conexão — nada foi registrado.");
    expect((screen.getByLabelText("Dormiu") as HTMLInputElement).value).toBe("23:10");
    expect((screen.getByLabelText("Acordou") as HTMLInputElement).value).toBe("06:50");
    expect((screen.getByRole("radio", { name: "2" }) as HTMLInputElement).checked).toBe(true);
    expect((screen.getByRole("button", { name: "Registrar" }) as HTMLButtonElement).disabled).toBe(false);
  });
});
