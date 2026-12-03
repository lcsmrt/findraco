import type {
  Category,
  ChangeImportRowRequest,
  Contact,
  ImportAction,
  ImportDraftRow,
  ImportLinkCandidate,
  PlanMember,
  TransactionKind,
} from "@/api/dtos";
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
export function personOptions(
  row: ImportDraftRow,
  members: PlanMember[],
  contacts: Contact[],
  kind: TransactionKind | null,
): PersonOption[] {
  const options = new Map<string, string>();
  for (const member of members) options.set(`member:${member.userId}`, member.name);
  // A contact takes a share of a plain expense only: a row with a kind (card bill, transfer...) has none to give.
  const takesContacts = row.type === "DEBIT" && kind === null;
  if (takesContacts) {
    for (const contact of contacts) options.set(`contact:${contact.id}`, contact.name);
  }
  for (const person of row.people) {
    if (takesContacts || person.contactId === null) options.set(personKey(person), person.name);
  }
  return [...options].map(([key, label]) => ({ key, label }));
}

/** The people left once contacts are dropped; when only contacts were chosen, the first member takes the row. */
export function withoutContacts(people: string[], options: PersonOption[]): string[] {
  const members = people.filter((key) => key.startsWith("member:"));
  if (members.length > 0) return members;
  const first = options.find((option) => option.key.startsWith("member:"));
  return first ? [first.key] : [];
}

/**
 * The whole editable state of the row: a neutral kind takes no category, a row with a kind takes no contact, and
 * only a LINK carries a target.
 */
export function toImportRowBody(values: ImportRowFormOutput): ChangeImportRowRequest["body"] {
  return {
    action: values.action,
    description: values.description,
    categoryId: isNeutralKind(values.kind) ? null : (values.category?.id ?? null),
    kind: values.kind,
    people: values.people
      .filter((key) => values.kind === null || key.startsWith("member:"))
      .map((key) => {
        const [kind, id] = key.split(":");
        return kind === "contact" ? { contactId: Number(id) } : { memberId: Number(id) };
      }),
    linkTransactionId: values.action === "LINK" ? values.linkTransactionId : null,
  };
}

/** The row as it stands with another action, for a choice that edits nothing else (link, ignore). */
export function toKeptBody(
  row: ImportDraftRow,
  action: ImportAction,
  linkTransactionId: number | null,
): ChangeImportRowRequest["body"] {
  return {
    action,
    description: row.description,
    categoryId: row.category?.id ?? null,
    kind: row.kind,
    people: row.people.map((person) =>
      person.contactId !== null ? { contactId: person.contactId } : { memberId: person.memberId ?? undefined },
    ),
    linkTransactionId,
  };
}

/** Every recorded transaction the row may confirm: the one it has, then its candidates and its near matches. */
export function linkChoices(row: ImportDraftRow): ImportLinkCandidate[] {
  const choices = new Map<number, ImportLinkCandidate>();
  for (const choice of [row.linked, ...row.candidates, ...row.nearMatches]) {
    if (choice && !choices.has(choice.id)) choices.set(choice.id, choice);
  }
  return [...choices.values()];
}
