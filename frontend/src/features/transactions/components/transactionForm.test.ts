import { describe, expect, it } from "vitest";
import { Transaction } from "@/api/dtos/transaction";
import {
  TransactionFormOutput,
  TransactionFormValues,
  buildDefaultValues,
  categoryAttribution,
  contactSplitRows,
  initialFormValues,
  itemsRemainderCents,
  ownerDefaultAttribution,
  participantsForMode,
  showsAttribution,
  splitRows,
  toInlineSavePayload,
  toPayload,
  transactionFormSchema,
} from "./transactionForm";
import type { PlanMember } from "@/api/dtos/plan";

const validValues: TransactionFormOutput = {
  type: "DEBIT",
  description: "Groceries",
  amount: 100,
  category: { id: 1, version: 0, type: "DEBIT", description: "Food", spendingLimit: null },
  date: new Date(2026, 6, 1),
  recurring: false,
  seriesEdit: false,
  requiresConfirmation: true,
  confirmed: false,
  attributionMode: "ME",
  splitMode: "EQUAL",
  participants: [],
  items: [],
};

const baseTransaction: Transaction = {
  id: 42,
  permissions: { edit: true, delete: true },
  version: 0,
  type: "DEBIT",
  amount: 150.5,
  description: "Rent",
  startDate: "2026-07-01T00:00:00.000Z",
  endDate: "2026-07-01T00:00:00.000Z",
  splitMode: "EQUAL",
  participants: [],
  items: [
    {
      id: 1,
      description: "Base rent",
      amount: 150.5,
      quantity: 1,
    },
  ],
  status: "ACTUAL", requiresConfirmation: false,
};

describe("transactionFormSchema — plain transaction validation", () => {
  it("accepts a fully valid transaction", () => {
    const result = transactionFormSchema.safeParse(validValues);
    expect(result.success).toBe(true);
  });

  it("rejects an empty description", () => {
    const result = transactionFormSchema.safeParse({
      ...validValues,
      description: "",
    });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(
        result.error.issues.find((i) => i.path[0] === "description")
          ?.message,
      ).toBe("transactions.form.descriptionIsRequired");
    }
  });

  it("rejects a zero amount", () => {
    const result = transactionFormSchema.safeParse({
      ...validValues,
      amount: 0,
    });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(
        result.error.issues.find((i) => i.path[0] === "amount")?.message,
      ).toBe("transactions.form.amountMustBePositive");
    }
  });

  it("rejects an empty amount (STD-06 AC 4)", () => {
    const result = transactionFormSchema.safeParse({ ...validValues, amount: null });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(result.error.issues.find((i) => i.path[0] === "amount")?.message).toBe(
        "transactions.form.amountMustBePositive",
      );
    }
  });

  it("rejects an item with an empty amount (STD-06 AC 4)", () => {
    const result = transactionFormSchema.safeParse({
      ...validValues,
      items: [{ description: "Snacks", amount: null }],
    });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(result.error.issues.find((i) => i.path.join(".") === "items.0.amount")?.message).toBe(
        "transactions.form.amountMustBePositive",
      );
    }
  });

  it("compares items with the total in cents, so float drift does not exceed it (STD-06 AC 4)", () => {
    const result = transactionFormSchema.safeParse({
      ...validValues,
      amount: 0.3,
      items: [
        { description: "Item 1", amount: 0.1 },
        { description: "Item 2", amount: 0.2 },
      ],
    });

    expect(result.success).toBe(true);
  });

  it("accepts EXACT shares that add up to the total in cents (STD-06 AC 4)", () => {
    const result = transactionFormSchema.safeParse({
      ...validValues,
      amount: 0.3,
      attributionMode: "SPLIT",
      splitMode: "EXACT",
      participants: [
        { memberId: 1, memberName: "Alice", shareAmount: 0.1 },
        { memberId: 2, memberName: "Bob", shareAmount: 0.2 },
      ],
    });

    expect(result.success).toBe(true);
  });

  it("rejects a missing date", () => {
    const withoutDate: Record<string, unknown> = { ...validValues };
    delete withoutDate.date;
    const result = transactionFormSchema.safeParse(withoutDate);

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(
        result.error.issues.find((i) => i.path[0] === "date")?.message,
      ).toBe("transactions.form.dateIsRequired");
    }
  });

  it("rejects items whose total exceeds the transaction amount", () => {
    const result = transactionFormSchema.safeParse({
      ...validValues,
      amount: 100,
      items: [
        { description: "Item 1", amount: 60 },
        { description: "Item 2", amount: 60 },
      ],
    });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(
        result.error.issues.find((i) => i.path[0] === "items")?.message,
      ).toBe("transactions.form.itemsCannotExceedTheTransaction");
    }
  });

  it("rejects EXACT split shares that don't add up to the total", () => {
    const result = transactionFormSchema.safeParse({
      ...validValues,
      amount: 100,
      attributionMode: "SPLIT",
      splitMode: "EXACT",
      participants: [
        { memberId: 1, memberName: "Alice", shareAmount: 30 },
        { memberId: 2, memberName: "Bob", shareAmount: 30 },
      ],
    });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(
        result.error.issues.find((i) => i.path[0] === "participants")
          ?.message,
      ).toBe("transactions.form.sharesMustAddUpTo");
    }
  });
});

