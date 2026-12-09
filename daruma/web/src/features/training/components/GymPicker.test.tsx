import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { GymPicker } from "./GymPicker";

const gyms = [
  { name: "Smart Fit", machines: [] },
  { name: "Bulk Fit", machines: [] },
];

describe("GymPicker", () => {
  it("reports the gym chosen", async () => {
    const onChange = vi.fn();
    render(<GymPicker gyms={gyms} value="Smart Fit" onChange={onChange} onCreate={() => undefined} />);
    await userEvent.selectOptions(screen.getByLabelText("Academia"), "Bulk Fit");
    expect(onChange).toHaveBeenCalledWith("Bulk Fit");
  });

  it("creates a gym by the name typed and refuses an empty one", async () => {
    const onCreate = vi.fn();
    render(<GymPicker gyms={gyms} value="Smart Fit" onChange={() => undefined} onCreate={onCreate} />);
    await userEvent.click(screen.getByRole("button", { name: "Nova academia" }));
    await userEvent.click(screen.getByRole("button", { name: "Criar" }));
    expect(screen.getByText("Informe o nome da academia.")).toBeTruthy();
    expect(onCreate).not.toHaveBeenCalled();
    await userEvent.type(screen.getByRole("textbox", { name: /Nome da academia/ }), " Alpha ");
    await userEvent.click(screen.getByRole("button", { name: "Criar" }));
    expect(onCreate).toHaveBeenCalledWith("Alpha");
  });

  it("offers a placeholder choice when no gym is chosen", () => {
    render(<GymPicker gyms={[]} value="" onChange={() => undefined} onCreate={() => undefined} />);
    expect(screen.getByRole("option", { name: "Escolha a academia" })).toBeTruthy();
  });
});
