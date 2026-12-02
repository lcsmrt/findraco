import { Category } from "@/api/dtos";
import { Transaction, ParticipantShare } from "@/api/dtos/transaction";
import { PlanMember } from "@/api/dtos/plan";
import { Avatar, AvatarFallback } from "@/components/avatar/base/Avatar";
import { Badge } from "@/components/badge/base/Badge";
import { Button } from "@/components/button/base/Button";
import { TransactionAmount } from "@/components/money/TransactionAmount";
import { Checkbox } from "@/components/input/base/Checkbox";
import { CurrencyInput } from "@/components/input/CurrencyInput";
import { Input } from "@/components/input/base/Input";
import { Popover, PopoverContent, PopoverTrigger } from "@/components/popover/base/Popover";
import { Text } from "@/components/typography/base/Text";
import { toCents } from "@/utils/money";
import { datePlaceholder, formatDate, parseDate, toIsoDate } from "@/utils/dates";
import { getFirstAndLastInitials } from "@/utils/string/formatters";
import { maskDate } from "@/utils/string/masks";
import { isValid } from "date-fns";
import { CheckIcon, CopyIcon, PencilIcon, Trash2Icon, UsersIcon } from "lucide-react";
import { useState } from "react";
import { categoryTypeFor, isNeutralKind } from "@/components/transactions/utils/movementKind";
import { CategoryCombobox } from "@/components/transactions/CategoryCombobox";
import { TransactionBadges } from "./TransactionBadges";
import type { InlineSaveBody } from "./transactionColumns";
import { useTranslation } from "react-i18next";

type EditableCellProps = {
  transaction: Transaction;
  onSave: (transaction: Transaction, body: InlineSaveBody) => void;
};

function EditableDescriptionCell({ transaction, onSave }: EditableCellProps) {
  const { t } = useTranslation();

  const [editing, setEditing] = useState(false);
  const [draft, setDraft] = useState(transaction.description);

  function commit() {
    const trimmed = draft.trim();
    if (trimmed && trimmed !== transaction.description) {
      onSave(transaction, { description: trimmed });
    } else {
      setDraft(transaction.description);
    }
    setEditing(false);
  }

  if (!transaction.permissions.edit) {
    return <span>{transaction.description}</span>;
  }

  if (!editing) {
    return (
      <span
        className="cursor-text decoration-dotted underline-offset-2 hover:underline"
        onClick={() => {
          setDraft(transaction.description);
          setEditing(true);
        }}
      >
        {transaction.description}
      </span>
    );
  }

  return (
    <Input
      autoFocus
      aria-label={t("transactions.editableDescriptionCell.description")}
      value={draft}
      onChange={(e) => setDraft(e.target.value)}
      onBlur={commit}
      onKeyDown={(e) => {
        if (e.key === "Enter") commit();
        if (e.key === "Escape") {
          setDraft(transaction.description);
          setEditing(false);
        }
      }}
      className="h-7 min-w-40"
    />
  );
}

export function EditableAmountCell({ transaction, onSave }: EditableCellProps) {
  const { t } = useTranslation();

  const { amount, type } = transaction;
  const [editing, setEditing] = useState(false);
  const [draft, setDraft] = useState<number | null>(null);

  function commit() {
    if (draft !== null && draft > 0 && toCents(draft) !== toCents(amount)) {
      onSave(transaction, { amount: draft });
    }
    setEditing(false);
  }

  if (!transaction.permissions.edit) {
    return <TransactionAmount amount={amount} type={type} />;
  }

  if (!editing) {
    return (
      <div
        className="cursor-text decoration-dotted underline-offset-2 hover:underline"
        onClick={() => {
          setDraft(amount);
          setEditing(true);
        }}
      >
        <TransactionAmount amount={amount} type={type} />
      </div>
    );
  }

  return (
    <CurrencyInput
      autoFocus
      aria-label={t("common.amount")}
      value={draft}
      onValueChange={setDraft}
      onBlur={commit}
      onKeyDown={(e) => {
        if (e.key === "Enter") commit();
        if (e.key === "Escape") setEditing(false);
      }}
      className="h-7 w-32 tabular-nums"
    />
  );
}

