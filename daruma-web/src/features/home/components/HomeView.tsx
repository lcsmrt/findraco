import type { HomeResponse } from "@/api/dtos";
import { AchievementsPanel } from "./AchievementsPanel";
import { CompanionPanel } from "./CompanionPanel";
import { ConditionsPanel } from "./ConditionsPanel";
import { HabitsPanel } from "./HabitsPanel";
import { StillPanel } from "./StillPanel";
import { TodayPanel } from "./TodayPanel";

type HomeViewProps = {
  home: HomeResponse;
};

export function HomeView({ home }: HomeViewProps) {
  return (
    <div className="flex flex-col gap-5">
      <CompanionPanel home={home} />
      <ConditionsPanel conditions={home.conditions} />
      <StillPanel questions={home.stillQuestions} />
      <TodayPanel today={home.today} />
      <HabitsPanel habits={home.habits} />
      <AchievementsPanel achievements={home.achievements} />
    </div>
  );
}
