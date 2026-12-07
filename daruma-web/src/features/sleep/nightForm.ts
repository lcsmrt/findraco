import type { DefaultValues } from "react-hook-form";
import { z } from "zod";
import { copy } from "@/copy/pt-BR";

const time = z.string().min(1, copy.sleep.validation.timeRequired).regex(/^\d{2}:\d{2}$/, copy.sleep.validation.timeInvalid);

export const nightFormSchema = z.object({
  night: z.string(),
  slept: time,
  woke: time,
  wakeFeeling: z
    .number({ required_error: copy.sleep.validation.wakeFeelingRequired, invalid_type_error: copy.sleep.validation.wakeFeelingRequired })
    .int()
    .min(1)
    .max(5),
});

/** What the fields hold while editing. */
export type NightFormValues = z.input<typeof nightFormSchema>;

/** The rating starts unpicked: "como acordou" is told, never guessed. */
export const EMPTY_NIGHT_FORM: DefaultValues<NightFormValues> = { night: "", slept: "", woke: "" };
