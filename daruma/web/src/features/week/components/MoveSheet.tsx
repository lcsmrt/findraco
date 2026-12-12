import type { AgendaBlockResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { Notice } from "@/components/feedback/Notice";
import { Panel } from "@/components/panel/Panel";
import { copy } from "@/copy/pt-BR";
import { weekdayDay } from "@/lib/dates";

type MoveSheetProps = {
  block: AgendaBlockResponse;
  /** The day picked, as an ISO date. */
  onPick: (day: string) => void;
  onCancel: () => void;
  isPending: boolean;
  /** Why the move failed, when it did. */
  errorMessage?: string | null;
};

/** The days a block can move to, one button each. */
export function MoveSheet({ block, onPick, onCancel, isPending, errorMessage }: MoveSheetProps) {
  return (
    <Panel title={copy.week.move.title(block.title)}>
      {errorMessage && <Notice tone="error" title={errorMessage} />}
      <div className="flex flex-wrap gap-3">
        {block.movableDays.map((day) => (
          <Button key={day} variant="outline" disabled={isPending} onClick={() => onPick(day)}>
            {weekdayDay(day)}
          </Button>
        ))}
      </div>
      <Button variant="outline" onClick={onCancel} className="self-start">
        {copy.week.move.cancel}
      </Button>
    </Panel>
  );
}
