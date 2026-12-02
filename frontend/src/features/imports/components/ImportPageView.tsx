import type { ImportCommitResponse } from "@/api/dtos";
import { Button } from "@/components/button/base/Button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/dialog/base/Dialog";
import { PageHeader } from "@/components/pageHeader/PageHeader";
import { Skeleton } from "@/components/skeleton/base/Skeleton";
import { Heading } from "@/components/typography/base/Heading";
import { Text } from "@/components/typography/base/Text";
import { UploadIcon } from "lucide-react";
import { useRef, type ChangeEvent, type ReactNode } from "react";
import { useTranslation } from "react-i18next";

export type ImportPageMode = "loading" | "upload" | "continue" | "review" | "result";

type ImportPageViewProps = {
  mode: ImportPageMode;
  /** The member's draft in progress, offered for continuing; null when there is none. */
  draft: { fileName: string; touchedCount: number } | null;
  result: ImportCommitResponse | null;
  isUploading: boolean;
  isDiscarding: boolean;
  /** An upload was refused because a draft exists: ask to continue it or replace it. */
  conflictOpen: boolean;
  onFile: (file: File) => void;
  onContinue: () => void;
  onDiscard: () => void;
  onConflictContinue: () => void;
  onConflictDiscard: () => void;
  onConflictDismiss: () => void;
  onViewTransactions: () => void;
  onImportAnother: () => void;
  /** The review of the draft, shown in `review` mode. */
  review: ReactNode;
  /** The past imports, shown beside every mode but the review. */
  history: ReactNode;
};

type UploadPickerProps = {
  isUploading: boolean;
  onFile: (file: File) => void;
};

function UploadPicker({ isUploading, onFile }: UploadPickerProps) {
  const { t } = useTranslation();
  const inputRef = useRef<HTMLInputElement>(null);

  function handleChange(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    if (!file) return;
    onFile(file);
    // The same file can be chosen again after a refusal.
    event.target.value = "";
  }

  return (
    <>
      <Button type="button" variant="outline" isLoading={isUploading} onClick={() => inputRef.current?.click()}>
        <UploadIcon />
        {t("imports.importPageView.chooseFile")}
      </Button>
      <input
        ref={inputRef}
        type="file"
        accept=".csv"
        className="hidden"
        aria-label={t("imports.importPageView.file")}
        onChange={handleChange}
      />
    </>
  );
}

/** The import screen: upload, the draft waiting to be continued, the review, the result and the history. */
export function ImportPageView({
  mode,
  draft,
  result,
  isUploading,
  isDiscarding,
  conflictOpen,
  onFile,
  onContinue,
  onDiscard,
  onConflictContinue,
  onConflictDiscard,
  onConflictDismiss,
  onViewTransactions,
  onImportAnother,
  review,
  history,
}: ImportPageViewProps) {
  const { t } = useTranslation();

  return (
    <div className="flex flex-col gap-4 px-4">
      <PageHeader title={t("imports.importPageView.title")} />

      {mode === "loading" && <Skeleton className="h-24" />}

      {(mode === "upload" || mode === "continue") && (
        <div className="flex flex-col gap-3">
          <Text variant="secondary" as="p">
            {t("imports.importPageView.uploadHint")}
          </Text>
          <div className="flex">
            <UploadPicker isUploading={isUploading} onFile={onFile} />
          </div>
        </div>
      )}

      {mode === "continue" && draft && (
        <div className="border-border flex flex-col gap-3 rounded-lg border p-3">
          <div className="flex flex-col gap-1">
            <Text variant="label">{draft.fileName}</Text>
            <Text variant="caption">{t("imports.importPageView.touched", { count: draft.touchedCount })}</Text>
          </div>
          <div className="flex gap-2">
            <Button type="button" onClick={onContinue}>
              {t("imports.importPageView.continueReview")}
            </Button>
            <Button type="button" variant="outline" isLoading={isDiscarding} onClick={onDiscard}>
              {t("imports.importPageView.discard")}
            </Button>
          </div>
        </div>
      )}

      {mode === "review" && review}

      {mode === "result" && result && (
        <div role="status" className="border-border flex flex-col gap-3 rounded-lg border p-3">
          <Heading level={2} variant="title">
            {t("imports.importPageView.done")}
          </Heading>
          <Text as="p">
            {t("imports.importPageView.result", {
              created: result.created,
              linked: result.linked,
              ignored: result.ignored,
            })}
          </Text>
          <div className="flex gap-2">
            <Button type="button" onClick={onViewTransactions}>
              {t("imports.importPageView.viewTransactions")}
            </Button>
            <Button type="button" variant="outline" onClick={onImportAnother}>
              {t("imports.importPageView.importAnother")}
            </Button>
          </div>
        </div>
      )}

      {mode !== "review" && mode !== "loading" && (
        <div className="flex flex-col gap-3">
          <Heading level={2} variant="title">
            {t("imports.importPageView.history")}
          </Heading>
          {history}
        </div>
      )}

      <Dialog open={conflictOpen} onOpenChange={(open) => !open && onConflictDismiss()}>
        <DialogContent className="sm:max-w-sm">
          <DialogHeader>
            <DialogTitle>{t("imports.importPageView.conflictTitle")}</DialogTitle>
            <DialogDescription>{t("imports.importPageView.conflictDescription")}</DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button type="button" variant="outline" isLoading={isDiscarding} onClick={onConflictDiscard}>
              {t("imports.importPageView.discardAndUpload")}
            </Button>
            <Button type="button" onClick={onConflictContinue}>
              {t("imports.importPageView.continueReview")}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
