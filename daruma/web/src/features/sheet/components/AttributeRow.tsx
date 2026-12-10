import { useId, useState, type ReactNode } from "react";
import { Link } from "react-router-dom";
import type { LevelResponse } from "@/api/dtos";
import { Icon } from "@/components/icon/Icon";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

type AttributeRowProps = {
  title: string;
  /** The attribute's level: the row is a button that opens its detail. */
  level?: LevelResponse | null;
  /** Without a level, the line says what earns the first one; `to` makes it a link. */
  empty?: { text: string; to?: string };
  /** A secondary line under the level line. */
  note?: string;
  /** The detail, rendered only while the row is open. */
  children: ReactNode;
};

function EmptyLine({ title, empty }: { title: string; empty: { text: string; to?: string } }) {
  if (!empty.to) return <Text variant="body">{`${copy.sheet.emptyLine(title)}${empty.text}`}</Text>;
  return (
    <Text variant="body">
      {copy.sheet.emptyLine(title)}
      <Link to={empty.to} className="underline">
        {empty.text}
      </Link>
    </Text>
  );
}

/** One attribute of the Ficha: one line with its tier, division and next step; tapping it opens where you are and why. */
export function AttributeRow({ title, level, empty, note, children }: AttributeRowProps) {
  const [open, setOpen] = useState(false);
  const detailId = useId();
  if (!level) {
    return (
      <li className="flex flex-col gap-1 py-2">
        {empty && <EmptyLine title={title} empty={empty} />}
      </li>
    );
  }
  return (
    <li className="flex flex-col">
      <button
        type="button"
        aria-expanded={open}
        aria-controls={open ? detailId : undefined}
        onClick={() => setOpen((value) => !value)}
        className="flex min-h-11 items-center justify-between gap-2 text-left text-ink focus-visible:outline-2 focus-visible:outline-ring"
      >
        <Text variant="body" className="text-balance">
          {copy.sheet.line(title, level.name, level.next ?? null)}
        </Text>
        <Icon name={open ? "chevron-down" : "chevron-right"} />
      </button>
      {note && <Text variant="secondary">{note}</Text>}
      {open && (
        <div id={detailId} className="flex flex-col gap-2 pb-3">
          {children}
        </div>
      )}
    </li>
  );
}
