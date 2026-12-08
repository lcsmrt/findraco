import type { TrainingResponse } from "@/api/dtos";
import { Panel } from "@/components/panel/Panel";
import { Heading } from "@/components/typography/Heading";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { formatNumber } from "@/lib/numbers";

type SessionsPanelProps = {
  sessions: TrainingResponse["sessions"];
};

export function SessionsPanel({ sessions }: SessionsPanelProps) {
  if (sessions.length === 0) return null;
  const text = copy.training.sessions;
  return (
    <Panel title={text.title}>
      {sessions.map((session) => (
        <article key={session.sessionKey} className="flex flex-col gap-1">
          <Heading level={3} variant="label">
            {text.heading(dayMonth(session.day), session.gym, session.routine ?? null)}
          </Heading>
          <Text variant="secondary">
            {[
              text.minutes(session.minutes),
              text.effort(session.effort),
              text.load(session.load),
              text.rendimento(session.rendimentoPercent),
            ].join(" · ")}
          </Text>
          <ul className="flex flex-col gap-1">
            {session.sets.map((set) => (
              <li key={`${set.exercise}-${set.machine}-${set.unilateral}`}>
                <Text variant="body">
                  {text.set(
                    set.exercise,
                    set.sets,
                    set.reps,
                    copy.chart.kg(formatNumber(set.totalKg)),
                    set.machine === set.exercise ? null : set.machine,
                    set.unilateral,
                  )}
                </Text>
              </li>
            ))}
          </ul>
        </article>
      ))}
    </Panel>
  );
}
