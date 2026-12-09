import { stack } from "./tests/support/stack";

/** Stops the system and drops its data, unless E2E_KEEP_STACK=1 (or a reused stack) asks to leave it up. */
export default async function globalTeardown(): Promise<void> {
  if (process.env.E2E_KEEP_STACK !== "1" && process.env.E2E_REUSE_STACK !== "1") {
    stack.compose(["down", "-v"]);
  }
}
