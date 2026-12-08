import { useId, useState } from "react";
import type { WeekDayResponse } from "@/api/dtos";
import { Icon } from "@/components/icon/Icon";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { weekGrid, type GridRow } from "../utils/weekGrid";

type AgendaPanelProps = {
  days: WeekDayResponse[];
  /** ISO date of the game day: it tells a planned day that is still ahead from one that was missed. */
  gameDay: string;
};

const COLUMNS = ["night", "checkin", "training", "reading"] as const;
const ROW_GRID = "grid grid-cols-[4rem_repeat(4,minmax(0,1fr))_1.5rem] items-center gap-2";

function DayRow({ row }: { row: GridRow }) {
  const [open, setOpen] = useState(false);
  const detailId = useId();
  return (
    <li className="flex flex-col">
      <button
        type="button"
        aria-expanded={open}
        aria-controls={open ? detailId : undefined}
        onClick={() => setOpen((value) => !value)}
        className={`${ROW_GRID} min-h-11 text-left text-ink focus-visible:outline-2 focus-visible:outline-ring`}
      >
        <Text variant="label">{row.label}</Text>
        {COLUMNS.map((column) => (
          <Text key={column} variant="body" className="text-center">
            <span className="sr-only">{copy.week.columns[column]} </span>
            {row.marks[column]}
          </Text>
        ))}
        <Icon name={open ? "chevron-down" : "chevron-right"} />
      </button>
      {open && (
        <ul id={detailId} className="flex flex-col gap-1 pb-3">
          {(row.detail.length > 0 ? row.detail : [copy.week.day.nothing]).map((line) => (
            <li key={line}>
              <Text variant="secondary">{line}</Text>
            </li>
          ))}
        </ul>
      )}
    </li>
  );
}

/** One row per day with a column per habit; tapping a row opens what the day holds. */
export function AgendaPanel({ days, gameDay }: AgendaPanelProps) {
  return (
    <Panel title={copy.week.agenda.title}>
      <div aria-hidden className={`${ROW_GRID} text-ink-muted`}>
        <span />
        {COLUMNS.map((column) => (
          <Text key={column} variant="caption" className="whitespace-nowrap text-center">
            {copy.week.columns[column]}
          </Text>
        ))}
        <span />
      </div>
      <ul className="flex flex-col">
        {weekGrid(days, gameDay).map((row) => (
          <DayRow key={row.date} row={row} />
        ))}
      </ul>
    </Panel>
  );
}
