import type { TrainingResponse } from "@/api/dtos";
import { PATHS } from "@/app/routing/paths";
import { LinkButton } from "@/components/button/LinkButton";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { EquivalenceProposals, type EquivalenceProposalsProps } from "./components/EquivalenceProposals";
import { MachinesPanel, type MachinesPanelProps } from "./components/MachinesPanel";
import { RoutinesPanel } from "./components/RoutinesPanel";
import { SessionsPanel } from "./components/SessionsPanel";

type TrainingViewProps = {
  training: TrainingResponse;
  /** What a workout just saved suggests, to confirm above the sessions. */
  proposals: EquivalenceProposalsProps;
  /** The machines of each gym and the way to edit one. */
  machines: Omit<MachinesPanelProps, "gyms">;
};

export function TrainingView({ training, proposals, machines }: TrainingViewProps) {
  const { routines, sessions } = training;
  const isEmpty = routines.length === 0 && sessions.length === 0;
  return (
    <div className="flex flex-col gap-6">
      <LinkButton to={PATHS.registerWorkout} variant="primary" block>
        {copy.training.register}
      </LinkButton>
      {sessions.length > 0 && (
        <LinkButton to={PATHS.evolution} variant="outline" block>
          {copy.training.evolution}
        </LinkButton>
      )}
      {isEmpty && (
        <Panel>
          <Text variant="body" as="p">
            {copy.training.empty}
          </Text>
        </Panel>
      )}
      <EquivalenceProposals {...proposals} />
      <RoutinesPanel routines={routines} />
      <SessionsPanel sessions={sessions} />
      <MachinesPanel gyms={training.gyms} {...machines} />
    </div>
  );
}
