import type { DefaultValues } from "react-hook-form";
import { z } from "zod";
import type { ProfileDetailResponse, UpdateProfileRequest } from "@/api/dtos";
import { copy } from "@/copy/pt-BR";
import { parseDecimal } from "@/lib/numbers";

const MIN_KG = 30;
const MAX_KG = 300;

export const dataFormSchema = z
  .object({ birthDate: z.string(), sex: z.enum(["", "M", "F"]) })
  .refine((values) => values.birthDate !== "" || values.sex !== "", {
    message: copy.profile.data.empty,
    path: ["birthDate"],
  });

export type DataFormValues = z.input<typeof dataFormSchema>;

export function dataDefaults(profile: ProfileDetailResponse): DefaultValues<DataFormValues> {
  return { birthDate: profile.birthDate ?? "", sex: profile.sex ?? "" };
}

/** Only the filled fields travel: what is not sent does not change. */
export function dataBody(values: DataFormValues): UpdateProfileRequest["body"] {
  return {
    ...(values.birthDate !== "" && { birthDate: values.birthDate }),
    ...(values.sex !== "" && { sex: values.sex }),
  };
}

function inRange(text: string, min: number, max: number): boolean {
  const value = parseDecimal(text);
  return value >= min && value <= max;
}

export const weightFormSchema = z.object({
  kg: z.string().refine((text) => inRange(text, MIN_KG, MAX_KG), copy.profile.weight.invalid),
});

export type WeightFormValues = z.input<typeof weightFormSchema>;

export const EMPTY_WEIGHT_FORM: DefaultValues<WeightFormValues> = { kg: "" };

export function weightBody(values: WeightFormValues) {
  return { kg: parseDecimal(values.kg) };
}
