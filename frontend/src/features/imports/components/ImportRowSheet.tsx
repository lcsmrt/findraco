import type {
  Category,
  ChangeImportRowRequest,
  Contact,
  ImportDraftRow,
  PlanMember,
  TransactionType,
} from "@/api/dtos";
import { FormField } from "@/components/form/FormField";
import { FormSheet } from "@/components/form/FormSheet";
import { Checkbox } from "@/components/input/base/Checkbox";
import { Input } from "@/components/input/base/Input";
import { RadioGroup, RadioGroupItem } from "@/components/input/base/RadioGroup";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/input/base/Select";
import { Money } from "@/components/money/Money";
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
} from "@/components/sheet/base/Sheet";
import {
  categoryTypeFor,
  isNeutralKind,
  KIND_LABEL_KEYS,
  kindsForType,
} from "@/components/transactions/utils/movementKind";
import { Text } from "@/components/typography/base/Text";
import { formatDate } from "@/utils/dates";
import { zodResolver } from "@hookform/resolvers/zod";
import type { ReactNode } from "react";
import { useForm, useWatch } from "react-hook-form";
import { useTranslation } from "react-i18next";
import {
  EDITABLE_ACTIONS,
  importRowFormSchema,
  personOptions,
  toImportRowBody,
  toImportRowFormValues,
  withoutContacts,
  type ImportRowFormOutput,
  type ImportRowFormValues,
} from "./importRowForm";

// A Select needs a value for "no kind"; the form keeps `null`.
const NORMAL = "NORMAL";

const ACTION_LABEL_KEYS = {
  IMPORT: "imports.importReviewView.actionImport",
  LINK: "imports.importReviewView.actionLink",
  IGNORE: "imports.importReviewView.actionIgnore",
} as const;

/** What the sheet hands the category picker: the container supplies the one wired to the plan's categories. */
export type ImportCategoryFieldProps = {
  id: string;
  value: Category | null;
  onChange: (value: Category | null) => void;
  type: TransactionType;
  disabled: boolean;
};

type ImportRowSheetProps = {
  /** The row being edited; null keeps the sheet closed. */
  row: ImportDraftRow | null;
  onOpenChange: (open: boolean) => void;
  members: PlanMember[];
  contacts: Contact[];
  isSaving: boolean;
  onSave: (row: ImportDraftRow, body: ChangeImportRowRequest["body"]) => void;
  renderCategory: (props: ImportCategoryFieldProps) => ReactNode;
};

type ImportRowFormSheetProps = Omit<ImportRowSheetProps, "row"> & { row: ImportDraftRow };

