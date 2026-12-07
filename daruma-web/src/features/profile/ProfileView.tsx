import type { ProfileDetailResponse } from "@/api/dtos";
import { DadosPanel } from "./components/DadosPanel";
import { MetasPanel } from "./components/MetasPanel";
import { PesoPanel } from "./components/PesoPanel";
import { Vo2maxPanel } from "./components/Vo2maxPanel";
import type { DataFormValues, TargetsFormValues, Vo2maxFormValues, WeightFormValues } from "./profileForms";
import type { SectionProps } from "./sectionProps";

type ProfileViewProps = {
  profile: ProfileDetailResponse;
  data: SectionProps<DataFormValues>;
  weight: SectionProps<WeightFormValues>;
  targets: SectionProps<TargetsFormValues>;
  vo2max: SectionProps<Vo2maxFormValues>;
};

export function ProfileView({ profile, data, weight, targets, vo2max }: ProfileViewProps) {
  return (
    <div className="flex flex-col gap-6">
      <DadosPanel profile={profile} {...data} />
      <PesoPanel last={profile.weight} {...weight} />
      <MetasPanel profile={profile} {...targets} />
      <Vo2maxPanel profile={profile} {...vo2max} />
    </div>
  );
}
