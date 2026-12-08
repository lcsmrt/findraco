import { readFileSync } from "node:fs";
import path from "node:path";
import { render, screen } from "@testing-library/react";
import { useForm } from "react-hook-form";
import { describe, expect, it } from "vitest";
import { FormField } from "./FormField";
import { SelectField } from "./SelectField";
import { TimeField } from "./TimeField";

const css = readFileSync(path.resolve(__dirname, "../../index.css"), "utf-8");

type Values = { name: string; kind: string; slept: string };

function Harness() {
  const { control } = useForm<Values>({ defaultValues: { name: "", kind: "a", slept: "" } });
  return (
    <div className="pixel-panel">
      <FormField control={control} name="name" label="Nome" />
      <SelectField control={control} name="kind" label="Tipo" options={[{ value: "a", label: "Força" }]} />
      <TimeField control={control} name="slept" label="Dormiu às" />
    </div>
  );
}

describe("form fields", () => {
  it("use the light colour scheme and a pixel chevron on the select", () => {
    const { container } = render(<Harness />);

    // Inside a panel the page's dark scheme is switched off, so native glyphs are dark on parchment.
    const start = css.indexOf("@utility pixel-panel {");
    expect(css.slice(start, css.indexOf("\n}", start))).toContain("color-scheme: light;");
    for (const field of [screen.getByLabelText("Nome"), screen.getByLabelText("Tipo"), screen.getByLabelText("Dormiu às")]) {
      expect(field.classList.contains("scheme-light"), field.tagName).toBe(true);
    }

    expect((screen.getByLabelText("Dormiu às") as HTMLInputElement).type).toBe("time");

    const select = screen.getByLabelText("Tipo");
    expect(select.classList.contains("appearance-none")).toBe(true);
    // The chevron-down icon is the only svg, drawn next to the select.
    const icons = container.querySelectorAll("svg");
    expect(icons).toHaveLength(1);
    expect(select.parentElement?.contains(icons[0])).toBe(true);
    expect(icons[0].querySelectorAll("rect")).toHaveLength(6);
  });
});
