import { useSearchParams } from "react-router-dom";
import { useGetWeek } from "@/api/services/useWeekService";
import { LoadFailedView } from "@/components/feedback/LoadFailedView";
import { LoadingState } from "@/components/feedback/LoadingState";
import { copy } from "@/copy/pt-BR";
import { DayView } from "./components/DayView";
import { MoveSheet } from "./components/MoveSheet";
import { useAgendaFlow } from "./useAgendaFlow";
import { WeekView } from "./WeekView";

export function WeekPage() {
  const [params] = useSearchParams();
  const { data: week, isPending, refetch } = useGetWeek(params.get("start") ?? undefined);
  const flow = useAgendaFlow();

  if (isPending) return <LoadingState />;
  if (!week) return <LoadFailedView message={copy.week.loadFailed} onRetry={() => void refetch()} />;
  const openDay = week.days.find((day) => day.date === flow.openDate);
  if (openDay && flow.moving) {
    return (
      <MoveSheet
        block={flow.moving}
        onPick={flow.pickDay}
        onCancel={flow.cancelMove}
        isPending={flow.isMoving}
        errorMessage={flow.moveError}
      />
    );
  }
  if (openDay) return <DayView day={openDay} onBack={flow.closeDay} onMove={flow.startMove} />;
  return <WeekView week={week} onOpenDay={flow.openDay} reply={flow.reply} onCloseReply={flow.closeReply} />;
}
