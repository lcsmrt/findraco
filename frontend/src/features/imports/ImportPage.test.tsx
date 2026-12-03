import type {
  Category,
  ImportBatch,
  ImportDraft,
  ImportDraftRow,
  ImportLinkCandidate,
  Plan,
  PlanMember,
} from "@/api/dtos";
import { categoryHandlers } from "@/api/services/category.handlers";
import { contactHandlers } from "@/api/services/contact.handlers";
import { importHandlers } from "@/api/services/import.handlers";
import { planHandlers } from "@/api/services/plan.handlers";
import type { PlanContextValue } from "@/app/providers/usePlanContext";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { cleanup, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { Toaster } from "sonner";
import { afterEach, describe, expect, it, vi } from "vitest";
import { ImportPage } from "./ImportPage";

const PLAN_ID = 5;
const ana: PlanMember = { userId: 1, name: "Ana", email: "ana@example.com", role: "OWNER" };
const energy: Category = { id: 4, version: 0, type: "DEBIT", description: "Energy" };

const plan: Plan = {
  id: PLAN_ID,
  name: "Home",
  isDefault: true,
  myRole: "OWNER",
  permissions: { createTransactions: true, attributeToOthers: true, manageCategories: true, managePlan: true },
};
const planContext: PlanContextValue = {
  activePlanId: PLAN_ID,
  setActivePlanId: vi.fn(),
  activePlan: plan,
  plans: [plan],
  isLoading: false,
};

function row(id: number, overrides: Partial<ImportDraftRow> = {}): ImportDraftRow {
  return {
    id,
    position: id,
    date: "2026-11-03",
    amount: -42.5,
    type: "DEBIT",
    sourceText: "Pix ENEL",
    action: "IMPORT",
    description: "Pix ENEL",
    category: null,
    kind: null,
    people: [{ memberId: 1, contactId: null, name: "Ana" }],
    linkTransactionId: null,
    linked: null,
    candidates: [],
    nearMatches: [],
    categorySuggested: false,
    peopleSuggested: false,
    touched: false,
    ...overrides,
  };
}

function recorded(overrides: Partial<ImportLinkCandidate> = {}): ImportLinkCandidate {
  return {
    id: 90,
    description: "Táxi",
    date: "2026-11-03",
    category: energy,
    status: "ACTUAL",
    people: [{ memberId: 1, contactId: null, name: "Ana" }],
    ...overrides,
  };
}

function matchedRow(overrides: Partial<ImportDraftRow> = {}): ImportDraftRow {
  const taxi = recorded();
  return row(1, {
    action: "LINK",
    description: "Pix UBER BR",
    sourceText: "Pix UBER BR",
    linkTransactionId: 90,
    linked: taxi,
    candidates: [taxi, recorded({ id: 91, description: "Táxi da volta", date: "2026-11-04" })],
    nearMatches: [recorded({ id: 77, description: "Pagamento de Michael", date: "2026-11-29" })],
    ...overrides,
  });
}

function draftOf(rows: ImportDraftRow[], touchedCount = 0): ImportDraft {
  return {
    fileName: "nubank.csv",
    createdAt: "2026-11-04T10:00:00Z",
    updatedAt: "2026-11-04T10:00:00Z",
    touchedCount,
    rows,
  };
}

const batch: ImportBatch = {
  id: 3,
  fileName: "nubank-october.csv",
  importedAt: "2026-10-04T10:00:00Z",
  importedBy: { id: 1, name: "Ana" },
  created: 4,
  linked: 1,
  ignored: 2,
  undoneAt: null,
};

function pageOf(batches: ImportBatch[]) {
  return { content: batches, page: 0, size: 20, totalElements: batches.length, totalPages: 1, last: true };
}

function renderPage(...handlers: Parameters<typeof server.use>) {
  server.use(
    planHandlers.members([ana]),
    contactHandlers.list([]),
    categoryHandlers.list({ content: [energy], page: 0, size: 1000, totalElements: 1, totalPages: 1, last: true }),
    ...handlers,
  );
  renderWithProviders(
    <>
      <ImportPage />
      {/* The real Toaster shows the outcome the member reads. */}
      <Toaster />
    </>,
    { plan: planContext, route: "/import" },
  );
}

function statementFile() {
  return new File(["date,amount\n"], "nubank.csv", { type: "text/csv" });
}

afterEach(cleanup);

describe("ImportPage", () => {
  it("shows the review after the upload", async () => {
    const user = userEvent.setup();
    const requests = recordRequests();
    renderPage(
      importHandlers.noDraft(),
      importHandlers.list(pageOf([])),
      importHandlers.open(draftOf([row(1, { description: "Mercado" }), row(2, { description: "Padaria" })])),
    );

    await user.upload(await screen.findByLabelText("Statement file"), statementFile());

    expect(await screen.findByText("Mercado")).toBeTruthy();
    expect(screen.getByText("Padaria")).toBeTruthy();
    expect(screen.getByRole<HTMLButtonElement>("button", { name: "Add 2 · confirm 0" }).disabled).toBe(false);
    // The upload only reads the file into a draft: no transaction route is called.
    expect(requests.map((request) => `${request.method} ${new URL(request.url).pathname}`)).not.toContainEqual(
      expect.stringContaining("/transaction"),
    );
    expect(requests.some((request) => request.method === "POST" && request.url.endsWith("/imports/draft"))).toBe(true);
  });

  it("shows a matched row as the recorded transaction", async () => {
    const user = userEvent.setup();
    const matched = row(1, {
      action: "LINK",
      sourceText: "Pix UBER BR",
      description: "Pix UBER BR",
      linkTransactionId: 90,
      linked: recorded({ date: "2026-11-05" }),
      candidates: [recorded({ date: "2026-11-05" })],
    });
    renderPage(importHandlers.draft(draftOf([matched])), importHandlers.list(pageOf([])));

    await user.click(await screen.findByRole("button", { name: "Continue review" }));

    const card = await screen.findByRole("button", { name: /Táxi/ });
    expect(card.textContent).toContain("Already recorded");
    expect(card.textContent).toContain("Energy");
    expect(card.textContent).toContain("Ana");
    // The card shows the recorded date (05/11); the bank row's date (03/11) only appears as where it moves to.
    expect(card.textContent).toContain("05/11/2026 · Energy");
    expect(card.textContent).toContain("Date moves to 03/11/2026");
    // The bank text stays, below the member's own transaction.
    expect(card.textContent).toContain("Pix UBER BR");
    expect(card.textContent?.indexOf("Táxi")).toBeLessThan(card.textContent?.indexOf("Pix UBER BR") ?? -1);
  });

  it("says what a match changes", async () => {
    const user = userEvent.setup();
    const moved = row(1, {
      action: "LINK",
      date: "2026-11-13",
      description: "Pix UBER BR",
      linkTransactionId: 90,
      linked: recorded({ date: "2026-11-12", status: "FORECAST" }),
    });
    const untouched = row(2, {
      action: "LINK",
      date: "2026-11-03",
      description: "Pix MERCADO",
      linkTransactionId: 91,
      linked: recorded({ id: 91, description: "Mercado", date: "2026-11-03", status: "ACTUAL" }),
    });
    renderPage(importHandlers.draft(draftOf([moved, untouched])), importHandlers.list(pageOf([])));

    await user.click(await screen.findByRole("button", { name: "Continue review" }));

    const changed = await screen.findByRole("button", { name: /Táxi/ });
    expect(changed.textContent).toContain("Date moves to 13/11/2026");
    expect(changed.textContent).toContain("Forecast → confirmed");
    const same = screen.getByRole("button", { name: /Mercado/ });
    expect(same.textContent).not.toContain("Date moves");
    expect(same.textContent).not.toContain("→ confirmed");
  });

  it("shows a new row as the transaction it creates", async () => {
    const user = userEvent.setup();
    const bill = row(1, {
      description: "Pagamento de fatura",
      kind: "CARD_BILL_PAYMENT",
      peopleSuggested: true,
    });
    const unknown = row(2, { description: "Pix DESCONHECIDO" });
    const known = row(3, { description: "Enel", category: energy, categorySuggested: true, touched: true });
    renderPage(importHandlers.draft(draftOf([bill, unknown, known])), importHandlers.list(pageOf([])));

    await user.click(await screen.findByRole("button", { name: "Continue review" }));

    const billCard = await screen.findByRole("button", { name: /Pagamento de fatura/ });
    expect(billCard.textContent).toContain("New");
    expect(billCard.textContent).toContain("Card bill (suggested)");
    expect(billCard.textContent).toContain("Ana (suggested)");
    expect(billCard.textContent).not.toContain("No category");
    const unknownCard = screen.getByRole("button", { name: /Pix DESCONHECIDO/ });
    expect(unknownCard.textContent).toContain("New");
    expect(unknownCard.textContent).toContain("No category · tap to complete");
    const knownCard = screen.getByRole("button", { name: /Enel/ });
    expect(knownCard.textContent).toContain("Energy (suggested)");
    expect(knownCard.textContent).not.toContain("No category");
  });

  it("links a near match when the member confirms it", async () => {
    const user = userEvent.setup();
    const requests = recordRequests();
    const near = recorded({ id: 77, description: "Pagamento de Michael", date: "2026-11-29" });
    const open = row(1, { description: "Pix Michael", date: "2026-11-14", nearMatches: [near] });
    const linked = row(1, {
      description: "Pix Michael",
      date: "2026-11-14",
      action: "LINK",
      linkTransactionId: 77,
      linked: near,
      nearMatches: [near],
      touched: true,
    });
    renderPage(
      importHandlers.draft(draftOf([open])),
      importHandlers.list(pageOf([])),
      importHandlers.changeRow(linked),
    );

    await user.click(await screen.findByRole("button", { name: "Continue review" }));
    expect(await screen.findByText("Similar to Pagamento de Michael (29/11/2026)")).toBeTruthy();
    // Offering is not linking: nothing was sent yet.
    expect(requests.some((request) => request.method === "PATCH")).toBe(false);
    server.use(importHandlers.draft(draftOf([linked], 1)));
    await user.click(screen.getByRole("button", { name: "That's it" }));

    const card = await screen.findByRole("button", { name: /Pagamento de Michael/ });
    expect(card.textContent).toContain("Already recorded");
    expect(screen.queryByText(/Similar to/)).toBeNull();
    const patch = requests.find((request) => request.method === "PATCH");
    expect(new URL(patch?.url ?? "").pathname).toBe("/api/findraco/plan/5/imports/draft/rows/1");
    expect(await patch?.json()).toEqual({
      action: "LINK",
      description: "Pix Michael",
      categoryId: null,
      kind: null,
      people: [{ memberId: 1 }],
      linkTransactionId: 77,
    });
  });

  it("stays on the upload screen when the statement has no movements", async () => {
    const user = userEvent.setup();
    const requests = recordRequests();
    renderPage(
      importHandlers.noDraft(),
      importHandlers.list(pageOf([])),
      importHandlers.openRejected(422, "import-file-empty"),
    );

    await user.upload(await screen.findByLabelText("Statement file"), statementFile());

    await waitFor(() =>
      expect(requests.some((request) => request.method === "POST" && request.url.endsWith("/imports/draft"))).toBe(true),
    );
    expect(await screen.findByText("This statement has no movements.")).toBeTruthy();
    expect(screen.queryByRole("button", { name: /^Add / })).toBeNull();
    expect(screen.getByLabelText("Statement file")).toBeTruthy();
  });

  it("shows only choices for a matched row", async () => {
    const user = userEvent.setup();
    const matched = matchedRow();
    renderPage(importHandlers.draft(draftOf([matched])), importHandlers.list(pageOf([])));

    await user.click(await screen.findByRole("button", { name: "Continue review" }));
    await user.click(await screen.findByRole("button", { name: /Táxi/ }));

    const sheet = await screen.findByRole("dialog");
    expect(within(sheet).queryByRole("textbox")).toBeNull();
    expect(within(sheet).queryByText("Description")).toBeNull();
    expect(within(sheet).queryByText("Category")).toBeNull();
    expect(within(sheet).queryByText("People")).toBeNull();
    expect(within(sheet).queryByRole("combobox")).toBeNull();
    // The recorded transaction, the other candidate and the near match are the choices.
    const recordedChoice = within(sheet).getByRole("radio", { name: /Táxi · 03\/11\/2026/ });
    expect(recordedChoice.getAttribute("aria-checked")).toBe("true");
    expect(within(sheet).getByRole("radio", { name: /Táxi da volta · 04\/11\/2026/ })).toBeTruthy();
    expect(within(sheet).getByRole("radio", { name: /Pagamento de Michael · 29\/11\/2026/ })).toBeTruthy();
    expect(within(sheet).getByRole("button", { name: "Not this one, add as new" })).toBeTruthy();
    expect(within(sheet).getByRole("button", { name: "Ignore" })).toBeTruthy();
  });

  it("picks another candidate for a matched row", async () => {
    const user = userEvent.setup();
    const requests = recordRequests();
    const matched = matchedRow();
    const repicked = matchedRow({ linkTransactionId: 91, linked: recorded({ id: 91, description: "Táxi da volta" }) });
    renderPage(
      importHandlers.draft(draftOf([matched])),
      importHandlers.list(pageOf([])),
      importHandlers.changeRow(repicked),
    );

    await user.click(await screen.findByRole("button", { name: "Continue review" }));
    await user.click(await screen.findByRole("button", { name: /Táxi/ }));
    const sheet = await screen.findByRole("dialog");
    await user.click(within(sheet).getByRole("radio", { name: /Táxi da volta/ }));
    server.use(importHandlers.draft(draftOf([repicked], 1)));
    await user.click(within(sheet).getByRole("button", { name: "Save" }));

    expect(await screen.findByRole("button", { name: /Táxi da volta/ })).toBeTruthy();
    const patch = requests.find((request) => request.method === "PATCH");
    expect(await patch?.json()).toEqual({
      action: "LINK",
      description: "Pix UBER BR",
      categoryId: null,
      kind: null,
      people: [{ memberId: 1 }],
      linkTransactionId: 91,
    });
  });

  it("adds a matched row as new instead", async () => {
    const user = userEvent.setup();
    const requests = recordRequests();
    const matched = matchedRow();
    const added = row(1, { description: "Uber to work", sourceText: "Pix UBER BR", category: energy, touched: true });
    renderPage(
      importHandlers.draft(draftOf([matched])),
      importHandlers.list(pageOf([])),
      importHandlers.changeRow(added),
    );

    await user.click(await screen.findByRole("button", { name: "Continue review" }));
    await user.click(await screen.findByRole("button", { name: /Táxi/ }));
    const sheet = await screen.findByRole("dialog");
    await user.click(within(sheet).getByRole("button", { name: "Not this one, add as new" }));

    const description = await screen.findByRole("textbox", { name: "Description" });
    expect(screen.queryByRole("radio")).toBeNull();
    await user.clear(description);
    await user.type(description, "Uber to work");
    server.use(importHandlers.draft(draftOf([added], 1)));
    await user.click(screen.getByRole("button", { name: "Save" }));

    const card = await screen.findByRole("button", { name: /Uber to work/ });
    expect(card.textContent).toContain("New");
    const patch = requests.find((request) => request.method === "PATCH");
    expect(await patch?.json()).toMatchObject({
      action: "IMPORT",
      description: "Uber to work",
      linkTransactionId: null,
    });
  });

  it("ignores a matched row from its sheet", async () => {
    const user = userEvent.setup();
    const requests = recordRequests();
    const ignored = row(1, { action: "IGNORE", description: "Pix UBER BR", touched: true });
    renderPage(
      importHandlers.draft(draftOf([matchedRow()])),
      importHandlers.list(pageOf([])),
      importHandlers.changeRow(ignored),
    );

    await user.click(await screen.findByRole("button", { name: "Continue review" }));
    await user.click(await screen.findByRole("button", { name: /Táxi/ }));
    server.use(importHandlers.draft(draftOf([ignored], 1)));
    await user.click(within(await screen.findByRole("dialog")).getByRole("button", { name: "Ignore" }));

    const card = await screen.findByRole("button", { name: /Pix UBER BR/ });
    expect(card.textContent).toContain("Ignore");
    const patch = requests.find((request) => request.method === "PATCH");
    expect(await patch?.json()).toMatchObject({ action: "IGNORE", linkTransactionId: null });
  });

  it("saves a row change", async () => {
    const user = userEvent.setup();
    const requests = recordRequests();
    const original = row(1, { description: "Pix ENEL" });
    const saved = row(1, { description: "Energy bill", category: energy, touched: true });
    renderPage(
      importHandlers.draft(draftOf([original])),
      importHandlers.list(pageOf([])),
      importHandlers.changeRow(saved),
    );

    await user.click(await screen.findByRole("button", { name: "Continue review" }));
    await user.click(await screen.findByRole("button", { name: /Pix ENEL/ }));
    const sheet = await screen.findByRole("dialog");
    const description = within(sheet).getByRole("textbox", { name: "Description" });
    await user.clear(description);
    await user.type(description, "Energy bill");
    // The refetch after the save reads the stored row.
    server.use(importHandlers.draft(draftOf([saved], 1)));
    await user.click(within(sheet).getByRole("button", { name: "Save" }));

    expect(await screen.findByRole("button", { name: /Energy bill/ })).toBeTruthy();
    const patch = requests.find((request) => request.method === "PATCH");
    expect(new URL(patch?.url ?? "").pathname).toBe("/api/findraco/plan/5/imports/draft/rows/1");
    expect(await patch?.json()).toEqual({
      action: "IMPORT",
      description: "Energy bill",
      categoryId: null,
      kind: null,
      people: [{ memberId: 1 }],
      linkTransactionId: null,
    });
  });

  it("shows the result after the commit", async () => {
    const user = userEvent.setup();
    renderPage(
      importHandlers.draft(draftOf([row(1), row(2, { action: "IGNORE" })])),
      importHandlers.list(pageOf([])),
      importHandlers.commit({ created: 1, linked: 0, ignored: 1 }),
    );

    await user.click(await screen.findByRole("button", { name: "Continue review" }));
    await user.click(await screen.findByRole("button", { name: "Add 1 · confirm 0 · ignore 1" }));

    expect(await screen.findByText("1 created · 0 linked · 1 ignored")).toBeTruthy();
    expect(screen.getByRole("button", { name: "View transactions" })).toBeTruthy();
  });

  it("offers to continue an existing draft", async () => {
    renderPage(importHandlers.draft(draftOf([row(1)], 2)), importHandlers.list(pageOf([])));

    expect(await screen.findByRole("button", { name: "Continue review" })).toBeTruthy();
    expect(screen.getByText("nubank.csv")).toBeTruthy();
    expect(screen.getByText("2 rows changed")).toBeTruthy();
  });

  it("continues with earlier choices", async () => {
    const user = userEvent.setup();
    renderPage(
      importHandlers.draft(
        draftOf([row(1, { description: "Energy bill", action: "IGNORE", category: energy, touched: true })], 1),
      ),
      importHandlers.list(pageOf([])),
    );

    await user.click(await screen.findByRole("button", { name: "Continue review" }));

    const earlier = await screen.findByRole("button", { name: /Energy bill/ });
    expect(earlier.textContent).toContain("Ignore");
    expect(earlier.textContent).toContain("Energy");
  });

  it("asks before replacing a draft", async () => {
    const user = userEvent.setup();
    const requests = recordRequests();
    renderPage(
      importHandlers.draft(draftOf([row(1)], 1)),
      importHandlers.list(pageOf([])),
      importHandlers.openRejected(409, "import-draft-exists"),
    );

    await user.upload(await screen.findByLabelText("Statement file"), statementFile());

    const dialog = await screen.findByRole("dialog", { name: "You already have an import in review" });
    expect(requests.some((request) => request.method === "DELETE")).toBe(false);

    await user.click(within(dialog).getByRole("button", { name: "Continue review" }));

    expect(await screen.findByRole("button", { name: /Pix ENEL/ })).toBeTruthy();
    expect(requests.some((request) => request.method === "DELETE")).toBe(false);
  });

  it("replaces the draft when the member discards it", async () => {
    const user = userEvent.setup();
    const requests = recordRequests();
    renderPage(
      importHandlers.draft(draftOf([row(1)], 1)),
      importHandlers.list(pageOf([])),
      importHandlers.openRejected(409, "import-draft-exists"),
    );

    await user.upload(await screen.findByLabelText("Statement file"), statementFile());
    const dialog = await screen.findByRole("dialog", { name: "You already have an import in review" });
    server.use(
      importHandlers.discard(),
      importHandlers.open(draftOf([row(7, { description: "Mercado" })])),
      importHandlers.draft(draftOf([row(7, { description: "Mercado" })])),
    );
    await user.click(within(dialog).getByRole("button", { name: "Discard and use the new file" }));

    expect(await screen.findByRole("button", { name: /Mercado/ })).toBeTruthy();
    const sent = requests.map((request) => `${request.method} ${new URL(request.url).pathname}`);
    const discarded = sent.indexOf("DELETE /api/findraco/plan/5/imports/draft");
    const uploaded = sent.lastIndexOf("POST /api/findraco/plan/5/imports/draft");
    expect(discarded).toBeGreaterThan(-1);
    expect(uploaded).toBeGreaterThan(discarded);
    // The refused upload and the held file sent again after the discard.
    expect(sent.filter((entry) => entry === "POST /api/findraco/plan/5/imports/draft")).toHaveLength(2);
  });

  it("undoes a past import after confirmation", async () => {
    const user = userEvent.setup();
    const requests = recordRequests();
    renderPage(
      importHandlers.noDraft(),
      importHandlers.list(pageOf([batch])),
      importHandlers.undo({ ...batch, undoneAt: "2026-10-05T10:00:00Z" }),
    );

    await user.click(await screen.findByRole("button", { name: "Undo import" }));
    const dialog = await screen.findByRole("dialog");
    expect(requests.some((request) => request.method === "POST")).toBe(false);
    server.use(importHandlers.list(pageOf([{ ...batch, undoneAt: "2026-10-05T10:00:00Z" }])));
    await user.click(within(dialog).getByRole("button", { name: "Undo import" }));

    expect(await screen.findByText("Undone")).toBeTruthy();
    await waitFor(() =>
      expect(requests.some((request) => request.method === "POST" && request.url.endsWith("/imports/3/undo"))).toBe(
        true,
      ),
    );
  });
});
