import { PATHS } from "@/app/routing/paths";
import { Button } from "@/components/button/Button";
import { LinkButton } from "@/components/button/LinkButton";
import { Heading } from "@/components/typography/Heading";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { DeleteDataForm } from "./DeleteDataForm";

type AccountViewProps = {
  isExporting: boolean;
  isDeleting: boolean;
  /** The sentence of the last failed export or deletion, if any. */
  errorMessage: string | null;
  onExport: () => void;
  onDelete: () => void;
};

export function AccountView({ isExporting, isDeleting, errorMessage, onExport, onDelete }: AccountViewProps) {
  return (
    <div className="flex flex-col gap-8">
      <Heading level={2} variant="headline">
        {copy.account.title}
      </Heading>
      <LinkButton to={PATHS.profile} block>
        {copy.account.profile}
      </LinkButton>
      <section className="flex flex-col gap-3">
        <Heading level={2} variant="title">
          {copy.account.export.title}
        </Heading>
        <Text variant="secondary" as="p">
          {copy.account.export.description}
        </Text>
        <Button variant="outline" block disabled={isExporting} onClick={onExport}>
          {copy.account.export.button}
        </Button>
      </section>
      <DeleteDataForm isDeleting={isDeleting} onConfirm={onDelete} />
      {errorMessage && (
        <div role="alert">
          <Text variant="label" as="p" className="text-destructive">
            {errorMessage}
          </Text>
        </div>
      )}
    </div>
  );
}
