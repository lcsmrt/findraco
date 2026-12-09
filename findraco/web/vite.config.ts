/// <reference types="vitest/config" />
import { defineConfig, type Plugin } from "vite";
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";
import path from "path";

// https://vite.dev/config/
import { fileURLToPath } from "node:url";
import { readFileSync } from "node:fs";
import { createRequire } from "node:module";
import { storybookTest } from "@storybook/addon-vitest/vitest-plugin";
import { VitePWA } from "vite-plugin-pwa";
import { criticalModules } from "./scripts/testTable.ts";
import { rejectDuplicateUrls } from "./scripts/precacheManifest.ts";
import { buildVersionManifest } from "./scripts/versionManifest.ts";
const dirname =
  typeof __dirname !== "undefined"
    ? __dirname
    : path.dirname(fileURLToPath(import.meta.url));

const pkg = JSON.parse(
  readFileSync(new URL("./package.json", import.meta.url), "utf-8"),
);
function readMinSupportedVersion(): string {
  const value: unknown = pkg.findraco?.minSupportedVersion;
  if (typeof value !== "string") {
    throw new Error("package.json is missing findraco.minSupportedVersion");
  }
  return value;
}
const buildDate = new Date().toISOString().slice(0, 10).replace(/-/g, "");

/**
 * Every public Base UI entry point (`@base-ui/react/tabs`, …), read from its package manifest.
 *
 * The Storybook project pre-bundles dependencies from what its first scan finds and reuses that cache
 * until the lockfile changes. A Base UI subpath imported for the first time (a new primitive) is then
 * discovered mid-run: Vite re-optimises, reloads, and the stories loading at that moment fail. Listing
 * every subpath up front makes the bundle complete before any story loads, so no retry is needed.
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

/**
 * Emits `version.json` for the running app to compare itself against. It stays outside the worker's
 * precache so a device always reads the live file, and it only exists in builds: the dev server has
 * no worker and nothing to update.
 */
function versionManifestPlugin(): Plugin {
  return {
    name: "findraco-version-manifest",
    apply: "build",
    generateBundle() {
      this.emitFile({
        type: "asset",
        fileName: "version.json",
        source: JSON.stringify(buildVersionManifest(pkg.version, readMinSupportedVersion())),
      });
    },
  };
}

// The plugin's virtual module exists only in a real build; tests get a controllable fake of that
// external boundary instead.
const pwaRegisterAlias = {
  "virtual:pwa-register/react": path.resolve(__dirname, "./src/test/fakePwaRegister.ts"),
};

