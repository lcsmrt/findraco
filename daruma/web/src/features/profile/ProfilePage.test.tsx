import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { profileHandlers } from "@/api/services/profile.handlers";
import { buildEmptyProfile, buildProfile } from "@/test/profileFixture";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { ProfilePage } from "./ProfilePage";

async function renderProfile(profile = buildProfile()) {
  server.use(profileHandlers.get(profile));
  renderWithProviders(<ProfilePage />);
  await screen.findByText("Dados");
  return userEvent.setup();
}

function writes(requests: Request[]) {
  return requests.filter((request) => request.method !== "GET");
}

describe("ProfilePage", () => {
  it("shows the load-failed notice and loads again on retry", async () => {
    server.use(profileHandlers.getUnreachable());
    renderWithProviders(<ProfilePage />);
    const user = userEvent.setup();

    expect(screen.getByText("Abrindo o Daruma…")).toBeTruthy();
    expect((await screen.findByRole("alert")).textContent).toContain("Não deu para carregar. Verifique a conexão.");
    server.use(profileHandlers.get(buildProfile()));
    await user.click(screen.getByRole("button", { name: "Tentar de novo" }));

    expect(await screen.findByRole("region", { name: "Dados" })).toBeTruthy();
  });

  it("uses outline buttons for its four sections", async () => {
    await renderProfile();

    for (const name of ["Salvar dados", "Registrar peso", "Salvar metas", "Registrar VO2max"]) {
      const button = screen.getByRole("button", { name });
      expect(button.className).toContain("bg-surface");
      expect(button.className).not.toContain("bg-action");
    }
  });

  it("saves only the filled fields of Dados", async () => {
    server.use(profileHandlers.save({ sex: "F", companion: "cat" }));
    const user = await renderProfile(buildEmptyProfile());
    const requests = recordRequests();

    await user.selectOptions(screen.getByLabelText("Sexo"), "F");
    await user.click(screen.getByRole("button", { name: "Salvar dados" }));

    expect((await screen.findByRole("status")).textContent).toBe("Dados salvos.");
    const [request] = writes(requests);
    expect(request.method).toBe("PUT");
    expect(new URL(request.url).pathname).toBe("/api/daruma/profile");
    expect(await request.json()).toEqual({ sex: "F" });
  });

  it("asks for the birth date or the sex when Dados is empty", async () => {
    const user = await renderProfile(buildEmptyProfile());
    const requests = recordRequests();

    await user.click(screen.getByRole("button", { name: "Salvar dados" }));

    expect(await screen.findByText("Informe o nascimento ou o sexo.")).toBeTruthy();
    expect(writes(requests)).toHaveLength(0);
  });

  it("records the weight typed with a comma and updates the last weight", async () => {
    const user = await renderProfile(buildProfile({ weight: null }));
    const peso = screen.getByRole("region", { name: "Peso" });
    expect(within(peso).getByText("Nenhum registro ainda")).toBeTruthy();
    server.use(
      profileHandlers.recordWeight({ day: "2026-12-07", kg: 82.5 }),
      profileHandlers.get(buildProfile({ weight: { day: "2026-12-07", kg: 82.5 } })),
    );
    const requests = recordRequests();

    await user.type(within(peso).getByLabelText("Peso de hoje (kg)"), "82,5");
    await user.click(within(peso).getByRole("button", { name: "Registrar peso" }));

    expect((await within(peso).findByRole("status")).textContent).toBe("Peso de 82,5 kg registrado.");
    expect(await within(peso).findByText("Último: 82,5 kg · 07/12")).toBeTruthy();
    const [request] = writes(requests);
    expect(new URL(request.url).pathname).toBe("/api/daruma/profile/weight");
    expect(await request.json()).toEqual({ kg: 82.5 });
  });

  it("refuses a weight outside 30 to 300 before sending", async () => {
    const user = await renderProfile();
    const requests = recordRequests();
    const field = screen.getByLabelText("Peso de hoje (kg)");
    const submit = screen.getByRole("button", { name: "Registrar peso" });

    await user.click(submit);
    expect(await screen.findByText("Use de 30 a 300 kg.")).toBeTruthy();
    for (const typed of ["29", "301"]) {
      await user.clear(field);
      await user.type(field, typed);
      await user.click(submit);
      expect(await screen.findByText("Use de 30 a 300 kg.")).toBeTruthy();
    }

    expect(writes(requests)).toHaveLength(0);
  });

  it("shows the rule's text when the API refuses a save and keeps the values", async () => {
    server.use(
      profileHandlers.refuseWeight({
        type: "urn:daruma:problem:future-day",
        status: 422,
        detail: "Esse dia ainda não chegou.",
      }),
    );
    const user = await renderProfile();

    await user.type(screen.getByLabelText("Peso de hoje (kg)"), "80");
    await user.click(screen.getByRole("button", { name: "Registrar peso" }));

    expect((await screen.findByRole("alert")).textContent).toBe("Esse dia ainda não chegou.");
    expect((screen.getByLabelText("Peso de hoje (kg)") as HTMLInputElement).value).toBe("80");
  });

  it("shows the offline notice when the API is unreachable", async () => {
    server.use(profileHandlers.weightUnreachable());
    const user = await renderProfile();

    await user.type(screen.getByLabelText("Peso de hoje (kg)"), "80");
    await user.click(screen.getByRole("button", { name: "Registrar peso" }));

    expect((await screen.findByRole("alert")).textContent).toBe("Sem conexão — nada foi registrado.");
    expect((screen.getByLabelText("Peso de hoje (kg)") as HTMLInputElement).value).toBe("80");
  });

  it("keeps the unsaved values of the other sections", async () => {
    server.use(profileHandlers.save({ sex: "F", companion: "cat" }));
    const user = await renderProfile();

    await user.type(screen.getByLabelText("Peso de hoje (kg)"), "90");
    await user.selectOptions(screen.getByLabelText("Sexo"), "F");
    await user.click(screen.getByRole("button", { name: "Salvar dados" }));

    expect((await screen.findByRole("status")).textContent).toBe("Dados salvos.");
    expect((screen.getByLabelText("Peso de hoje (kg)") as HTMLInputElement).value).toBe("90");
  });

  it("saves the targets with the seven wake times and names the Sunday", async () => {
    server.use(profileHandlers.saveTargets({ effectiveFrom: "2026-12-06", trainingPerWeek: 5, readingDaysPerWeek: 3 }));
    const user = await renderProfile();
    const metas = screen.getByRole("region", { name: "Metas" });
    const requests = recordRequests();

    await user.clear(within(metas).getByLabelText("Treinos por semana"));
    await user.type(within(metas).getByLabelText("Treinos por semana"), "5");
    await user.clear(within(metas).getByLabelText("Segunda"));
    await user.type(within(metas).getByLabelText("Terça"), "0715");
    await user.click(within(metas).getByRole("button", { name: "Salvar metas" }));

    expect((await within(metas).findByRole("status")).textContent).toBe("Metas salvas. Valem a partir de domingo, 06/12.");
    const [request] = writes(requests);
    expect(request.method).toBe("PUT");
    expect(new URL(request.url).pathname).toBe("/api/daruma/profile/targets");
    expect(await request.json()).toEqual({
      trainingPerWeek: 5,
      readingDaysPerWeek: 3,
      wake: {
        MONDAY: null,
        TUESDAY: "07:15",
        WEDNESDAY: null,
        THURSDAY: null,
        FRIDAY: null,
        SATURDAY: null,
        SUNDAY: "08:00",
      },
    });
  });

  it("refuses a target outside 1 to 7 before sending", async () => {
    const user = await renderProfile();
    const metas = screen.getByRole("region", { name: "Metas" });
    const requests = recordRequests();
    const field = within(metas).getByLabelText("Treinos por semana");
    const submit = within(metas).getByRole("button", { name: "Salvar metas" });

    for (const typed of ["", "0", "8"]) {
      await user.clear(field);
      if (typed) await user.type(field, typed);
      await user.click(submit);
      expect(await within(metas).findByText("Use de 1 a 7.")).toBeTruthy();
    }

    expect(writes(requests)).toHaveLength(0);
  });

  it("fills every section and shows the latest weight and VO2max", async () => {
    await renderProfile();

    const dados = screen.getByRole("region", { name: "Dados" });
    expect((within(dados).getByLabelText("Nascimento") as HTMLInputElement).value).toBe("1990-05-03");
    expect((within(dados).getByLabelText("Sexo") as HTMLSelectElement).value).toBe("M");
    const peso = screen.getByRole("region", { name: "Peso" });
    expect(within(peso).getByText("Último: 82,5 kg · 06/12")).toBeTruthy();
    const metas = screen.getByRole("region", { name: "Metas" });
    expect((within(metas).getByLabelText("Treinos por semana") as HTMLInputElement).value).toBe("4");
    expect((within(metas).getByLabelText("Dias de leitura por semana") as HTMLInputElement).value).toBe("3");
    expect((within(metas).getByLabelText("Segunda") as HTMLInputElement).value).toBe("06:30");
    expect((within(metas).getByLabelText("Terça") as HTMLInputElement).value).toBe("");
    expect((within(metas).getByLabelText("Domingo") as HTMLInputElement).value).toBe("08:00");
    const vo2max = screen.getByRole("region", { name: "VO2max" });
    expect(within(vo2max).getByText("Último: 51,3 (teste de Cooper, 2800 m) · 01/12")).toBeTruthy();
  });

  it("shows four sections with their own buttons", async () => {
    await renderProfile();

    for (const [section, button] of [
      ["Dados", "Salvar dados"],
      ["Peso", "Registrar peso"],
      ["Metas", "Salvar metas"],
      ["VO2max", "Registrar VO2max"],
    ]) {
      const region = screen.getByRole("region", { name: section });
      expect(within(region).getAllByRole("button")).toHaveLength(1);
      expect(within(region).getByRole("button", { name: button })).toBeTruthy();
    }
  });

  it("records a VO2max from the watch", async () => {
    server.use(profileHandlers.recordVo2max({ day: "2026-12-07", value: 48.2, source: "watch" }));
    const user = await renderProfile(buildProfile({ vo2max: null }));
    const vo2max = screen.getByRole("region", { name: "VO2max" });
    expect(within(vo2max).getByText("Nenhum registro ainda")).toBeTruthy();
    const requests = recordRequests();

    await user.selectOptions(within(vo2max).getByLabelText("Fonte"), "Relógio");
    await user.type(within(vo2max).getByLabelText("VO2max (ml/kg/min)"), "48,2");
    await user.click(within(vo2max).getByRole("button", { name: "Registrar VO2max" }));

    expect((await within(vo2max).findByRole("status")).textContent).toBe("VO2max de 48,2 registrado.");
    const [request] = writes(requests);
    expect(new URL(request.url).pathname).toBe("/api/daruma/profile/vo2max");
    expect(await request.json()).toEqual({ source: "watch", value: 48.2 });
  });

  it("asks for the Cooper distance and shows the converted value", async () => {
    server.use(
      profileHandlers.recordVo2max({ day: "2026-12-07", value: 51.3, source: "cooper", cooperDistanceMeters: 2800 }),
    );
    const user = await renderProfile(buildProfile({ vo2max: null }));
    const vo2max = screen.getByRole("region", { name: "VO2max" });
    const requests = recordRequests();

    await user.selectOptions(within(vo2max).getByLabelText("Fonte"), "Teste de Cooper");
    expect(within(vo2max).queryByLabelText("VO2max (ml/kg/min)")).toBeNull();
    await user.type(within(vo2max).getByLabelText("Distância em 12 minutos (m)"), "2800");
    await user.click(within(vo2max).getByRole("button", { name: "Registrar VO2max" }));

    expect((await within(vo2max).findByRole("status")).textContent).toBe(
      "VO2max de 51,3 registrado (teste de Cooper, 2800 m).",
    );
    const [request] = writes(requests);
    expect(await request.json()).toEqual({ source: "cooper", cooperDistanceMeters: 2800 });
  });

  it("refuses a VO2max or a distance out of range before sending", async () => {
    const user = await renderProfile(buildProfile({ vo2max: null }));
    const vo2max = screen.getByRole("region", { name: "VO2max" });
    const requests = recordRequests();
    const submit = within(vo2max).getByRole("button", { name: "Registrar VO2max" });
    const value = within(vo2max).getByLabelText("VO2max (ml/kg/min)");

    for (const typed of ["9", "91"]) {
      await user.clear(value);
      await user.type(value, typed);
      await user.click(submit);
      expect(await within(vo2max).findByText("Use de 10 a 90.")).toBeTruthy();
    }
    await user.selectOptions(within(vo2max).getByLabelText("Fonte"), "Teste de Cooper");
    const distance = within(vo2max).getByLabelText("Distância em 12 minutos (m)");
    for (const typed of ["499", "5001"]) {
      await user.clear(distance);
      await user.type(distance, typed);
      await user.click(submit);
      expect(await within(vo2max).findByText("Use de 500 a 5000 m.")).toBeTruthy();
    }

    expect(writes(requests)).toHaveLength(0);
  });
});