describe("buildDefaultValues — plain transaction", () => {
  it("returns create-mode defaults when no transaction is given", () => {
    const defaults = buildDefaultValues(undefined, 7, undefined);

    expect(defaults.type).toBe("DEBIT");
    expect(defaults.description).toBe("");
    expect(defaults.amount).toBeNull();
    expect(defaults.category).toBeNull();
    expect(defaults.recurring).toBe(false);
    expect(defaults.seriesEdit).toBe(false);
    expect(defaults.attributionMode).toBe("ME");
    expect(defaults.splitMode).toBe("EQUAL");
    expect(defaults.participants).toEqual([]);
    expect(defaults.items).toEqual([]);
  });

  it("maps an existing transaction (non-series edit) into edit-mode defaults", () => {
    const defaults = buildDefaultValues(baseTransaction, 99, undefined);

    expect(defaults.description).toBe("Rent");
    expect(defaults.amount).toBe(150.5);
    expect(defaults.seriesEdit).toBe(false);
    expect(defaults.recurrenceMode).toBeUndefined();
    expect(defaults.attributionMode).toBe("ME");
    expect(defaults.participants).toEqual([]);
    expect(defaults.items).toEqual([
      { description: "Base rent", amount: 150.5, category: null, quantity: 1 },
    ]);
    expect(defaults.date).toEqual(new Date(2026, 6, 1));
  });
});

describe("buildDefaultValues — attribution of an existing transaction", () => {
  it("opens a transaction attributed to another member as Someone else", () => {
    const defaults = buildDefaultValues(
      { ...baseTransaction, participants: [{ id: 8, name: "Livia", shareAmount: 150.5 }] },
      99,
    );

    expect(defaults.attributionMode).toBe("SOMEONE");
    expect(defaults.participants).toEqual([{ memberId: 8, memberName: "Livia", shareAmount: 150.5 }]);
  });

  it("opens a transaction attributed only to the current user as Me", () => {
    const defaults = buildDefaultValues(
      { ...baseTransaction, participants: [{ id: 99, name: "Lucas", shareAmount: 150.5 }] },
      99,
    );

    expect(defaults.attributionMode).toBe("ME");
    expect(defaults.participants).toEqual([]);
  });

  it("opens an exact split with its mode and each member's share", () => {
    const defaults = buildDefaultValues(
      {
        ...baseTransaction,
        splitMode: "EXACT",
        participants: [
          { id: 99, name: "Lucas", shareAmount: 100 },
          { id: 8, name: "Livia", shareAmount: 50.5 },
        ],
      },
      99,
    );

    expect(defaults.attributionMode).toBe("SPLIT");
    expect(defaults.splitMode).toBe("EXACT");
    expect(defaults.participants).toEqual([
      { memberId: 99, memberName: "Lucas", shareAmount: 100 },
      { memberId: 8, memberName: "Livia", shareAmount: 50.5 },
    ]);
  });
});

describe("toPayload — plain transaction", () => {
  it("maps form values into the create/update request body", () => {
    const body = toPayload(validValues, false, undefined);

    expect(body).toEqual({
      type: "DEBIT",
      description: "Groceries",
      amount: 100,
      categoryId: 1,
      startDate: "2026-07-01",
      splitMode: undefined,
      participants: undefined,
      items: [],
    });
  });

  it("sends back the parcel count and end date of the transaction being edited", () => {
    const stored = { parcelsNumber: 3, endDate: "2026-07-31T00:00:00.000Z" };

    const body = toPayload(validValues, false, undefined, stored);

    expect(body.parcelsNumber).toBe(3);
    expect(body.endDate).toBe("2026-07-31");
  });

  it("sends no parcel count or end date when nothing is being edited", () => {
    const body = toPayload(validValues, false, undefined);

    expect(body.parcelsNumber).toBeUndefined();
    expect(body.endDate).toBeUndefined();
  });

  it("sends no attribution for Me while the current user is unknown", () => {
    const body = toPayload(validValues, true, undefined);

    expect(body.participants).toBeUndefined();
    expect(body.splitMode).toBeUndefined();
  });

  it("sends no attribution for Someone else before a member is picked", () => {
    const body = toPayload({ ...validValues, attributionMode: "SOMEONE", participants: [] }, true, 7);

    expect(body.participants).toBeUndefined();
    expect(body.splitMode).toBeUndefined();
  });

  it("sends the picked member at 100% for Someone else", () => {
    const body = toPayload(
      { ...validValues, attributionMode: "SOMEONE", participants: [{ memberId: 8, memberName: "Livia", shareAmount: null }] },
      true,
      7,
    );

    expect(body.participants).toEqual([{ memberId: 8 }]);
    expect(body.splitMode).toBe("EQUAL");
  });

  it("includes attribution when showAttribution is true", () => {
    const body = toPayload(validValues, true, 7);

    expect(body.participants).toEqual([{ memberId: 7 }]);
    expect(body.splitMode).toBe("EQUAL");
  });

  it("sends EXACT shares as the numbers the form holds (STD-06 AC 4)", () => {
    const body = toPayload(
      {
        ...validValues,
        attributionMode: "SPLIT",
        splitMode: "EXACT",
        participants: [
          { memberId: 1, memberName: "Alice", shareAmount: 30.25 },
          { memberId: 2, memberName: "Bob", shareAmount: 69.75 },
        ],
      },
      true,
      1,
    );

    expect(body.participants).toEqual([
      { memberId: 1, shareAmount: 30.25 },
      { memberId: 2, shareAmount: 69.75 },
    ]);
    expect(body.splitMode).toBe("EXACT");
  });

  it("maps items with converted amounts and category ids", () => {
    const body = toPayload(
      {
        ...validValues,
        items: [
          {
            description: "Snacks",
            amount: 25,
            category: { id: 5, version: 0, type: "DEBIT", description: "Food" },
          },
        ],
      },
      false,
      undefined,
    );

    expect(body.items).toEqual([
      { description: "Snacks", amount: 25, categoryId: 5 },
    ]);
  });
});

