import { readFileSync } from "node:fs";
import path from "node:path";
import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { Panel } from "./Panel";

const css = readFileSync(path.resolve(__dirname, "../../index.css"), "utf-8");

describe("Panel", () => {
  it("draws the default, danger and success insets", () => {
    render(
      <>
        <Panel title="Padrão">a</Panel>
        <Panel title="Falha" tone="danger">
          b
        </Panel>
        <Panel title="Pronto" tone="success">
          c
        </Panel>
      </>,
    );

    // The utility draws its inset from --panel-inset, gold when nothing sets it.
    const start = css.indexOf("@utility pixel-panel {");
    expect(css.slice(start, css.indexOf("\n}", start))).toContain("inset 0 0 0 var(--px) var(--panel-inset, var(--accent))");

    expect(screen.getByRole("region", { name: "Padrão" }).className).not.toContain("--panel-inset");
    expect(screen.getByRole("region", { name: "Falha" }).className).toContain("[--panel-inset:var(--danger)]");
    expect(screen.getByRole("region", { name: "Pronto" }).className).toContain("[--panel-inset:var(--good)]");
  });
});
