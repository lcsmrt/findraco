import type { ProfileDetailResponse } from "@/api/dtos";
import { Heading } from "@/components/typography/Heading";
import { copy } from "@/copy/pt-BR";
import { DadosPanel } from "./components/DadosPanel";
import { MetasPanel } from "./components/MetasPanel";
import { PesoPanel } from "./components/PesoPanel";
import type { DataFormValues, TargetsFormValues, WeightFormValues } from "./profileForms";
import type { SectionProps } from "./sectionProps";

type ProfileViewProps = {
  profile: ProfileDetailResponse;
  data: SectionProps<DataFormValues>;
  weight: SectionProps<WeightFormValues>;
  targets: SectionProps<TargetsFormValues>;
};

export function ProfileView({ profile, data, weight, targets }: ProfileViewProps) {
  return (
    <div className="flex flex-col gap-5">
      <Heading level={2} variant="headline">
        {copy.profile.title}
      </Heading>
      <DadosPanel profile={profile} {...data} />
      <PesoPanel last={profile.weight} {...weight} />
      <MetasPanel profile={profile} {...targets} />
    </div>
  );
}
