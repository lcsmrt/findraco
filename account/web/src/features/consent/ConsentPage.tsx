import { useClient } from "@/api/services/useAccountService";
import { readClientId } from "@/utils/accountParams";
import { useSearchParams } from "react-router-dom";
import { ConsentView } from "./ConsentView";

/** The provider sends a signed-in user here to allow or deny a connector (Claude). */
export function ConsentPage() {
  const [params] = useSearchParams();
  const clientId = readClientId(params);
  const state = params.get("state") ?? "";
  const { data: client, isLoading } = useClient(clientId, state);

  return (
    <ConsentView
      isLoading={isLoading}
      client={client}
      clientId={clientId ?? ""}
      scope={params.get("scope") ?? ""}
      state={state}
    />
  );
}
