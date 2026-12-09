import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { findracoApi } from "../clients/findracoApi";
import type {
  ChangeImportRowRequest,
  ImportBatch,
  ImportCommitResponse,
  ImportDraft,
  ImportDraftRow,
  OpenImportDraftRequest,
  PagedResponse,
  UndoImportRequest,
} from "../dtos";
import type { MutationOptions } from "../types/mutationOptions";
import type { QueryOptions } from "../types/queryOptions";
import { buildMutationOptions } from "../utils/buildMutationOptions";
import { problemType } from "../utils/problems";
import { invalidateTransactionData } from "./useTransactionService";
import { usePlanContext } from "@/app/providers/usePlanContext";

async function openImportDraft(planId: number, { file }: OpenImportDraftRequest): Promise<ImportDraft> {
  const formData = new FormData();
  formData.append("file", file);
  const { data } = await findracoApi.post<ImportDraft>(`/plan/${planId}/imports/draft`, formData, {
    headers: { "Content-Type": "multipart/form-data" },
  });
  return data;
}

export function useOpenImportDraft(options?: MutationOptions<ImportDraft, OpenImportDraftRequest>) {
  const queryClient = useQueryClient();
  const { activePlanId } = usePlanContext();
  return useMutation({
    mutationFn: (payload: OpenImportDraftRequest) => openImportDraft(activePlanId!, payload),
    // The review that opens is its own confirmation.
    ...buildMutationOptions({ showSuccessToast: false }, {
      ...options,
      onSuccess: (data, variables) => {
        queryClient.setQueryData(["importDraft", activePlanId], data);
        options?.onSuccess?.(data, variables);
      },
    }),
  });
}

/** The caller's draft, or null when there is none: that is a state of the page, not a failure. */
async function getImportDraft(planId: number): Promise<ImportDraft | null> {
  try {
    const { data } = await findracoApi.get<ImportDraft>(`/plan/${planId}/imports/draft`);
    return data;
  } catch (error) {
    if (problemType(error) === "import-draft-not-found") return null;
    throw error;
  }
}

export function useGetImportDraft(options?: QueryOptions<ImportDraft | null>) {
  const { activePlanId } = usePlanContext();
  return useQuery({
    queryFn: () => getImportDraft(activePlanId!),
    queryKey: ["importDraft", activePlanId],
    ...options,
    enabled: activePlanId != null && (options?.enabled ?? true),
  });
}

async function changeImportRow(planId: number, payload: ChangeImportRowRequest): Promise<ImportDraftRow> {
  const { data } = await findracoApi.patch<ImportDraftRow>(
    `/plan/${planId}/imports/draft/rows/${payload.params.rowId}`,
    payload.body,
  );
  return data;
}

export function useChangeImportRow(options?: MutationOptions<ImportDraftRow, ChangeImportRowRequest>) {
  const queryClient = useQueryClient();
  const { activePlanId } = usePlanContext();
  return useMutation({
    mutationFn: (payload: ChangeImportRowRequest) => changeImportRow(activePlanId!, payload),
    ...buildMutationOptions({ showSuccessToast: false }, {
      ...options,
      onSuccess: (data, variables) => {
        queryClient.invalidateQueries({ queryKey: ["importDraft"] });
        options?.onSuccess?.(data, variables);
      },
    }),
  });
}

async function discardImportDraft(planId: number): Promise<void> {
  await findracoApi.delete(`/plan/${planId}/imports/draft`);
}

export function useDiscardImportDraft(options?: MutationOptions<void, void>) {
  const queryClient = useQueryClient();
  const { activePlanId } = usePlanContext();
  return useMutation({
    mutationFn: () => discardImportDraft(activePlanId!),
    ...buildMutationOptions({ successMessage: "api.toast.importDiscarded" }, {
      ...options,
      onSuccess: (data, variables) => {
        queryClient.setQueryData(["importDraft", activePlanId], null);
        options?.onSuccess?.(data, variables);
      },
    }),
  });
}

async function commitImport(planId: number): Promise<ImportCommitResponse> {
  const { data } = await findracoApi.post<ImportCommitResponse>(`/plan/${planId}/imports/draft/commit`);
  return data;
}

export function useCommitImport(options?: MutationOptions<ImportCommitResponse, void>) {
  const queryClient = useQueryClient();
  const { activePlanId } = usePlanContext();
  return useMutation({
    mutationFn: () => commitImport(activePlanId!),
    // The page answers with the created, linked and ignored counts, so no toast says it twice.
    ...buildMutationOptions({ showSuccessToast: false }, {
      ...options,
      onSuccess: (data, variables) => {
        invalidateTransactionData(queryClient);
        queryClient.setQueryData(["importDraft", activePlanId], null);
        queryClient.invalidateQueries({ queryKey: ["imports"] });
        options?.onSuccess?.(data, variables);
      },
    }),
  });
}

async function getImports(planId: number): Promise<PagedResponse<ImportBatch>> {
  const { data } = await findracoApi.get<PagedResponse<ImportBatch>>(`/plan/${planId}/imports`);
  return data;
}

export function useGetImports(options?: QueryOptions<PagedResponse<ImportBatch>>) {
  const { activePlanId } = usePlanContext();
  return useQuery({
    queryFn: () => getImports(activePlanId!),
    queryKey: ["imports", activePlanId],
    ...options,
    enabled: activePlanId != null && (options?.enabled ?? true),
  });
}

async function undoImport(planId: number, { params }: UndoImportRequest): Promise<ImportBatch> {
  const { data } = await findracoApi.post<ImportBatch>(`/plan/${planId}/imports/${params.batchId}/undo`);
  return data;
}

export function useUndoImport(options?: MutationOptions<ImportBatch, UndoImportRequest>) {
  const queryClient = useQueryClient();
  const { activePlanId } = usePlanContext();
  return useMutation({
    mutationFn: (payload: UndoImportRequest) => undoImport(activePlanId!, payload),
    ...buildMutationOptions({ successMessage: "api.toast.importUndone" }, {
      ...options,
      onError: (error) => {
        // Someone undid it first: the list on screen is stale, so it shows the batch as undone.
        if (problemType(error) === "import-batch-already-undone") {
          queryClient.invalidateQueries({ queryKey: ["imports"] });
        }
        options?.onError?.(error);
      },
      onSuccess: (data, variables) => {
        invalidateTransactionData(queryClient);
        queryClient.invalidateQueries({ queryKey: ["imports"] });
        options?.onSuccess?.(data, variables);
      },
    }),
  });
}
