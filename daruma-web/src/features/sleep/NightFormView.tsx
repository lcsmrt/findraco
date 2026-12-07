import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { Button } from "@/components/button/Button";
import { FormField } from "@/components/form/FormField";
import { TimeField } from "@/components/form/TimeField";
import { RatingField } from "@/components/form/RatingField";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { EMPTY_NIGHT_FORM, nightFormSchema, type NightFormValues } from "./nightForm";

type NightFormViewProps = {
  onSubmit: (values: NightFormValues) => void;
  isSubmitting: boolean;
  /** The sentence of the last failed record, if any. */
  errorMessage: string | null;
};

export function NightFormView({ onSubmit, isSubmitting, errorMessage }: NightFormViewProps) {
  const { control, handleSubmit } = useForm<NightFormValues>({
    resolver: zodResolver(nightFormSchema),
    defaultValues: EMPTY_NIGHT_FORM,
  });

  return (
    <Panel title={copy.sleep.title}>
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-col gap-4">
        <FormField control={control} name="night" label={copy.sleep.night} type="date" />
        <TimeField control={control} name="slept" label={copy.sleep.slept} />
        <TimeField control={control} name="woke" label={copy.sleep.woke} />
        <RatingField
          control={control}
          name="wakeFeeling"
          label={copy.sleep.wakeFeeling}
          max={5}
          anchors={copy.sleep.wakeAnchors}
          goodEnd="max"
        />
        {errorMessage && (
          <div role="alert">
            <Text as="p" variant="label" className="text-danger">
              {errorMessage}
            </Text>
          </div>
        )}
        <Button type="submit" block disabled={isSubmitting}>
          {isSubmitting ? copy.sleep.submitting : copy.sleep.submit}
        </Button>
      </form>
    </Panel>
  );
}
