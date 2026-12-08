import { zodResolver } from "@hookform/resolvers/zod";
import { useForm, useWatch } from "react-hook-form";
import type { ProfileDetailResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { FormField } from "@/components/form/FormField";
import { SelectField } from "@/components/form/SelectField";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { formatNumber } from "@/lib/numbers";
import { vo2maxDefaults, vo2maxFormSchema, vo2maxMeasured, type Vo2maxFormValues } from "../profileForms";
import type { SectionProps } from "../sectionProps";
import { SectionFeedback } from "./SectionFeedback";

type Vo2maxPanelProps = SectionProps<Vo2maxFormValues> & { profile: ProfileDetailResponse };

const SOURCE_OPTIONS = [
  { value: "lab", label: copy.profile.vo2max.sources.lab },
  { value: "watch", label: copy.profile.vo2max.sources.watch },
  { value: "cooper", label: copy.profile.vo2max.sources.cooper },
];

export function Vo2maxPanel({ profile, onSubmit, isSubmitting, successMessage, errorMessage }: Vo2maxPanelProps) {
  const { control, handleSubmit } = useForm<Vo2maxFormValues>({
    resolver: zodResolver(vo2maxFormSchema),
    defaultValues: vo2maxDefaults(profile),
  });
  const source = useWatch({ control, name: "source" });
  const { vo2max } = profile;

  return (
    <Panel title={copy.profile.vo2max.title}>
      <Text variant="secondary" as="p">
        {vo2max
          ? copy.profile.vo2max.last(formatNumber(vo2max.value), vo2maxMeasured(vo2max), dayMonth(vo2max.day))
          : copy.profile.vo2max.none}
      </Text>
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-col gap-4">
        <SelectField control={control} name="source" label={copy.profile.vo2max.source} options={SOURCE_OPTIONS} />
        {source === "cooper" ? (
          <FormField control={control} name="distance" label={copy.profile.vo2max.distance} inputMode="numeric" />
        ) : (
          <FormField control={control} name="value" label={copy.profile.vo2max.value} inputMode="decimal" />
        )}
        <Button type="submit" variant="outline" block disabled={isSubmitting}>
          {isSubmitting ? copy.profile.vo2max.submitting : copy.profile.vo2max.submit}
        </Button>
        <SectionFeedback successMessage={successMessage} errorMessage={errorMessage} />
      </form>
    </Panel>
  );
}
