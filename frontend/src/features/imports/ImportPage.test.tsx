import type { Category, ImportBatch, ImportDraft, ImportDraftRow, Plan, PlanMember } from "@/api/dtos";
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
  renderWithProviders(<ImportPage />, { plan: planContext, route: "/import" });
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
