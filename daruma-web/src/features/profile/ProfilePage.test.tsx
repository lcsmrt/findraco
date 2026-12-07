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
  await screen.findByRole("region", { name: "Dados" });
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
});