describe("edit-mode reset — plain transaction", () => {
  it("resets away from create-mode defaults once an existing transaction is provided", () => {
    const createDefaults = buildDefaultValues(undefined, 99, undefined);
    expect(createDefaults.description).toBe("");
    expect(createDefaults.amount).toBeNull();

    const editDefaults = buildDefaultValues(baseTransaction, 99, undefined);
    expect(editDefaults.description).toBe("Rent");
    expect(editDefaults.amount).toBe(150.5);
    expect(editDefaults).not.toEqual(createDefaults);
  });
});

describe("ownerDefaultAttribution — owned category default participant (CAT-17)", () => {
  const me: PlanMember = { userId: 1, name: "Lucas", email: "l@x.com", role: "OWNER" };
  const partner: PlanMember = { userId: 2, name: "Livia", email: "v@x.com", role: "EDITOR" };
  const members = [me, partner];

  it("sets another member who owns the category as the single 100% participant", () => {
    const attribution = ownerDefaultAttribution({
      category: { ownerId: 2 },
      members,
      currentUserId: 1,
      participantsTouched: false,
    });
    expect(attribution).toEqual({
      attributionMode: "SOMEONE",
      splitMode: "EQUAL",
      participants: [{ memberId: 2, memberName: "Livia", shareAmount: null }],
    });
    expect(
      toPayload({ ...validValues, ...attribution! }, true, 1).participants,
    ).toEqual([{ memberId: 2 }]);
  });

  it("attributes to the current user when they own the category", () => {
    const attribution = ownerDefaultAttribution({
      category: { ownerId: 1 },
      members,
      currentUserId: 1,
      participantsTouched: false,
    });
    expect(attribution).toEqual({ attributionMode: "ME", splitMode: "EQUAL", participants: [] });
    const splitBefore: TransactionFormOutput = { ...validValues, attributionMode: "SPLIT" };
    expect(toPayload({ ...splitBefore, ...attribution! }, true, 1).participants).toEqual([
      { memberId: 1 },
    ]);
  });

  it("is not applied after a manual participant edit", () => {
    expect(
      ownerDefaultAttribution({
        category: { ownerId: 2 },
        members,
        currentUserId: 1,
        participantsTouched: true,
      }),
    ).toBeNull();
  });

  it("has no owner attribution for an unowned category", () => {
    expect(
      ownerDefaultAttribution({
        category: { ownerId: null },
        members,
        currentUserId: 1,
        participantsTouched: false,
      }),
    ).toBeNull();
    expect(
      ownerDefaultAttribution({ category: null, members, currentUserId: 1, participantsTouched: false }),
    ).toBeNull();
  });

  it("is not applied when the owner is no longer a member of the plan", () => {
    expect(
      ownerDefaultAttribution({
        category: { ownerId: 3 },
        members,
        currentUserId: 1,
        participantsTouched: false,
      }),
    ).toBeNull();
  });
});

