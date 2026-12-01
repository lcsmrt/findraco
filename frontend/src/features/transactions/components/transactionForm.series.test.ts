import { describe, expect, it } from "vitest";
import {
  Transaction,
  RecurrenceDefinitionResponse,
} from "@/api/dtos/transaction";
import {
  TransactionFormOutput,
  buildDefaultValues,
  lastInstallment,
  occurrenceParcel,
  seriesParcelsChanged,
  toSeriesCreatePayload,
  toSeriesEditPayload,
  transactionFormSchema,
} from "./transactionForm";

const baseValues: TransactionFormOutput = {
  type: "DEBIT",
  description: "Rent",
  amount: 100,
  category: null,
  date: new Date(2026, 6, 1),
  recurring: true,
  seriesEdit: false,
  requiresConfirmation: true,
  confirmed: false,
  attributionMode: "ME",
  splitMode: "EQUAL",
  participants: [],
  items: [],
};

const installmentTransaction: Transaction = {
  id: 55,
  permissions: { edit: true, delete: true },
  version: 0,
  seriesId: "series-abc",
  type: "DEBIT",
  amount: 100,
  description: "Rent (3/12)",
  startDate: "2026-07-01T00:00:00.000Z",
  endDate: "2026-07-01T00:00:00.000Z",
  splitMode: "EQUAL",
  participants: [],
  items: [],
  status: "ACTUAL", requiresConfirmation: false,
};

const installmentDefinition: RecurrenceDefinitionResponse = {
  id: 9,
  version: 6,
  seriesId: "series-abc",
  type: "DEBIT",
  amount: 100,
  description: "Rent",
  mode: "INSTALLMENT",
  parcelsNumber: 12,
  firstParcel: 3,
  startDate: "2026-05-01",
  splitMode: "EQUAL",
  participants: [],
  requiresConfirmation: false,
};

const recurringDefinition: RecurrenceDefinitionResponse = {
  id: 10,
  version: 0,
  seriesId: "series-xyz",
  type: "CREDIT",
  amount: 200,
  description: "Salary",
  mode: "RECURRING",
  interval: "MONTHLY",
  startDate: "2026-01-01",
  endDate: "2026-12-01",
  splitMode: "EQUAL",
  participants: [],
  requiresConfirmation: false,
};

describe("transactionFormSchema — recurring (create) validation", () => {
  it("rejects fewer than 2 installments", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurrenceMode: "INSTALLMENT",
      parcelsNumber: 1,
    });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(
        result.error.issues.find((i) => i.path[0] === "parcelsNumber")
          ?.message,
      ).toBe("transactions.form.enterAtLeast2Installments");
    }
  });

  it("accepts a valid installment configuration", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurrenceMode: "INSTALLMENT",
      parcelsNumber: 12,
    });

    expect(result.success).toBe(true);
  });

  it("rejects a current installment below 1", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurrenceMode: "INSTALLMENT",
      parcelsNumber: 12,
      currentParcel: 0,
    });

    expect(result.success).toBe(false);
    expect(result.error?.issues.map((i) => [i.path[0], i.message])).toEqual([
      ["currentParcel", "transactions.form.theCurrentInstallmentMustBe"],
    ]);
  });

  it("rejects a current installment beyond the total", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurrenceMode: "INSTALLMENT",
      parcelsNumber: 12,
      currentParcel: 13,
    });

    expect(result.success).toBe(false);
    expect(result.error?.issues.map((i) => [i.path[0], i.message])).toEqual([
      ["currentParcel", "transactions.form.theCurrentInstallmentCannotBe"],
    ]);
  });

  it("accepts the last installment as the current one", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurrenceMode: "INSTALLMENT",
      parcelsNumber: 12,
      currentParcel: 12,
    });

    expect(result.success).toBe(true);
  });

  it("accepts a recurring transaction with an empty end date (open-ended)", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurrenceMode: "RECURRING",
    });

    expect(result.success).toBe(true);
  });

  it("still rejects an installment missing its parcel count", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurrenceMode: "INSTALLMENT",
      parcelsNumber: undefined,
    });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(
        result.error.issues.find((i) => i.path[0] === "parcelsNumber")
          ?.message,
      ).toBe("transactions.form.enterAtLeast2Installments");
    }
  });

  it("rejects an end date before the start date", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurrenceMode: "RECURRING",
      endDate: new Date(2026, 5, 1),
    });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(
        result.error.issues.find((i) => i.path[0] === "endDate")?.message,
      ).toBe("transactions.form.theEndDateMustBe");
    }
  });

  it("rejects recurring=true without a chosen recurrence mode", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurrenceMode: undefined,
    });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(
        result.error.issues.find((i) => i.path[0] === "recurrenceMode")
          ?.message,
      ).toBe("transactions.form.selectInstallmentOrRecurring");
    }
  });
});

