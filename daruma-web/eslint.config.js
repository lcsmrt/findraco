import i18next from "eslint-plugin-i18next";
import storybook from "eslint-plugin-storybook";
import js from "@eslint/js";
import { defineConfig } from "eslint/config";
import globals from "globals";
import reactHooks from "eslint-plugin-react-hooks";
import reactRefresh from "eslint-plugin-react-refresh";
import tseslint from "typescript-eslint";
import { componentLogicCap } from "./eslint/rules/componentLogicCap.ts";
import { noJsxIife } from "./eslint/rules/noJsxIife.ts";

// A trimmed copy of findraco's frontend rules: the code style of `component-creation`, the colour and
// typography bans, and the "interface texts live in one keyed file" rule (D15). Nothing is imported
// across the two apps, so a change in one config never reaches the other.
const local = {
  rules: {
    "component-logic-cap": componentLogicCap,
    "no-jsx-iife": noJsxIife,
  },
};

// Colour that carries meaning comes from a theme token in src/index.css, never from the raw palette.
const PALETTE_CLASS = String.raw`(^|[\s:!])(text|bg|border(-[xytrbl])?|ring|fill|stroke|outline|decoration|from|via|to|divide|placeholder|caret|accent|shadow)-(red|orange|amber|yellow|lime|green|emerald|teal|cyan|sky|blue|indigo|violet|purple|fuchsia|pink|rose|slate|gray|zinc|neutral|stone)-\d`;
const PALETTE_MESSAGE =
  "Raw palette colour: use a theme token from src/index.css. A missing meaning gets a new token there.";

// Text is sized and weighted only through Heading/Text, one scale in src/components/typography/.
const TYPOGRAPHY_CLASS = String.raw`(^|[\s:!])(text-(2?xs|sm|md|base|lg|xl|[2-9]xl|\[[^\]]*\])|font-(thin|extralight|light|normal|medium|semibold|bold|extrabold|black))(?![\w-])`;
const TYPOGRAPHY_MESSAGE =
  "Size or weight class: render text through Heading/Text with a variant. A case no variant fits gets a new role variant in typographyVariants.";

// Gap, padding, margin and space follow one scale of steps: 0, 1, 2, 3, 4 and 6 (0/4/8/12/16/24 px).
// Arbitrary values (`pb-[calc(...)]`) stay allowed for safe-area math.
const SPACING_CLASS = String.raw`(^|[\s:!-])(gap|gap-x|gap-y|space-x|space-y|p[xytrblse]?|m[xytrblse]?)-(?!(0|1|2|3|4|6)(?![\w.]))\d`;
const SPACING_MESSAGE =
  "Spacing step off the scale: use 0, 1, 2, 3, 4 or 6 (0/4/8/12/16/24 px). A missing role gets a new step in the README first.";

const colourSelectors = [
  { selector: `Literal[value=/${PALETTE_CLASS}/]`, message: PALETTE_MESSAGE },
  { selector: `TemplateElement[value.raw=/${PALETTE_CLASS}/]`, message: PALETTE_MESSAGE },
];
const typographySelectors = [
  { selector: `Literal[value=/${TYPOGRAPHY_CLASS}/]`, message: TYPOGRAPHY_MESSAGE },
  { selector: `TemplateElement[value.raw=/${TYPOGRAPHY_CLASS}/]`, message: TYPOGRAPHY_MESSAGE },
];
const spacingSelectors = [
  { selector: `Literal[value=/${SPACING_CLASS}/]`, message: SPACING_MESSAGE },
  { selector: `TemplateElement[value.raw=/${SPACING_CLASS}/]`, message: SPACING_MESSAGE },
];
const syntaxSelectors = [
  ...colourSelectors,
  ...typographySelectors,
  ...spacingSelectors,
  {
    selector: "JSXOpeningElement[name.name=/^(p|h[1-6])$/]",
    message: 'Raw <p>/<hN>: use <Text as="p" variant="..."> or <Heading level={n} variant="...">.',
  },
];

// Handler factories and src/test/ exist for tests; outside them they would hide application code.
const testSupportImports = [
  {
    group: ["**/*.handlers", "@/test/*"],
    message: "Handler factories and src/test/ are test support: import them only from *.test.ts(x).",
  },
];