describe("categoryAttribution — participants follow the selected category (CAT-17, P3 AC 6)", () => {
  const me: PlanMember = { userId: 1, name: "Lucas", email: "l@x.com", role: "OWNER" };
  const partner: PlanMember = { userId: 2, name: "Livia", email: "v@x.com", role: "EDITOR" };
  const third: PlanMember = { userId: 4, name: "Rafa", email: "r@x.com", role: "EDITOR" };
  const members = [me, partner, third];
  function pick({ attributionMode, splitMode, participants }: TransactionFormValues) {
    return {
      attributionMode,
      splitMode,
      participants,
    };
  }
  const createDefaults = pick(buildDefaultValues(undefined, 1, undefined));

  /** Applies a category selection to the form's attribution like the drawer does. */
  function select(
    current: ReturnType<typeof pick>,
    ownerId: number | null | undefined,
    {
      mode = "create",
      defaults = createDefaults,
      participantsTouched = false,
    }: {
      mode?: "create" | "edit" | "duplicate";
      defaults?: ReturnType<typeof pick>;
      participantsTouched?: boolean;
    } = {},
  ) {
    return categoryAttribution({
      mode,
      defaults,
      category: ownerId === undefined ? null : { ownerId },
      members,
      currentUserId: 1,
      participantsTouched,
    }) ?? current;
  }

  const livia = {
    attributionMode: "SOMEONE",
    splitMode: "EQUAL",
    participants: [{ memberId: 2, memberName: "Livia", shareAmount: null }],
  };

  it("sets the owner of an owned category at 100%", () => {
    expect(select(createDefaults, 2)).toEqual(livia);
  });

  it("restores the default participants when an unowned category replaces an owned one", () => {
    const owned = select(createDefaults, 2);
    expect(select(owned, null)).toEqual({ attributionMode: "ME", splitMode: "EQUAL", participants: [] });
  });

  it("restores the default participants when the category is cleared", () => {
    expect(select(select(createDefaults, 2), undefined)).toEqual(createDefaults);
  });

  it("restores the default participants when the new category's owner is a former member", () => {
    expect(select(select(createDefaults, 2), 3)).toEqual(createDefaults);
  });

  it("switches to the new owner when another owned category is selected", () => {
    expect(select(select(createDefaults, 2), 4)).toEqual({
      attributionMode: "SOMEONE",
      splitMode: "EQUAL",
      participants: [{ memberId: 4, memberName: "Rafa", shareAmount: null }],
    });
  });

  it("restores the duplicated transaction's participants as the default when duplicating", () => {
    const duplicated: Transaction = {
      ...baseTransaction,
      participants: [{ id: 4, name: "Rafa", shareAmount: 150.5 }],
    };
    const defaults = pick(buildDefaultValues(duplicated, 1, undefined));
    const owned = select(defaults, 2, { mode: "duplicate", defaults });
    expect(owned).toEqual(livia);
    expect(select(owned, null, { mode: "duplicate", defaults })).toEqual({
      attributionMode: "SOMEONE",
      splitMode: "EQUAL",
      participants: [{ memberId: 4, memberName: "Rafa", shareAmount: 150.5 }],
    });
  });

  it("changes nothing after a manual participant edit", () => {
    const manual = {
      attributionMode: "SPLIT" as const,
      splitMode: "EQUAL" as const,
      participants: [
        { memberId: 1, memberName: "Lucas", shareAmount: null },
        { memberId: 4, memberName: "Rafa", shareAmount: null },
      ],
    };
    expect(select(manual, 2, { participantsTouched: true })).toBe(manual);
    expect(select(manual, null, { participantsTouched: true })).toBe(manual);
  });

  it("never changes the participants in edit mode", () => {
    const editing = pick(buildDefaultValues(baseTransaction, 1, undefined));
    expect(select(editing, 2, { mode: "edit", defaults: editing })).toBe(editing);
    expect(select(editing, null, { mode: "edit", defaults: createDefaults })).toBe(editing);
  });
});

describe("itemsRemainderCents — what the items leave of the total (STD-07 AC 3)", () => {
  it("is the total minus the items, in cents", () => {
    expect(itemsRemainderCents(100, [{ amount: 30.25 }, { amount: 19.75 }])).toBe(5000);
  });

  it("is negative when the items exceed the total", () => {
    expect(itemsRemainderCents(10, [{ amount: 20 }])).toBe(-1000);
  });

  it("counts empty amounts as nothing", () => {
    expect(itemsRemainderCents(null, [{ amount: 2.5 }, { amount: null }])).toBe(-250);
  });

  it("sums in cents, so float drift leaves no remainder", () => {
    expect(itemsRemainderCents(0.3, [{ amount: 0.1 }, { amount: 0.2 }])).toBe(0);
  });
});

describe("participantsForMode — the participants an attribution mode starts with", () => {
  const ana: PlanMember = { userId: 1, name: "Ana", email: "ana@example.com", role: "OWNER" };
  const bia: PlanMember = { userId: 2, name: "Bia", email: "bia@example.com", role: "EDITOR" };
  const caio: PlanMember = { userId: 3, name: "Caio", email: "caio@example.com", role: "EDITOR" };
  function asParticipant(member: PlanMember, shareAmount: number | null = null) {
    return {
      memberId: member.userId,
      memberName: member.name,
      shareAmount,
    };
  }

  it("clears the participants for Me", () => {
    expect(participantsForMode("ME", [asParticipant(bia)], [ana, bia], 1)).toEqual([]);
  });

  it("keeps the first other member for Someone else", () => {
    const participants = [asParticipant(ana), asParticipant(bia), asParticipant(caio)];

    expect(participantsForMode("SOMEONE", participants, [ana, bia, caio], 1)).toEqual([
      asParticipant(bia),
    ]);
  });

  it("splits between every member when fewer than two were chosen", () => {
    expect(participantsForMode("SPLIT", [asParticipant(bia)], [ana, bia], 1)).toEqual([
      asParticipant(ana),
      asParticipant(bia),
    ]);
  });

  it("keeps a split's participants and shares when two or more were chosen", () => {
    const participants = [asParticipant(ana, 30), asParticipant(caio, 70)];

    expect(participantsForMode("SPLIT", participants, [ana, bia, caio], 1)).toBe(participants);
  });
});

