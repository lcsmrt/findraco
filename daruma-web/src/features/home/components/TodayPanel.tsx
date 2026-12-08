import type { StillQuestionResponse, TodayResponse } from "@/api/dtos";
import { PATHS } from "@/app/routing/paths";
import { ActionRow } from "@/components/list/ActionRow";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { nightPoints } from "@/lib/nights";

type TodayPanelProps = {
  today: TodayResponse;
  /** The game day, which the register screen opens on. */
  gameDay: string;
  /** The questions the check-in still has about a condition. */
  stillQuestions: StillQuestionResponse[];
};

function registerLink(routine: string, gameDay: string): string {
  return `${PATHS.registerWorkout}?${new URLSearchParams({ rotina: routine, dia: gameDay })}`;
}

function NightRow({ today }: { today: TodayResponse }) {
  const { night, anyNight, expectedNight } = today;
  const text = copy.home.today;
  if (night) {
    return (
      <ActionRow
        to={PATHS.night}
        label={text.night(dayMonth(night.night), nightPoints(night.points, night.good))}
        status="done"
        secondaryAction={{ to: PATHS.night, label: text.correct }}
      />
    );
  }
  return <ActionRow to={PATHS.night} label={anyNight ? text.nightPending(dayMonth(expectedNight)) : text.noNight} status="todo" />;
}

/** What is left to do today, one row each; a row that is done says so and offers to correct it. */
export function TodayPanel({ today, gameDay, stillQuestions }: TodayPanelProps) {
  const { routine, workouts, pages } = today;
  const text = copy.home.today;
  return (
    <Panel title={text.title}>
      <NightRow today={today} />
      {today.checkin ? (
        <ActionRow
          to={PATHS.checkin}
          label={text.checkinDone}
          status="done"
          secondaryAction={{ to: PATHS.checkin, label: text.correct }}
        />
      ) : (
        <ActionRow
          to={PATHS.checkin}
          label={text.doCheckin}
          detail={stillQuestions.map((question) => question.text).join(" ") || undefined}
          status="todo"
        />
      )}
      <ActionRow
        to={PATHS.training}
        label={routine ? text.routine(routine.code, routine.name) : text.workouts(workouts)}
        detail={routine && workouts > 0 ? text.workouts(workouts) : undefined}
        status={workouts > 0 ? "done" : "todo"}
        secondaryAction={routine ? { to: registerLink(routine.code, gameDay), label: text.registerWorkout } : undefined}
      />
      <Text variant="secondary" as="p">
        {text.pages(pages)}
      </Text>
    </Panel>
  );
}
