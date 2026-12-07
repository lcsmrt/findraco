import type { Vo2maxResponse } from "@/api/dtos";
import { useRecordVo2max, useRecordWeight, useSaveProfile, useSaveTargets } from "@/api/services/useProfileService";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { formatNumber } from "@/lib/numbers";
import { recordErrorMessage } from "@/lib/recordError";
import {
  dataBody,
  targetsBody,
  vo2maxBody,
  weightBody,
  type DataFormValues,
  type TargetsFormValues,
  type Vo2maxFormValues,
  type WeightFormValues,
} from "./profileForms";
import type { SectionProps } from "./sectionProps";

function vo2maxRecorded(vo2max: Vo2maxResponse): string {
  const value = formatNumber(vo2max.value);
  return vo2max.cooperDistanceMeters
    ? copy.profile.vo2max.recordedCooper(value, vo2max.cooperDistanceMeters)
    : copy.profile.vo2max.recorded(value);
}

/** The four writes of Perfil, each shaped as what its section needs: submit, pending, and the last sentence. */
export function useProfileSections() {
  const saveProfile = useSaveProfile();
  const recordWeight = useRecordWeight();
  const saveTargets = useSaveTargets();
  const recordVo2max = useRecordVo2max();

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
  const vo2max: SectionProps<Vo2maxFormValues> = {
    onSubmit: (values) => recordVo2max.mutate(vo2maxBody(values)),
    isSubmitting: recordVo2max.isPending,
    successMessage: recordVo2max.data ? vo2maxRecorded(recordVo2max.data) : null,
    errorMessage: recordErrorMessage(recordVo2max.error),
  };
  return { data, weight, targets, vo2max };
}
