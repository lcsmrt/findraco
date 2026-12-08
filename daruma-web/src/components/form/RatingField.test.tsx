import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { useForm } from "react-hook-form";
import { describe, expect, it } from "vitest";
import { RatingField } from "./RatingField";

type Values = { feeling: number | undefined };

function Harness({ goodEnd }: { goodEnd: "min" | "max" }) {
  const { control } = useForm<Values>({ defaultValues: { feeling: undefined } });
  return <RatingField control={control} name="feeling" label="Como você acordou?" max={5} anchors={{ min: "péssimo", max: "ótimo" }} goodEnd={goodEnd} />;
}

describe("RatingField", () => {
  it("draws digits in the option role and colours the good end", () => {
    const { unmount } = render(<Harness goodEnd="max" />);
    expect(screen.getByText("3").classList.contains("text-option")).toBe(true);
    expect(screen.getByText("ótimo").classList.contains("text-good")).toBe(true);
    expect(screen.getByText("péssimo").classList.contains("text-good")).toBe(false);
    unmount();

    render(<Harness goodEnd="min" />);
    expect(screen.getByText("péssimo").classList.contains("text-good")).toBe(true);
    expect(screen.getByText("ótimo").classList.contains("text-good")).toBe(false);
  });

  it("renders the selected option pressed and checked", async () => {
    render(<Harness goodEnd="max" />);
    const radios = screen.getAllByRole("radio") as HTMLInputElement[];
    expect(radios.every((radio) => !radio.checked)).toBe(true);

    await userEvent.setup().click(screen.getByText("4"));

    const checked = radios.filter((radio) => radio.checked);
    expect(checked.map((radio) => radio.value)).toEqual(["4"]);
    const face = checked[0].nextElementSibling;
    expect(face?.className).toContain("peer-checked:pixel-pressed");
    expect(face?.className).toContain("peer-checked:bg-accent");
  });

  it("starts at the given minimum and keeps the digit as text when asked", async () => {
    function ZeroBased() {
      const { control, watch } = useForm<{ effort: string }>({ defaultValues: { effort: "" } });
      return (
        <>
          <RatingField control={control} name="effort" label="Esforço" min={0} max={10} asText anchors={{ min: "leve", max: "máximo" }} goodEnd="min" />
          <output>{`valor:${watch("effort")}`}</output>
        </>
      );
    }
    render(<ZeroBased />);
    const radios = screen.getAllByRole("radio") as HTMLInputElement[];
    expect(radios.map((radio) => radio.value)).toEqual(["0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10"]);

    await userEvent.setup().click(screen.getByRole("radio", { name: "0" }));

    expect(screen.getByText("valor:0")).toBeTruthy();
    expect(radios[0].checked).toBe(true);
  });
});
