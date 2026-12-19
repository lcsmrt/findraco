import type { TrainingResponse } from "@/api/dtos";
import { Panel } from "@/components/panel/Panel";
import { Heading } from "@/components/typography/Heading";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { formatLoad } from "@/lib/load";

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
            {session.sets.map((set, index) => (
              <li key={`${index}-${set.exercise}-${set.machine}`}>
                <Text variant="body">
                  {text.set(
                    set.exercise,
                    set.sets,
                    set.reps,
                    formatLoad(set.totalKg, set.bodyweight),
                    set.machine === set.exercise ? null : set.machine,
                    set.unilateral,
                    set.warmup,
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
