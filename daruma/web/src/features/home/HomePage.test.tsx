import { cleanup, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import type { DailyQuestionResponse } from "@/api/dtos";
import { focusHandlers } from "@/api/services/focus.handlers";
import { homeHandlers } from "@/api/services/home.handlers";
import { questionHandlers } from "@/api/services/question.handlers";
import { readingHandlers } from "@/api/services/reading.handlers";
import { sleepHandlers } from "@/api/services/sleep.handlers";
import { recordRequests } from "@/test/recordRequests";
import { buildHome } from "@/test/homeFixture";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { HomePage } from "./HomePage";

async function renderHome(overrides: Parameters<typeof buildHome>[0] = {}, recorded?: { title: string; detail?: string }) {
  server.use(homeHandlers.get(buildHome(overrides)));
  const view = renderWithProviders(<HomePage />, { route: { pathname: "/", state: recorded ? { recorded } : null } });
  await screen.findByRole("heading", { name: "Hoje" });
  return view;
}

/** The icon is decoration, so it is found by the rects its shape draws; the check's tick is at 6,2. */
function iconRects(row: HTMLElement): string {
  return Array.from(row.querySelectorAll("svg rect"))
    .map((rect) => rect.getAttribute("x") + "," + rect.getAttribute("y"))
    .join(" ");
}

const SLEEP_QUESTION: DailyQuestionResponse = {
  habit: "sleep",
  day: "2026-12-06",
  when: "ontem",
  books: [],
  slept: "23:10",
  woke: "07:00",
};

const READING_QUESTION: DailyQuestionResponse = {
  habit: "reading",
  day: "2026-12-06",
  when: "ontem",
  books: [
    { id: 1, title: "O Engenheiro Eficaz" },
    { id: 2, title: "Hábitos Atômicos" },
  ],
};

const TRAINING_QUESTION: DailyQuestionResponse = {
  habit: "training",
  day: "2026-12-07",
  when: "hoje",
  routine: { code: "A", name: "Peito e tríceps" },
  books: [],
};

function question(name: string) {
  return within(screen.getByRole("group", { name }));
}

/** The requests that wrote something: Início's own refetches are reads. */
function writes(requests: Request[]) {
  return requests.filter((request) => request.method === "POST");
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
    expect(bar("Fadiga").getAttribute("value")).toBe("61");
    expect(bar("Estresse").getAttribute("value")).toBe("42");
    expect(screen.getByText("Você se sente pior do que as noites dizem.")).toBeTruthy();

    const conditions = screen.getByRole("region", { name: "Condições" });
    expect(within(conditions).getByText("Dor muscular: peito")).toBeTruthy();
    expect(within(conditions).getByText("Para sair: Responda no check-in que a dor passou.")).toBeTruthy();

    const today = screen.getByRole("region", { name: "Hoje" });
    expect(within(today).getByText("Noite de 06/12 · 3/3 · boa")).toBeTruthy();
    expect(within(today).getByText("Check-in feito")).toBeTruthy();
    expect(within(today).getByText("2 treinos hoje")).toBeTruthy();
    expect(within(today).getByText("30 páginas lidas hoje")).toBeTruthy();

    const habits = screen.getByRole("region", { name: "Hábitos da semana" });
    expect(within(habits).getByText("4 / 5")).toBeTruthy();
    expect(within(habits).getByText("1 folga guardada")).toBeTruthy();
    expect(within(habits).getByText("semana boa · folga ganha")).toBeTruthy();
    expect(screen.queryByText(/^Daruma v\d/)).toBeNull();
  });

  it("shows no Saúde meter", async () => {
    await renderHome();

    expect(screen.queryByRole("progressbar", { name: "Saúde" })).toBeNull();
    expect(screen.queryByText(/Saúde/)).toBeNull();
  });

  it("shows each habit's maturity stage and points to the next stage", async () => {
    await renderHome();

    const habits = screen.getByRole("region", { name: "Hábitos da semana" });
    expect(within(habits).getByText("Sono · Em formação")).toBeTruthy();
    expect(within(habits).getByText("faltam 16 para Estável")).toBeTruthy();
    expect(within(habits).getByText("Treino · Novo")).toBeTruthy();
    expect(within(habits).getByText("faltam 7 para Em formação")).toBeTruthy();
    expect(within(habits).getByText("Leitura · Consolidado")).toBeTruthy();
    expect(within(habits).getAllByText("Consolidado")).toHaveLength(1);
  });

  it("shows the focus habit first with its stage", async () => {
    const [sleep, training, reading] = buildHome().maturity;
    await renderHome({ maturity: [{ ...training, focus: true }, sleep, reading], canAddFocus: false });

    const rows = within(screen.getByRole("region", { name: "Hábitos da semana" })).getAllByRole("listitem");
    expect(rows[0].textContent).toContain("Treino · Novo · Foco");
    expect(within(rows[0]).getByRole("button", { name: "Tirar foco de Treino" })).toBeTruthy();
    expect(rows[1].textContent).not.toContain("Foco");
    expect(screen.queryByText("Escolha um hábito para focar.")).toBeNull();
    expect(screen.queryByRole("button", { name: "Focar Sono" })).toBeNull();
  });

  it("invites to choose a focus when there is none", async () => {
    await renderHome();
    server.use(focusHandlers.add({ foci: ["sleep"] }));
    const requests = recordRequests();

    expect(screen.getByText("Escolha um hábito para focar.")).toBeTruthy();
    await userEvent.click(screen.getByRole("button", { name: "Focar Sono" }));

    await vi.waitFor(() => expect(requests.some((request) => request.method === "POST")).toBe(true));
    const post = requests.find((request) => request.method === "POST");
    expect(new URL(post!.url).pathname).toBe("/api/daruma/focus");
    expect(await post!.json()).toEqual({ habit: "sleep" });
  });

  it("shows why a focus was refused", async () => {
    const [sleep, training, reading] = buildHome().maturity;
    await renderHome({ maturity: [{ ...sleep, focus: true }, training, reading] });
    server.use(
      focusHandlers.addRefused({
        type: "urn:daruma:problem:focus-not-stable",
        status: 409,
        detail: "Seu foco atual ainda não está Estável.",
      }),
    );

    await userEvent.click(screen.getByRole("button", { name: "Focar Treino" }));

    expect((await screen.findByRole("alert")).textContent).toContain("Seu foco atual ainda não está Estável.");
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
    expect(screen.getByRole("link", { name: "Nenhuma noite registrada ainda" }).getAttribute("href")).toBe("/noite");
    expect(screen.getByRole("link", { name: "Fazer o check-in" }).getAttribute("href")).toBe("/checkin");
  });

  it("lists the achievements of the last days", async () => {
    await renderHome({ achievements: [{ date: "2026-12-06", kind: "GOOD_WEEK", text: "Semana boa de treino." }] });

    expect(within(screen.getByRole("region", { name: "Conquistas" })).getByText("Semana boa de treino.")).toBeTruthy();
  });

  it("shows the record notice as a success status", async () => {
    await renderHome({}, { title: "Noite de 06/12 registrada · 2/3 · boa", detail: "Energia 83 → 81 · faltaram 15 min" });

    const notice = screen.getByRole("status");
    expect(within(notice).getByText("Noite de 06/12 registrada · 2/3 · boa")).toBeTruthy();
    expect(within(notice).getByText("Energia 83 → 81 · faltaram 15 min")).toBeTruthy();
    expect(notice.querySelector("svg")).toBeTruthy();
  });

  it("shows no confirmation when Início is opened any other way", async () => {
    await renderHome();

    expect(screen.queryByRole("status")).toBeNull();
  });

  it("orders the notice, companion, Hoje, Condições, Hábitos and Conquistas", async () => {
    await renderHome(
      {
        conditions: [
          { code: "DESCANSADO", kind: "BUFF", name: "Descansado", effect: "Mais disposição.", exit: "Passa amanhã.", origin: "Sono" },
        ],
        achievements: [{ date: "2026-12-06", kind: "GOOD_WEEK", text: "Semana de 30/11: boa de sono" }],
      },
      { title: "Check-in registrado · Fadiga 35 · Estresse 33" },
    );

    const sequence = [
      screen.getByRole("status"),
      screen.getByRole("img"),
      screen.getByRole("heading", { name: "Hoje" }),
      screen.getByRole("heading", { name: "Condições" }),
      screen.getByRole("heading", { name: "Hábitos da semana" }),
      screen.getByRole("heading", { name: "Conquistas" }),
    ];
    sequence.slice(1).forEach((node, index) => {
      expect(sequence[index].compareDocumentPosition(node) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
    });
    expect(screen.queryByRole("heading", { name: "Ainda?" })).toBeNull();
  });

  it("shows the mood with its reason", async () => {
    await renderHome({ companion: { animal: "cat", mood: "orgulhoso", reason: "Semana de 30/11: boa de leitura" } });
    expect(screen.getByText("Orgulhoso · Semana de 30/11: boa de leitura")).toBeTruthy();
    cleanup();

    await renderHome({ companion: { animal: "cat", mood: "normal", reason: null } });
    expect(screen.getByText("Normal")).toBeTruthy();
  });

  it("shows a recorded night with Corrigir", async () => {
    await renderHome();

    const today = screen.getByRole("region", { name: "Hoje" });
    const night = within(today).getByRole("link", { name: "Noite de 06/12 · 3/3 · boa" });
    expect(night.getAttribute("href")).toBe("/noite");
    expect(iconRects(night)).toContain("6,2");
    expect(within(today).getByRole("link", { name: "Corrigir" }).getAttribute("href")).toBe("/noite");
  });

  it("shows the expected night as not recorded, or no night at all for a new player", async () => {
    await renderHome({ today: { ...buildHome().today, night: null } });
    expect(screen.getByRole("link", { name: "Noite de 06/12 ainda sem registro" }).getAttribute("href")).toBe("/noite");
    cleanup();

    await renderHome({ today: { ...buildHome().today, night: null, anyNight: false } });
    expect(screen.getByRole("link", { name: "Nenhuma noite registrada ainda" }).getAttribute("href")).toBe("/noite");
  });

  it("shows one check-in row with the still questions under it", async () => {
    await renderHome({
      stillQuestions: [{ condition: "DOR_MUSCULAR", muscleGroup: "PEITO", text: "O peito ainda dói?" }],
    });

    const row = screen.getByRole("link", { name: /Fazer o check-in/ });
    expect(row.getAttribute("href")).toBe("/checkin");
    expect(within(row).getByText("O peito ainda dói?")).toBeTruthy();
    expect(screen.queryByRole("heading", { name: "Ainda?" })).toBeNull();
  });

  it("shows a done check-in with Corrigir", async () => {
    await renderHome({
      today: { ...buildHome().today, night: null, checkin: { day: "2026-12-07", sleepQuality: 5, stress: 2, fatigue: 3, soreness: 2 } },
    });

    const today = screen.getByRole("region", { name: "Hoje" });
    const done = within(today).getByRole("link", { name: "Check-in feito" });
    expect(done.getAttribute("href")).toBe("/checkin");
    expect(iconRects(done)).toContain("6,2");
    expect(within(today).getByRole("link", { name: "Corrigir" }).getAttribute("href")).toBe("/checkin");
    expect(within(today).queryByRole("link", { name: /Fazer o check-in/ })).toBeNull();
  });

  it("shows today's planned routine", async () => {
    await renderHome({ today: { ...buildHome().today, routine: { code: "A", name: "Empurrar" } } });

    expect(screen.getByRole("link", { name: "Hoje: rotina A · Empurrar" }).getAttribute("href")).toBe("/treino");
  });

  it("offers Registrar treino on the planned routine with its routine and day", async () => {
    await renderHome({ today: { ...buildHome().today, routine: { code: "B", name: "Puxar" } } });

    const today = screen.getByRole("region", { name: "Hoje" });
    expect(within(today).getByRole("link", { name: "Registrar treino" }).getAttribute("href")).toBe(
      "/treino/registrar?rotina=B&dia=2026-12-07",
    );
  });

  it("offers no Registrar treino when no routine is planned", async () => {
    await renderHome();

    expect(screen.queryByRole("link", { name: "Registrar treino" })).toBeNull();
  });

  it("fills each bar with its meaning", async () => {
    await renderHome({
      fadiga: { value: 61 },
      estresse: { value: 42 },
      habits: [
        { habit: "training", label: "treino", name: "Treino", done: 2, target: 3, good: false, folgas: 0, folgaUsed: 0, folgaEarned: 0 },
        { habit: "reading", label: "leitura", name: "Leitura", done: 4, target: 4, good: true, folgas: 0, folgaUsed: 0, folgaEarned: 0 },
      ],
    });

    expect(bar("Energia").className).toContain("bg-energy");
    expect(bar("Fadiga").className).toContain("bg-bad");
    expect(bar("Estresse").className).toContain("bg-bad");
    expect(bar("Treino").className).toContain("bg-habit");
    expect(bar("Leitura").className).toContain("bg-good");
  });

  it("shows habit names in sentence case", async () => {
    await renderHome({
      habits: [
        { habit: "sleep", label: "sono", name: "Sono", done: 4, target: 5, good: false, folgas: 0, folgaUsed: 0, folgaEarned: 0 },
        { habit: "training", label: "treino", name: "Treino", done: 3, target: 3, good: true, folgas: 0, folgaUsed: 0, folgaEarned: 0 },
        { habit: "reading", label: "leitura", name: "Leitura", done: 0, target: 4, good: false, folgas: 0, folgaUsed: 0, folgaEarned: 0 },
      ],
    });

    const habits = within(screen.getByRole("region", { name: "Hábitos da semana" })).getAllByRole("progressbar");
    expect(habits.map((habit) => habit.getAttribute("aria-label"))).toEqual(["Sono", "Treino", "Leitura"]);
  });

  it("states a condition's end once", async () => {
    await renderHome({
      conditions: [
        {
          code: "DOR_MUSCULAR",
          kind: "DEBUFF",
          name: "Dor muscular: peito",
          effect: "Peito pede descanso.",
          exit: "Passa amanhã, ou quando você disser no check-in que a dor passou.",
          origin: "Treino de ontem",
          muscleGroup: "PEITO",
          endsOn: "2026-12-08",
        },
      ],
    });

    const conditions = screen.getByRole("region", { name: "Condições" });
    expect(within(conditions).getByText("Dor muscular: peito")).toBeTruthy();
    expect(within(conditions).getByText("Para sair: Passa amanhã, ou quando você disser no check-in que a dor passou.")).toBeTruthy();
    expect(conditions.textContent).not.toMatch(/até|08\/12/);
  });

  it("offers a retry when Início cannot be loaded", async () => {
    server.use(homeHandlers.getUnreachable());
    renderWithProviders(<HomePage />);

    expect((await screen.findByRole("alert")).textContent).toBe("Não deu para carregar. Verifique a conexão.");

    server.use(homeHandlers.get(buildHome()));
    await userEvent.setup().click(screen.getByRole("button", { name: "Tentar de novo" }));

    expect(await screen.findByRole("heading", { name: "Hoje" })).toBeTruthy();
  });

  it("lists the open questions first", async () => {
    await renderHome({ questions: [TRAINING_QUESTION, SLEEP_QUESTION, READING_QUESTION] });

    const panel = screen.getByRole("region", { name: "Perguntas" });
    expect(within(panel).getByText("Treino · hoje")).toBeTruthy();
    expect(within(panel).getByText("Sono · ontem")).toBeTruthy();
    expect(within(panel).getByText("Leitura · ontem")).toBeTruthy();
    const first = screen.getByRole("heading", { name: "Perguntas" });
    [screen.getByRole("img"), screen.getByRole("heading", { name: "Hoje" })].forEach((node) => {
      expect(first.compareDocumentPosition(node) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
    });
  });

  it("hides the questions panel when there is none", async () => {
    await renderHome({ questions: [] });

    expect(screen.queryByRole("region", { name: "Perguntas" })).toBeNull();
    expect(screen.queryByRole("heading", { name: "Perguntas" })).toBeNull();
  });

  it("prefills the sleep question", async () => {
    await renderHome({ questions: [SLEEP_QUESTION] });

    expect((question("Sono · ontem").getByLabelText("Dormiu") as HTMLInputElement).value).toBe("23:10");
    expect((question("Sono · ontem").getByLabelText("Acordou") as HTMLInputElement).value).toBe("07:00");
  });

  it("confirms the night from its question", async () => {
    await renderHome({ questions: [SLEEP_QUESTION] });
    server.use(
      sleepHandlers.record({
        night: "2026-12-06",
        durationMinutes: 470,
        points: { duration: true, timing: true, regularity: true, total: 3 },
        good: true,
        shortfallMinutes: 0,
      }),
      homeHandlers.get(buildHome({ questions: [] })),
    );
    const requests = recordRequests();

    await userEvent.click(question("Sono · ontem").getByRole("button", { name: "Confirmar" }));

    await vi.waitFor(() => expect(screen.queryByRole("region", { name: "Perguntas" })).toBeNull());
    const [post] = writes(requests);
    expect(new URL(post.url).pathname).toBe("/api/daruma/sleep");
    expect(await post.json()).toMatchObject({ night: "2026-12-06", slept: "23:10", woke: "07:00" });
  });

  it("shows the reading question with the book chosen", async () => {
    await renderHome({ questions: [READING_QUESTION] });

    const reading = question("Leitura · ontem");
    expect(reading.getByLabelText("Páginas lidas")).toBeTruthy();
    expect((reading.getByLabelText("Livro") as HTMLSelectElement).value).toBe("1");
    expect(reading.getAllByRole("option").map((option) => option.textContent)).toEqual(["O Engenheiro Eficaz", "Hábitos Atômicos"]);
  });

  it("records the pages from the reading question", async () => {
    await renderHome({ questions: [READING_QUESTION] });
    server.use(
      readingHandlers.record({ bookId: 2, title: "Hábitos Atômicos", pages: 4, day: "2026-12-06" }),
      homeHandlers.get(buildHome({ questions: [] })),
    );
    const requests = recordRequests();
    const reading = question("Leitura · ontem");

    await userEvent.selectOptions(reading.getByLabelText("Livro"), "2");
    await userEvent.type(reading.getByLabelText("Páginas lidas"), "4");
    await userEvent.click(reading.getByRole("button", { name: "Confirmar" }));

    await vi.waitFor(() => expect(screen.queryByRole("region", { name: "Perguntas" })).toBeNull());
    const [post] = writes(requests);
    expect(new URL(post.url).pathname).toBe("/api/daruma/readings");
    expect(await post.json()).toMatchObject({ bookId: 2, pages: 4, day: "2026-12-06" });
  });

  it("refuses a reading answer without valid pages", async () => {
    await renderHome({ questions: [READING_QUESTION] });
    const requests = recordRequests();
    const reading = question("Leitura · ontem");

    await userEvent.click(reading.getByRole("button", { name: "Confirmar" }));
    expect(await reading.findByText("Informe as páginas lidas.")).toBeTruthy();

    await userEvent.type(reading.getByLabelText(/^Páginas lidas/), "2001");
    await userEvent.click(reading.getByRole("button", { name: "Confirmar" }));
    expect(await reading.findByText("Informe as páginas lidas.")).toBeTruthy();

    expect(writes(requests)).toHaveLength(0);
    expect(screen.getByRole("region", { name: "Perguntas" })).toBeTruthy();
  });

  it("opens the register filled from the workout question", async () => {
    await renderHome({ questions: [TRAINING_QUESTION] });

    const link = question("Treino · hoje").getByRole("link", { name: "Treinei" });
    expect(link.getAttribute("href")).toBe("/treino/registrar?rotina=A&dia=2026-12-07");
  });

  it("closes a question with a negative answer", async () => {
    await renderHome({ questions: [READING_QUESTION] });
    server.use(
      questionHandlers.answer({ habit: "reading", day: "2026-12-06" }),
      homeHandlers.get(buildHome({ questions: [] })),
    );
    const requests = recordRequests();

    await userEvent.click(question("Leitura · ontem").getByRole("button", { name: "Não li" }));

    await vi.waitFor(() => expect(screen.queryByRole("region", { name: "Perguntas" })).toBeNull());
    const [post] = writes(requests);
    expect(new URL(post.url).pathname).toBe("/api/daruma/questions/answers");
    expect(await post.json()).toMatchObject({ habit: "reading", day: "2026-12-06" });
  });
});
