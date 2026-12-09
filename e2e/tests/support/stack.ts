import { execFileSync } from "node:child_process";
import { fileURLToPath } from "node:url";

const COMPOSE_FILE = fileURLToPath(new URL("../../stack/compose.yml", import.meta.url));

/** The services built from this repository's Dockerfiles, in the order the suite builds them. */
const builtServices = [
  "account-api",
  "account-web",
  "findraco-api",
  "findraco-web",
  "daruma-api",
  "daruma-web",
] as const;

type Service = (typeof builtServices)[number];

function compose(args: string[]): string {
  return execFileSync("docker", ["compose", "-f", COMPOSE_FILE, ...args], {
    encoding: "utf8",
    stdio: ["ignore", "pipe", "inherit"],
  });
}

/** The running services of the stack, by name. */
function running(): string[] {
  return compose(["ps", "--status", "running", "--services"]).split("\n").filter(Boolean);
}

/** Stops one service, as `docker stop` does on the VPS. */
function stop(service: Service): void {
  compose(["stop", service]);
}

/**
 * Starts a stopped service and waits for it to be healthy. An API may come back on another address, which its web
 * container resolved once at start, so that web restarts too.
 */
function start(service: Service): void {
  compose(["up", "-d", "--wait", "--no-deps", service]);
  if (service.endsWith("-api")) {
    compose(["restart", service.replace(/-api$/, "-web")]);
    compose(["up", "-d", "--wait", "--no-deps", service.replace(/-api$/, "-web")]);
  }
}

async function waitForBrowserServer(): Promise<void> {
  const endpoint = (process.env.E2E_BROWSER_SERVER ?? "ws://127.0.0.1:3333/").replace(/^ws/, "http");
  const deadline = Date.now() + 120_000;
  for (;;) {
    try {
      await fetch(endpoint);
      return;
    } catch (error) {
      if (Date.now() > deadline) throw error;
      await new Promise((resolve) => setTimeout(resolve, 1_000));
    }
  }
}

export const stack = { builtServices, compose, running, stop, start, waitForBrowserServer };
