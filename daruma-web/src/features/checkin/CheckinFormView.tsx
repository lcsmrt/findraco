import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import type { StillQuestionResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { RatingField } from "@/components/form/RatingField";
import { YesNoField } from "@/components/form/YesNoField";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { checkinFormSchema, emptyCheckinForm, type CheckinFormValues } from "./checkinForm";

type CheckinFormViewProps = {
  questions: StillQuestionResponse[];
  onSubmit: (values: CheckinFormValues) => void;
  isSubmitting: boolean;
  /** The sentence of the last failed record, if any. */
  errorMessage: string | null;
};

const RATINGS = ["sleepQuality", "stress", "fatigue", "soreness"] as const;

export function CheckinFormView({ questions, onSubmit, isSubmitting, errorMessage }: CheckinFormViewProps) {
  const { control, handleSubmit } = useForm<CheckinFormValues>({
    resolver: zodResolver(checkinFormSchema),
    defaultValues: emptyCheckinForm(questions),
  });

  return (
    <Panel title={copy.checkin.title}>
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-col gap-4">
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
          {isSubmitting ? copy.checkin.submitting : copy.checkin.submit}
        </Button>
      </form>
    </Panel>
  );
}
