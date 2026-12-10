import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { useForm } from "react-hook-form";
import { describe, expect, it } from "vitest";
import type { WorkoutFormValues } from "../utils/workoutForm";
import { SetRow } from "./SetRow";

function Harness({ equipment, baseKg }: { equipment: "BARRA_LIVRE" | "HALTER" | "CABO" | "PESO_CORPORAL"; baseKg?: number }) {
  const { control } = useForm<WorkoutFormValues>({
    defaultValues: {
      day: "",
      gym: "",
      routine: "",
      minutes: "",
      effort: "",
      exercises: [{ exercise: "X", name: "X", machineId: null, targetReps: 12, rows: [{ done: false, load: "", reps: "", unilateral: false }] }],
    },
  });
  return <SetRow control={control} base="exercises.0.rows.0" equipment={equipment} baseKg={baseKg} repsPlaceholder="12" onRemove={() => undefined} />;
}

describe("SetRow", () => {
  it("names the load unit by the equipment and adds por lado when unilateral", async () => {
    render(<Harness equipment="BARRA_LIVRE" />);
    expect(screen.getByLabelText("Carga (kg além da base)")).toBeTruthy();
    expect(screen.getByPlaceholderText("12")).toBeTruthy();
    await userEvent.click(screen.getByRole("button", { name: "Unilateral" }));
    expect(screen.getByLabelText("Carga (kg além da base, por lado)")).toBeTruthy();
    await userEvent.click(screen.getByRole("button", { name: "Feita" }));
    expect(screen.getByRole("button", { name: "Feita" }).getAttribute("aria-pressed")).toBe("true");
  });

  it("says kg por halter for a dumbbell", () => {
    render(<Harness equipment="HALTER" />);
    expect(screen.getByLabelText("Carga (kg por halter)")).toBeTruthy();
  });

  it("says how much base the typed load leaves out, since other screens show the total", () => {
    const { unmount } = render(<Harness equipment="BARRA_LIVRE" baseKg={20} />);
    expect(screen.getByLabelText("Carga (kg, sem os 20 kg da base)")).toBeTruthy();
    unmount();
    render(<Harness equipment="CABO" baseKg={0} />);
    expect(screen.getByLabelText("Carga (kg)")).toBeTruthy();
  });

  it("says peso do corpo for a bodyweight exercise", () => {
    render(<Harness equipment="PESO_CORPORAL" />);
    expect(screen.getByLabelText("Carga (kg além do peso do corpo)")).toBeTruthy();
  });
});