function ImportRowFormSheet({
  row,
  onOpenChange,
  members,
  contacts,
  isSaving,
  onSave,
  renderCategory,
}: ImportRowFormSheetProps) {
  const { t } = useTranslation();
  const { control, handleSubmit, setValue } = useForm<ImportRowFormValues, unknown, ImportRowFormOutput>({
    resolver: zodResolver(importRowFormSchema),
    defaultValues: toImportRowFormValues(row),
  });
  const [action, kind, people] = useWatch({ control, name: ["action", "kind", "people"] });
  const kinds = kindsForType(row.type);
  const kindLabels = {
    [NORMAL]: t("transactions.kinds.normal"),
    ...Object.fromEntries(kinds.map((option) => [option, t(KIND_LABEL_KEYS[option])])),
  };
  const options = personOptions(row, members, contacts, kind);

  function handleAction(next: string | null) {
    const chosen = EDITABLE_ACTIONS.find((option) => option === next);
    if (!chosen) return;
    setValue("action", chosen);
    // A link needs a target, so the closest candidate (the first) is picked until the member chooses.
    if (chosen === "LINK" && row.linkTransactionId === null) {
      setValue("linkTransactionId", row.candidates[0]?.id ?? null);
    }
  }

  function handleKind(next: string | null, current: typeof kind) {
    const chosen = kinds.find((option) => option === next) ?? null;
    setValue("kind", chosen);
    // A neutral kind takes no category, and a refund sits in an expense category.
    if (isNeutralKind(chosen) || categoryTypeFor(row.type, chosen) !== categoryTypeFor(row.type, current)) {
      setValue("category", null);
    }
    // A contact shares a plain expense only, so a kind leaves the people to the members.
    if (chosen) setValue("people", withoutContacts(people, options), { shouldValidate: true });
  }

  function handlePerson(key: string, isChecked: boolean) {
    setValue("people", isChecked ? [...people, key] : people.filter((item) => item !== key), {
      shouldValidate: true,
    });
  }

  return (
    <FormSheet
      open
      onOpenChange={onOpenChange}
      title={t("imports.importRowSheet.title")}
      onSubmit={handleSubmit((values) => onSave(row, toImportRowBody(values)))}
      isSubmitting={isSaving}
      submitLabel={t("common.save")}
    >
      <Text variant="secondary" as="p">
        {row.sourceText}
      </Text>

      <FormField control={control} name="action" label={t("imports.importRowSheet.action")}>
        {(field) => (
          <Select
            value={field.value}
            items={{
              IMPORT: t(ACTION_LABEL_KEYS.IMPORT),
              ...(row.candidates.length > 0 && { LINK: t(ACTION_LABEL_KEYS.LINK) }),
              IGNORE: t(ACTION_LABEL_KEYS.IGNORE),
            }}
            onValueChange={handleAction}
          >
            <SelectTrigger id={field.id} className="w-full">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              {EDITABLE_ACTIONS.filter((option) => option !== "LINK" || row.candidates.length > 0).map((option) => (
                <SelectItem key={option} value={option}>
                  {t(ACTION_LABEL_KEYS[option])}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        )}
      </FormField>

      {action === "LINK" && (
        <FormField control={control} name="linkTransactionId" label={t("imports.importRowSheet.linkTarget")}>
          {(field) => (
            <RadioGroup
              id={field.id}
              value={field.value}
              onValueChange={(value) => field.onChange(value)}
              aria-label={t("imports.importRowSheet.linkTarget")}
            >
              {row.candidates.map((candidate) => (
                <label key={candidate.id} className="flex items-center gap-2">
                  <RadioGroupItem value={candidate.id} />
                  <Text className="min-w-0 flex-1 truncate">
                    {candidate.description}
                    {" · "}
                    {formatDate(candidate.date)}
                    {candidate.category && ` · ${candidate.category.description}`}
                  </Text>
                </label>
              ))}
            </RadioGroup>
          )}
        </FormField>
      )}

      <FormField control={control} name="description" label={t("imports.importRowSheet.description")}>
        {(field) => <Input {...field} />}
      </FormField>

      <FormField control={control} name="kind" label={t("imports.importRowSheet.kind")}>
        {(field) => (
          <Select
            value={field.value ?? NORMAL}
            items={kindLabels}
            onValueChange={(next) => handleKind(next, field.value)}
          >
            <SelectTrigger id={field.id} className="w-full">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value={NORMAL}>{kindLabels[NORMAL]}</SelectItem>
              {kinds.map((option) => (
                <SelectItem key={option} value={option}>
                  {t(KIND_LABEL_KEYS[option])}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        )}
      </FormField>

      {!isNeutralKind(kind) && (
        <FormField control={control} name="category" label={t("imports.importRowSheet.category")}>
          {(field) =>
            renderCategory({
              id: field.id,
              value: field.value,
              onChange: field.onChange,
              type: categoryTypeFor(row.type, kind),
              disabled: isSaving,
            })
          }
        </FormField>
      )}

      <FormField control={control} name="people" label={t("imports.importRowSheet.people")}>
        {() => (
          <div className="flex flex-col gap-2">
            {options.map(({ key, label }) => (
              <label key={key} className="flex items-center gap-2">
                <Checkbox
                  checked={people.includes(key)}
                  onCheckedChange={(isChecked) => handlePerson(key, isChecked)}
                />
                <Text className="min-w-0 flex-1 truncate">{label}</Text>
              </label>
            ))}
          </div>
        )}
      </FormField>
    </FormSheet>
  );
}

type AlreadyImportedSheetProps = {
  row: ImportDraftRow;
  onOpenChange: (open: boolean) => void;
};

/** A row already in the plan cannot change: the sheet only shows what the bank wrote. */
function AlreadyImportedSheet({ row, onOpenChange }: AlreadyImportedSheetProps) {
  const { t } = useTranslation();

  return (
    <Sheet open onOpenChange={(open) => onOpenChange(open)}>
      <SheetContent>
        <SheetHeader>
          <SheetTitle>{t("imports.importRowSheet.title")}</SheetTitle>
          <SheetDescription>{t("imports.importRowSheet.alreadyImported")}</SheetDescription>
        </SheetHeader>
        <div className="flex flex-col gap-2 px-4">
          <Text variant="label">{row.description}</Text>
          <Text variant="caption">{row.sourceText}</Text>
          <Text variant="caption">{formatDate(row.date)}</Text>
          <Money value={row.amount} tone="bySign" variant="label" />
        </div>
      </SheetContent>
    </Sheet>
  );
}

/** Edits one review row: what it does, what it links to, how it reads and who it belongs to. */
export function ImportRowSheet({ row, ...props }: ImportRowSheetProps) {
  if (!row) return null;
  if (row.action === "ALREADY_IMPORTED") return <AlreadyImportedSheet row={row} onOpenChange={props.onOpenChange} />;
  return <ImportRowFormSheet key={row.id} row={row} {...props} />;
}
