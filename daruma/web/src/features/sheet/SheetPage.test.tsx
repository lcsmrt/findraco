import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { sheetHandlers } from "@/api/services/sheet.handlers";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { buildLevel, buildSheet } from "@/test/sheetFixture";
import { SheetPage } from "./SheetPage";

async function renderSheet(sheet = buildSheet()) {
  server.use(sheetHandlers.get(sheet));
  renderWithProviders(<SheetPage />);
  await screen.findByText("Companheiro");
}

const LINE = {
  vigor: "Vigor · Experiente III · próximo: Experiente II",
  forca: "Força · Praticante I · próximo: Intermediário IV",
  resistencia: "Resistência · Intermediário IV · próximo: Intermediário III",
  sabedoria: "Sabedoria · Praticante III · próximo: Praticante II",
};

async function openAll() {
  const user = userEvent.setup();
  for (const name of Object.values(LINE)) await user.click(screen.getByRole("button", { name }));
}

describe("SheetPage", () => {
  it("shows one line per attribute with its tier, division and next step", async () => {
    await renderSheet();

    const panel = screen.getByRole("region", { name: "Atributos" });
    const lines = within(panel).getAllByRole("button");
    expect(lines.map((line) => line.textContent)).toEqual(Object.values(LINE));
    expect(within(panel).queryByRole("progressbar")).toBeNull();
    expect(panel.textContent).not.toContain("%");
  });

  it("says topo da escada at Lenda I", async () => {
    const sheet = buildSheet();
    await renderSheet({ ...sheet, forca: { ...sheet.forca, level: buildLevel("Lenda I", 32, 100, null) } });

    expect(screen.getByRole("button", { name: "Força · Lenda I · topo da escada" })).toBeTruthy();
    expect(screen.getByRole("button", { name: LINE.vigor })).toBeTruthy();
  });

  it("opening a line lists the eight tiers with the player's tier and division marked", async () => {
    await renderSheet();
    const user = userEvent.setup();
    const line = screen.getByRole("button", { name: LINE.forca });
    expect(line.getAttribute("aria-expanded")).toBe("false");
    expect(screen.queryByRole("list", { name: "Escada" })).toBeNull();

    await user.click(line);

    expect(line.getAttribute("aria-expanded")).toBe("true");
    const tiers = within(screen.getByRole("list", { name: "Escada" })).getAllByRole("listitem");
    expect(tiers.map((tier) => tier.textContent)).toEqual([
      "Iniciante", "Praticante I", "Intermediário", "Experiente", "Avançado", "Mestre", "Grão-mestre", "Lenda",
    ]);
    expect(tiers.filter((tier) => tier.getAttribute("aria-current") === "step").map((tier) => tier.textContent)).toEqual(["Praticante I"]);

    await user.click(line);

    expect(line.getAttribute("aria-expanded")).toBe("false");
    expect(screen.queryByRole("list", { name: "Escada" })).toBeNull();
  });

  it("each detail says what the position means for that attribute", async () => {
    await renderSheet();

    await openAll();

    expect(screen.getByText("Acima de ~43% de quem treina")).toBeTruthy();
    expect(screen.getByText("Acima de ~51% das pessoas do seu sexo e idade")).toBeTruthy();
    expect(screen.getByText("Vigor 72,4/100 em 40 noites")).toBeTruthy();
    expect(screen.getByText("600 páginas nos últimos 365 dias · 2 livros terminados")).toBeTruthy();
  });

  it("lists each lift with its level, ratio, source set and the load for its next division", async () => {
    const sheet = buildSheet();
    const [bench] = sheet.forca.lifts;
    const pullUp = {
      ...bench,
      exercise: "BARRA_FIXA",
      name: "Barra fixa",
      bodyweight: true,
      setKg: 0,
      setReps: 8,
      ratio: 1.27,
      nextKg: 5,
    };
    const deadlift = { ...bench, exercise: "LEVANTAMENTO_TERRA", name: "Levantamento terra", setKg: null, setReps: null, ratio: null, level: null, nextKg: null, needsShortSet: true };
    await renderSheet({ ...sheet, forca: { ...sheet.forca, lifts: [bench, pullUp, deadlift] } });

    await userEvent.setup().click(screen.getByRole("button", { name: LINE.forca }));

    expect(screen.getByText("Supino reto com barra · Praticante III · ×0,95 do peso, estimado de 65 kg × 5")).toBeTruthy();
    expect(screen.getByText("70 kg × 5 → Praticante II")).toBeTruthy();
    expect(screen.getByText("Barra fixa · Praticante III · ×1,27 do peso, estimado de peso do corpo × 8")).toBeTruthy();
    expect(screen.getByText("peso do corpo + 5 kg × 8 → Praticante II")).toBeTruthy();
    expect(screen.getByText("Levantamento terra · Faça uma série de até 10 repetições para medir")).toBeTruthy();
  });

  it("Força lists unmeasured lifts as Ainda não medido", async () => {
    await renderSheet();

    await userEvent.setup().click(screen.getByRole("button", { name: LINE.forca }));

    for (const name of ["Agachamento livre", "Levantamento terra", "Desenvolvimento com barra", "Remada curvada com barra", "Barra fixa"]) {
      expect(screen.getByText(`${name} · Ainda não medido`)).toBeTruthy();
    }
    expect(screen.queryByText("Supino reto com barra · Ainda não medido")).toBeNull();
  });

  it("Força says how many of the six lifts make the mean", async () => {
    const sheet = buildSheet();
    const [bench] = sheet.forca.lifts;
    const squat = { ...bench, exercise: "AGACHAMENTO_LIVRE", name: "Agachamento livre" };
    await renderSheet({
      ...sheet,
      forca: { ...sheet.forca, lifts: [bench, squat], measuredCount: 2, unmeasured: sheet.forca.unmeasured.filter((lift) => lift.exercise !== "AGACHAMENTO_LIVRE") },
    });

    await userEvent.setup().click(screen.getByRole("button", { name: LINE.forca }));

    expect(screen.getByText("Média de 2 dos 6 levantamentos")).toBeTruthy();
  });

  it("each detail shows its measure and the measure that reaches the next division", async () => {
    await renderSheet();

    await openAll();

    expect(screen.getByText("VO2max 42,5 ml/kg/min · teste de Cooper, 03/10/2026 · medida antiga")).toBeTruthy();
    expect(screen.getByText("VO2max 43 → Intermediário III")).toBeTruthy();
    expect(screen.getByText("Vigor 72,5 → Experiente II")).toBeTruthy();
    expect(screen.getByText("875 páginas em 365 dias → Praticante II")).toBeTruthy();
    expect(screen.getByText("Filosofia: 400")).toBeTruthy();
  });

  it("a new player's Ficha says what earns each first level", async () => {
    const sheet = buildSheet();
    await renderSheet({
      ...sheet,
      profile: { animal: "cat" },
      vigor: { value: null, nights: 3, minNights: 7, level: null, nextValue: null },
      forca: { level: null, missing: "PROFILE", lifts: [], measuredCount: 0, rulerLiftCount: 6, unmeasured: [{ exercise: "AGACHAMENTO_LIVRE", name: "Agachamento livre" }, { exercise: "SUPINO_RETO_BARRA", name: "Supino reto com barra" }, { exercise: "LEVANTAMENTO_TERRA", name: "Levantamento terra" }, { exercise: "DESENVOLVIMENTO_BARRA", name: "Desenvolvimento com barra" }, { exercise: "REMADA_CURVADA_BARRA", name: "Remada curvada com barra" }, { exercise: "BARRA_FIXA", name: "Barra fixa" }] },
      resistencia: { stale: false, level: null, missing: "PROFILE" },
      sabedoria: { ...sheet.sabedoria, totalPages: 0, pagesYear: 0, booksFinished: 0, byArea: [], level: buildLevel("Iniciante IV", 1, 0, "Iniciante III"), nextPages: 63 },
    });

    expect(screen.getByText("Vigor · Registre 7 noites para ganhar o primeiro nível (3/7)")).toBeTruthy();
    expect(screen.queryByRole("button", { name: /^Vigor/ })).toBeNull();
    const links = screen.getAllByRole("link", { name: "Complete o perfil (peso, nascimento, sexo)" });
    expect(links.map((link) => link.getAttribute("href"))).toEqual(["/perfil", "/perfil"]);
    expect(screen.getByRole("button", { name: "Sabedoria · Iniciante IV · próximo: Iniciante III" })).toBeTruthy();
    expect(screen.getByText("Cada página lida conta")).toBeTruthy();
    expect(screen.queryByText(/Sem nível ainda/)).toBeNull();
  });

  it("with a profile it asks for a ruler set and a VO2max", async () => {
    const sheet = buildSheet();
    await renderSheet({
      ...sheet,
      forca: { level: null, missing: "RULER_SET", lifts: [], measuredCount: 0, rulerLiftCount: 6, unmeasured: [{ exercise: "AGACHAMENTO_LIVRE", name: "Agachamento livre" }, { exercise: "SUPINO_RETO_BARRA", name: "Supino reto com barra" }, { exercise: "LEVANTAMENTO_TERRA", name: "Levantamento terra" }, { exercise: "DESENVOLVIMENTO_BARRA", name: "Desenvolvimento com barra" }, { exercise: "REMADA_CURVADA_BARRA", name: "Remada curvada com barra" }, { exercise: "BARRA_FIXA", name: "Barra fixa" }] },
      resistencia: { stale: false, level: null, missing: "VO2MAX" },
    });

    expect(screen.getByText(/Faça uma série de até 10 repetições de agachamento livre, supino reto, levantamento terra, desenvolvimento, remada curvada ou barra fixa/)).toBeTruthy();
    expect(screen.getByRole("link", { name: "Registre um VO2max no Perfil" }).getAttribute("href")).toBe("/perfil");
  });

  it("draws each month's position on a fixed 0-100 scale with the tier starts", async () => {
    await renderSheet();

    await userEvent.setup().click(screen.getByRole("button", { name: LINE.vigor }));

    const chart = screen.getByRole("img", { name: "Vigor nos últimos 12 meses" });
    expect(chart.getAttribute("viewBox")).toBe("0 0 12 100");
    expect(Array.from(chart.querySelectorAll("line"), (line) => line.getAttribute("y1"))).toEqual(["80", "50", "35", "20", "5", "1", "0.5"]);
    const columns = Array.from(chart.querySelectorAll("rect"));
    expect(columns.map((column) => column.getAttribute("height"))).toEqual(["50", "55", "60", "72.4"]);
    expect(columns.map((column) => column.getAttribute("x"))).toEqual(["8.15", "9.15", "10.15", "11.15"]);
    expect(chart.textContent).toContain("dez: Experiente III");
  });

  it("writes each record as load × reps", async () => {
    await renderSheet();

    const records = screen.getByRole("region", { name: "Recordes" });
    expect(within(records).getByText("Panturrilha em pé: 60 kg × 12 · 05/12")).toBeTruthy();
  });

  it("marks the chosen companion pressed in accent", async () => {
    await renderSheet();

    const chosen = screen.getByRole("button", { name: "Gato" });
    const other = screen.getByRole("button", { name: "Cachorro" });
    expect(chosen.getAttribute("aria-pressed")).toBe("true");
    expect(other.getAttribute("aria-pressed")).toBe("false");
    expect(chosen.className).toContain("aria-pressed:bg-accent");
    expect(chosen.className).toContain("aria-pressed:pixel-pressed");
    expect(chosen.className).not.toContain("bg-action");
    expect(other.className).not.toContain("bg-action");
  });

  it("saves the chosen animal", async () => {
    await renderSheet();
    expect(screen.getByRole("img", { name: /Gatinho/ }).getAttribute("src")).toBe("/sprites/cat-normal.svg");
    // What the refetch after the save answers: the dog.
    server.use(sheetHandlers.chooseCompanion({ companion: "dog" }), sheetHandlers.get(buildSheet({ profile: { animal: "dog" } })));
    const requests = recordRequests();

    await userEvent.setup().click(screen.getByRole("button", { name: "Cachorro" }));

    expect((await screen.findByRole("img", { name: /Cachorro/ })).getAttribute("src")).toBe("/sprites/dog-normal.svg");
    const put = requests.find((request) => request.method === "PUT");
    expect(new URL(put?.url ?? "").pathname).toBe("/api/daruma/profile/companion");
    expect(await put?.json()).toEqual({ companion: "dog" });
    expect(screen.getByRole("button", { name: "Cachorro" }).getAttribute("aria-pressed")).toBe("true");
  });
});
