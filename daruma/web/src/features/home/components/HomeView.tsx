import type { HomeResponse } from "@/api/dtos";
import { Notice } from "@/components/feedback/Notice";
import type { RecordedNotice } from "@/lib/recordedNotice";
import { AchievementsPanel } from "./AchievementsPanel";
import { CompanionPanel } from "./CompanionPanel";
import { ConditionsPanel } from "./ConditionsPanel";
import { HabitsPanel } from "./HabitsPanel";
import { TodayPanel } from "./TodayPanel";

type HomeViewProps = {
  home: HomeResponse;
  /** What a form that just sent the player back here recorded, if one did. */
  recorded: RecordedNotice | null;
};

export function HomeView({ home, recorded }: HomeViewProps) {
  return (
    <div className="flex flex-col gap-6">
      {recorded && <Notice tone="success" title={recorded.title} detail={recorded.detail} />}
      <CompanionPanel home={home} />
      <TodayPanel today={home.today} gameDay={home.gameDay} stillQuestions={home.stillQuestions} />
      <ConditionsPanel conditions={home.conditions} />
      <HabitsPanel habits={home.habits} />
      <AchievementsPanel achievements={home.achievements} />
    </div>
  );
}
