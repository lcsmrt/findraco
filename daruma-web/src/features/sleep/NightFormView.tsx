import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { useForm, useWatch } from "react-hook-form";
import type { TodayResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { FormField } from "@/components/form/FormField";
import { RatingField } from "@/components/form/RatingField";
import { TimeField } from "@/components/form/TimeField";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth, shiftDays, weekdayDayMonth } from "@/lib/dates";
import { formatDuration, nightDuration } from "@/lib/duration";
import { nightFormDefaults, nightFormSchema, type NightFormValues } from "./nightForm";

type NightFormViewProps = {
  /** What is known about today: the expected night, its record if there is one, the times to start from. */
  today: TodayResponse;
  onSubmit: (values: NightFormValues) => void;
  isSubmitting: boolean;
  /** The sentence of the last failed record, if any. */
  errorMessage: string | null;
};

const TIME = /^\d{2}:\d{2}$/;

export function NightFormView({ today, onSubmit, isSubmitting, errorMessage }: NightFormViewProps) {
  const [otherNight, setOtherNight] = useState(false);
  const { control, handleSubmit } = useForm<NightFormValues>({
    resolver: zodResolver(nightFormSchema),
    defaultValues: nightFormDefaults(today),
  });
  const [night, slept, woke] = useWatch({ control, name: ["night", "slept", "woke"] });

  const named = night || today.expectedNight;
  const recorded = today.night && !night ? today.night : null;
  const duration = TIME.test(slept ?? "") && TIME.test(woke ?? "") ? formatDuration(nightDuration(slept, woke)) : null;

  return (
    <Panel>
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-col gap-4">
        <Text variant="label" as="p">
          {copy.sleep.named(weekdayDayMonth(named), weekdayDayMonth(shiftDays(named, 1)))}
        </Text>
        {otherNight ? (
          <FormField control={control} name="night" label={copy.sleep.night} type="date" />
        ) : (
          <button
            type="button"
            onClick={() => setOtherNight(true)}
            className="flex min-h-11 items-center self-start text-ink underline focus-visible:outline-2 focus-visible:outline-ring"
          >
            <Text variant="secondary">{copy.sleep.otherNight}</Text>
          </button>
        )}
        {recorded && (
          <Text variant="secondary" as="p">
            {copy.sleep.alreadyRecorded(dayMonth(recorded.night), recorded.sleptAt, recorded.wokeAt)}
          </Text>
        )}
        <TimeField control={control} name="slept" label={copy.sleep.slept} />
        <TimeField control={control} name="woke" label={copy.sleep.woke} />
        {duration && (
          <Text variant="label" as="p">
            {duration}
          </Text>
        )}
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
          {isSubmitting ? copy.sleep.submitting : recorded ? copy.sleep.correct : copy.sleep.submit}
        </Button>
      </form>
    </Panel>
  );
}
