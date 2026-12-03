import type { ImportAction } from "@/api/dtos";

export type ImportCounts = {
  /** Rows that become new transactions. */
  toAdd: number;
  /** Rows that confirm a transaction the member already recorded. */
  toConfirm: number;
  /** Rows the commit leaves out: ignored or already in the plan. */
  toIgnore: number;
  canCommit: boolean;
};

export function importCounts(rows: { action: ImportAction }[]): ImportCounts {
  const toAdd = rows.filter(({ action }) => action === "IMPORT").length;
  const toConfirm = rows.filter(({ action }) => action === "LINK").length;
  return { toAdd, toConfirm, toIgnore: rows.length - toAdd - toConfirm, canCommit: toAdd + toConfirm > 0 };
}
