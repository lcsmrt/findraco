import { useDeleteData, useExportData } from "@/api/services/useAccountService";
import { useAuth } from "@/app/providers/useAuth";
import { copy } from "@/copy/pt-BR";
import { downloadJson } from "@/lib/downloadJson";
import { DELETE_CONFIRMATION } from "./deleteForm";
import { AccountView } from "./components/AccountView";

export function AccountPage() {
  const { signOut } = useAuth();
  const exporting = useExportData();
  const deleting = useDeleteData();

  return (
    <AccountView
      isExporting={exporting.isPending}
      isDeleting={deleting.isPending}
      errorMessage={exporting.error || deleting.error ? copy.account.error : null}
      onExport={() => exporting.mutate(undefined, { onSuccess: (data) => downloadJson(copy.account.export.filename, data) })}
      onDelete={() =>
        deleting.mutate({ body: { confirmation: DELETE_CONFIRMATION } }, { onSuccess: () => void signOut() })
      }
    />
  );
}
