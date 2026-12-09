import axios from "axios";
import type { ParseKeys } from "i18next";
import type { ProblemType } from "../dtos";

const PREFIX = "urn:account:problem:";

/** The copy of each problem the API can answer. A new backend slug fails the build until it has copy. */
const PROBLEM_COPY = {
  "malformed-request": "problems.malformed-request",
  "unsupported-request": "problems.unsupported-request",
  "validation-failed": "problems.validation-failed",
  unauthenticated: "problems.unauthenticated",
  forbidden: "problems.forbidden",
  "not-found": "problems.not-found",
  "rate-limited": "problems.rate-limited",
  internal: "problems.internal",
  "invalid-credentials": "problems.invalid-credentials",
  "reset-token-invalid": "problems.reset-token-invalid",
  "email-taken": "problems.email-taken",
  "current-password-wrong": "problems.current-password-wrong",
} satisfies Record<ProblemType, ParseKeys>;

function isProblemType(slug: string): slug is ProblemType {
  return slug in PROBLEM_COPY;
}

/** The problem type an API error carries, or undefined for a network failure or a body that is no problem. */
export function problemType(error: unknown): ProblemType | undefined {
  if (!axios.isAxiosError(error)) return undefined;
  const type: unknown = (error.response?.data as { type?: unknown } | undefined)?.type;
  if (typeof type !== "string" || !type.startsWith(PREFIX)) return undefined;
  const slug = type.slice(PREFIX.length);
  return isProblemType(slug) ? slug : undefined;
}

/** The copy to show for a failed request: the problem's own, or the generic one when none can be read. */
export function problemMessage(error: unknown): ParseKeys {
  const type = problemType(error);
  return type ? PROBLEM_COPY[type] : "problems.network";
}
