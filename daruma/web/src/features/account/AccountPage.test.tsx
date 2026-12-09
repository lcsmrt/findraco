import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { Route, Routes, useLocation } from "react-router-dom";
import { afterEach, describe, expect, it, vi } from "vitest";
import { accountHandlers } from "@/api/services/account.handlers";
import type { AuthContextValue } from "@/app/providers/useAuth";
import { PATHS } from "@/app/routing/paths";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { AccountPage } from "./AccountPage";

function LocationProbe() {
  return <output data-testid="location">{useLocation().pathname}</output>;
}

const auth: AuthContextValue = {
  status: "authenticated",
  accountUrl: "https://account.example",
  signOut: vi.fn(),
  retry: vi.fn(),
};

function renderAccount() {
  return renderWithProviders(
    <>
      <LocationProbe />
      <Routes>
        <Route path={PATHS.account} element={<AccountPage />} />
        <Route path={PATHS.profile} element={<output>perfil</output>} />
      </Routes>
    </>,
    { route: PATHS.account, auth },
  );
}

afterEach(() => {
  // jsdom has no object URLs; the test defines them on the real URL (replacing the whole class would
  // break the request layer) and removes them after.
  Reflect.deleteProperty(URL, "createObjectURL");
  Reflect.deleteProperty(URL, "revokeObjectURL");
  vi.restoreAllMocks();
  vi.mocked(auth.signOut).mockReset();
});

const EXPORT_SENTENCE =
  "Baixe tudo o que o Daruma guarda sobre você (noites, check-ins, treinos, leituras, livros, academias, rotinas, peso, VO2max, perfil e metas) em um arquivo JSON.";
const DELETE_SENTENCE =
  "Isso apaga tudo o que o Daruma guarda sobre você: noites, check-ins, treinos, leituras, livros, academias, rotinas, peso, VO2max, perfil e metas. Sua conta de acesso continua. Não dá para desfazer.";

describe("AccountPage", () => {
  it("puts each section in a panel with delete in danger and the version last", () => {
    const { container } = renderAccount();

    const panels = screen.getAllByRole("region");
    expect(panels.map((panel) => within(panel).getByRole("heading").textContent)).toEqual([
      "Perfil",
      "Acesso",
      "Meus dados",
      "Apagar meus dados",
    ]);
    expect(panels[3].className).toContain("--panel-inset:var(--danger)");
    expect(panels[0].className).not.toContain("--danger");
    expect(panels[1].className).not.toContain("--danger");
    expect(panels[2].className).not.toContain("--danger");
    expect(container.lastElementChild?.lastElementChild?.textContent).toMatch(/^Daruma v\d/);
  });

  it("says export covers everything Daruma keeps", () => {
    renderAccount();

    expect(within(screen.getByRole("region", { name: "Meus dados" })).getByText(EXPORT_SENTENCE)).toBeTruthy();
  });

  it("says delete covers everything and keeps the account", () => {
    renderAccount();

    expect(within(screen.getByRole("region", { name: "Apagar meus dados" })).getByText(DELETE_SENTENCE)).toBeTruthy();
  });

  it("change password links to the account", () => {
    renderAccount();

    const changePassword = within(screen.getByRole("region", { name: "Acesso" })).getByRole("link", {
      name: "Trocar senha",
    });

    expect(changePassword.getAttribute("href")).toBe("https://account.example/password?client_id=daruma");
  });

  it("sign out signs out of everything through the account", async () => {
    renderAccount();

    await userEvent.setup().click(screen.getByRole("button", { name: "Sair" }));

    expect(auth.signOut).toHaveBeenCalledTimes(1);
  });

  it("deletes only after typing APAGAR", async () => {
    server.use(accountHandlers.deleteData());
    const requests = recordRequests();
    renderAccount();
    const user = userEvent.setup();
    const button = screen.getByRole("button", { name: "Apagar meus dados" }) as HTMLButtonElement;
    const field = screen.getByLabelText("Digite APAGAR para confirmar");

    expect(button.disabled).toBe(true);
    await user.type(field, "APAGA");
    expect(button.disabled).toBe(true);
    await user.type(field, "R");
    expect(button.disabled).toBe(false);
    await user.click(button);

    await vi.waitFor(() => expect(auth.signOut).toHaveBeenCalledTimes(1));
    const deletion = requests.find((request) => request.method === "DELETE");
    expect(await deletion?.json()).toEqual({ confirmation: "APAGAR" });
  });

  it("downloads the export as a JSON file", async () => {
    const exported = { facts: [] };
    server.use(accountHandlers.export(exported));
    const blobs: Blob[] = [];
    Object.defineProperty(URL, "createObjectURL", {
      configurable: true,
      value: (blob: Blob) => {
        blobs.push(blob);
        return "blob:daruma";
      },
    });
    Object.defineProperty(URL, "revokeObjectURL", { configurable: true, value: () => {} });
    // jsdom cannot follow a download link; the file name is read from the link that was clicked.
    const fileNames: string[] = [];
    vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(function (this: HTMLAnchorElement) {
      fileNames.push(this.download);
    });
    renderAccount();

    await userEvent.setup().click(screen.getByRole("button", { name: "Exportar meus dados" }));

    await vi.waitFor(() => expect(blobs).toHaveLength(1));
    expect(JSON.parse(await blobs[0].text())).toEqual(exported);
    expect(fileNames).toEqual(["daruma-meus-dados.json"]);
  });

  it("shows the failure and stays signed in when the deletion does not reach the API", async () => {
    server.use(accountHandlers.deleteUnreachable());
    renderAccount();
    const user = userEvent.setup();

    await user.type(screen.getByLabelText("Digite APAGAR para confirmar"), "APAGAR");
    await user.click(screen.getByRole("button", { name: "Apagar meus dados" }));

    expect((await screen.findByRole("alert")).textContent).toBe(
      "Não deu certo agora. Verifique a conexão e tente de novo.",
    );
    expect(screen.getByTestId("location").textContent).toBe(PATHS.account);
    expect(auth.signOut).not.toHaveBeenCalled();
  });

  it("opens Perfil from the link", async () => {
    renderAccount();

    await userEvent.setup().click(screen.getByRole("link", { name: "Abrir o perfil" }));

    await screen.findByText("perfil");
    expect(screen.getByTestId("location").textContent).toBe(PATHS.profile);
  });
});
