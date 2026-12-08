import { readFileSync } from "node:fs";
import path from "node:path";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import { describe, expect, it, vi } from "vitest";
import { Button } from "./Button";
import { LinkButton } from "./LinkButton";

const css = readFileSync(path.resolve(__dirname, "../../index.css"), "utf-8");

function utilityBlock(name: string): string {
  const start = css.indexOf(`@utility ${name} {`);
  return css.slice(start, css.indexOf("\n}", start));
}

describe("Button", () => {
  it("sinks when pressed and greys out without opacity when disabled", async () => {
    const onClick = vi.fn();
    render(
      <>
        <Button onClick={onClick}>Salvar</Button>
        <Button disabled onClick={onClick}>
          Indisponível
        </Button>
      </>,
    );
    const enabled = screen.getByRole("button", { name: "Salvar" }).className;
    expect(enabled).toContain("pixel-raised");
    expect(enabled).toContain("not-disabled:active:pixel-pressed");

    const pressed = utilityBlock("pixel-pressed");
    expect(pressed).toContain("translate: 0 calc(2 * var(--px));");
    expect(pressed, "the raised foot is gone").not.toContain("0 calc(2 * var(--px)) 0 0 var(--border)");

    const disabled = screen.getByRole("button", { name: "Indisponível" });
    expect(disabled.className).toContain("disabled:bg-surface-sunken");
    expect(disabled.className).toContain("disabled:text-ink-muted");
    expect(disabled.className).not.toContain("opacity");

    await userEvent.setup().click(disabled);
    expect(onClick).not.toHaveBeenCalled();
    await userEvent.setup().click(screen.getByRole("button", { name: "Salvar" }));
    expect(onClick).toHaveBeenCalledTimes(1);
  });

  it("offers primary, outline and danger in Button and LinkButton", () => {
    render(
      <MemoryRouter>
        <Button variant="primary">B-primary</Button>
        <Button variant="outline">B-outline</Button>
        <Button variant="danger">B-danger</Button>
        <LinkButton to="/" variant="primary">
          L-primary
        </LinkButton>
        <LinkButton to="/" variant="outline">
          L-outline
        </LinkButton>
        <LinkButton to="/" variant="danger">
          L-danger
        </LinkButton>
      </MemoryRouter>,
    );
    const expected = { primary: "bg-action", outline: "bg-surface", danger: "bg-danger" };
    for (const [variant, fill] of Object.entries(expected)) {
      const button = screen.getByRole("button", { name: `B-${variant}` });
      const link = screen.getByRole("link", { name: `L-${variant}` });
      expect(button.classList.contains(fill), `Button ${variant}`).toBe(true);
      expect(link.classList.contains(fill), `LinkButton ${variant}`).toBe(true);
    }
  });
});
