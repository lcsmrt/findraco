import { z } from "zod";

/** The word the player types before everything is erased; the API checks it too. */
export const DELETE_CONFIRMATION = "APAGAR";

export const deleteFormSchema = z.object({
  confirmation: z.string().refine((typed) => typed === DELETE_CONFIRMATION),
});

/** What the field holds while the player types. */
export type DeleteFormValues = z.input<typeof deleteFormSchema>;

export const EMPTY_DELETE_FORM: DeleteFormValues = { confirmation: "" };