describe("transactionFormSchema — series edit validation", () => {
  it("rejects fewer than 2 installments regardless of the recurring flag", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurring: false,
      seriesEdit: true,
      recurrenceMode: "INSTALLMENT",
      parcelsNumber: 1,
    });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(
        result.error.issues.find((i) => i.path[0] === "parcelsNumber")
          ?.message,
      ).toBe("transactions.form.enterAtLeast2Installments");
    }
  });

  it("accepts an empty end date for a recurring series edit (open-ended)", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurring: false,
      seriesEdit: true,
      recurrenceMode: "RECURRING",
    });

    expect(result.success).toBe(true);
  });

  it("still rejects an installment series edit missing its parcel count", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurring: false,
      seriesEdit: true,
      recurrenceMode: "INSTALLMENT",
      parcelsNumber: undefined,
    });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(
        result.error.issues.find((i) => i.path[0] === "parcelsNumber")
          ?.message,
      ).toBe("transactions.form.enterAtLeast2Installments");
    }
  });

  it("rejects an end date before the start date on a recurring series edit", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurring: false,
      seriesEdit: true,
      recurrenceMode: "RECURRING",
      endDate: new Date(2026, 5, 1),
    });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(
        result.error.issues.find((i) => i.path[0] === "endDate")?.message,
      ).toBe("transactions.form.theEndDateMustBe");
    }
  });

  it("accepts a valid series edit even though recurring is false", () => {
    const result = transactionFormSchema.safeParse({
      ...baseValues,
      recurring: false,
      seriesEdit: true,
      recurrenceMode: "INSTALLMENT",
      parcelsNumber: 12,
    });

    expect(result.success).toBe(true);
  });
});

describe("buildDefaultValues — series edit mode", () => {
  it("maps an installment series into edit defaults, stripping the parcel suffix", () => {
    const defaults = buildDefaultValues(
      installmentTransaction,
      1,
      installmentDefinition,
    );

    expect(defaults.seriesEdit).toBe(true);
    expect(defaults.description).toBe("Rent");
    expect(defaults.recurrenceMode).toBe("INSTALLMENT");
    expect(defaults.parcelsNumber).toBe(12);
    expect(defaults.endDate).toBeUndefined();
    expect(defaults.items).toEqual([]);
  });

  it("maps a recurring series into edit defaults with a parsed end date", () => {
    const recurringTransaction: Transaction = {
      ...installmentTransaction,
      seriesId: "series-xyz",
      description: "Salary",
    };

    const defaults = buildDefaultValues(
      recurringTransaction,
      1,
      recurringDefinition,
    );

    expect(defaults.seriesEdit).toBe(true);
    expect(defaults.recurrenceMode).toBe("RECURRING");
    expect(defaults.parcelsNumber).toBeUndefined();
    expect(defaults.endDate).toEqual(new Date(2026, 11, 1));
  });
});

