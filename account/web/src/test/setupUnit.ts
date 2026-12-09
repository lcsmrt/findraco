import { cleanup } from "@testing-library/react";
import { afterAll, afterEach, beforeAll, beforeEach } from "vitest";
import { forgetCsrfToken } from "../api/clients/accountApi";
import { i18n, initI18n } from "../i18n/i18n";
import { server } from "./server";
import { createUnhandledRequestRecorder } from "./unhandledRequests";

// Every test asserts English copy; the device language of the runner must never leak in.
initI18n("en");

const unhandledRequests = createUnhandledRequestRecorder();

beforeAll(() => {
  server.listen({
    onUnhandledRequest(request) {
      unhandledRequests.record(request);
    },
  });
});

beforeEach(async () => {
  await i18n.changeLanguage("en");
  // The client keeps the session's CSRF token between requests; each test starts with a new session.
  forgetCsrfToken();
});

afterEach(() => {
  // Vitest runs without globals, so Testing Library cannot unmount the last render by itself.
  cleanup();
  server.resetHandlers();
  try {
    unhandledRequests.assertNone();
  } finally {
    // One failing test must not fail the next one with its leftovers.
    unhandledRequests.reset();
  }
});

afterAll(() => {
  server.close();
});
