import type { ImportBatch } from "@/api/dtos";
import { Badge } from "@/components/badge/base/Badge";
import { Button } from "@/components/button/base/Button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/dialog/base/Dialog";
import { Text } from "@/components/typography/base/Text";
import { formatDateTime } from "@/utils/dates";
import { useState } from "react";
import { useTranslation } from "react-i18next";

type ImportHistoryViewProps = {
  batches: ImportBatch[];
  /** The batch whose undo is running, if any. */
  undoingId: number | null;
  onUndo: (batch: ImportBatch) => void;
};

type HistoryItemProps = {
  batch: ImportBatch;
  isUndoing: boolean;
  onAskUndo: (batch: ImportBatch) => void;
};

function HistoryItem({ batch, isUndoing, onAskUndo }: HistoryItemProps) {
  const { t } = useTranslation();

  return (
    <li className="border-border flex items-center justify-between gap-3 rounded-lg border p-3">
      <div className="flex min-w-0 flex-col gap-1">
        <Text variant="label" className="truncate">
          {batch.fileName}
        </Text>
        <Text variant="caption">
          {formatDateTime(new Date(batch.importedAt))}
          {batch.importedBy && ` · ${batch.importedBy.name}`}
        </Text>
        <Text variant="caption">
          {t("imports.importHistoryView.counts", {
            created: batch.created,
            linked: batch.linked,
            ignored: batch.ignored,
          })}
        </Text>
      </div>
      {batch.undoneAt ? (
        <Badge variant="status" tone="neutral">
          {t("imports.importHistoryView.undone")}
        </Badge>
      ) : (
        <Button type="button" variant="outline" size="sm" isLoading={isUndoing} onClick={() => onAskUndo(batch)}>
          {t("imports.importHistoryView.undo")}
        </Button>
      )}
    </li>
  );
}

/** The plan's past imports, newest first, each undoable once after a confirmation. */
export function ImportHistoryView({ batches, undoingId, onUndo }: ImportHistoryViewProps) {
  const { t } = useTranslation();
  const [asking, setAsking] = useState<ImportBatch | null>(null);

  function handleConfirm() {
    if (asking) onUndo(asking);
    setAsking(null);
  }

  if (batches.length === 0) {
    return (
      <Text as="p" className="text-muted-foreground py-6 text-center">
        {t("imports.importHistoryView.empty")}
      </Text>
    );
  }

  return (
    <>
      <ul className="flex flex-col gap-2">
        {batches.map((batch) => (
          <HistoryItem key={batch.id} batch={batch} isUndoing={undoingId === batch.id} onAskUndo={setAsking} />
        ))}
      </ul>
      <Dialog open={asking !== null} onOpenChange={(open) => !open && setAsking(null)}>
        <DialogContent className="sm:max-w-sm">
          <DialogHeader>
            <DialogTitle>{t("imports.importHistoryView.undo")}</DialogTitle>
            <DialogDescription>
              {t("imports.importHistoryView.confirmUndo", { fileName: asking?.fileName ?? "" })}
            </DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button type="button" variant="outline" onClick={() => setAsking(null)}>
              {t("common.cancel")}
            </Button>
            <Button type="button" variant="destructive" onClick={handleConfirm}>
              {t("imports.importHistoryView.undo")}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </>
  );
}