describe("toSeriesCreatePayload", () => {
  it("maps an installment recurrence into the series create body", () => {
    const body = toSeriesCreatePayload(
      {
        ...baseValues,
        recurrenceMode: "INSTALLMENT",
        parcelsNumber: 12,
        currentParcel: 3,
      },
      false,
      undefined,
    );

    expect(body).toEqual({
      type: "DEBIT",
      description: "Rent",
      amount: 100,
      categoryId: undefined,
      mode: "INSTALLMENT",
      startDate: "2026-07-01",
      parcelsNumber: 12,
      currentParcel: 3,
      interval: undefined,
      endDate: undefined,
      splitMode: undefined,
      participants: undefined,
      items: [],
      requiresConfirmation: true,
    });
  });

  it("omits currentParcel when it is 1 or unset", () => {
    const body = toSeriesCreatePayload(
      {
        ...baseValues,
        recurrenceMode: "INSTALLMENT",
        parcelsNumber: 12,
      },
      false,
      undefined,
    );

    expect(body.currentParcel).toBeUndefined();
  });

  it("maps a recurring recurrence into the series create body", () => {
    const body = toSeriesCreatePayload(
      {
        ...baseValues,
        recurrenceMode: "RECURRING",
        endDate: new Date(2026, 11, 1),
      },
      false,
      undefined,
    );

    expect(body).toEqual({
      type: "DEBIT",
      description: "Rent",
      amount: 100,
      categoryId: undefined,
      mode: "RECURRING",
      startDate: "2026-07-01",
      parcelsNumber: undefined,
      currentParcel: undefined,
      interval: "MONTHLY",
      endDate: "2026-12-01",
      splitMode: undefined,
      participants: undefined,
      items: [],
      requiresConfirmation: true,
    });
  });

  it("omits endDate for an open-ended recurring series (no end date)", () => {
    const body = toSeriesCreatePayload(
      {
        ...baseValues,
        recurrenceMode: "RECURRING",
        endDate: undefined,
      },
      false,
      undefined,
    );

    expect(body.endDate).toBeUndefined();
    expect(body.interval).toBe("MONTHLY");
  });
});

describe("toSeriesEditPayload", () => {
  it("maps series edit form values into the series edit request body", () => {
    const body = toSeriesEditPayload(
      {
        ...baseValues,
        seriesEdit: true,
        recurring: false,
        recurrenceMode: "INSTALLMENT",
        parcelsNumber: 10,
      },
      installmentTransaction,
      installmentDefinition,
      "ALL",
      false,
      undefined,
    );

    expect(body).toEqual({
      scope: "ALL",
      pivotOccurrenceId: 55,
      pivotDate: null,
      series: {
        type: "DEBIT",
        amount: 100,
        description: "Rent",
        categoryId: undefined,
        mode: "INSTALLMENT",
        startDate: "2026-05-01",
        parcelsNumber: 10,
        interval: undefined,
        endDate: undefined,
        splitMode: undefined,
        participants: undefined,
        items: [],
        requiresConfirmation: true,
      },
      version: 6,
    });
  });

  it("keeps the item quantities", () => {
    const occurrence: Transaction = {
      ...installmentTransaction,
      items: [{ id: 1, description: "Tv", amount: 30, quantity: 3 }],
    };
    const values = transactionFormSchema.parse(buildDefaultValues(occurrence, 1, installmentDefinition));

    const body = toSeriesEditPayload(values, occurrence, installmentDefinition, "ALL", false, undefined);

    expect(body.series.items).toEqual([
      { description: "Tv", amount: 30, categoryId: undefined, quantity: 3 },
    ]);
  });

  it("sends the flag the form shows and the Status only for an occurrence that requires confirmation", () => {
    const form = { ...baseValues, seriesEdit: true, recurring: false, requiresConfirmation: false, confirmed: true };
    const required = { ...installmentTransaction, requiresConfirmation: true, status: "ACTUAL" as const };

    const asked = toSeriesEditPayload(form, required, installmentDefinition, "THIS_ONE", false, undefined);
    const notAsked = toSeriesEditPayload(form, installmentTransaction, installmentDefinition, "THIS_ONE", false, undefined);

    expect(asked.series.requiresConfirmation).toBe(false);
    expect(asked.pivotConfirmed).toBe(true);
    expect(notAsked.pivotConfirmed).toBeUndefined();
  });

  it("uses the definition's start date, not the form's date field", () => {
    const body = toSeriesEditPayload(
      {
        ...baseValues,
        seriesEdit: true,
        recurring: false,
        recurrenceMode: "INSTALLMENT",
        parcelsNumber: 10,
        date: new Date(2099, 0, 1),
      },
      installmentTransaction,
      installmentDefinition,
      "THIS_ONE",
      false,
      undefined,
    );

    expect(body.series.startDate).toBe("2026-05-01");
    expect(body.scope).toBe("THIS_ONE");
  });

  it("omits endDate when a recurring series edit is left open-ended", () => {
    const recurringTransaction: Transaction = {
      ...installmentTransaction,
      seriesId: "series-xyz",
      description: "Salary",
    };

    const body = toSeriesEditPayload(
      {
        ...baseValues,
        seriesEdit: true,
        recurring: false,
        recurrenceMode: "RECURRING",
        endDate: undefined,
      },
      recurringTransaction,
      recurringDefinition,
      "ALL",
      false,
      undefined,
    );

    expect(body.series.endDate).toBeUndefined();
    expect(body.series.mode).toBe("RECURRING");
  });
});

