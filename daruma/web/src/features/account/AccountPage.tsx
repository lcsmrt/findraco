import { useDeleteData, useExportData } from "@/api/services/useAccountService";
import { useAuth } from "@/app/providers/useAuth";
import { copy } from "@/copy/pt-BR";
import { downloadJson } from "@/lib/downloadJson";
import { DELETE_CONFIRMATION } from "./deleteForm";
import { AccountView } from "./components/AccountView";

/** Daruma's client id at the account, so the account's pages name Daruma and come back to it. */
const CLIENT_ID = "daruma";

export function AccountPage() {
  const { accountUrl, signOut } = useAuth();
  const exporting = useExportData();
  const deleting = useDeleteData();

  return (
    <AccountView
      changePasswordUrl={accountUrl ? `${accountUrl}/password?client_id=${CLIENT_ID}` : null}
      isExporting={exporting.isPending}
      isDeleting={deleting.isPending}
      errorMessage={exporting.error || deleting.error ? copy.account.error : null}
      onSignOut={signOut}
      onExport={() => exporting.mutate(undefined, { onSuccess: (data) => downloadJson(copy.account.export.filename, data) })}
      onDelete={() => deleting.mutate({ body: { confirmation: DELETE_CONFIRMATION } }, { onSuccess: signOut })}
    />
  );
}
