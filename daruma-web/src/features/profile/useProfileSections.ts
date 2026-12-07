import { useRecordWeight, useSaveProfile, useSaveTargets } from "@/api/services/useProfileService";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { formatNumber } from "@/lib/numbers";
import { recordErrorMessage } from "@/lib/recordError";
import {
  dataBody,
  targetsBody,
  weightBody,
  type DataFormValues,
  type TargetsFormValues,
  type WeightFormValues,
} from "./profileForms";
import type { SectionProps } from "./sectionProps";

/** The four writes of Perfil, each shaped as what its section needs: submit, pending, and the last sentence. */
export function useProfileSections() {
  const saveProfile = useSaveProfile();
  const recordWeight = useRecordWeight();
  const saveTargets = useSaveTargets();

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
  const targets: SectionProps<TargetsFormValues> = {
    onSubmit: (values) => saveTargets.mutate(targetsBody(values)),
    isSubmitting: saveTargets.isPending,
    successMessage: saveTargets.data ? copy.profile.targets.saved(dayMonth(saveTargets.data.effectiveFrom)) : null,
    errorMessage: recordErrorMessage(saveTargets.error),
  };
  return { data, weight, targets };
}
