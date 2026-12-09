import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import type { CheckinResponse, StillQuestionResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { RatingField } from "@/components/form/RatingField";
import { YesNoField } from "@/components/form/YesNoField";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { checkinFormSchema, checkinFormDefaults, type CheckinFormValues } from "./checkinForm";

type CheckinFormViewProps = {
  /** Today's check-in, when it was already made: the form opens with its ratings. */
  recorded: CheckinResponse | null | undefined;
  questions: StillQuestionResponse[];
  onSubmit: (values: CheckinFormValues) => void;
  isSubmitting: boolean;
  /** The sentence of the last failed record, if any. */
  errorMessage: string | null;
};

const RATINGS = ["sleepQuality", "stress", "fatigue", "soreness"] as const;

export function CheckinFormView({ recorded, questions, onSubmit, isSubmitting, errorMessage }: CheckinFormViewProps) {
  const { control, handleSubmit } = useForm<CheckinFormValues>({
    resolver: zodResolver(checkinFormSchema),
    defaultValues: checkinFormDefaults(questions, recorded),
  });

  return (
    <Panel>
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-col gap-4">
        {recorded && (
          <Text variant="secondary" as="p">
            {copy.checkin.alreadyDone}
          </Text>
        )}
        {RATINGS.map((name) => (
          <RatingField
            key={name}
            control={control}
            name={name}
            label={copy.checkin[name]}
            max={7}
            anchors={copy.checkin.anchors[name]}
            goodEnd={name === "sleepQuality" ? "max" : "min"}
          />
        ))}
        {questions.map((question, index) => (
          <YesNoField key={`${question.condition}-${question.muscleGroup ?? ""}`} control={control} name={`answers.${index}.still`} label={question.text} />
        ))}
        {errorMessage && (
          <div role="alert">
            <Text as="p" variant="label" className="text-danger">
              {errorMessage}
            </Text>
          </div>
        )}
        <Button type="submit" block disabled={isSubmitting}>
          {isSubmitting ? copy.checkin.submitting : recorded ? copy.checkin.correct : copy.checkin.submit}
        </Button>
      </form>
    </Panel>
  );
}