describe("participantsForMode", () => {
  const me: PlanMember = { userId: 1, name: "Ana", email: "ana@example.com", role: "OWNER" };
  const marina: PlanMember = { userId: 2, name: "Marina", email: "marina@example.com", role: "EDITOR" };
  const bruno: PlanMember = { userId: 3, name: "Bruno", email: "bruno@example.com", role: "EDITOR" };
  function asParticipant(member: PlanMember) {
    return { memberId: member.userId, memberName: member.name, shareAmount: null };
  }

  it("preselects the first other member for someone else", () => {
    const members = [me, marina, bruno];

    expect(participantsForMode("SOMEONE", [], members, 1)).toEqual([asParticipant(marina)]);
    // Only the current user chosen (coming from Dividir) leaves nobody else chosen.
    expect(participantsForMode("SOMEONE", [asParticipant(me)], members, 1)).toEqual([asParticipant(marina)]);
  });

  it("keeps an other member already chosen for someone else", () => {
    const members = [me, marina, bruno];

    expect(participantsForMode("SOMEONE", [asParticipant(me), asParticipant(bruno)], members, 1)).toEqual([
      asParticipant(bruno),
    ]);
  });
});

describe("transactionFormSchema", () => {
  it("someone else without a person is invalid with the choose-the-person message", () => {
    const result = transactionFormSchema.safeParse({
      ...validValues,
      attributionMode: "SOMEONE",
      participants: [],
    });

    expect(result.success).toBe(false);
    if (!result.success) {
      expect(result.error.issues.find((i) => i.path[0] === "participants")?.message).toBe(
        "transactions.form.choosePerson",
      );
    }
  });
});

describe("toInlineSavePayload — a table cell edit (STD-12 AC 1)", () => {
  const shared: Transaction = {
    id: 7,
    permissions: { edit: true, delete: true },
    version: 4,
    type: "CREDIT",
    amount: 300,
    description: "Dinner",
    category: { id: 3, version: 0, type: "CREDIT", description: "Food", spendingLimit: null },
    parcelsNumber: 3,
    startDate: "2026-05-10T00:00:00.000Z",
    endDate: "2026-05-10T00:00:00.000Z",
    splitMode: "EQUAL",
    participants: [
      { id: 1, name: "Ana", shareAmount: 150 },
      { id: 2, name: "Bia", shareAmount: 150 },
    ],
    items: [
      {
        id: 31,
        description: "Wine",
        amount: 80,
        quantity: 2,
        category: { id: 5, version: 0, type: "CREDIT", description: "Drinks", spendingLimit: null },
      },
      { id: 32, description: "Tip", amount: 20, quantity: 1 },
    ],
    status: "ACTUAL", requiresConfirmation: false,
  };
  const unchanged = {
    type: "CREDIT",
    description: "Dinner",
    amount: 300,
    categoryId: 3,
    startDate: "2026-05-10",
    // The PUT replaces these too: leaving them out would clear an installment's parcel count.
    parcelsNumber: 3,
    endDate: "2026-05-10",
    splitMode: "EQUAL",
    participants: [
      { memberId: 1, shareAmount: undefined },
      { memberId: 2, shareAmount: undefined },
    ],
    // The PUT replaces the items too: a cell edit sends them back unchanged, or they would be lost.
    items: [
      { description: "Wine", amount: 80, quantity: 2, categoryId: 5 },
      { description: "Tip", amount: 20, quantity: 1, categoryId: undefined },
    ],
    version: 4,
  };

  it("sends the transaction as it is, keyed by its id, when no field changes", () => {
    expect(toInlineSavePayload(shared, {})).toEqual({ params: { id: 7 }, body: unchanged });
  });

  it("sends each changed field in place of the stored one", () => {
    const change = {
      description: "Lunch",
      amount: 420,
      categoryId: 9,
      startDate: "2026-06-01",
      participants: [{ memberId: 2 }],
      splitMode: "EXACT" as const,
    };
    expect(toInlineSavePayload(shared, change).body).toEqual({ ...unchanged, ...change });
  });

  it("sends back the version it was read at, so a concurrent change is refused (BST-06 AC 9)", () => {
    expect(toInlineSavePayload(shared, { description: "Lunch" }).body.version).toBe(4);
  });

  it("sends no end date and no parcel count for a transaction that has none", () => {
    const plain = { ...shared, parcelsNumber: undefined, endDate: null } as unknown as Transaction;
    const { body } = toInlineSavePayload(plain, {});

    expect(body.parcelsNumber).toBeUndefined();
    expect(body.endDate).toBeUndefined();
  });

  it("sends no category for an uncategorised transaction", () => {
    const uncategorised: Transaction = { ...shared, category: undefined };
    expect(toInlineSavePayload(uncategorised, {}).body.categoryId).toBeUndefined();
  });

  it("keeps each participant's share of an exact split", () => {
    const exact: Transaction = {
      ...shared,
      splitMode: "EXACT",
      participants: [
        { id: 1, name: "Ana", shareAmount: 200 },
        { id: 2, name: "Bia", shareAmount: 100 },
      ],
    };
    expect(toInlineSavePayload(exact, { amount: 300 }).body.participants).toEqual([
      { memberId: 1, shareAmount: 200 },
      { memberId: 2, shareAmount: 100 },
    ]);
  });
});

