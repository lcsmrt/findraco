import { useNavigate } from "react-router-dom";
import { useRecordSleep } from "@/api/services/useSleepService";
import { PATHS } from "@/app/routing/paths";
import { recordErrorMessage } from "@/lib/recordError";
import { nightNotice, recordedNoticeState } from "@/lib/recordedNotice";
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
            onSuccess: (response) => navigate(PATHS.home, { state: recordedNoticeState(nightNotice(response)) }),
          },
        )
      }
    />
  );
}
