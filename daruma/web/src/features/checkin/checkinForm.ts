import type { DefaultValues } from "react-hook-form";
import { z } from "zod";
import type { CheckinResponse, StillQuestionResponse } from "@/api/dtos";
import { copy } from "@/copy/pt-BR";

const rating = z
  .number({
    required_error: copy.checkin.validation.ratingRequired,
    invalid_type_error: copy.checkin.validation.ratingRequired,
  })
  .int()
  .min(1)
  .max(7);

const answer = z.object({
  still: z.boolean({
    required_error: copy.checkin.validation.answerRequired,
    invalid_type_error: copy.checkin.validation.answerRequired,
  }),
});

export const checkinFormSchema = z.object({
  sleepQuality: rating,
  stress: rating,
  fatigue: rating,
  soreness: rating,
  /** One answer per "still?" question, in the order the API sent them. */
  answers: z.array(answer),
});

/** What the fields hold while editing. */
export type CheckinFormValues = z.input<typeof checkinFormSchema>;

/** Nothing is picked: a rating is told, never guessed, unless today's check-in already told it. */
export function checkinFormDefaults(
  questions: StillQuestionResponse[],
  recorded: CheckinResponse | null | undefined,
): DefaultValues<CheckinFormValues> {
  const answers = questions.map(() => ({}));
  if (!recorded) return { answers };
  const { sleepQuality, stress, fatigue, soreness } = recorded;
  return { sleepQuality, stress, fatigue, soreness, answers };
}