describe("buildDefaultValues — confirmation", () => {
  it("starts a new series requiring confirmation and not confirmed", () => {
    const defaults = buildDefaultValues(undefined, 7, undefined);

    expect(defaults.requiresConfirmation).toBe(true);
    expect(defaults.confirmed).toBe(false);
  });

  it("presets Status to the occurrence's state: actual is Actual, forecast and pending are Forecast", () => {
    const required = { ...baseTransaction, requiresConfirmation: true };

    expect(buildDefaultValues({ ...required, status: "ACTUAL" }, 7).confirmed).toBe(true);
    expect(buildDefaultValues({ ...required, status: "FORECAST" }, 7).confirmed).toBe(false);
    expect(buildDefaultValues({ ...required, status: "PENDING" }, 7).confirmed).toBe(false);
  });
});

describe("splitRows — who the participants list shows", () => {
  const ana: PlanMember = { userId: 1, name: "Ana", email: "ana@example.com", role: "OWNER" };
  const bia: PlanMember = { userId: 2, name: "Bia", email: "bia@example.com", role: "EDITOR" };

  it("lists the members, then a participant who is no longer one, under their stored name", () => {
    const participants = [
      { memberId: 1, memberName: "Ana", shareAmount: null },
      { memberId: 9, memberName: "Caio", shareAmount: 60 },
    ];

    expect(splitRows([ana, bia], participants)).toEqual([
      { userId: 1, name: "Ana", isFormer: false },
      { userId: 2, name: "Bia", isFormer: false },
      { userId: 9, name: "Caio", isFormer: true },
    ]);
  });

  it("lists no former member the row does not carry", () => {
    expect(splitRows([ana], [])).toEqual([{ userId: 1, name: "Ana", isFormer: false }]);
  });
});

describe("showsAttribution — when the form lists who the row is split with", () => {
  const ana: PlanMember = { userId: 1, name: "Ana", email: "ana@example.com", role: "OWNER" };
  const bia: PlanMember = { userId: 2, name: "Bia", email: "bia@example.com", role: "EDITOR" };
  const withBia = { id: 2, name: "Bia", shareAmount: 50 };
  const withCaio = { id: 9, name: "Caio", shareAmount: 50 };
  const input = { canAttributeToOthers: true, currentUserId: 1 };

  it("shows it when the plan has more than one member", () => {
    expect(showsAttribution({ ...input, members: [ana, bia], participants: [] })).toBe(true);
  });

  it("hides it in a one-member plan on a row that is only the user's", () => {
    const own = { id: 1, name: "Ana", shareAmount: 100 };

    expect(showsAttribution({ ...input, members: [ana], participants: [] })).toBe(false);
    expect(showsAttribution({ ...input, members: [ana], participants: [own] })).toBe(false);
  });

  it("shows it in a one-member plan when the row has someone who left, so saving keeps them", () => {
    expect(showsAttribution({ ...input, members: [ana], participants: [withBia, withCaio] })).toBe(true);
  });

  it("hides it from a member who may not attribute to others", () => {
    expect(
      showsAttribution({ ...input, canAttributeToOthers: false, members: [ana, bia], participants: [withCaio] }),
    ).toBe(false);
  });
});

describe("transactionForm", () => {
  function withKind(kind: Transaction["kind"]): Transaction {
    return { ...baseTransaction, kind };
  }

  it("maps the movement kind both ways", () => {
    expect(buildDefaultValues(withKind("CARD_BILL_PAYMENT")).kind).toBe("CARD_BILL_PAYMENT");
    expect(buildDefaultValues(baseTransaction).kind).toBeNull();
    expect(buildDefaultValues().kind).toBeNull();

    expect(toPayload({ ...validValues, kind: "CARD_BILL_PAYMENT" }, false).kind).toBe("CARD_BILL_PAYMENT");
    expect(toPayload({ ...validValues, kind: "SAVINGS" }, false).kind).toBe("SAVINGS");
    // The PUT clears a kind it leaves out, so a normal row sends none.
    expect(toPayload(validValues, false).kind).toBeUndefined();
    expect(toPayload({ ...validValues, kind: null }, false).kind).toBeUndefined();
  });

  it("sends a neutral movement without category, items or anyone but the user", () => {
    const withExtras: TransactionFormOutput = {
      ...validValues,
      kind: "TRANSFER",
      attributionMode: "SPLIT",
      splitMode: "EXACT",
      participants: [
        { memberId: 1, memberName: "Ana", shareAmount: 40 },
        { memberId: 2, memberName: "Bia", shareAmount: 60 },
      ],
      items: [{ description: "Wine", amount: 20, category: null }],
    };

    expect(toPayload(withExtras, true, 1)).toMatchObject({
      kind: "TRANSFER",
      categoryId: undefined,
      participants: [{ memberId: 1 }],
      splitMode: "EQUAL",
      items: [],
    });
  });

  it("keeps the category and the attribution of a refund and sends no items", () => {
    const refund: TransactionFormOutput = {
      ...validValues,
      type: "CREDIT",
      kind: "REFUND",
      attributionMode: "SOMEONE",
      participants: [{ memberId: 2, memberName: "Bia", shareAmount: null }],
      items: [{ description: "Pizza", amount: 20, category: null }],
    };

    expect(toPayload(refund, true, 1)).toMatchObject({
      kind: "REFUND",
      categoryId: 1,
      participants: [{ memberId: 2 }],
      items: [],
    });
  });

  it("requires a category on a refund", () => {
    const result = transactionFormSchema.safeParse({
      ...validValues,
      type: "CREDIT",
      kind: "REFUND",
      category: null,
    });

    expect(result.success).toBe(false);
    expect(result.error?.issues.map((issue) => [issue.path[0], issue.message])).toEqual([
      ["category", "transactions.form.refundNeedsACategory"],
    ]);
    expect(
      transactionFormSchema.safeParse({ ...validValues, type: "CREDIT", kind: "REFUND" }).success,
    ).toBe(true);
  });

  it("does not hold a neutral movement to the attribution it hides", () => {
    const hidden = {
      ...validValues,
      category: null,
      attributionMode: "SOMEONE",
      participants: [],
    };

    expect(transactionFormSchema.safeParse({ ...hidden, kind: "SAVINGS" }).success).toBe(true);
    expect(transactionFormSchema.safeParse(hidden).success).toBe(false);
    expect(
      transactionFormSchema.safeParse({
        ...hidden,
        kind: "SAVINGS",
        attributionMode: "SPLIT",
        splitMode: "EXACT",
        participants: [{ memberId: 2, memberName: "Bia", shareAmount: 10 }],
      }).success,
    ).toBe(true);
  });

  it("sends the kind back on a table cell edit, so the edit does not clear it", () => {
    const body = toInlineSavePayload(withKind("SAVINGS"), { description: "Piggy bank" }).body;

    expect(body.kind).toBe("SAVINGS");
    expect(toInlineSavePayload(baseTransaction, { description: "Rent" }).body.kind).toBeUndefined();
  });
});

