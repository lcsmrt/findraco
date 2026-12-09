import { PATHS } from "@/app/routing/paths";
import { Button } from "@/components/button/Button";
import { buttonVariants } from "@/components/button/buttonVariants";
import { LinkButton } from "@/components/button/LinkButton";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { DeleteDataForm } from "./DeleteDataForm";

type AccountViewProps = {
  /** The account's password page, naming Daruma; null before the session was read. */
  changePasswordUrl: string | null;
  isExporting: boolean;
  isDeleting: boolean;
  /** The sentence of the last failed export or deletion, if any. */
  errorMessage: string | null;
  onSignOut: () => void;
  onExport: () => void;
  onDelete: () => void;
};

export function AccountView({
  changePasswordUrl,
  isExporting,
  isDeleting,
  errorMessage,
  onSignOut,
  onExport,
  onDelete,
}: AccountViewProps) {
  return (
    <div className="flex flex-col gap-6">
      <Panel title={copy.account.profile}>
        <Text variant="secondary" as="p">
          {copy.account.profileDescription}
        </Text>
        <LinkButton to={PATHS.profile} block>
          {copy.account.openProfile}
        </LinkButton>
      </Panel>
      <Panel title={copy.account.access.title}>
        <Text variant="secondary" as="p">
          {copy.account.access.description}
        </Text>
        {changePasswordUrl && (
          <a href={changePasswordUrl} className={buttonVariants({ variant: "outline", block: true })}>
            <Text variant="label">{copy.account.access.changePassword}</Text>
          </a>
        )}
        <Button variant="outline" block onClick={onSignOut}>
          {copy.account.access.signOut}
        </Button>
      </Panel>
      <Panel title={copy.account.export.title}>
        <Text variant="secondary" as="p">
          {copy.account.export.description}
        </Text>
        <Button variant="outline" block disabled={isExporting} onClick={onExport}>
          {copy.account.export.button}
        </Button>
      </Panel>
      <DeleteDataForm isDeleting={isDeleting} onConfirm={onDelete} />
      {errorMessage && (
        <div role="alert">
          <Text variant="label" as="p" className="text-danger">
            {errorMessage}
          </Text>
        </div>
      )}
      <Text variant="caption" as="p" className="text-center text-foreground">
        {copy.app.version(__APP_VERSION__)}
      </Text>
    </div>
  );
}
