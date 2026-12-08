import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { sheetHandlers } from "@/api/services/sheet.handlers";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { buildSheet } from "@/test/sheetFixture";
import { SheetPage } from "./SheetPage";

async function renderSheet(sheet = buildSheet()) {
  server.use(sheetHandlers.get(sheet));
  renderWithProviders(<SheetPage />);
  await screen.findByText("Companheiro");
}

describe("SheetPage", () => {
  it("shows the four attributes with tier, bar, change, records and chart", async () => {
    await renderSheet();

    const vigor = screen.getByRole("region", { name: "Vigor" });
    expect(within(vigor).getByRole("progressbar", { name: "Bom · próximo: Ótimo" }).getAttribute("value")).toBe("45");
    expect(within(vigor).getByText("+3,2 em 30 dias")).toBeTruthy();
    const chart = within(vigor).getByRole("img", { name: "Vigor nos últimos 12 meses" });
    expect(chart.querySelectorAll("rect")).toHaveLength(4);
    expect(chart.textContent).toContain("dez: 72,4");

    const forca = screen.getByRole("region", { name: "Força" });
    // The mean tier position (3,3) is never the card's value: the tier and each lift's ratio to bodyweight are.
    expect(within(forca).getByText("Nível geral Intermediário")).toBeTruthy();
    expect(within(forca).queryByText(/Razão/)).toBeNull();
    expect(within(forca).queryByText("3,3")).toBeNull();
    expect(within(forca).getByText("-1 em 30 dias")).toBeTruthy();

    const resistencia = screen.getByRole("region", { name: "Resistência" });
    expect(within(resistencia).getByText("teste de Cooper, 03/10/2026 · medida antiga")).toBeTruthy();
    expect(within(resistencia).queryByText(/em 30 dias/)).toBeNull();

    const sabedoria = screen.getByRole("region", { name: "Sabedoria" });
    expect(within(sabedoria).getByText("640 páginas · 2 livros terminados")).toBeTruthy();
    expect(within(sabedoria).getByText("Filosofia: 400")).toBeTruthy();
    expect(within(sabedoria).queryByRole("progressbar")).toBeNull();

    expect(screen.getByRole("link", { name: "Abrir o treino" }).getAttribute("href")).toBe("/treino");
  });

  it("shows each lift's ratio and the set it was estimated from", async () => {
    await renderSheet();

    const forca = screen.getByRole("region", { name: "Força" });
    expect(within(forca).getByText("Supino reto com barra · ×0,54 do peso, estimado de 25 kg × 10 · Intermediário")).toBeTruthy();
    expect(within(forca).queryByText(/e1RM/)).toBeNull();
  });

  it("writes the pull-up from the body weight plus the added load", async () => {
    const sheet = buildSheet();
    const lift = { ...sheet.forca.lifts[0], exercise: "BARRA_FIXA", name: "Barra fixa", bodyweight: true, setKg: 5, setReps: 8, ratio: 1.2 };
    await renderSheet({ ...sheet, forca: { ...sheet.forca, lifts: [lift] } });

    const forca = screen.getByRole("region", { name: "Força" });
    expect(within(forca).getByText("Barra fixa · ×1,2 do peso, estimado de peso do corpo + 5 kg × 8 · Intermediário")).toBeTruthy();
  });

  it("asks for a set of up to 10 reps when a lift has none", async () => {
    const sheet = buildSheet();
    const lift = { ...sheet.forca.lifts[0], setKg: null, setReps: null, ratio: null, tier: null, nextTier: null, progressPercent: null, needsShortSet: true };
    await renderSheet({ ...sheet, forca: { ...sheet.forca, lifts: [lift] } });

    const forca = screen.getByRole("region", { name: "Força" });
    expect(within(forca).getByText("Supino reto com barra · Faça uma série de até 10 repetições para medir")).toBeTruthy();
  });

  it("writes each record as load × reps", async () => {
    await renderSheet();

    const records = screen.getByRole("region", { name: "Recordes" });
    expect(within(records).getByText("Panturrilha em pé: 60 kg × 12 · 05/12")).toBeTruthy();
  });

  it("writes Vigor out of 100 and VO2max with its unit", async () => {
    await renderSheet();

    const vigor = screen.getByRole("region", { name: "Vigor" });
    expect(vigor.querySelector("p")?.textContent).toBe("Vigor 72,4/100 · 40 noites");
    const resistencia = screen.getByRole("region", { name: "Resistência" });
    expect(resistencia.querySelector("p")?.textContent).toBe("VO2max 42,5\u00a0ml/kg/min");
  });

  it("draws each attribute's sparkline with its first and last values", async () => {
    await renderSheet();

    expect(within(screen.getByRole("region", { name: "Vigor" })).getByText("Vigor 50 → 72,4")).toBeTruthy();
    expect(within(screen.getByRole("region", { name: "Força" })).getByText("Força 3,2 → 3,3")).toBeTruthy();
    expect(within(screen.getByRole("region", { name: "Resistência" })).getByText("VO2max 42,5 → 42,5")).toBeTruthy();
    // The months with data only: Vigor has four, Força two, Resistência three.
    const charts = screen.getAllByRole("img", { name: /nos últimos 12 meses/ });
    expect(charts.map((chart) => chart.querySelectorAll("rect").length)).toEqual([4, 2, 3]);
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

  it("asks to complete the profile when it is missing and shows no tier for what it cannot rule", async () => {
    await renderSheet(
      buildSheet({
        profileMissing: true,
        profile: { animal: "cat" },
        forca: { overall: null, tier: null, nextTier: null, progressPercent: null, change30d: null, lifts: [] },
      }),
    );

    expect(screen.getByText("Complete o perfil (peso, nascimento, sexo)")).toBeTruthy();
    const forca = screen.getByRole("region", { name: "Força" });
    expect(within(forca).getAllByText("Sem nível ainda").length).toBeGreaterThan(0);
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

  it("links the missing-profile notice to Perfil", async () => {
    await renderSheet(buildSheet({ profileMissing: true }));

    expect(screen.getByRole("link", { name: "Completar o perfil" }).getAttribute("href")).toBe("/perfil");
  });
});