// Outside app/, only the global context hooks and the route paths: layouts and the router assemble
// features, so importing them from below would make the layers depend on each other.
const appInternalsImports = [
  {
    regex: "^@/app/(?!providers/|routing/paths$)",
    message: "Outside app/, import only @/app/providers/* and @/app/routing/paths.",
  },
];

// Only app/ composes features: what two features need is lifted one rung up the colocation ladder.
const crossFeatureImports = [
  {
    group: ["@/features/*"],
    message: "Only app/ imports features: lift the shared piece up the colocation ladder.",
  },
];

const testFiles = ["**/*.test.{ts,tsx}", "src/test/**"];

export default defineConfig(
  { ignores: ["dist", "dev-dist"] },
  {
    extends: [js.configs.recommended, ...tseslint.configs.recommended],
    files: ["**/*.{ts,tsx}"],
    // Lint is a signal only without exceptions: a wrong rule changes here for everyone, so
    // `eslint-disable` comments are ignored and the rule still reports.
    linterOptions: { noInlineConfig: true },
    languageOptions: { ecmaVersion: 2022, globals: globals.browser },
    plugins: { "react-hooks": reactHooks, "react-refresh": reactRefresh, local },
    rules: {
      ...reactHooks.configs.recommended.rules,
      "local/component-logic-cap": ["error", { max: 60 }],
      "local/no-jsx-iife": "error",
      "react-refresh/only-export-components": ["error", { allowConstantExport: true }],
      "@typescript-eslint/ban-ts-comment": [
        "error",
        { "ts-ignore": true, "ts-expect-error": true, "ts-nocheck": true },
      ],
      "@typescript-eslint/consistent-type-definitions": ["error", "type"],
      "func-style": [
        "error",
        "declaration",
        { allowArrowFunctions: false, allowTypeAnnotation: false, overrides: { namedExports: "declaration" } },
      ],
    },
  },
  {
    // Augmenting a library's types needs declaration merging, which only an interface does.
    files: ["**/*.d.ts"],
    rules: {
      "@typescript-eslint/consistent-type-definitions": "off",
      "@typescript-eslint/no-unused-vars": "off",
    },
  },
  {
    files: ["src/**/*.{ts,tsx}"],
    ignores: ["src/app/**", ...testFiles],
    rules: {
      "no-restricted-imports": [
        "error",
        { patterns: [...testSupportImports, ...appInternalsImports, ...crossFeatureImports] },
      ],
    },
  },
  {
    // Tests obey the layer they sit in, except that they may import test support.
    files: ["src/**/*.test.{ts,tsx}"],
    ignores: ["src/app/**"],
    rules: {
      "no-restricted-imports": ["error", { patterns: [...appInternalsImports, ...crossFeatureImports] }],
    },
  },
  {
    files: ["src/app/**/*.{ts,tsx}"],
    ignores: testFiles,
    rules: { "no-restricted-imports": ["error", { patterns: testSupportImports }] },
  },
  {
    files: ["src/**/*.{ts,tsx}"],
    rules: { "no-restricted-syntax": ["error", ...syntaxSelectors] },
  },
  {
    // The typography scale is where sizes and weights are written: it keeps the colour and spacing bans.
    files: ["src/components/typography/**/*.{ts,tsx}"],
    rules: { "no-restricted-syntax": ["error", ...colourSelectors, ...spacingSelectors] },
  },
  {
    // Interface texts live in src/copy/pt-BR.ts: a literal in a component's JSX would escape the one
    // file that holds the product's voice. Tests and stories assert and render copy as it is.
    files: ["src/**/*.tsx"],
    ignores: ["**/*.test.tsx", "**/*.stories.tsx", "src/test/**"],
    plugins: { i18next },
    rules: {
      "i18next/no-literal-string": [
        "error",
        {
          mode: "jsx-only",
          "should-validate-template": true,
          "jsx-attributes": { include: ["placeholder", "title", "aria-label", "alt"], exclude: [] },
        },
      ],
    },
  },
  storybook.configs["flat/recommended"],
);
