import type { HomeResponse } from "@/api/dtos";
import { AchievementsPanel } from "./AchievementsPanel";
import { CompanionPanel } from "./CompanionPanel";
import { ConditionsPanel } from "./ConditionsPanel";
import { HabitsPanel } from "./HabitsPanel";
import { RecordedPanel } from "./RecordedPanel";
import { StillPanel } from "./StillPanel";
import { TodayPanel } from "./TodayPanel";

type HomeViewProps = {
  home: HomeResponse;
  /** What a form that just sent the player back here recorded, if one did. */
  recorded: string | null;
};

export function HomeView({ home, recorded }: HomeViewProps) {
  return (
    <div className="flex flex-col gap-6">
      {recorded && <RecordedPanel message={recorded} />}
      <CompanionPanel home={home} />
      <ConditionsPanel conditions={home.conditions} />
      <StillPanel questions={home.stillQuestions} />
      <TodayPanel today={home.today} />
      <HabitsPanel habits={home.habits} />
      <AchievementsPanel achievements={home.achievements} />
    </div>
  );
}
