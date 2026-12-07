import { Text } from "@/components/typography/Text";

type SectionFeedbackProps = {
  /** The sentence of the last save, if it worked. */
  successMessage: string | null;
  /** The sentence of the last failed save, if any. */
  errorMessage: string | null;
};

/** What a section says under its button: that it was saved, or why it was not. */
export function SectionFeedback({ successMessage, errorMessage }: SectionFeedbackProps) {
  return (
    <>
      {successMessage && (
        <div role="status">
          <Text variant="label" as="p">
            {successMessage}
          </Text>
        </div>
      )}
      {errorMessage && (
        <div role="alert">
          <Text variant="label" as="p" className="text-destructive">
            {errorMessage}
          </Text>
        </div>
      )}
    </>
  );
}