describe("edit-mode reset — series edit", () => {
  it("stays in non-series shape while the recurrence definition is still loading", () => {
    const loadingDefaults = buildDefaultValues(installmentTransaction, 1, undefined);

    expect(loadingDefaults.seriesEdit).toBe(false);
    expect(loadingDefaults.recurrenceMode).toBeUndefined();
    expect(loadingDefaults.description).toBe("Rent (3/12)");
  });

  it("resets into series-edit shape once the recurrence definition arrives", () => {
    const loadingDefaults = buildDefaultValues(installmentTransaction, 1, undefined);
    const loadedDefaults = buildDefaultValues(
      installmentTransaction,
      1,
      installmentDefinition,
    );

    expect(loadedDefaults.seriesEdit).toBe(true);
    expect(loadedDefaults.recurrenceMode).toBe("INSTALLMENT");
    expect(loadedDefaults.parcelsNumber).toBe(12);
    expect(loadedDefaults.description).toBe("Rent");
    expect(loadedDefaults).not.toEqual(loadingDefaults);
  });
});

describe("seriesParcelsChanged — a new installment count applies to the whole series", () => {
  it("is false while the count matches the series definition", () => {
    expect(seriesParcelsChanged(installmentDefinition, 12)).toBe(false);
  });

  it("is true once the count differs from the series definition", () => {
    expect(seriesParcelsChanged(installmentDefinition, 10)).toBe(true);
  });

  it("is true when the count is cleared", () => {
    expect(seriesParcelsChanged(installmentDefinition, null)).toBe(true);
  });

  it("is false for a recurring series, which has no count", () => {
    expect(seriesParcelsChanged(recurringDefinition, undefined)).toBe(false);
  });

  it("is false while the definition is still loading", () => {
    expect(seriesParcelsChanged(undefined, 10)).toBe(false);
  });
});

describe("lastInstallment — the preview under the installment count (STD-07 AC 5)", () => {
  const july = new Date(2026, 6, 15);

  it("counts the months from the first installment", () => {
    expect(lastInstallment(july, 12, null)).toEqual({ number: 12, month: new Date(2027, 5, 15) });
  });

  it("counts the months left from a later current installment", () => {
    expect(lastInstallment(july, 12, 3)).toEqual({ number: 12, month: new Date(2027, 3, 15) });
  });

  it("is the current month when the current installment is the last one", () => {
    expect(lastInstallment(july, 2, 2)).toEqual({ number: 2, month: july });
  });

  it("shows nothing for a single installment", () => {
    expect(lastInstallment(july, 1, null)).toBeNull();
  });

  it("shows nothing while the count is empty", () => {
    expect(lastInstallment(july, null, null)).toBeNull();
  });

  it("shows nothing when the current installment is beyond the count or below 1", () => {
    expect(lastInstallment(july, 12, 13)).toBeNull();
    expect(lastInstallment(july, 12, 0)).toBeNull();
  });
});

describe("occurrenceParcel — the parcel of the occurrence being edited", () => {
  it("counts the months from the first generated parcel", () => {
    expect(occurrenceParcel(installmentDefinition, "2026-07-01T00:00:00.000Z")).toBe(5);
  });

  it("is the first parcel on the series' start month", () => {
    expect(occurrenceParcel(installmentDefinition, "2026-05-01")).toBe(3);
  });

  it("starts at 1 when the definition has no first parcel", () => {
    expect(
      occurrenceParcel({ startDate: "2026-11-30", firstParcel: undefined }, "2027-01-30"),
    ).toBe(3);
  });
});

