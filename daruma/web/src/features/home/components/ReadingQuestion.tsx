import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import type { DailyQuestionResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { FormField } from "@/components/form/FormField";
import { SelectField } from "@/components/form/SelectField";
import { copy } from "@/copy/pt-BR";
import { readingQuestionSchema, type ReadingQuestionValues } from "../utils/questionForms";

type ReadingQuestionProps = {
  question: DailyQuestionResponse;
  onConfirm: (reading: { bookId: number; pages: number }) => void;
  onDecline: () => void;
  disabled: boolean;
};

/** The pages read and the book, the most recently read one chosen, to confirm or to say nothing was read. */
export function ReadingQuestion({ question, onConfirm, onDecline, disabled }: ReadingQuestionProps) {
  const { control, handleSubmit } = useForm<ReadingQuestionValues>({
    resolver: zodResolver(readingQuestionSchema),
    defaultValues: { bookId: String(question.books[0]?.id ?? ""), pages: "" },
  });
  return (
    <form
      onSubmit={handleSubmit(({ bookId, pages }) => onConfirm({ bookId: Number(bookId), pages: Number(pages) }))}
      noValidate
      className="flex flex-col gap-3"
    >
      <FormField control={control} name="pages" label={copy.home.questions.pages} inputMode="numeric" />
      <SelectField
        control={control}
        name="bookId"
        label={copy.home.questions.book}
        options={question.books.map((book) => ({ value: String(book.id), label: book.title }))}
      />
      <div className="flex flex-wrap gap-3">
        <Button type="submit" disabled={disabled}>
          {copy.home.questions.confirm}
        </Button>
        <Button variant="outline" onClick={onDecline} disabled={disabled}>
          {copy.home.questions.didNotRead}
        </Button>
      </div>
    </form>
  );
}
