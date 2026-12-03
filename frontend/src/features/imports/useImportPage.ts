import type { ChangeImportRowRequest, ImportCommitResponse, ImportDraftRow } from "@/api/dtos";
import { useGetContacts } from "@/api/services/useContactService";
import {
  useChangeImportRow,
  useCommitImport,
  useDiscardImportDraft,
  useGetImportDraft,
  useOpenImportDraft,
} from "@/api/services/useImportService";
import { useGetPlanMembers } from "@/api/services/usePlanService";
import { problemToast, problemType } from "@/api/utils/problems";
import { usePlanContext } from "@/app/providers/usePlanContext";
import { PATHS } from "@/app/routing/paths";
import { usePlanPermissions } from "@/hooks/usePlanPermissions";
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { toast } from "sonner";
import type { ImportPageMode } from "./components/ImportPageView";
import { toKeptBody } from "./components/importRowForm";

/** What the import screen decides: which step it is in, and what each choice does. */
export function useImportPage() {
  const navigate = useNavigate();
  const { activePlanId } = usePlanContext();
  const { canAttributeToOthers } = usePlanPermissions();
  const { data: draft, isLoading } = useGetImportDraft();
  const { data: members = [] } = useGetPlanMembers(activePlanId ?? undefined);
  const { data: contacts = [] } = useGetContacts(undefined, { enabled: canAttributeToOthers });

  const [reviewing, setReviewing] = useState(false);
  const [result, setResult] = useState<ImportCommitResponse | null>(null);
  const [selectedRowId, setSelectedRowId] = useState<number | null>(null);
  // The file a refused upload carried, so discarding the old draft can send it at once.
  const [conflictFile, setConflictFile] = useState<File | null>(null);

  const open = useOpenImportDraft({
    showErrorToast: false,
    onSuccess: () => setReviewing(true),
    onError: handleOpenError,
  });
  const discard = useDiscardImportDraft();
  const commit = useCommitImport();
  const changeRow = useChangeImportRow();

  let mode: ImportPageMode = "upload";
  if (result) mode = "result";
  else if (isLoading) mode = "loading";
  else if (draft) mode = reviewing ? "review" : "continue";

  function handleOpenError(error: Error) {
    if (problemType(error) === "import-draft-exists") return;
    const { message, description } = problemToast(error);
    toast.error(message, description ? { description } : undefined);
  }

  function handleFile(file: File) {
    open.mutate(
      { file },
      { onError: (error) => problemType(error) === "import-draft-exists" && setConflictFile(file) },
    );
  }

  function handleConflictDiscard() {
    const file = conflictFile;
    discard.mutate(undefined, {
      onSuccess: () => {
        setConflictFile(null);
        if (file) handleFile(file);
      },
    });
  }

  function handleConflictContinue() {
    setConflictFile(null);
    setReviewing(true);
  }

  function handleSaveRow(row: ImportDraftRow, body: ChangeImportRowRequest["body"]) {
    changeRow.mutate({ params: { rowId: row.id }, body }, { onSuccess: () => setSelectedRowId(null) });
  }

  function handleLinkNearMatch(row: ImportDraftRow, transactionId: number) {
    changeRow.mutate({ params: { rowId: row.id }, body: toKeptBody(row, "LINK", transactionId) });
  }

  return {
    mode,
    draft,
    result,
    open,
    discard,
    commit,
    changeRow,
    members,
    contacts,
    conflictOpen: conflictFile !== null,
    selectedRow: draft?.rows.find((row) => row.id === selectedRowId) ?? null,
    onFile: handleFile,
    onContinue: () => setReviewing(true),
    onDiscard: () => discard.mutate(undefined, { onSuccess: () => setReviewing(false) }),
    onCommit: () => commit.mutate(undefined, { onSuccess: (done) => { setResult(done); setReviewing(false); } }),
    onConflictContinue: handleConflictContinue,
    onConflictDiscard: handleConflictDiscard,
    onConflictDismiss: () => setConflictFile(null),
    onSelectRow: (row: ImportDraftRow) => setSelectedRowId(row.id),
    onCloseRow: () => setSelectedRowId(null),
    onSaveRow: handleSaveRow,
    onLinkNearMatch: handleLinkNearMatch,
    onViewTransactions: () => navigate(PATHS.transactions),
    onImportAnother: () => setResult(null),
  };
}
