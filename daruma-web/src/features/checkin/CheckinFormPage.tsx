import { useNavigate } from "react-router-dom";
import { useRecordCheckin } from "@/api/services/useCheckinService";
import { useGetHome } from "@/api/services/useHomeService";
import { PATHS } from "@/app/routing/paths";
import { LoadFailedView } from "@/components/feedback/LoadFailedView";
import { LoadingState } from "@/components/feedback/LoadingState";
import { recordErrorMessage } from "@/lib/recordError";
import { checkinNotice, recordedNoticeState } from "@/lib/recordedNotice";
import { CheckinFormView } from "./CheckinFormView";

export function CheckinFormPage() {
  const navigate = useNavigate();
  const { data: home, isPending, refetch } = useGetHome();
  const { mutate: record, isPending: isRecording, error } = useRecordCheckin();

  if (isPending) return <LoadingState />;
  if (!home) return <LoadFailedView onRetry={() => void refetch()} />;

  const { stillQuestions, today } = home;
  return (
    <CheckinFormView
      recorded={today.checkin}
      questions={stillQuestions}
      isSubmitting={isRecording}
      errorMessage={recordErrorMessage(error)}
      onSubmit={({ answers, ...ratings }) =>
        record(
          {
            ...ratings,
            answers: stillQuestions.map((question, index) => ({
              condition: question.condition,
              muscleGroup: question.muscleGroup ?? undefined,
              still: answers[index].still,
            })),
          },
          { onSuccess: (response) => navigate(PATHS.home, { state: recordedNoticeState(checkinNotice(response)) }) },
        )
      }
    />
  );
}
