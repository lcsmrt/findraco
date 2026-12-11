import type { DailyQuestionResponse } from "@/api/dtos";
import { PATHS } from "@/app/routing/paths";
import { Button } from "@/components/button/Button";
import { LinkButton } from "@/components/button/LinkButton";
import { Notice } from "@/components/feedback/Notice";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import type { SleepQuestionValues } from "../utils/questionForms";
import { ReadingQuestion } from "./ReadingQuestion";
import { SleepQuestion } from "./SleepQuestion";

export type QuestionActions = {
  onSleep: (question: DailyQuestionResponse, times: SleepQuestionValues) => void;
  onReading: (question: DailyQuestionResponse, reading: { bookId: number; pages: number }) => void;
  /** Closes the question with its negative answer. */
  onDecline: (question: DailyQuestionResponse) => void;
  isPending: boolean;
  errorMessage?: string | null;
};

type QuestionsPanelProps = {
  questions: DailyQuestionResponse[];
  actions: QuestionActions;
};

function registerLink(routine: string, day: string): string {
  return `${PATHS.registerWorkout}?${new URLSearchParams({ rotina: routine, dia: day })}`;
}

function QuestionBody({ question, actions }: { question: DailyQuestionResponse; actions: QuestionActions }) {
  const text = copy.home.questions;
  function decline() {
    actions.onDecline(question);
  }
  if (question.habit === "sleep") {
    return (
      <SleepQuestion
        question={question}
        onConfirm={(times) => actions.onSleep(question, times)}
        onDecline={decline}
        disabled={actions.isPending}
      />
    );
  }
  if (question.habit === "reading") {
    return (
      <ReadingQuestion
        question={question}
        onConfirm={(reading) => actions.onReading(question, reading)}
        onDecline={decline}
        disabled={actions.isPending}
      />
    );
  }
  return (
    <div className="flex flex-wrap gap-3">
      {question.routine && <LinkButton to={registerLink(question.routine.code, question.day)}>{text.trained}</LinkButton>}
      <Button variant="outline" onClick={decline} disabled={actions.isPending}>
        {text.didNotTrain}
      </Button>
    </div>
  );
}

/** What is still unrecorded while it is worth a point, one block per question; absent when nothing is open. */
export function QuestionsPanel({ questions, actions }: QuestionsPanelProps) {
  const text = copy.home.questions;
  return (
    <Panel title={text.title}>
      {questions.map((question) => (
        <div
          key={`${question.habit}-${question.day}`}
          role="group"
          aria-label={text.label(text.habits[question.habit], question.when)}
          className="flex flex-col gap-2"
        >
          <Text variant="label" as="p">
            {text.label(text.habits[question.habit], question.when)}
          </Text>
          {question.routine && (
            <Text variant="secondary" as="p">
              {text.routine(question.routine.code, question.routine.name)}
            </Text>
          )}
          <QuestionBody question={question} actions={actions} />
        </div>
      ))}
      {actions.errorMessage && <Notice tone="error" title={actions.errorMessage} />}
    </Panel>
  );
}
