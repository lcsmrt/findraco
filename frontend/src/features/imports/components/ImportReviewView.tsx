import type { ImportAction, ImportDraftRow, ImportLinkCandidate } from "@/api/dtos";
import { Badge } from "@/components/badge/base/Badge";
import { Button } from "@/components/button/base/Button";
import { Money } from "@/components/money/Money";
import { KIND_LABEL_KEYS } from "@/components/transactions/utils/movementKind";
import { Text } from "@/components/typography/base/Text";
import { formatDate } from "@/utils/dates";
import { useTranslation } from "react-i18next";
import { importCounts } from "../utils/importCounts";

type ImportReviewViewProps = {
  fileName: string;
  rows: ImportDraftRow[];
  isCommitting: boolean;
  onSelectRow: (row: ImportDraftRow) => void;
  onLinkNearMatch: (row: ImportDraftRow, transactionId: number) => void;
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
        {t("imports.importReviewView.new")}
      </Badge>
    );
  }
  if (action === "LINK") {
    return (
      <Badge variant="status" tone="warning">
        {t("imports.importReviewView.recorded")}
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

type NewRowDetailsProps = {
  row: ImportDraftRow;
};

/** The transaction a new row will create: its kind, category and people, each marked when the app guessed it. */
function NewRowDetails({ row }: NewRowDetailsProps) {
  const { t } = useTranslation();
  function mark(value: string, suggested: boolean) {
    return suggested ? t("imports.importReviewView.suggestedValue", { value }) : value;
  }
  const parts: string[] = [];
  // Only the app fills a kind before the member touches the row.
  if (row.kind) parts.push(mark(t(KIND_LABEL_KEYS[row.kind]), !row.touched));
  if (row.category) parts.push(mark(row.category.description, row.categorySuggested));
  else if (!row.kind) parts.push(t("imports.importReviewView.noCategory"));
  if (row.people.length > 0) {
    parts.push(
      mark(
        row.people.map((person) => person.name).join(", "),
        row.peopleSuggested,
      ),
    );
  }

  return <Text variant="caption">{parts.join(" · ")}</Text>;
}

type MatchedRowProps = {
  row: ImportDraftRow;
  recorded: ImportLinkCandidate;
};

/** A row that confirms what the member recorded: their transaction first, the bank text below it. */
function MatchedRow({ row, recorded }: MatchedRowProps) {
  const { t } = useTranslation();
  const details = [
    formatDate(recorded.date),
    recorded.category?.description,
    recorded.people.map((person) => person.name).join(", "),
  ].filter(Boolean);
  const changes: string[] = [];
  if (recorded.date !== row.date) {
    changes.push(t("imports.importReviewView.dateMoves", { date: formatDate(row.date) }));
  }
  if (recorded.status !== "ACTUAL") changes.push(t("imports.importReviewView.becomesConfirmed"));

  return (
    <>
      <span className="flex items-start justify-between gap-3">
        <span className="flex min-w-0 flex-col gap-1">
          <Text variant="label" className="truncate">
            {recorded.description}
          </Text>
          <Text variant="caption">{details.join(" · ")}</Text>
          <Text variant="caption" className="truncate">
            {row.sourceText}
          </Text>
        </span>
        <Money value={row.amount} tone="bySign" variant="label" />
      </span>
      <span className="flex flex-wrap items-center gap-2">
        <ActionBadge action={row.action} />
        {changes.map((change) => (
          <Text key={change} variant="caption">
            {change}
          </Text>
        ))}
      </span>
    </>
  );
}

type PlainRowProps = {
  row: ImportDraftRow;
};

function PlainRow({ row }: PlainRowProps) {
  const { t } = useTranslation();

  return (
    <>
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
          {row.action === "IMPORT" && <NewRowDetails row={row} />}
        </span>
        <Money value={row.amount} tone="bySign" variant="label" />
      </span>
      <span className="flex flex-wrap items-center gap-2">
        <ActionBadge action={row.action} />
        {row.action !== "IMPORT" && row.category && <Badge variant="tag">{row.category.description}</Badge>}
      </span>
    </>
  );
}

type ReviewRowProps = {
  row: ImportDraftRow;
  onSelect: (row: ImportDraftRow) => void;
  onLinkNearMatch: (row: ImportDraftRow, transactionId: number) => void;
};

function ReviewRow({ row, onSelect, onLinkNearMatch }: ReviewRowProps) {
  const { t } = useTranslation();
  const nearMatch = row.action === "IMPORT" ? row.nearMatches[0] : undefined;

  return (
    <li className="flex flex-col gap-1">
      <button
        type="button"
        onClick={() => onSelect(row)}
        className="border-border hover:bg-muted flex w-full flex-col gap-2 rounded-lg border p-3 text-left"
      >
        {row.action === "LINK" && row.linked ? (
          <MatchedRow row={row} recorded={row.linked} />
        ) : (
          <PlainRow row={row} />
        )}
      </button>
      {nearMatch && (
        <div className="flex items-center justify-between gap-2 px-3">
          <Text variant="caption" className="min-w-0 flex-1">
            {t("imports.importReviewView.similarTo", {
              description: nearMatch.description,
              date: formatDate(nearMatch.date),
            })}
          </Text>
          <Button type="button" variant="outline" size="sm" onClick={() => onLinkNearMatch(row, nearMatch.id)}>
            {t("imports.importReviewView.isThis")}
          </Button>
        </div>
      )}
    </li>
  );
}

/** What the file would do, row by row, with the single commit that applies it. */
export function ImportReviewView({
  fileName,
  rows,
  isCommitting,
  onSelectRow,
  onLinkNearMatch,
  onCommit,
  onDiscard,
}: ImportReviewViewProps) {
  const { t } = useTranslation();
  const counts = importCounts(rows);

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
          <ReviewRow key={row.id} row={row} onSelect={onSelectRow} onLinkNearMatch={onLinkNearMatch} />
        ))}
      </ul>
      <div className="bg-background sticky bottom-0 py-3">
        <Button type="button" className="w-full" disabled={!counts.canCommit} isLoading={isCommitting} onClick={onCommit}>
          {t("imports.importReviewView.commit", counts)}
        </Button>
      </div>
    </div>
  );
}
