import type { AchievementResponse } from "@/api/dtos";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

type AchievementsPanelProps = {
  achievements: AchievementResponse[];
};

export function AchievementsPanel({ achievements }: AchievementsPanelProps) {
  if (achievements.length === 0) return null;
  return (
    <Panel title={copy.home.achievements.title}>
      <ul className="flex flex-col gap-1">
        {achievements.map((achievement) => (
          <li key={`${achievement.kind}-${achievement.date}-${achievement.text}`}>
            <Text variant="body">{achievement.text}</Text>
          </li>
        ))}
      </ul>
    </Panel>
  );
}
