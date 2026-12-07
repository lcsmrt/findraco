import { useRecordWeight, useSaveProfile } from "@/api/services/useProfileService";
import { copy } from "@/copy/pt-BR";
import { formatNumber } from "@/lib/numbers";
import { recordErrorMessage } from "@/lib/recordError";
import { dataBody, weightBody, type DataFormValues, type WeightFormValues } from "./profileForms";
import type { SectionProps } from "./sectionProps";

/** The four writes of Perfil, each shaped as what its section needs: submit, pending, and the last sentence. */
export function useProfileSections() {
  const saveProfile = useSaveProfile();
  const recordWeight = useRecordWeight();

  const data: SectionProps<DataFormValues> = {
    onSubmit: (values) => saveProfile.mutate(dataBody(values)),
    isSubmitting: saveProfile.isPending,
    successMessage: saveProfile.isSuccess ? copy.profile.data.saved : null,
    errorMessage: recordErrorMessage(saveProfile.error),
  };
  const weight: SectionProps<WeightFormValues> = {
    onSubmit: (values) => recordWeight.mutate(weightBody(values)),
    isSubmitting: recordWeight.isPending,
    successMessage: recordWeight.data ? copy.profile.weight.recorded(formatNumber(recordWeight.data.kg)) : null,
    errorMessage: recordErrorMessage(recordWeight.error),
  };
  return { data, weight };
}
