import axios from "axios";
import { SessionExpiredError } from "@/api/clients/sessionExpiredError";
import type { Problem } from "@/api/dtos";
import { copy } from "@/copy/pt-BR";

const DARUMA_PROBLEM = "urn:daruma:problem:";

function isDarumaRefusal(data: unknown): data is Problem & { detail: string } {
  return (
    typeof data === "object" &&
    data !== null &&
    "type" in data &&
    typeof data.type === "string" &&
    data.type.startsWith(DARUMA_PROBLEM) &&
    "detail" in data &&
    typeof data.detail === "string"
  );
}

/**
 * The sentence a failed record shows: a rule's own text (a night that has not started, a closed
 * window), the offline notice when the API was not reached, or a generic line.
 * @returns The copy to show, or null when nothing failed or the sign-in screen already took over.
 */
export function recordErrorMessage(error: unknown): string | null {
  if (error == null || error instanceof SessionExpiredError) return null;
  if (!axios.isAxiosError(error) || !error.response) return copy.record.errors.offline;
  // A broken rule (422) and a clash with what exists (409, a taken machine name) speak in the user's
  // words; the detail of any other status is for developers.
  const { status, data } = error.response;
  return (status === 422 || status === 409) && isDarumaRefusal(data) ? data.detail : copy.record.errors.unknown;
}
