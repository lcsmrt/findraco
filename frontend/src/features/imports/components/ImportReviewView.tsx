import type { ImportAction, ImportDraftRow } from "@/api/dtos";
import { Badge } from "@/components/badge/base/Badge";
import { Button } from "@/components/button/base/Button";
import { Money } from "@/components/money/Money";
import { Text } from "@/components/typography/base/Text";
import { formatDate } from "@/utils/dates";
import { useTranslation } from "react-i18next";
import { importCounts } from "../utils/importCounts";

type ImportReviewViewProps = {
  fileName: string;
  rows: ImportDraftRow[];
  isCommitting: boolean;
  onSelectRow: (row: ImportDraftRow) => void;
  onCommit: () => void;
  onDiscard: () => void;
};

type ActionBadgeProps = {
  action: ImportAction;
};

function ActionBadge({ action }: ActionBadgeProps) {
  const { t } = useTranslation();

  if (action === "IMPORT") {
    return (
      <Badge variant="status" tone="success">
        {t("imports.importReviewView.actionImport")}
      </Badge>
    );
  }
  if (action === "LINK") {
    return (
      <Badge variant="status" tone="warning">
        {t("imports.importReviewView.actionLink")}
      </Badge>
    );
  }
  return (
    <Badge variant="meta">
      {action === "IGNORE"
        ? t("imports.importReviewView.actionIgnore")
        : t("imports.importReviewView.actionAlreadyImported")}
    </Badge>
  );
}

type ReviewRowProps = {
  row: ImportDraftRow;
  onSelect: (row: ImportDraftRow) => void;
};

function ReviewRow({ row, onSelect }: ReviewRowProps) {
  const { t } = useTranslation();
  const target = row.candidates.find((candidate) => candidate.id === row.linkTransactionId);
  const suggested = row.categorySuggested || row.peopleSuggested;

  return (
    <li>
      <button
        type="button"
        onClick={() => onSelect(row)}
        className="border-border hover:bg-muted flex w-full flex-col gap-2 rounded-lg border p-3 text-left"
      >
        <span className="flex items-start justify-between gap-3">
          <span className="flex min-w-0 flex-col gap-1">
            <Text variant="label" className="truncate">
              {row.description}
            </Text>
            <Text variant="caption">
              {formatDate(row.date)}
              {" · "}
              {row.type === "CREDIT"
                ? t("imports.importReviewView.income")
                : t("imports.importReviewView.expense")}
            </Text>
          </span>
          <Money value={row.amount} tone="bySign" variant="label" />
        </span>
        <span className="flex flex-wrap items-center gap-2">
          <ActionBadge action={row.action} />
          {target && (
            <Text variant="caption">{t("imports.importReviewView.linkedTo", { description: target.description })}</Text>
          )}
          {row.category && <Badge variant="tag">{row.category.description}</Badge>}
          {suggested && <Badge variant="meta">{t("imports.importReviewView.suggested")}</Badge>}
        </span>
      </button>
    </li>
  );
}

/** What the file would do, row by row, with the single commit that applies it. */
export function ImportReviewView({
  fileName,
  rows,
  isCommitting,
  onSelectRow,
  onCommit,
  onDiscard,
}: ImportReviewViewProps) {
  const { t } = useTranslation();
  const { toImport, toIgnore, canCommit } = importCounts(rows);

  return (
    <div className="flex flex-col gap-3">
      <div className="flex items-center justify-between gap-3">
        <Text variant="secondary" className="truncate">
          {fileName}
        </Text>
        <Button type="button" variant="ghost" size="sm" onClick={onDiscard}>
          {t("imports.importReviewView.discard")}
        </Button>
      </div>
      <ul className="flex flex-col gap-2">
        {rows.map((row) => (
          <ReviewRow key={row.id} row={row} onSelect={onSelectRow} />
        ))}
      </ul>
      <div className="bg-background sticky bottom-0 py-3">
        <Button type="button" className="w-full" disabled={!canCommit} isLoading={isCommitting} onClick={onCommit}>
          {t("imports.importReviewView.commit", { toImport, toIgnore })}
        </Button>
      </div>
    </div>
  );
}
