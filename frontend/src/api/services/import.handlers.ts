import { http, HttpResponse, type HttpHandler } from "msw";
import type {
  ChangeImportRowRequest,
  ImportBatch,
  ImportCommitResponse,
  ImportDraft,
  ImportDraftRow,
  PagedResponse,
  Problem,
  ProblemType,
} from "../dtos";

type PlanParams = { planId: string };
type RowParams = PlanParams & { rowId: string };
type BatchParams = PlanParams & { batchId: string };

const base = "*/plan/:planId/imports";

export const importHandlers = {
  open(draft: ImportDraft): HttpHandler {
    return http.post<PlanParams, never, ImportDraft>(`${base}/draft`, () =>
      HttpResponse.json(draft, { status: 201 }),
    );
  },
  openRejected(status: number, type: ProblemType): HttpHandler {
    return http.post<PlanParams, never, Problem>(`${base}/draft`, () =>
      HttpResponse.json({ type: `urn:findraco:problem:${type}`, status }, { status }),
    );
  },
  draft(draft: ImportDraft): HttpHandler {
    return http.get<PlanParams, never, ImportDraft>(`${base}/draft`, () => HttpResponse.json(draft));
  },
  noDraft(): HttpHandler {
    return http.get<PlanParams, never, Problem>(`${base}/draft`, () =>
      HttpResponse.json({ type: "urn:findraco:problem:import-draft-not-found", status: 404 }, { status: 404 }),
    );
  },
  changeRow(row: ImportDraftRow): HttpHandler {
    return http.patch<RowParams, ChangeImportRowRequest["body"], ImportDraftRow>(
      `${base}/draft/rows/:rowId`,
      () => HttpResponse.json(row),
    );
  },
  discard(): HttpHandler {
    return http.delete<PlanParams>(`${base}/draft`, () => new HttpResponse(null, { status: 204 }));
  },
  commit(result: ImportCommitResponse): HttpHandler {
    return http.post<PlanParams, never, ImportCommitResponse>(`${base}/draft/commit`, () =>
      HttpResponse.json(result),
    );
  },
  list(page: PagedResponse<ImportBatch>): HttpHandler {
    return http.get<PlanParams, never, PagedResponse<ImportBatch>>(base, () => HttpResponse.json(page));
  },
  undoRejected(status: number, type: ProblemType): HttpHandler {
    return http.post<BatchParams, never, Problem>(`${base}/:batchId/undo`, () =>
      HttpResponse.json({ type: `urn:findraco:problem:${type}`, status }, { status }),
    );
  },
  undo(batch: ImportBatch): HttpHandler {
    return http.post<BatchParams, never, ImportBatch>(`${base}/:batchId/undo`, () =>
      HttpResponse.json(batch),
    );
  },
};
