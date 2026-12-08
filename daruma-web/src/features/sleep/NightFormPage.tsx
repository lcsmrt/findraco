import { useNavigate } from "react-router-dom";
import { useGetHome } from "@/api/services/useHomeService";
import { useRecordSleep } from "@/api/services/useSleepService";
import { PATHS } from "@/app/routing/paths";
import { LoadFailedView } from "@/components/feedback/LoadFailedView";
import { LoadingState } from "@/components/feedback/LoadingState";
import { recordErrorMessage } from "@/lib/recordError";
import { nightNotice, recordedNoticeState } from "@/lib/recordedNotice";
import { NightFormView } from "./NightFormView";

export function NightFormPage() {
  const navigate = useNavigate();
  const { data: home, isPending, refetch } = useGetHome();
  const { mutate: record, isPending: isRecording, error } = useRecordSleep();

  if (isPending) return <LoadingState />;
  if (!home) return <LoadFailedView onRetry={() => void refetch()} />;

  return (
    <NightFormView
      today={home.today}
      isSubmitting={isRecording}
      errorMessage={recordErrorMessage(error)}
      onSubmit={({ night, slept, woke, wakeFeeling }) =>
        record(
          { night: night || undefined, slept, woke, wakeFeeling },
          { onSuccess: (response) => navigate(PATHS.home, { state: recordedNoticeState(nightNotice(response)) }) },
        )
      }
    />
  );
}
