import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import type { ProfileDetailResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { FormField } from "@/components/form/FormField";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { targetsDefaults, targetsFormSchema, WEEKDAYS, type TargetsFormValues } from "../profileForms";
import type { SectionProps } from "../sectionProps";
import { SectionFeedback } from "./SectionFeedback";

type MetasPanelProps = SectionProps<TargetsFormValues> & { profile: ProfileDetailResponse };

export function MetasPanel({ profile, onSubmit, isSubmitting, successMessage, errorMessage }: MetasPanelProps) {
  const { control, handleSubmit } = useForm<TargetsFormValues>({
    resolver: zodResolver(targetsFormSchema),
    defaultValues: targetsDefaults(profile),
  });

  return (
    <Panel title={copy.profile.targets.title}>
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-col gap-4">
        <FormField control={control} name="trainingPerWeek" label={copy.profile.targets.training} inputMode="numeric" />
        <FormField
          control={control}
          name="readingDaysPerWeek"
          label={copy.profile.targets.reading}
          inputMode="numeric"
        />
        <fieldset className="flex flex-col gap-3">
          <legend className="mb-1.5">
            <Text variant="label">{copy.profile.targets.wake}</Text>
          </legend>
          <div className="grid grid-cols-2 gap-3">
            {WEEKDAYS.map((weekday) => (
              <FormField
                key={weekday}
                control={control}
                name={`wake.${weekday}`}
                label={copy.profile.targets.weekdays[weekday]}
                type="time"
              />
            ))}
          </div>
        </fieldset>
        <Button type="submit" block disabled={isSubmitting}>
          {isSubmitting ? copy.profile.targets.submitting : copy.profile.targets.submit}
        </Button>
        <SectionFeedback successMessage={successMessage} errorMessage={errorMessage} />
      </form>
    </Panel>
  );
}
