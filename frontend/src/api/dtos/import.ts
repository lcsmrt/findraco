import type { Category } from "./category";
import type { TransactionKind, TransactionType } from "./transaction";

/** What a review row will do at the commit. `ALREADY_IMPORTED` is fixed by the server. */
export type ImportAction = "IMPORT" | "LINK" | "IGNORE" | "ALREADY_IMPORTED";

/** Someone a review row is attributed to: a member or a contact, never both. */
export type ImportPerson = {
  memberId: number | null;
  contactId: number | null;
  name: string;
};

/** A transaction a review row could be linked to. */
export type ImportLinkCandidate = {
  id: number;
  description: string;
  date: string;
  category: Category | null;
};

/** `amount` is signed as the bank wrote it; `candidates` are the transactions the row could link to now. */
export type ImportDraftRow = {
  id: number;
  position: number;
  date: string;
  amount: number;
  type: TransactionType;
  sourceText: string;
  action: ImportAction;
  description: string;
  category: Category | null;
  kind: TransactionKind | null;
  people: ImportPerson[];
  linkTransactionId: number | null;
  candidates: ImportLinkCandidate[];
  categorySuggested: boolean;
  peopleSuggested: boolean;
  touched: boolean;
};

/** A member's review in progress; `touchedCount` is how many rows they already changed. */
export type ImportDraft = {
  fileName: string;
  createdAt: string;
  updatedAt: string;
  touchedCount: number;
  rows: ImportDraftRow[];
};

export type OpenImportDraftRequest = {
  file: File;
};

/** The whole editable state of a row: an absent category or kind means none. */
export type ChangeImportRowRequest = {
  params: { rowId: number };
  body: {
    action: ImportAction;
    description: string;
    categoryId: number | null;
    kind: TransactionKind | null;
    /** Between 1 and 50; each holds exactly one of `memberId` and `contactId`. */
    people: { memberId?: number; contactId?: number }[];
    linkTransactionId: number | null;
  };
};

/** What a commit did: rows created, existing ones linked, and rows left out. */
export type ImportCommitResponse = {
  created: number;
  linked: number;
  ignored: number;
};

/** A past import; `undoneAt` is set once it was undone. */
export type ImportBatch = {
  id: number;
  fileName: string;
  importedAt: string;
  importedBy: { id: number; name: string } | null;
  created: number;
  linked: number;
  ignored: number;
  undoneAt: string | null;
};

export type UndoImportRequest = {
  params: { batchId: number };
};
