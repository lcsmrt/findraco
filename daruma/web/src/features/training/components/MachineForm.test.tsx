import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { MachineForm } from "./MachineForm";

describe("MachineForm", () => {
  it("submits the trimmed name and the base weight typed with a comma", async () => {
    const onSubmit = vi.fn();
    render(<MachineForm mode="create" onSubmit={onSubmit} onCancel={() => undefined} />);
    await userEvent.type(screen.getByLabelText("Nome da máquina"), "  Smith ");
    await userEvent.type(screen.getByLabelText("Peso base (kg)"), "17,5");
    await userEvent.click(screen.getByRole("button", { name: "Criar máquina" }));
    await waitFor(() => expect(onSubmit).toHaveBeenCalledWith({ name: "Smith", baseKg: 17.5 }));
  });

  it("marks a missing name and a base weight over 500 and submits nothing", async () => {
    const onSubmit = vi.fn();
    render(<MachineForm mode="edit" initial={{ name: "", baseKg: 600 }} onSubmit={onSubmit} onCancel={() => undefined} />);
    await userEvent.click(screen.getByRole("button", { name: "Salvar máquina" }));
    expect(await screen.findByText("Informe o nome, de 1 a 60 letras.")).toBeTruthy();
    expect(screen.getByText("Informe o peso base, de 0 a 500 kg.")).toBeTruthy();
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it("shows the refusal of the server", () => {
    render(<MachineForm mode="create" onSubmit={() => undefined} onCancel={() => undefined} errorMessage="Nome em uso." />);
    expect(screen.getByText("Nome em uso.")).toBeTruthy();
  });
});
