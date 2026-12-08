import { zodResolver } from "@hookform/resolvers/zod";
import { useForm, useWatch } from "react-hook-form";
import { Button } from "@/components/button/Button";
import { FormField } from "@/components/form/FormField";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import {
  DELETE_CONFIRMATION,
  deleteFormSchema,
  EMPTY_DELETE_FORM,
  type DeleteFormValues,
} from "../deleteForm";

type DeleteDataFormProps = {
  isDeleting: boolean;
  onConfirm: () => void;
};

export function DeleteDataForm({ isDeleting, onConfirm }: DeleteDataFormProps) {
  const { control, handleSubmit } = useForm<DeleteFormValues>({
    resolver: zodResolver(deleteFormSchema),
    defaultValues: EMPTY_DELETE_FORM,
  });
  const typed = useWatch({ control, name: "confirmation" });

  return (
    <Panel title={copy.account.delete.title} tone="danger">
      <Text variant="secondary" as="p">
        {copy.account.delete.description}
      </Text>
      <form onSubmit={handleSubmit(onConfirm)} noValidate className="flex flex-col gap-3">
        <FormField control={control} name="confirmation" label={copy.account.delete.confirmLabel(DELETE_CONFIRMATION)} />
        <Button type="submit" variant="danger" block disabled={typed !== DELETE_CONFIRMATION || isDeleting}>
          {isDeleting ? copy.account.delete.deleting : copy.account.delete.button}
        </Button>
      </form>
    </Panel>
  );
}
