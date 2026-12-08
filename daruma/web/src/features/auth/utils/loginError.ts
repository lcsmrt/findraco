import axios from "axios";
import { copy } from "@/copy/pt-BR";

/**
 * The sentence a failed sign-in shows. A refusal is told apart by its status, never by its body: the
 * API's own wording is for developers.
 * @returns The copy to show, or null when nothing failed.
 */
export function loginErrorMessage(error: unknown): string | null {
  if (error == null) return null;
  if (!axios.isAxiosError(error) || !error.response) return copy.login.errors.offline;
  if (error.response.status === 401) return copy.login.errors.invalidCredentials;
  if (error.response.status === 429) return copy.login.errors.tooManyAttempts;
  return copy.login.errors.unknown;
}
