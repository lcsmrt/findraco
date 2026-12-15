import type { RecordResponse } from "@/api/dtos";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { formatLoad } from "@/lib/load";
import { formatNumber } from "@/lib/numbers";

type RecordsPanelProps = {
  records: RecordResponse[];
};

export function RecordsPanel({ records }: RecordsPanelProps) {
  if (records.length === 0) return null;
  return (
    <Panel title={copy.sheet.records.title}>
      <ul className="flex flex-col gap-1">
        {records.map((record) => (
          <li key={`${record.kind}-${record.label}`}>
            <Text variant="body">
              {record.kind === "HEAVIEST_SET" && record.reps != null
                ? copy.sheet.records.heaviestSet(record.label, formatLoad(record.value, record.bodyweight), record.reps, dayMonth(record.date))
                : copy.sheet.records.row(record.label, formatNumber(record.value), record.unit, dayMonth(record.date))}
            </Text>
          </li>
        ))}
      </ul>
    </Panel>
  );
}
