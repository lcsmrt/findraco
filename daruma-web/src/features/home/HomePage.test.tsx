import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { homeHandlers } from "@/api/services/home.handlers";
import { buildHome } from "@/test/homeFixture";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { HomePage } from "./HomePage";

async function renderHome(overrides: Parameters<typeof buildHome>[0] = {}, recorded?: string) {
  server.use(homeHandlers.get(buildHome(overrides)));
  const view = renderWithProviders(<HomePage />, { route: { pathname: "/", state: recorded ? { recorded: { title: recorded } } : null } });
  await screen.findByRole("heading", { name: "Hoje" });
  return view;
}

function bar(name: string) {
  return screen.getByRole("progressbar", { name });
}

describe("HomePage", () => {
  it("shows companion, status, conditions, today and habits", async () => {
    await renderHome({
      companion: { animal: "dog", mood: "cansado" },
      fadiga: { value: 61 },
      estresse: { value: 42 },
      notice: "Você se sente pior do que as noites dizem.",
      conditions: [
        {
          code: "DOR_MUSCULAR",
          kind: "DEBUFF",
          name: "Dor muscular: peito",
          effect: "Peito pede descanso.",
          exit: "Responda no check-in que a dor passou.",
          origin: "Treino de ontem",
          muscleGroup: "PEITO",
          endsOn: "2026-12-09",
        },
      ],
      today: {
        ...buildHome().today,
        checkin: { day: "2026-12-07", sleepQuality: 5, stress: 2, fatigue: 3, soreness: 2 },
        workouts: 2,
        pages: 30,
      },
    });

    expect(screen.getByRole("img").getAttribute("src")).toBe("/sprites/dog-cansado.svg");
    expect(bar("Energia").getAttribute("value")).toBe("74");
    expect(bar("Saúde").getAttribute("value")).toBe("88");
    expect(bar("Fadiga").getAttribute("value")).toBe("61");
    expect(bar("Estresse").getAttribute("value")).toBe("42");
    expect(screen.getByText("Você se sente pior do que as noites dizem.")).toBeTruthy();

    const conditions = screen.getByRole("region", { name: "Condições" });
    expect(within(conditions).getByText("Dor muscular: peito · até 09/12")).toBeTruthy();
    expect(within(conditions).getByText("Para sair: Responda no check-in que a dor passou.")).toBeTruthy();

    const today = screen.getByRole("region", { name: "Hoje" });
    expect(within(today).getByText("Noite de 06/12: 3 pontos")).toBeTruthy();
    expect(within(today).getByText("Check-in feito")).toBeTruthy();
    expect(within(today).getByText("2 treinos hoje")).toBeTruthy();
    expect(within(today).getByText("30 páginas lidas hoje")).toBeTruthy();
    expect(within(today).getByRole("link", { name: "Registrar a noite" }).getAttribute("href")).toBe("/noite");
    expect(within(today).getByRole("link", { name: "Ver o treino" }).getAttribute("href")).toBe("/treino");

    const habits = screen.getByRole("region", { name: "Hábitos da semana" });
    expect(within(habits).getByText("4 / 5")).toBeTruthy();
    expect(within(habits).getByText("1 folga")).toBeTruthy();
    expect(within(habits).getByText("semana boa · folga ganha")).toBeTruthy();
  });

  it("hides Fadiga and Estresse when the API does not send them", async () => {
    await renderHome();

    expect(screen.queryByRole("progressbar", { name: "Fadiga" })).toBeNull();
    expect(screen.queryByRole("progressbar", { name: "Estresse" })).toBeNull();
    expect(screen.queryByRole("region", { name: "Condições" })).toBeNull();
  });

  it("says Energia has no data and offers the night form when nothing was recorded", async () => {
    await renderHome({
      energia: { value: null, band: "sem_dados", reason: "Nenhuma noite registrada nos últimos 7 dias." },
      today: { ...buildHome().today, night: null, anyNight: false, lastSleptAt: null, checkin: null },
    });

    expect(screen.getByText("sem dados")).toBeTruthy();
    expect(screen.getByText("Nenhuma noite registrada nos últimos 7 dias.")).toBeTruthy();
    expect(screen.getByText("Nenhuma noite registrada ainda.")).toBeTruthy();
    expect(screen.getByRole("link", { name: "Fazer o check-in" }).getAttribute("href")).toBe("/checkin");
  });

  it("links the still questions to the check-in", async () => {
    await renderHome({
      stillQuestions: [{ condition: "DOR_MUSCULAR", muscleGroup: "PEITO", text: "O peito ainda dói?" }],
    });

    const still = screen.getByRole("region", { name: "Ainda?" });
    expect(within(still).getByText("O peito ainda dói?")).toBeTruthy();
    expect(within(still).getByRole("link", { name: "Responder no check-in" }).getAttribute("href")).toBe("/checkin");
  });

  it("lists the achievements of the last days", async () => {
    await renderHome({ achievements: [{ date: "2026-12-06", kind: "GOOD_WEEK", text: "Semana boa de treino." }] });

    expect(within(screen.getByRole("region", { name: "Conquistas" })).getByText("Semana boa de treino.")).toBeTruthy();
  });

  it("confirms what the form that sent the player back recorded", async () => {
    await renderHome({}, "Check-in registrado");

    expect(screen.getByRole("status").textContent).toBe("Check-in registrado");
  });

  it("shows no confirmation when Início is opened any other way", async () => {
    await renderHome();

    expect(screen.queryByRole("status")).toBeNull();
  });

  it("offers a retry when Início cannot be loaded", async () => {
    server.use(homeHandlers.getUnreachable());
    renderWithProviders(<HomePage />);

    expect((await screen.findByRole("alert")).textContent).toBe("Não deu para carregar. Verifique a conexão.");

    server.use(homeHandlers.get(buildHome()));
    await userEvent.setup().click(screen.getByRole("button", { name: "Tentar de novo" }));

    expect(await screen.findByRole("heading", { name: "Hoje" })).toBeTruthy();
  });
});
