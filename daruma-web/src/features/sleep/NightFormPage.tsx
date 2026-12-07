import { useNavigate } from "react-router-dom";
import { useRecordSleep } from "@/api/services/useSleepService";
import { PATHS } from "@/app/routing/paths";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { recordErrorMessage } from "@/lib/recordError";
import { recordedNoticeState } from "@/lib/recordedNotice";
import { NightFormView } from "./NightFormView";

export function NightFormPage() {
  const navigate = useNavigate();
  const { mutate: record, isPending, error } = useRecordSleep();

  return (
    <NightFormView
      isSubmitting={isPending}
      errorMessage={recordErrorMessage(error)}
      onSubmit={({ night, slept, woke, wakeFeeling }) =>
        record(
          { night: night || undefined, slept, woke, wakeFeeling },
          {
            onSuccess: (response) =>
              navigate(PATHS.home, {
                state: recordedNoticeState(copy.sleep.recorded(dayMonth(response.night), response.points.total)),
              }),
          },
        )
      }
    />
  );
}
