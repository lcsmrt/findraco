import { waitFor } from "@testing-library/react";
import type { QueryClient } from "@tanstack/react-query";
import { describe, expect, it } from "vitest";
import type { ImportBatch, ImportDraft, ImportDraftRow, PagedResponse } from "@/api/dtos";
import type { PlanContextValue } from "@/app/providers/usePlanContext";
import { recordRequests } from "@/test/recordRequests";
import { renderHookWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { importHandlers as handlers } from "./import.handlers";
import {
  useChangeImportRow,
  useCommitImport,
  useDiscardImportDraft,
  useGetImportDraft,
  useGetImports,
  useOpenImportDraft,
  useUndoImport,
} from "./useImportService";

const plan5: PlanContextValue = {
  activePlanId: 5,
  setActivePlanId: () => {},
  plans: [],
  isLoading: false,
};
const path = "/api/findraco/plan/5/imports";

const row: ImportDraftRow = {
  id: 11,
  position: 0,
  date: "2026-10-03",
  amount: -42.5,
  type: "DEBIT",
  sourceText: "PIX ENEL",
  action: "IMPORT",
  description: "PIX ENEL",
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
};

const draft: ImportDraft = {
  fileName: "nubank.csv",
  createdAt: "2026-10-04T10:00:00Z",
  updatedAt: "2026-10-04T10:00:00Z",
  touchedCount: 0,
  rows: [row],
};

const batch: ImportBatch = {
  id: 3,
  fileName: "nubank.csv",
  importedAt: "2026-10-04T10:00:00Z",
  importedBy: { id: 1, name: "Ana" },
  created: 1,
  linked: 0,
  ignored: 0,
  undoneAt: null,
};

const page: PagedResponse<ImportBatch> = {
  content: [batch],
  page: 0,
  size: 20,
  totalElements: 1,
  totalPages: 1,
  last: true,
};

function sent(request: Request) {
  return [request.method, new URL(request.url).pathname];
}

function seed(client: QueryClient) {
  client.setQueryData(["transactions", 5, undefined], { content: [] });
  client.setQueryData(["dashboardSummary", 5, {}], {});
  client.setQueryData(["imports", 5], page);
  client.setQueryData(["importDraft", 5], draft);
}

function invalidated(client: QueryClient) {
  return {
    transactions: client.getQueryState(["transactions", 5, undefined])?.isInvalidated,
    summary: client.getQueryState(["dashboardSummary", 5, {}])?.isInvalidated,
    imports: client.getQueryState(["imports", 5])?.isInvalidated,
  };
}

describe("useOpenImportDraft", () => {
  it("uploads the file to the draft route and keeps the draft in the cache", async () => {
    server.use(handlers.open(draft));
    const requests = recordRequests();
    const { result, queryClient } = renderHookWithProviders(() => useOpenImportDraft(), { plan: plan5 });

    result.current.mutate({ file: new File(["a"], "nubank.csv", { type: "text/csv" }) });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests.map(sent)).toEqual([["POST", `${path}/draft`]]);
    expect(queryClient.getQueryData(["importDraft", 5])).toEqual(draft);
  });
});

describe("useGetImportDraft", () => {
  it("reads the draft", async () => {
    server.use(handlers.draft(draft));
    const { result } = renderHookWithProviders(() => useGetImportDraft(), { plan: plan5 });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(result.current.data).toEqual(draft);
  });

  it("answers null when the member has no draft", async () => {
    server.use(handlers.noDraft());
    const { result } = renderHookWithProviders(() => useGetImportDraft(), { plan: plan5 });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(result.current.data).toBeNull();
  });
});

describe("useChangeImportRow", () => {
  it("patches the row with the whole editable state and refreshes the draft", async () => {
    const changed = { ...row, action: "IGNORE" as const, touched: true };
    server.use(handlers.changeRow(changed));
    const requests = recordRequests();
    const { result, queryClient } = renderHookWithProviders(() => useChangeImportRow(), { plan: plan5 });
    seed(queryClient);

    result.current.mutate({
      params: { rowId: 11 },
      body: {
        action: "IGNORE",
        description: "PIX ENEL",
        categoryId: null,
        kind: null,
        people: [{ memberId: 1 }],
        linkTransactionId: null,
      },
    });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests.map(sent)).toEqual([["PATCH", `${path}/draft/rows/11`]]);
    expect(await requests[0].json()).toEqual({
      action: "IGNORE",
      description: "PIX ENEL",
      categoryId: null,
      kind: null,
      people: [{ memberId: 1 }],
      linkTransactionId: null,
    });
    expect(queryClient.getQueryState(["importDraft", 5])?.isInvalidated).toBe(true);
  });
});

describe("useDiscardImportDraft", () => {
  it("deletes the draft and empties it in the cache", async () => {
    server.use(handlers.discard());
    const requests = recordRequests();
    const { result, queryClient } = renderHookWithProviders(() => useDiscardImportDraft(), { plan: plan5 });
    seed(queryClient);

    result.current.mutate();

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests.map(sent)).toEqual([["DELETE", `${path}/draft`]]);
    expect(queryClient.getQueryData(["importDraft", 5])).toBeNull();
  });
});

describe("useCommitImport", () => {
  it("commits and refreshes transactions", async () => {
    server.use(handlers.commit({ created: 1, linked: 0, ignored: 2 }));
    const requests = recordRequests();
    const { result, queryClient } = renderHookWithProviders(() => useCommitImport(), { plan: plan5 });
    seed(queryClient);

    result.current.mutate();

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests.map(sent)).toEqual([["POST", `${path}/draft/commit`]]);
    expect(result.current.data).toEqual({ created: 1, linked: 0, ignored: 2 });
    expect(invalidated(queryClient)).toEqual({ transactions: true, summary: true, imports: true });
    expect(queryClient.getQueryData(["importDraft", 5])).toBeNull();
  });
});

describe("useGetImports", () => {
  it("lists the past imports", async () => {
    server.use(handlers.list(page));
    const { result } = renderHookWithProviders(() => useGetImports(), { plan: plan5 });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(result.current.data).toEqual(page);
  });
});

describe("useUndoImport", () => {
  it("refreshes the list when the batch was already undone", async () => {
    server.use(handlers.undoRejected(409, "import-batch-already-undone"));
    const { result, queryClient } = renderHookWithProviders(() => useUndoImport(), { plan: plan5 });
    seed(queryClient);

    result.current.mutate({ params: { batchId: 3 } });

    await waitFor(() => expect(result.current.isError).toBe(true));
    expect(invalidated(queryClient)).toMatchObject({ imports: true });
  });

  it("posts the undo of the batch and refreshes transactions and the list", async () => {
    server.use(handlers.undo({ ...batch, undoneAt: "2026-10-05T10:00:00Z" }));
    const requests = recordRequests();
    const { result, queryClient } = renderHookWithProviders(() => useUndoImport(), { plan: plan5 });
    seed(queryClient);

    result.current.mutate({ params: { batchId: 3 } });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(requests.map(sent)).toEqual([["POST", `${path}/3/undo`]]);
    expect(invalidated(queryClient)).toEqual({ transactions: true, summary: true, imports: true });
  });
});
