import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { Route, Routes, useLocation } from "react-router-dom";
import { describe, expect, it } from "vitest";
import type { StillQuestionResponse } from "@/api/dtos";
import { checkinHandlers } from "@/api/services/checkin.handlers";
import { homeHandlers } from "@/api/services/home.handlers";
import { PATHS } from "@/app/routing/paths";
import { recordedNoticeOf } from "@/lib/recordedNotice";
import { buildHome } from "@/test/homeFixture";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { CheckinFormPage } from "./CheckinFormPage";

const CHEST: StillQuestionResponse = { condition: "DOR_MUSCULAR", muscleGroup: "PEITO", text: "O peito ainda dói?" };

/** Stands where Início is: shows the screen the form went to and the sentence it left there. */
function HomeProbe() {
  const location = useLocation();
  return (
    <output role="status">
      {location.pathname} {recordedNoticeOf(location.state)?.title}
    </output>
  );
}

async function renderCheckin(questions: StillQuestionResponse[] = []) {
  server.use(homeHandlers.get(buildHome({ stillQuestions: questions })));
  renderWithProviders(
    <Routes>
      <Route path={PATHS.checkin} element={<CheckinFormPage />} />
      <Route path={PATHS.home} element={<HomeProbe />} />
    </Routes>,
    { route: PATHS.checkin },
  );
  await screen.findByRole("group", { name: "Fadiga" });
  return userEvent.setup();
}

async function rate(user: ReturnType<typeof userEvent.setup>, group: string, value: string) {
  await user.click(within(screen.getByRole("group", { name: group })).getByRole("radio", { name: value }));
}

async function rateAll(user: ReturnType<typeof userEvent.setup>) {
  await rate(user, "Qualidade do sono", "3");
  await rate(user, "Estresse", "2");
  await rate(user, "Fadiga", "4");
  await rate(user, "Dor muscular", "5");
}

describe("CheckinFormPage", () => {
  it("records the check-in with the still answers", async () => {
    server.use(checkinHandlers.record({ day: "2026-12-07", sleepQuality: 3, stress: 2, fatigue: 4, soreness: 5 }));
    const requests = recordRequests();
    const user = await renderCheckin([CHEST]);

    await rateAll(user);
    await user.click(within(screen.getByRole("group", { name: "O peito ainda dói?" })).getByRole("radio", { name: "Não" }));
    await user.click(screen.getByRole("button", { name: "Registrar o check-in" }));

    expect((await screen.findByRole("status")).textContent).toBe("/ Check-in registrado");
    const body = await requests.find((request) => request.method === "POST")?.json();
    expect(body).toMatchObject({
      sleepQuality: 3,
      stress: 2,
      fatigue: 4,
      soreness: 5,
      answers: [{ condition: "DOR_MUSCULAR", muscleGroup: "PEITO", still: false }],
    });
    expect(body.idempotencyKey).toBeTruthy();
  });

  it("writes what the ends of each scale mean", async () => {
    await renderCheckin();

    const sleep = screen.getByRole("group", { name: "Qualidade do sono" });
    expect(within(sleep).getByText("muito bem")).toBeTruthy();
    expect(within(sleep).getByText("péssima")).toBeTruthy();
    expect(within(sleep).getAllByRole("radio")).toHaveLength(7);
  });

  it("asks for every rating and every answer before sending anything", async () => {
    const requests = recordRequests();
    const user = await renderCheckin([CHEST]);

    await rate(user, "Estresse", "2");
    await user.click(screen.getByRole("button", { name: "Registrar o check-in" }));

    expect(await screen.findAllByText("Escolha uma nota.")).toHaveLength(3);
    expect(screen.getByText("Responda.")).toBeTruthy();
    expect(requests.filter((request) => request.method === "POST")).toHaveLength(0);
  });

  it("keeps the form when the API is unreachable", async () => {
    server.use(checkinHandlers.recordUnreachable());
    const user = await renderCheckin();

    await rateAll(user);
    await user.click(screen.getByRole("button", { name: "Registrar o check-in" }));

    expect((await screen.findByRole("alert")).textContent).toBe("Sem conexão — nada foi registrado.");
    const fatigue = within(screen.getByRole("group", { name: "Fadiga" })).getByRole("radio", { name: "4" });
    expect((fatigue as HTMLInputElement).checked).toBe(true);
    expect((screen.getByRole("button", { name: "Registrar o check-in" }) as HTMLButtonElement).disabled).toBe(false);
  });
});