// More info at: https://storybook.js.org/docs/next/writing-tests/integrations/vitest-addon
export default defineConfig({
  define: {
    __APP_VERSION__: JSON.stringify(pkg.version),
    __APP_BUILD_DATE__: JSON.stringify(buildDate),
  },
  plugins: [
    react(),
    tailwindcss(),
    versionManifestPlugin(),
    VitePWA({
      // The app asks before swapping workers, so a tab is never replaced mid-edit.
      registerType: "prompt",
      // Registration lives in the app (one adapter), not in an injected script.
      injectRegister: false,
      manifest: {
        name: "findraco",
        short_name: "findraco",
        start_url: "/",
        scope: "/",
        display: "standalone",
        // The manifest is static; the theme-color meta tag overrides the theme colour at runtime.
        background_color: "#f5f3ec",
        theme_color: "#f5f3ec",
      },
      pwaAssets: {
        config: true,
        overrideManifestIcons: true,
        includeHtmlHeadLinks: true,
        // ThemeProvider and the inline script own the meta tag, from the --background token.
        injectThemeColor: false,
      },
      // A file over the size limit is dropped from the precache; that would leave the offline shell
      // incomplete, so the build fails instead of warning.
      showMaximumFileSizeToCacheInBytesWarning: false,
      integration: {
        // Workbox applies transforms before it appends the plugin's own entries, so the list is
        // checked here, once those entries are known.
        beforeBuildServiceWorker(options) {
          const added = (options.workbox.additionalManifestEntries ?? []).map((entry) =>
            typeof entry === "string" ? entry : entry.url,
          );
          options.workbox.manifestTransforms = [
            ...(options.workbox.manifestTransforms ?? []),
            rejectDuplicateUrls(added),
          ];
        },
      },
      workbox: {
        // The plugin adds the web manifest to the precache itself; globbing it too duplicates the entry.
        globPatterns: ["**/*.{js,css,html,woff2,png,ico,svg}"],
        // The 1024 px logo source is only read at build time; no page renders it.
        globIgnores: ["findraco-logo.png"],
        navigateFallback: "index.html",
        // The API (its sign-in route too), the account's callback and back-channel logout, the OAuth
        // authorization server and the MCP endpoint are never served from the shell, and nothing under
        // them is cached: an installed app must still reach them on a navigation.
        navigateFallbackDenylist: [
          /^\/api\//,
          /^\/login\/oauth2\//,
          /^\/logout\//,
          /^\/oauth2\//,
          /^\/mcp/,
          /^\/\.well-known\//,
        ],
      },
    }),
  ],
  server: {
    // The port the API's local default for FINDRACO_ORIGIN names; the account sends the browser back here.
    port: 5173,
    // Same origin as in production (nginx proxies these), so the session cookie works without CORS.
    proxy: {
      "/api": "http://localhost:3000",
      "/login/oauth2": "http://localhost:3000",
      "/logout/connect": "http://localhost:3000",
      "/oauth2": "http://localhost:3000",
      "/.well-known": "http://localhost:3000",
      "/mcp": "http://localhost:3000",
    },
  },
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "./src"),
    },
  },
  test: {
    // The fork pool (`unit`, `tooling`) and the browser pool (`storybook`) are sized separately,
    // both from this value, and default to one worker per core minus one each. Together with the
    // Vite server and Chromium's renderers that oversubscribed the CPU about twice over, and
    // user-event tests starved past their timeout at random. A quarter of the cores per pool keeps
    // a workstation under one busy process per core, but gives the 4-core CI runner a single worker,
    // so CI gets a fixed number measured on the runner instead.
    // Vitest types `maxWorkers` as root-only, so the two pools cannot get different caps.
    maxWorkers: process.env.CI ? 2 : "25%",
    // `--changed` follows imports only. A change to a file tests depend on without importing it
    // (theme CSS, test setup, Storybook config, the lockfile, the test table) reruns everything.
    // Setting this replaces Vitest's defaults, so they are listed again first; its config glob ends in
    // `/**`, which never matches the config file itself, so it is written without one.
    forceRerunTriggers: [
      "**/package.json/**",
      "**/{vitest,vite}.config.*",
      "**/pnpm-lock.yaml",
      "**/src/index.css",
      "**/src/test/**",
      "**/.storybook/**",
      "**/scripts/testTable.ts",
    ],
    // Branch coverage on the critical modules only: an error there writes wrong data or drops the
    // session unnoticed, while a display error is visible. Each module must reach the floor on its
    // own, so the failure names it. Coverage runs only in the `critical` project, over each module's
    // own tests: an unrelated test that loads a critical module partly would fail it for no defect.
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
          // The plugin will run tests for the stories defined in your Storybook config
          // See options at: https://storybook.js.org/docs/next/writing-tests/integrations/vitest-addon#storybooktest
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
            instances: [
              {
                browser: "chromium",
              },
            ],
          },
          setupFiles: [".storybook/vitest.setup.ts"],
        },
      },
      {
        extends: true,
        test: {
          name: "unit",
          environment: "jsdom",
          alias: pwaRegisterAlias,
          include: ["src/**/*.test.{ts,tsx}"],
          setupFiles: ["src/test/setupUnit.ts"],
        },
      },
      {
        extends: true,
        test: {
          name: "critical",
          environment: "jsdom",
          alias: pwaRegisterAlias,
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
          // Lint config, local rules and gate scripts run in Node: they never touch the DOM.
          name: "tooling",
          environment: "node",
          include: [
            "eslint.config.test.ts",
            "eslint/**/*.test.ts",
            "scripts/**/*.test.ts",
          ],
          // Vitest's default exclude drops every `eslint.config.*` file, which would skip the config test.
          exclude: ["**/node_modules/**", "**/dist/**"],
        },
      },
    ],
  },
});
