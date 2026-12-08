import type { DefaultValues } from "react-hook-form";
import { z } from "zod";
import type { TodayResponse } from "@/api/dtos";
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

/**
 * What the form starts from. A recorded night opens with its own values; otherwise Acordou is today's
 * wake target and Dormiu the sleep time of the latest night, each empty when unknown. How the player
 * woke is told, never guessed, unless it was already told.
 */
export function nightFormDefaults(today: TodayResponse): DefaultValues<NightFormValues> {
  if (today.night) {
    return { night: "", slept: today.night.sleptAt, woke: today.night.wokeAt, wakeFeeling: today.night.wakeFeeling };
  }
  return { night: "", slept: today.lastSleptAt ?? "", woke: today.wakeTarget ?? "" };
}
