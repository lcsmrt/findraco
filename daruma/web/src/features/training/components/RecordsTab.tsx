import { useState } from "react";
import type { EvolutionLineResponse, RecentRecordResponse } from "@/api/dtos";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { formatLoad } from "@/lib/load";
import { latestRecordDay } from "../utils/evolutionText";

type RecordsTabProps = {
  evolution: EvolutionLineResponse[];
  recentRecords: RecentRecordResponse[];
};

function lineKey(line: EvolutionLineResponse): string {
  return `${line.exercise}-${line.machine ?? ""}-${line.gym ?? ""}-${line.unilateral}`;
}

function RecordTable({ line }: { line: EvolutionLineResponse }) {
  const columns = copy.evolution.records.columns;
  return (
    <table className="w-full text-left">
      <thead>
        <tr>
          <th scope="col">
            <Text variant="caption">{columns.reps}</Text>
          </th>
          <th scope="col">
            <Text variant="caption">{columns.load}</Text>
          </th>
          <th scope="col">
            <Text variant="caption">{columns.day}</Text>
          </th>
        </tr>
      </thead>
      <tbody>
        {line.records.map((record) => (
          <tr key={record.reps}>
            <td>
              <Text variant="body" numeric>
                {record.reps}
              </Text>
            </td>
            <td>
              <Text variant="body" numeric>
                {formatLoad(record.kg, line.bodyweight)}
              </Text>
            </td>
            <td>
              <Text variant="secondary">{dayMonth(record.day)}</Text>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

/** Recordes: the five newest records, then one row per line that opens its table of the heaviest load per reps. */
export function RecordsTab({ evolution, recentRecords }: RecordsTabProps) {
  const [open, setOpen] = useState<string | null>(null);
  const text = copy.evolution.records;
  const withRecords = evolution.filter((line) => line.records.length > 0);
  return (
    <>
      <Panel title={text.recent}>
        <ul className="flex flex-col gap-2">
          {recentRecords.map((record) => (
            <li key={`${record.name}-${record.machine ?? ""}-${record.gym ?? ""}-${record.unilateral}-${record.reps}`} className="flex justify-between gap-2">
              <Text variant="body">{copy.evolution.heading(record.name, record.machine ?? null, record.gym ?? null, record.unilateral)}</Text>
              <Text variant="secondary" numeric>
                {`${text.row(formatLoad(record.kg, record.bodyweight), record.reps)} · ${dayMonth(record.day)}`}
              </Text>
            </li>
          ))}
        </ul>
      </Panel>
      <Panel title={text.byExercise}>
        <Text variant="caption" as="p">
          {text.hint}
        </Text>
        <ul className="flex flex-col gap-2">
          {withRecords.map((line) => {
            const key = lineKey(line);
            const name = copy.evolution.heading(line.name, line.machine ?? null, line.gym ?? null, line.unilateral);
            return (
              <li key={key} className="flex flex-col gap-2">
                <button
                  type="button"
                  aria-expanded={open === key}
                  onClick={() => setOpen(open === key ? null : key)}
                  className="flex min-h-11 flex-col items-start text-left focus-visible:outline-2 focus-visible:outline-ring"
                >
                  <Text variant="label">{name}</Text>
                  <Text variant="caption">{text.summary(line.records.length, dayMonth(latestRecordDay(line.records)))}</Text>
                </button>
                {open === key && <RecordTable line={line} />}
              </li>
            );
          })}
        </ul>
      </Panel>
    </>
  );
}
