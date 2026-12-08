import { z } from "zod";
import { copy } from "@/copy/pt-BR";
import { parseKg } from "./workoutForm";

const validation = copy.training.form.validation;

export const machineFormSchema = z.object({
  name: z.string().trim().min(1, validation.machineName).max(60, validation.machineName),
  baseKg: z.string().refine((text) => {
    const kg = parseKg(text);
    return Number.isFinite(kg) && kg >= 0 && kg <= 500;
  }, validation.machineBase),
});

/** What the fields hold while editing; the base weight is typed with a comma or a point. */
export type MachineFormValues = z.input<typeof machineFormSchema>;
