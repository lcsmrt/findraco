import { CategoryCombobox } from "@/components/transactions/CategoryCombobox";
import { ImportHistory } from "./components/ImportHistory";
import { ImportPageView } from "./components/ImportPageView";
import { ImportReviewView } from "./components/ImportReviewView";
import { ImportRowSheet } from "./components/ImportRowSheet";
import { useImportPage } from "./useImportPage";

/** Uploads a statement, reviews what it would do row by row, commits it, and lists past imports. */
export function ImportPage() {
  const page = useImportPage();
  const { draft } = page;

  return (
    <>
      <ImportPageView
        mode={page.mode}
        draft={draft ? { fileName: draft.fileName, touchedCount: draft.touchedCount } : null}
        result={page.result}
        isUploading={page.open.isPending}
        isDiscarding={page.discard.isPending}
        conflictOpen={page.conflictOpen}
        onFile={page.onFile}
        onContinue={page.onContinue}
        onDiscard={page.onDiscard}
        onConflictContinue={page.onConflictContinue}
        onConflictDiscard={page.onConflictDiscard}
        onConflictDismiss={page.onConflictDismiss}
        onViewTransactions={page.onViewTransactions}
        onImportAnother={page.onImportAnother}
        review={
          draft && (
            <ImportReviewView
              fileName={draft.fileName}
              rows={draft.rows}
              isCommitting={page.commit.isPending}
              onSelectRow={page.onSelectRow}
              onLinkNearMatch={page.onLinkNearMatch}
              onCommit={page.onCommit}
              onDiscard={page.onDiscard}
            />
          )
        }
        history={<ImportHistory />}
      />
      <ImportRowSheet
        row={page.selectedRow}
        onOpenChange={page.onCloseRow}
        members={page.members}
        contacts={page.contacts}
        isSaving={page.changeRow.isPending}
        onSave={page.onSaveRow}
        renderCategory={(field) => (
          <CategoryCombobox
            id={field.id}
            value={field.value}
            onValueChange={(category) => field.onChange(category ?? null)}
            type={field.type}
            disabled={field.disabled}
          />
        )}
      />
    </>
  );
}
