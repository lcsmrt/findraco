/// <reference types="vitest/config" />
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";
import path from "path";
import { fileURLToPath } from "node:url";
import { createRequire } from "node:module";
import { readFileSync } from "node:fs";
import { storybookTest } from "@storybook/addon-vitest/vitest-plugin";
import { criticalModules } from "./scripts/testTable.ts";

const dirname =
  typeof __dirname !== "undefined"
    ? __dirname
    : path.dirname(fileURLToPath(import.meta.url));

/**
 * Every public Base UI entry point, read from its package manifest, so the Storybook project's
 * pre-bundle is complete before any story loads (see findraco/web/vite.config.ts).
 */
function baseUiEntryPoints(): string[] {
  const manifestPath = createRequire(import.meta.url).resolve("@base-ui/react/package.json");
  const manifest: unknown = JSON.parse(readFileSync(manifestPath, "utf-8"));
  if (typeof manifest !== "object" || manifest === null || !("exports" in manifest)) {
    throw new Error(`No exports map in ${manifestPath}`);
  }
  const { exports } = manifest;
  if (typeof exports !== "object" || exports === null) {
    throw new Error(`No exports map in ${manifestPath}`);
  }
  return Object.keys(exports)
    .filter((subpath) => subpath !== "./package.json" && subpath !== "./types")
    .filter((subpath) => !subpath.startsWith("./internals/"))
    .map((subpath) => path.posix.join("@base-ui/react", subpath));
}

// The account API runs on 3002 in development; the pages and the API share one origin, as behind nginx.
const API = "http://localhost:3002";

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5175,
    proxy: {
      "/api/account": API,
      "/oauth2": API,
      "/connect": API,
      "/.well-known": API,
      "/userinfo": API,
    },
  },
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "./src"),
    },
  },
  test: {
    // A quarter of the cores per pool keeps a workstation responsive; CI gets a fixed number.
    maxWorkers: process.env.CI ? 2 : "25%",
    forceRerunTriggers: [
      "**/package.json/**",
      "**/{vitest,vite}.config.*",
      "**/pnpm-lock.yaml",
      "**/src/index.css",
      "**/src/test/**",
      "**/.storybook/**",
      "**/scripts/testTable.ts",
    ],
    // Branch coverage on the critical modules only, each on its own tests.
    coverage: {
      provider: "v8",
      include: criticalModules.map((modulePath) => `src/${modulePath}`),
      reporter: ["text"],
      thresholds: Object.fromEntries(
        criticalModules.map((modulePath) => [`src/${modulePath}`, { branches: 90 }]),
      ),
    },
    projects: [
      {
        extends: true,
        plugins: [
          storybookTest({
            configDir: path.join(dirname, ".storybook"),
          }),
        ],
        optimizeDeps: {
          include: baseUiEntryPoints(),
        },
        test: {
          name: "storybook",
          browser: {
            enabled: true,
            headless: true,
            provider: "playwright",
            instances: [{ browser: "chromium" }],
          },
          setupFiles: [".storybook/vitest.setup.ts"],
        },
      },
      {
        extends: true,
        test: {
          name: "unit",
          environment: "jsdom",
          include: ["src/**/*.test.{ts,tsx}"],
          setupFiles: ["src/test/setupUnit.ts"],
        },
      },
      {
        extends: true,
        test: {
          name: "critical",
          environment: "jsdom",
          include: criticalModules.flatMap((modulePath) => {
            const base = `src/${modulePath.replace(/\.ts$/, "")}`;
            return [`${base}.test.ts`, `${base}.*.test.ts`];
          }),
          setupFiles: ["src/test/setupUnit.ts"],
        },
      },
      {
        extends: true,
        test: {
          // Lint rules and gate scripts run in Node: they never touch the DOM.
          name: "tooling",
          environment: "node",
          include: ["eslint/**/*.test.ts", "scripts/**/*.test.ts"],
          exclude: ["**/node_modules/**", "**/dist/**"],
        },
      },
    ],
  },
});
