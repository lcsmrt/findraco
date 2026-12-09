/// <reference types="vitest/config" />
import { readFileSync } from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { storybookTest } from "@storybook/addon-vitest/vitest-plugin";
import tailwindcss from "@tailwindcss/vite";
import react from "@vitejs/plugin-react";
import { VitePWA } from "vite-plugin-pwa";
import { defineConfig } from "vite";
import { NAVIGATE_FALLBACK_DENYLIST } from "./src/pwaConfig";

const dirname = path.dirname(fileURLToPath(import.meta.url));
const pkg = JSON.parse(readFileSync(new URL("./package.json", import.meta.url), "utf-8"));

// The night colour of the manifest: --background of src/index.css, which the icon and pwa-assets.config.ts paint too.
const BACKGROUND = "#1c1626";

export default defineConfig({
  define: {
    __APP_VERSION__: JSON.stringify(pkg.version),
  },
  plugins: [
    react(),
    tailwindcss(),
    VitePWA({
      // One user, one screen: a new version replaces the old one at the next open, with no prompt.
      registerType: "autoUpdate",
      manifest: {
        name: "Daruma",
        short_name: "Daruma",
        lang: "pt-BR",
        start_url: "/",
        scope: "/",
        display: "standalone",
        orientation: "portrait",
        background_color: BACKGROUND,
        theme_color: BACKGROUND,
      },
      pwaAssets: {
        config: true,
        overrideManifestIcons: true,
        includeHtmlHeadLinks: true,
      },
      workbox: {
        globPatterns: ["**/*.{js,css,html,woff2,png,ico,svg}"],
        // The shell is all the worker serves: the API, the sign-in through the account, the MCP endpoint and
        // the discovery documents always reach the server, so a navigation to them is never answered with
        // index.html (src/pwaConfig.ts).
        navigateFallback: "index.html",
        navigateFallbackDenylist: NAVIGATE_FALLBACK_DENYLIST,
      },
    }),
  ],
  resolve: {
    alias: {
      "@": path.resolve(dirname, "./src"),
    },
  },
  server: {
    // The port the API's local default for DARUMA_ORIGIN names.
    port: 5174,
    // Same origin as in production (nginx proxies these), so the Daruma session cookie works without CORS and the
    // account sends the browser back here.
    proxy: {
      "/api": "http://localhost:3000",
      "/login/oauth2": "http://localhost:3000",
      "/logout/connect": "http://localhost:3000",
    },
  },
  test: {
    // The Storybook project's Chromium and one jsdom worker per core oversubscribed the CPU, and
    // findBy* polls starved past their timeout at random. A quarter of the cores keeps a workstation
    // under one busy process per core; CI gets a fixed number. Vitest types `maxWorkers` as root-only.
    maxWorkers: process.env.CI ? 2 : "25%",
    projects: [
      {
        extends: true,
        plugins: [storybookTest({ configDir: path.join(dirname, ".storybook") })],
        test: {
          // Every story runs in Chromium with axe in error mode.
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
          // The local lint rules run in Node and never touch the DOM.
          name: "tooling",
          environment: "node",
          include: ["eslint/**/*.test.ts"],
        },
      },
    ],
  },
});
