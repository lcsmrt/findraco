import { useGetImports, useUndoImport } from "@/api/services/useImportService";
import { ImportHistoryView } from "./ImportHistoryView";

/** The plan's past imports with their undo. */
export function ImportHistory() {
  const { data } = useGetImports();
  const undo = useUndoImport();

  return (
    <ImportHistoryView
      batches={data?.content ?? []}
      undoingId={undo.isPending ? (undo.variables?.params.batchId ?? null) : null}
      onUndo={(batch) => undo.mutate({ params: { batchId: batch.id } })}
    />
  );
}