describe("transactionForm contacts", () => {
  const sharedWithMae: Transaction = {
    ...baseTransaction,
    splitMode: "EXACT",
    participants: [
      { id: 1, name: "Lucas", shareAmount: 30 },
      { id: null, name: "Mãe", contactId: 7, contactName: "Mãe", shareAmount: 70 },
    ],
    amount: 100,
    items: [],
  };

  it("round-trips a contact share", () => {
    const defaults = buildDefaultValues(sharedWithMae, 1);

    expect(defaults.attributionMode).toBe("SPLIT");
    expect(defaults.participants).toEqual([
      { memberId: 1, memberName: "Lucas", shareAmount: 30 },
      { contactId: 7, memberName: "Mãe", shareAmount: 70 },
    ]);

    const parsed = transactionFormSchema.parse(defaults);
    const body = toPayload(parsed, true, 1);

    expect(body.participants).toEqual([
      { memberId: 1, shareAmount: 30 },
      { contactId: 7, shareAmount: 70 },
    ]);
    expect(body.participants?.[1]).not.toHaveProperty("memberId");
  });

  it("reads a row shared with only a contact as a split, not as someone else", () => {
    const onlyMae: Transaction = {
      ...baseTransaction,
      participants: [{ id: null, name: "Mãe", contactId: 7, contactName: "Mãe", shareAmount: 150.5 }],
    };

    const defaults = buildDefaultValues(onlyMae, 1);

    expect(defaults.attributionMode).toBe("SPLIT");
    expect(toPayload(transactionFormSchema.parse(defaults), true, 1).participants).toEqual([{ contactId: 7 }]);
  });

  it("keeps a contact share when a table cell edits another field", () => {
    const { body } = toInlineSavePayload(sharedWithMae, { description: "Dinner" });

    expect(body.participants).toEqual([
      { memberId: 1, shareAmount: 30 },
      { contactId: 7, shareAmount: 70 },
    ]);
  });

  it("refuses a contact share on an income or a refund", () => {
    const withMae = [{ contactId: 7, memberName: "Mãe", shareAmount: null }];
    const split = { ...validValues, attributionMode: "SPLIT" as const, participants: withMae };

    expect(transactionFormSchema.safeParse(split).success).toBe(true);
    for (const patch of [{ type: "CREDIT" as const, category: null }, { kind: "REFUND" as const }]) {
      const result = transactionFormSchema.safeParse({ ...split, ...patch });
      expect(result.error?.issues.map((issue) => [issue.path[0], issue.message])).toContainEqual([
        "participants",
        "transactions.form.contactsOnExpensesOnly",
      ]);
    }
  });

  it("lists the active contacts, then an archived one the row carries", () => {
    const participants = [
      { memberId: 1, memberName: "Lucas", shareAmount: null },
      { contactId: 8, memberName: "Tio", shareAmount: null },
    ];

    expect(contactSplitRows([{ id: 7, name: "Mãe" }], participants)).toEqual([
      { contactId: 7, name: "Mãe", isArchived: false },
      { contactId: 8, name: "Tio", isArchived: true },
    ]);
    expect(contactSplitRows([{ id: 7, name: "Mãe" }], [])).toEqual([{ contactId: 7, name: "Mãe", isArchived: false }]);
  });

  it("lists no contact among the former members of a split", () => {
    const lucas: PlanMember = { userId: 1, name: "Lucas", email: "l@example.com", role: "OWNER" };

    expect(splitRows([lucas], [{ contactId: 7, memberName: "Mãe", shareAmount: null }])).toEqual([
      { userId: 1, name: "Lucas", isFormer: false },
    ]);
  });

  it("offers the split in a plan of one member only when it has a contact to split with", () => {
    const lucas: PlanMember = { userId: 1, name: "Lucas", email: "l@example.com", role: "OWNER" };
    const input = { canAttributeToOthers: true, members: [lucas], participants: [], currentUserId: 1 };

    expect(showsAttribution(input)).toBe(false);
    expect(showsAttribution({ ...input, hasContacts: true })).toBe(true);
  });

  it("never turns a contact into the person of 'someone else'", () => {
    const participants = [{ contactId: 7, memberName: "Mãe", shareAmount: null }];

    expect(participantsForMode("SOMEONE", participants, [], 1)).toEqual([]);
  });
});

