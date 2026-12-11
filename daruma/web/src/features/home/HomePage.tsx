import { useLocation } from "react-router-dom";
import { useAddFocus, useRemoveFocus } from "@/api/services/useFocusService";
import { useGetHome } from "@/api/services/useHomeService";
import { useAnswerQuestion } from "@/api/services/useQuestionService";
import { useRecordReading } from "@/api/services/useReadingService";
import { useRecordSleep } from "@/api/services/useSleepService";
import { LoadFailedView } from "@/components/feedback/LoadFailedView";
import { LoadingState } from "@/components/feedback/LoadingState";
import { recordErrorMessage } from "@/lib/recordError";
import { recordedNoticeOf } from "@/lib/recordedNotice";
import { HomeView } from "./components/HomeView";

export function HomePage() {
  const { data: home, isPending, refetch } = useGetHome();
  const recorded = recordedNoticeOf(useLocation().state);
  const addFocus = useAddFocus();
  const removeFocus = useRemoveFocus();
  const recordSleep = useRecordSleep();
  const recordReading = useRecordReading();
  const answerQuestion = useAnswerQuestion();

  if (isPending) return <LoadingState />;
  if (!home) return <LoadFailedView onRetry={() => void refetch()} />;
  return (
    <HomeView
      home={home}
      recorded={recorded}
      focus={{
        onAdd: (habit) => addFocus.mutate(habit),
        onRemove: (habit) => removeFocus.mutate(habit),
        isPending: addFocus.isPending || removeFocus.isPending,
        errorMessage: recordErrorMessage(addFocus.error ?? removeFocus.error),
      }}
      questions={{
        onSleep: (question, times) => recordSleep.mutate({ night: question.day, ...times }),
        onReading: (question, reading) => recordReading.mutate({ ...reading, day: question.day }),
        onDecline: (question) => answerQuestion.mutate({ habit: question.habit, day: question.day }),
        isPending: recordSleep.isPending || recordReading.isPending || answerQuestion.isPending,
        errorMessage: recordErrorMessage(recordSleep.error ?? recordReading.error ?? answerQuestion.error),
      }}
    />
  );
}
