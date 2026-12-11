import { z } from "zod";
import { copy } from "@/copy/pt-BR";

const MAX_PAGES = 2000;

const time = z.string().min(1, copy.sleep.validation.timeRequired).regex(/^\d{2}:\d{2}$/, copy.sleep.validation.timeInvalid);

export const sleepQuestionSchema = z.object({ slept: time, woke: time });

export type SleepQuestionValues = z.input<typeof sleepQuestionSchema>;

/** The pages a reading question accepts: a whole number from 1 to 2000, the bound the API keeps. */
export const readingQuestionSchema = z.object({
  bookId: z.string(),
  pages: z.string().refine((pages) => /^\d+$/.test(pages) && Number(pages) >= 1 && Number(pages) <= MAX_PAGES, copy.home.questions.pagesRequired),
});

export type ReadingQuestionValues = z.input<typeof readingQuestionSchema>;
