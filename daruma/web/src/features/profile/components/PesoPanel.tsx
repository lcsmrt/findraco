import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import type { WeightResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { FormField } from "@/components/form/FormField";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { formatNumber } from "@/lib/numbers";
import { EMPTY_WEIGHT_FORM, weightFormSchema, type WeightFormValues } from "../profileForms";
import type { SectionProps } from "../sectionProps";
import { SectionFeedback } from "./SectionFeedback";

type PesoPanelProps = SectionProps<WeightFormValues> & {
  /** The latest weight recorded, if there is one. */
  last?: WeightResponse | null;
};

export function PesoPanel({ last, onSubmit, isSubmitting, successMessage, errorMessage }: PesoPanelProps) {
  const { control, handleSubmit } = useForm<WeightFormValues>({
    resolver: zodResolver(weightFormSchema),
    defaultValues: EMPTY_WEIGHT_FORM,
  });

  return (
    <Panel title={copy.profile.weight.title}>
      <Text variant="secondary" as="p">
        {last ? copy.profile.weight.last(formatNumber(last.kg), dayMonth(last.day)) : copy.profile.weight.none}
      </Text>
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-col gap-4">
        <FormField control={control} name="kg" label={copy.profile.weight.label} inputMode="decimal" />
        <Button type="submit" variant="outline" block disabled={isSubmitting}>
          {isSubmitting ? copy.profile.weight.submitting : copy.profile.weight.submit}
        </Button>
        <SectionFeedback successMessage={successMessage} errorMessage={errorMessage} />
      </form>
    </Panel>
  );
}