export function EditableCategoryCell({ transaction, onSave }: EditableCellProps) {
  const { category, type, kind } = transaction;
  const [editing, setEditing] = useState(false);

  function handleValueChange(newCategory: Category | null | undefined) {
    if (newCategory != null) {
      onSave(transaction, { categoryId: newCategory.id });
    }
    setEditing(false);
  }

  function handleOpenChange(open: boolean) {
    if (!open) setEditing(false);
  }

  const display = category ? (
    <Badge variant="tag">{category.description}</Badge>
  ) : (
    <Text variant="caption" className="text-muted-foreground/50">
      —
    </Text>
  );

  // A neutral movement has no category, and the API refuses one.
  if (!transaction.permissions.edit || isNeutralKind(kind)) {
    return display;
  }

  if (!editing) {
    return (
      <div className="cursor-pointer" onClick={() => setEditing(true)}>
        {display}
      </div>
    );
  }

  return (
    <div className="min-w-44">
      <CategoryCombobox
        value={category ?? null}
        onValueChange={handleValueChange}
        type={categoryTypeFor(type, kind)}
        defaultOpen
        onOpenChange={handleOpenChange}
      />
    </div>
  );
}

export function EditableDateCell({ transaction, onSave }: EditableCellProps) {
  const { t } = useTranslation();

  const displayDate = formatDate(transaction.startDate);
  const [editing, setEditing] = useState(false);
  const [draft, setDraft] = useState("");

  function commit() {
    const parsed = parseDate(draft);
    if (isValid(parsed)) {
      const newStartDate = toIsoDate(parsed);
      if (newStartDate !== transaction.startDate.split("T")[0]) {
        onSave(transaction, { startDate: newStartDate });
      }
    }
    setEditing(false);
  }

  if (!transaction.permissions.edit) {
    return <span>{displayDate}</span>;
  }

  if (!editing) {
    return (
      <span
        className="cursor-text decoration-dotted underline-offset-2 hover:underline"
        onClick={() => {
          setDraft(displayDate);
          setEditing(true);
        }}
      >
        {displayDate}
      </span>
    );
  }

  return (
    <Input
      autoFocus
      aria-label={t("transactions.editableDateCell.date")}
      value={draft}
      placeholder={datePlaceholder()}
      onChange={(e) => setDraft(maskDate(e.target.value))}
      onBlur={commit}
      onKeyDown={(e) => {
        if (e.key === "Enter") commit();
        if (e.key === "Escape") setEditing(false);
      }}
      className="h-7 w-28"
    />
  );
}

function ParticipantsSummary({ participants }: { participants: ParticipantShare[] }) {
  const { t } = useTranslation();

  if (participants.length === 0) {
    return (
      <Text variant="caption" className="text-muted-foreground/50">
        —
      </Text>
    );
  }

  if (participants.length === 1) {
    const [participant] = participants;
    return (
      <span className="inline-flex items-center gap-1.5">
        <Avatar size="sm">
          <AvatarFallback>{getFirstAndLastInitials(participant.name)}</AvatarFallback>
        </Avatar>
        <Text>{participant.name}</Text>
      </span>
    );
  }

  const names = participants.map((p) => p.name).join(", ");
  // A contact is not a member to count: her name is on the row, so the split reads at a glance.
  const hasContact = participants.some((p) => p.contactId != null);
  return (
    <Badge variant="meta" className="max-w-48 gap-1" title={names}>
      <UsersIcon className="h-3 w-3 shrink-0" />
      <span className="truncate">
        {hasContact ? names : t("transactions.transactionCells.people", { count: participants.length })}
      </span>
    </Badge>
  );
}

function EditableParticipantsCell({
  transaction,
  members,
  onSave,
}: {
  transaction: Transaction;
  members: PlanMember[];
  onSave: (transaction: Transaction, body: InlineSaveBody) => void;
}) {
  const { t } = useTranslation();

  const [open, setOpen] = useState(false);
  const [draft, setDraft] = useState<number[]>([]);

  function handleOpenChange(next: boolean) {
    if (next) {
      setDraft(transaction.participants.flatMap((p) => (p.id === null ? [] : [p.id])));
    } else {
      const original = transaction.participants
        .flatMap((p) => (p.id === null ? [] : [p.id]))
        .sort()
        .join(",");
      const current = [...draft].sort().join(",");
      if (original !== current) {
        onSave(transaction, {
          participants: draft.map((memberId) => ({ memberId })),
          splitMode: "EQUAL",
        });
      }
    }
    setOpen(next);
  }

  function toggle(userId: number) {
    setDraft((prev) =>
      prev.includes(userId) ? prev.filter((x) => x !== userId) : [...prev, userId],
    );
  }

  return (
    <Popover open={open} onOpenChange={handleOpenChange}>
      <PopoverTrigger
        render={
          <button
            type="button"
            className="cursor-pointer rounded text-left decoration-dotted underline-offset-2 hover:underline"
          />
        }
      >
        <ParticipantsSummary participants={transaction.participants} />
      </PopoverTrigger>
      <PopoverContent
        align="start"
        className="w-56 gap-1"
        aria-label={t("transactions.editableParticipantsCell.participants")}
      >
        {members.map((member) => (
          <label
            key={member.userId}
            className="hover:bg-muted flex cursor-pointer items-center gap-2 rounded px-1.5 py-1"
          >
            <Checkbox
              checked={draft.includes(member.userId)}
              onCheckedChange={() => toggle(member.userId)}
            />
            <Text className="flex-1">{member.name}</Text>
          </label>
        ))}
      </PopoverContent>
    </Popover>
  );
}