describe("transactionForm series date", () => {
  const form = {
    ...baseValues,
    seriesEdit: true,
    recurring: false,
    recurrenceMode: "INSTALLMENT" as const,
    parcelsNumber: 12,
  };

  it("sends the pivot date only when it changed", () => {
    // The occurrence was opened on 2026-07-01.
    const unchanged = toSeriesEditPayload(form, installmentTransaction, installmentDefinition, "THIS_ONE", false, undefined);
    const sameDayLaterHour = toSeriesEditPayload(
      { ...form, date: new Date(2026, 6, 1, 15, 30) },
      installmentTransaction,
      installmentDefinition,
      "ALL",
      false,
      undefined,
    );
    const moved = toSeriesEditPayload(
      { ...form, date: new Date(2026, 6, 18) },
      installmentTransaction,
      installmentDefinition,
      "THIS_AND_FOLLOWING",
      false,
      undefined,
    );

    expect(unchanged.pivotDate).toBeNull();
    expect(sameDayLaterHour.pivotDate).toBeNull();
    expect(moved.pivotDate).toBe("2026-07-18");
  });

  it("opens a series edit with the occurrence's date and installment count to compare against", () => {
    const defaults = buildDefaultValues(installmentTransaction, 1, installmentDefinition);

    expect(defaults.original).toEqual({ date: new Date(2026, 6, 1), parcelsNumber: 12 });
    expect(buildDefaultValues(installmentTransaction, 1, undefined).original).toBeUndefined();
  });

  it("refuses a new date and a new installment count together, on the count", () => {
    const original = { date: new Date(2026, 6, 1), parcelsNumber: 12 };
    const both = transactionFormSchema.safeParse({ ...form, original, date: new Date(2026, 6, 18), parcelsNumber: 10 });
    const dateOnly = transactionFormSchema.safeParse({ ...form, original, date: new Date(2026, 6, 18) });
    const countOnly = transactionFormSchema.safeParse({ ...form, original, parcelsNumber: 10 });

    expect(both.success).toBe(false);
    if (!both.success) {
      expect(both.error.issues.map((issue) => [issue.path[0], issue.message])).toEqual([
        ["parcelsNumber", "transactions.form.dateAndInstallmentsInSeparateEdits"],
      ]);
    }
    expect(dateOnly.success).toBe(true);
    expect(countOnly.success).toBe(true);
  });

  it("lets the last occurrence move past the series' end date", () => {
    const recurring = {
      ...baseValues,
      seriesEdit: true,
      recurring: false,
      recurrenceMode: "RECURRING" as const,
      original: { date: new Date(2026, 5, 16), parcelsNumber: null },
      endDate: new Date(2026, 5, 16),
    };

    expect(transactionFormSchema.safeParse({ ...recurring, date: new Date(2026, 5, 18) }).success).toBe(true);
    // An end date before the opened occurrence is still refused.
    expect(transactionFormSchema.safeParse({ ...recurring, date: new Date(2026, 5, 18), endDate: new Date(2026, 5, 10) }).success).toBe(false);
  });
});

const groceries = { id: 7, version: 0, type: "DEBIT", description: "Groceries" } as const;

describe("buildDefaultValues", () => {
  it("loads the occurrence items on a series edit", () => {
    const occurrence: Transaction = {
      ...installmentTransaction,
      items: [
        { id: 1, description: "Milk", amount: 12.5, quantity: 1, category: groceries },
        { id: 2, description: "Bread", amount: 7, quantity: 1 },
      ],
    };

    const defaults = buildDefaultValues(occurrence, 1, installmentDefinition);

    expect(defaults.seriesEdit).toBe(true);
    expect(defaults.items).toEqual([
      { description: "Milk", amount: 12.5, category: groceries, quantity: 1 },
      { description: "Bread", amount: 7, category: null, quantity: 1 },
    ]);
  });
});

describe("toSeriesCreatePayload", () => {
  it("sends the items", () => {
    const body = toSeriesCreatePayload(
      {
        ...baseValues,
        recurrenceMode: "RECURRING",
        items: [
          { description: "Milk", amount: 12.5, category: groceries },
          { description: "Bread", amount: 7, category: null },
        ],
      },
      false,
      undefined,
    );

    expect(body.items).toEqual([
      { description: "Milk", amount: 12.5, categoryId: 7 },
      { description: "Bread", amount: 7, categoryId: undefined },
    ]);
  });

});

describe("toSeriesEditPayload", () => {
  it("sends the items", () => {
    const body = toSeriesEditPayload(
      { ...baseValues, seriesEdit: true, items: [{ description: "Milk", amount: 12.5, category: groceries }] },
      installmentTransaction,
      installmentDefinition,
      "ALL",
      false,
      undefined,
    );

    expect(body.series.items).toEqual([{ description: "Milk", amount: 12.5, categoryId: 7 }]);
  });
});
