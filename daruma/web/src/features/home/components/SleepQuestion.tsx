import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import type { DailyQuestionResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { TimeField } from "@/components/form/TimeField";
import { copy } from "@/copy/pt-BR";
import { sleepQuestionSchema, type SleepQuestionValues } from "../utils/questionForms";

type SleepQuestionProps = {
  question: DailyQuestionResponse;
  onConfirm: (times: SleepQuestionValues) => void;
  onDecline: () => void;
  disabled: boolean;
};

/** The night's bedtime and wake time, filled with what is known, to confirm or to say it is not remembered. */
export function SleepQuestion({ question, onConfirm, onDecline, disabled }: SleepQuestionProps) {
  const { control, handleSubmit } = useForm<SleepQuestionValues>({
    resolver: zodResolver(sleepQuestionSchema),
    defaultValues: { slept: question.slept ?? "", woke: question.woke ?? "" },
  });
  return (
    <form onSubmit={handleSubmit(onConfirm)} noValidate className="flex flex-col gap-3">
      <TimeField control={control} name="slept" label={copy.sleep.slept} />
      <TimeField control={control} name="woke" label={copy.sleep.woke} />
      <div className="flex flex-wrap gap-3">
        <Button type="submit" disabled={disabled}>
          {copy.home.questions.confirm}
        </Button>
        <Button variant="outline" onClick={onDecline} disabled={disabled}>
          {copy.home.questions.dontRemember}
        </Button>
      </div>
    </form>
  );
}
