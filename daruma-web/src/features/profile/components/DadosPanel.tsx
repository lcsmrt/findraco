import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { Button } from "@/components/button/Button";
import { FormField } from "@/components/form/FormField";
import { SelectField } from "@/components/form/SelectField";
import { Panel } from "@/components/panel/Panel";
import { copy } from "@/copy/pt-BR";
import { dataDefaults, dataFormSchema, type DataFormValues } from "../profileForms";
import type { SectionProps } from "../sectionProps";
import type { ProfileDetailResponse } from "@/api/dtos";
import { SectionFeedback } from "./SectionFeedback";

type DadosPanelProps = SectionProps<DataFormValues> & { profile: ProfileDetailResponse };

const SEX_OPTIONS = [
  { value: "", label: copy.profile.data.sexOptions.none },
  { value: "M", label: copy.profile.data.sexOptions.M },
  { value: "F", label: copy.profile.data.sexOptions.F },
];

export function DadosPanel({ profile, onSubmit, isSubmitting, successMessage, errorMessage }: DadosPanelProps) {
  const { control, handleSubmit } = useForm<DataFormValues>({
    resolver: zodResolver(dataFormSchema),
    defaultValues: dataDefaults(profile),
  });

  return (
    <Panel title={copy.profile.data.title}>
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-col gap-4">
        <FormField control={control} name="birthDate" label={copy.profile.data.birthDate} type="date" />
        <SelectField control={control} name="sex" label={copy.profile.data.sex} options={SEX_OPTIONS} />
        <Button type="submit" variant="outline" block disabled={isSubmitting}>
          {isSubmitting ? copy.profile.data.submitting : copy.profile.data.submit}
        </Button>
        <SectionFeedback successMessage={successMessage} errorMessage={errorMessage} />
      </form>
    </Panel>
  );
}
