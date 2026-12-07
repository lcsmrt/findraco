import type { TrainingResponse } from "@/api/dtos";
import { Panel } from "@/components/panel/Panel";
import { Heading } from "@/components/typography/Heading";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { ProgressionPanel } from "./components/ProgressionPanel";
import { RoutinesPanel } from "./components/RoutinesPanel";
import { SessionsPanel } from "./components/SessionsPanel";

type TrainingViewProps = {
  training: TrainingResponse;
};

export function TrainingView({ training }: TrainingViewProps) {
  const { routines, sessions, progression } = training;
  const isEmpty = routines.length === 0 && sessions.length === 0;
  return (
    <div className="flex flex-col gap-6">
      <Heading level={2} variant="headline">
        {copy.training.title}
      </Heading>
      {isEmpty && (
        <Panel>
          <Text variant="body" as="p">
            {copy.training.empty}
          </Text>
        </Panel>
      )}
      <RoutinesPanel routines={routines} />
      <SessionsPanel sessions={sessions} />
      <ProgressionPanel progression={progression} />
    </div>
  );
}
