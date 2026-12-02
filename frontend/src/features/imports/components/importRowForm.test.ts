import { describe, expect, it } from "vitest";
import type { ImportDraftRow } from "@/api/dtos";
import { importRowFormSchema, personOptions, toImportRowBody, toImportRowFormValues } from "./importRowForm";

const row: ImportDraftRow = {
  id: 1,
  position: 0,
  date: "2026-11-03",
  amount: -42.5,
  type: "DEBIT",
  sourceText: "Pix ENEL",
  action: "LINK",
  description: "Pix ENEL",
  category: { id: 4, version: 0, type: "DEBIT", description: "Energy" },
  kind: null,
  people: [
    { memberId: 7, contactId: null, name: "Ana" },
    { memberId: null, contactId: 3, name: "Rui" },
  ],
  linkTransactionId: 90,
  candidates: [{ id: 90, description: "Energy bill", date: "2026-11-02", category: null }],
  categorySuggested: false,
  peopleSuggested: false,
  touched: false,
};

describe("importRowForm", () => {
  it("sends the whole editable state of the row, members and contacts apart", () => {
    const values = importRowFormSchema.parse(toImportRowFormValues(row));

    expect(toImportRowBody(values)).toEqual({
      action: "LINK",
      description: "Pix ENEL",
      categoryId: 4,
      kind: null,
      people: [{ memberId: 7 }, { contactId: 3 }],
      linkTransactionId: 90,
    });
  });

  it("refuses a link without a chosen transaction", () => {
    const result = importRowFormSchema.safeParse({ ...toImportRowFormValues(row), linkTransactionId: null });

    expect(result.success).toBe(false);
    expect(result.error?.issues[0]).toMatchObject({
      path: ["linkTransactionId"],
      message: "imports.importRowForm.linkRequired",
    });
  });

  it("refuses a blank description and a row with nobody attributed", () => {
    const result = importRowFormSchema.safeParse({ ...toImportRowFormValues(row), description: "  ", people: [] });

    expect(result.error?.issues.map((issue) => issue.message)).toEqual([
      "imports.importRowForm.descriptionRequired",
      "imports.importRowForm.peopleRequired",
    ]);
  });

  it("drops the category of a neutral kind and the target of a row that is not a link", () => {
    const values = importRowFormSchema.parse({ ...toImportRowFormValues(row), kind: "TRANSFER", action: "IMPORT" });

    expect(toImportRowBody(values)).toMatchObject({ categoryId: null, kind: "TRANSFER", linkTransactionId: null });
  });

  it("offers the members, the contacts of an expense and whoever the row already names", () => {
    const members = [{ userId: 7, name: "Ana", email: "a@x", role: "OWNER" as const }];
    const contact = { id: 3, name: "Rui", archived: false, owed: 0, credit: 0, version: 0 };
    const former = { memberId: 9, contactId: null, name: "Bia (former)" };

    expect(personOptions({ ...row, people: [former] }, members, [contact])).toEqual([
      { key: "member:7", label: "Ana" },
      { key: "contact:3", label: "Rui" },
      { key: "member:9", label: "Bia (former)" },
    ]);
    expect(personOptions({ ...row, type: "CREDIT", people: [] }, members, [contact])).toEqual([
      { key: "member:7", label: "Ana" },
    ]);
  });
});
