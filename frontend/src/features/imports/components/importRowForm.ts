import type { Category, Contact, ImportAction, ImportDraftRow, PlanMember, TransactionKind, ChangeImportRowRequest } from "@/api/dtos";
import { isNeutralKind } from "@/components/transactions/utils/movementKind";
import { z } from "zod";

/** The actions a member may pick; an already imported row has none, it only reads. */
export const EDITABLE_ACTIONS = ["IMPORT", "LINK", "IGNORE"] as const satisfies ImportAction[];

export const importRowFormSchema = z
  .object({
    action: z.enum(EDITABLE_ACTIONS),
    linkTransactionId: z.number().nullable(),
    description: z
      .string()
      .trim()
      .min(1, "imports.importRowForm.descriptionRequired")
      .max(255, "imports.importRowForm.descriptionTooLong"),
    category: z.custom<Category>().nullable(),
    kind: z.custom<TransactionKind>().nullable(),
    /** `member:<userId>` or `contact:<id>`: one key per person the row is attributed to. */
    people: z.array(z.string()).min(1, "imports.importRowForm.peopleRequired"),
  })
  .superRefine((values, context) => {
    if (values.action === "LINK" && values.linkTransactionId === null) {
      context.addIssue({
        code: z.ZodIssueCode.custom,
        path: ["linkTransactionId"],
        message: "imports.importRowForm.linkRequired",
      });
    }
  });

export type ImportRowFormValues = z.input<typeof importRowFormSchema>;
export type ImportRowFormOutput = z.output<typeof importRowFormSchema>;

export type PersonOption = { key: string; label: string };

function personKey(person: { memberId: number | null; contactId: number | null }) {
  return person.contactId !== null ? `contact:${person.contactId}` : `member:${person.memberId}`;
}

/** What the sheet opens with: an action the row cannot take (already imported) falls back to import. */
export function toImportRowFormValues(row: ImportDraftRow): ImportRowFormValues {
  const action = row.action === "ALREADY_IMPORTED" ? "IMPORT" : row.action;
  return {
    action,
    linkTransactionId: row.linkTransactionId,
    description: row.description,
    category: row.category,
    kind: row.kind,
    people: row.people.map(personKey),
  };
}

/**
 * Who the row can be attributed to: the plan's members, the active contacts on an expense, and whoever
 * the row already names, so a former member the review proposed stays visible and can be unticked.
 */
export function personOptions(row: ImportDraftRow, members: PlanMember[], contacts: Contact[]): PersonOption[] {
  const options = new Map<string, string>();
  for (const member of members) options.set(`member:${member.userId}`, member.name);
  if (row.type === "DEBIT") {
    for (const contact of contacts) options.set(`contact:${contact.id}`, contact.name);
  }
  for (const person of row.people) options.set(personKey(person), person.name);
  return [...options].map(([key, label]) => ({ key, label }));
}

/** The whole editable state of the row: a neutral kind takes no category, and only a LINK carries a target. */
export function toImportRowBody(values: ImportRowFormOutput): ChangeImportRowRequest["body"] {
  return {
    action: values.action,
    description: values.description,
    categoryId: isNeutralKind(values.kind) ? null : (values.category?.id ?? null),
    kind: values.kind,
    people: values.people.map((key) => {
      const [kind, id] = key.split(":");
      return kind === "contact" ? { contactId: Number(id) } : { memberId: Number(id) };
    }),
    linkTransactionId: values.action === "LINK" ? values.linkTransactionId : null,
  };
}
