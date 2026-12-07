import type { StillQuestionResponse } from "@/api/dtos";
import { LinkButton } from "@/components/button/LinkButton";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { PATHS } from "@/app/routing/paths";
import { copy } from "@/copy/pt-BR";

type StillPanelProps = {
  questions: StillQuestionResponse[];
};

/** The "still?" questions the check-in answers: one link takes them there. */
export function StillPanel({ questions }: StillPanelProps) {
  if (questions.length === 0) return null;
  return (
    <Panel title={copy.home.still.title}>
      <ul className="flex flex-col gap-1">
        {questions.map((question) => (
          <li key={`${question.condition}-${question.muscleGroup ?? ""}`}>
            <Text variant="body">{question.text}</Text>
          </li>
        ))}
      </ul>
      <LinkButton to={PATHS.checkin}>{copy.home.still.answer}</LinkButton>
    </Panel>
  );
}