type DescriptionCellProps = EditableCellProps;

export function DescriptionCell({ transaction, onSave }: DescriptionCellProps) {
  return (
    <div className="flex items-center gap-1.5">
      <EditableDescriptionCell transaction={transaction} onSave={onSave} />
      <TransactionBadges transaction={transaction} />
    </div>
  );
}

type ParticipantsCellProps = {
  transaction: Transaction;
  members: PlanMember[];
  canEdit?: boolean;
  onSave: (transaction: Transaction, body: InlineSaveBody) => void;
};

export function ParticipantsCell({ transaction, members, canEdit, onSave }: ParticipantsCellProps) {
  // A neutral movement is the user's own: the API refuses anyone else on it. The cell lists members only, so
  // saving a row with a contact's share from here would drop that share: its form changes it instead.
  const hasContactShare = transaction.participants.some((participant) => participant.contactId != null);
  if (!canEdit || !transaction.permissions.edit || isNeutralKind(transaction.kind) || hasContactShare) {
    return <ParticipantsSummary participants={transaction.participants} />;
  }
  return <EditableParticipantsCell transaction={transaction} members={members} onSave={onSave} />;
}

type ActionsCellProps = {
  transaction: Transaction;
  isDeleting?: boolean;
  onDuplicate: (transaction: Transaction) => void;
  onEdit: (transaction: Transaction) => void;
  onDelete: (transaction: Transaction) => void;
  /** Present only for a row the member may confirm. */
  onConfirm?: (transaction: Transaction) => void;
};

export function ActionsCell({
  transaction,
  isDeleting,
  onDuplicate,
  onEdit,
  onDelete,
  onConfirm,
}: ActionsCellProps) {
  const { t } = useTranslation();

  return (
    <div className="flex items-center justify-end gap-1 opacity-100 transition-opacity sm:opacity-0 sm:group-focus-within/row:opacity-100 sm:group-hover/row:opacity-100">
      {onConfirm && (
        <Button
          type="button"
          size="icon"
          variant="ghost"
          className="text-muted-foreground hover:bg-accent hover:text-foreground rounded p-1"
          aria-label={t("common.confirm")}
          onClick={() => onConfirm(transaction)}
        >
          <CheckIcon className="h-4 w-4" />
        </Button>
      )}
      <Button
        type="button"
        size="icon"
        variant="ghost"
        className="text-muted-foreground hover:bg-accent hover:text-foreground rounded p-1"
        aria-label={t("transactions.actionsCell.duplicate")}
        onClick={() => onDuplicate(transaction)}
      >
        <CopyIcon className="h-4 w-4" />
      </Button>
      {transaction.permissions.edit && (
        <Button
          type="button"
          size="icon"
          variant="ghost"
          className="text-muted-foreground hover:bg-accent hover:text-foreground rounded p-1"
          aria-label={t("transactions.actionsCell.edit")}
          onClick={() => onEdit(transaction)}
        >
          <PencilIcon className="h-4 w-4" />
        </Button>
      )}
      {transaction.permissions.delete && (
        <Button
          type="button"
          size="icon"
          variant="ghost"
          className="text-muted-foreground hover:bg-accent hover:text-destructive rounded p-1"
          aria-label={t("common.delete")}
          disabled={isDeleting}
          onClick={() => onDelete(transaction)}
        >
          <Trash2Icon className="h-4 w-4" />
        </Button>
      )}
    </div>
  );
}
