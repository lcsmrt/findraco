import type { ImportAction } from "@/api/dtos";

export type ImportCounts = {
  /** Rows the commit acts on: created or linked. */
  toImport: number;
  /** Rows the commit leaves out: ignored or already in the plan. */
  toIgnore: number;
  canCommit: boolean;
};

export function importCounts(rows: { action: ImportAction }[]): ImportCounts {
  const toImport = rows.filter(({ action }) => action === "IMPORT" || action === "LINK").length;
  return { toImport, toIgnore: rows.length - toImport, canCommit: toImport > 0 };
}
