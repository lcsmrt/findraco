import { execFileSync } from "node:child_process";
import { stack } from "./tests/support/stack";

/** Builds and starts the whole system, unless E2E_REUSE_STACK=1 says one is already up. */
export default async function globalSetup(): Promise<void> {
  if (process.env.E2E_REUSE_STACK !== "1") {
    execFileSync(new URL("./stack/prepare.sh", import.meta.url).pathname, { stdio: "inherit" });
    // One image at a time: three Maven builds at once do not fit a small machine.
    for (const service of stack.builtServices) {
      stack.compose(["build", service]);
    }
    stack.compose(["up", "-d", "--wait"]);
  }
  await stack.waitForBrowserServer();
}
