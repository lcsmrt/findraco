import { useClient } from "@/api/services/useAccountService";
import { PATHS } from "@/app/routing/paths";
import { accountLink, readClientId } from "@/utils/accountParams";
import { useSearchParams } from "react-router-dom";
import { SignedOutView } from "./SignedOutView";

/** Where an app's "sign out" lands, after the account ended this browser's sessions. */
export function SignedOutPage() {
  const [params] = useSearchParams();
  const clientId = readClientId(params);
  const { data: client } = useClient(clientId);

  return <SignedOutView app={client} signInHref={accountLink(PATHS.signIn, clientId)} />;
}