describe("transactionForm contact payment", () => {
  const rows = [
    { participantId: 10, date: "2026-10-05", description: "Market", open: 200, checked: true, amount: 200 },
    { participantId: 11, date: "2026-11-10", description: "Dinner", open: 300, checked: false, amount: null },
  ];
  const payment: TransactionFormOutput = {
    ...validValues,
    type: "CREDIT",
    kind: "REPAYMENT",
    description: "Payment from Mãe",
    amount: 300,
    category: null,
    repaymentContact: { id: 7, name: "Mãe" },
    allocations: rows,
  };

  it("sends the contact and only the ticked allocations, with no category or items", () => {
    const body = toPayload(payment, false, 1);

    expect(body).toMatchObject({
      type: "CREDIT",
      kind: "REPAYMENT",
      amount: 300,
      contactId: 7,
      allocations: [{ participantId: 10, amount: 200 }],
      items: [],
    });
    expect(body.categoryId).toBeUndefined();
  });

  it("sends an empty allocation list when nothing is ticked, so the whole payment becomes credit", () => {
    const body = toPayload({ ...payment, allocations: rows.map((row) => ({ ...row, checked: false })) }, false, 1);

    expect(body.allocations).toEqual([]);
  });

  it("sends the member who received it when the user chose one", () => {
    const received = { ...payment, attributionMode: "SOMEONE" as const, participants: [{ memberId: 2, memberName: "Livia", shareAmount: null }] };

    expect(toPayload(received, true, 1).participants).toEqual([{ memberId: 2 }]);
  });

  it("asks for the paying contact and keeps each ticked amount within what is open", () => {
    function messages(values: unknown) {
      return transactionFormSchema.safeParse(values).error?.issues.map((issue) => [issue.path.join("."), issue.message]);
    }

    expect(transactionFormSchema.safeParse(payment).success).toBe(true);
    expect(messages({ ...payment, repaymentContact: null })).toContainEqual([
      "repaymentContact",
      "transactions.form.choosePayingContact",
    ]);
    expect(messages({ ...payment, allocations: [{ ...rows[0], amount: 250 }, rows[1]] })).toContainEqual([
      "allocations.0.amount",
      "transactions.form.allocationAboveOpen",
    ]);
    expect(messages({ ...payment, allocations: [{ ...rows[0], amount: null }, rows[1]] })).toContainEqual([
      "allocations.0.amount",
      "transactions.form.allocationNeedsAmount",
    ]);
  });

  it("refuses ticked amounts that add up to more than the payment, and accepts a payment that leaves credit", () => {
    const all = rows.map((row) => ({ ...row, checked: true, amount: row.open }));

    const over = transactionFormSchema.safeParse({ ...payment, amount: 400, allocations: all });
    const credit = transactionFormSchema.safeParse({ ...payment, amount: 700, allocations: all });

    expect(over.error?.issues.map((issue) => [issue.path.join("."), issue.message])).toContainEqual([
      "allocations",
      "transactions.form.allocationsAboveAmount",
    ]);
    expect(credit.success).toBe(true);
  });

  it("loads the contact of a stored payment and keeps its settled purchases on an inline edit", () => {
    const stored: Transaction = {
      ...baseTransaction,
      type: "CREDIT",
      kind: "REPAYMENT",
      amount: 300,
      participants: [{ id: 1, name: "Lucas", shareAmount: 300 }],
      repayment: {
        contactId: 7,
        contactName: "Mãe",
        allocations: [{ participantId: 10, transactionId: 3, amount: 200 }],
      },
    };

    expect(buildDefaultValues(stored, 1).repaymentContact).toEqual({ id: 7, name: "Mãe" });
    const { body } = toInlineSavePayload(stored, { description: "Pix" });
    expect(body).toMatchObject({ kind: "REPAYMENT", contactId: 7, allocations: [{ participantId: 10, amount: 200 }] });
  });

  it("opens a new row as a contact payment from the preset contact, and leaves an existing row alone", () => {
    const preset = { contact: { id: 7, name: "Mãe" }, description: "Payment from Mãe" };

    const created = initialFormValues("create", undefined, 1, undefined, preset);

    expect(created).toMatchObject({
      type: "CREDIT",
      kind: "REPAYMENT",
      description: "Payment from Mãe",
      repaymentContact: { id: 7, name: "Mãe" },
    });
    expect(initialFormValues("edit", baseTransaction, 1, undefined, preset).kind).toBeNull();
    expect(initialFormValues("create", undefined, 1, undefined, undefined).kind).toBeNull();
  });
});
