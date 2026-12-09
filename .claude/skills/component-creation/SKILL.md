---
name: component-creation
description: Write or change a React component (.tsx) in the findraco frontend, and the code-style rules every frontend file follows. Covers function-declaration anatomy, what a component file may export and when logic must leave it (extraction triggers, 60-line logic cap, no IIFE in JSX), container vs presentational and when a story is required, shared component families with editable `base/` primitives, adding a shadcn/Base UI primitive, typography through `Heading`/`Text` (eight-step scale and the `numeric` flag), token-only colours, money display (`Money`, `formatMoney`), role checks (`usePlanPermissions`), overlay state and container choice, `type` over `interface`, comments that explain why, and the no-bypass lint policy. Use when writing or refactoring any .tsx component, a primitive, a page, a modal/drawer, or when styling text or colour. Triggers on "react component", "create a component", "tsx", "shadcn", "base ui", "primitive", "cva variant", "typography", "Heading", "Text", "colour token", "story needed", "container component", "extract a hook", "eslint-disable", "comment style".
metadata:
  type: reference
---

# Component Creation

Rules here are enforced by lint, the sibling gate script (`scripts/check-siblings.ts`) or review.
Each rule names its enforcement. Where code lives (the colocation ladder, layers, providers) is in
`feature-structure`; forms are in `form-creation`; tests and stories are in `frontend-testing`.

---

## Before writing a component

Check in this order and stop at the first hit:

1. An existing shared component in `src/components/` (see "Use the shared piece" below).
2. The shadcn registry, Base UI flavour. Install it (see "Adding a primitive").
3. Base UI itself. Compose it in a component of ours.
4. Only if neither offers it: write it by hand.

Why: shadcn and Base UI ship accessibility (roles, `aria-*`, keyboard navigation) that hand-built
controls tend to miss. The hand-built toggles never exposed `aria-pressed` or arrow keys.

---

## Anatomy

```tsx
import { Text } from "@/components/typography/base/Text";
import { cn } from "@/lib/mergeClasses";

type StatusBadgeProps = {
  label: string;
  active: boolean;
  className?: string;
};

export function StatusBadge({ label, active, className }: StatusBadgeProps) {
  return (
    <span
      className={cn(
        "rounded-full px-2 py-0.5",
        active ? "bg-success/10 text-success" : "bg-muted text-muted-foreground",
        className,
      )}
    >
      <Text variant="label">{label}</Text>
    </span>
  );
}
```

| Rule | Enforced by |
| --- | --- |
| Components, top-level helpers and handlers declared inside components are `function` declarations. Arrows only as inline callbacks (`onClick={() => …}`, `.map((x) => …)`). | lint `func-style: ["error", "declaration"]` |
| Named exports only. Never `export default` (story files excepted: Storybook needs `export default meta`). Never `React.FC`. | review |
| Props: `type XxxProps = { … }` at module scope, above the component. No inline prop types. | lint `@typescript-eslint/consistent-type-definitions` (for `type`); review |
| A component that renders a root element accepts `className` and merges it with `cn()` from `@/lib/mergeClasses`. Never string concatenation or template literals for classes. | review |
| Visual variants use `cva` + `VariantProps`. | review |
| Files: `PascalCase.tsx`, named after the component. | review |

Why `function`: it matches react.dev and shadcn (generated code and snippets arrive this way),
generics read cleanly in `.tsx`, and overloads are possible.

- You cannot annotate the function as a whole (`const f: UseFormSetValue<T> = …`). Type the parameters instead.
- Hoisting is not a reason. A helper defined below the component is already loaded by render time, so
  helpers may sit below the component either way.

```tsx
// Wrong: arrow assigned to a variable (func-style error)
export const SummaryCard = ({ title }: SummaryCardProps) => { … };
const handleSave = () => mutate(values);

// Right
export function SummaryCard({ title }: SummaryCardProps) { … }
function handleSave() {
  mutate(values);
}
```

---

## What a component file exports

**A `.tsx` component file exports only components.** Enforced by lint
`react-refresh/only-export-components`. Why: Fast Refresh swaps a component in place and keeps its
state only when the file exports nothing else; a mixed file forces a full reload.

Non-exported helpers may stay in the component's file **unless they hit a trigger**. A helper moves
to its own `.ts` module when it has any of:

1. a branch or loop that computes a value (`if`, ternary, `switch`, `reduce`, `map` with logic). A
   ternary that only picks a className does not count;
2. arithmetic on money, dates or quantities;
3. a business rule, i.e. something the spec defines;
4. more than 10 lines.

What stays in the component file: one-expression formatters, className builders, constants, `cva`
configs used only by this file, and JSX-only sub-components.

- A business rule or a computation shown to the user (a sort, a grouping, a scale) goes to the
  feature's `utils/` folder with a sibling `.test.ts`: the test table requires it there
  (`frontend-testing`). Glue (column definitions, labels, class maps, prop mapping) sits **next to the
  component** with no test.
- Either moves up only when a second consumer appears: see the colocation ladder in `feature-structure`.
- A `cva` config another module needs (a link styled as a button) moves to a sibling
  `buttonVariants.ts`.
- Example: a form's schema and mappers live in `transactionForm.ts` beside `TransactionFormDrawer.tsx`.

A large JSX tree is fine. There is no file-size cap: a file with many small JSX sub-components
(`CategorySpendingList.tsx`, 12 of them) is a legitimately rich screen.

---

## The logic cap: 60 lines before the main `return`

A component (a PascalCase function, or a function assigned to a PascalCase name including inside
`memo(...)`; in a `.tsx` file the name alone is enough, so getting the JSX from a variable or a
render helper, local or module-level, never escapes the cap) may have **at most 60 lines of code from the start of its body to its
main `return`**. Enforced by lint `local/component-logic-cap`; the limit is hard and the same for
everyone.

- Only code lines count. Blank lines and comment-only lines do not, so a component may show more than
  60 physical lines before its `return` and still pass. Do not compact code or delete "why" comments to
  fit.
- The main `return` is the last top-level `return`. Early returns (`if (!plan) return null;`) count as
  logic.
- Over the cap: extract a `useXxx` hook that holds the state, effects and handlers, and returns what the
  JSX needs. Extracting logic into a hook is always possible, so there is no exception. The hook sits
  next to the component until a second consumer lifts it (`feature-structure`); a feature hook has no
  test of its own, its container's flow test covers it (`frontend-testing`).

**No immediately invoked function in JSX.** Enforced by lint `local/no-jsx-iife`. An IIFE hides logic
from the cap. Compute a variable before the `return`, call a tested helper, or extract a component.

```tsx
// Wrong (local/no-jsx-iife)
{(() => {
  const last = addMonths(startDate, count - 1);
  return <Text variant="caption">Last installment: {formatDate(last, "MMM yyyy")}</Text>;
})()}

// Right: a tested helper in a sibling .ts, a variable before the return
const lastInstallment = lastInstallmentDate(startDate, count);
// …
<Text variant="caption">Last installment: {formatDate(lastInstallment, "MMM yyyy")}</Text>
```

---

## Container vs presentational: every visual gets a story

- **Presentational**: renders only from props plus local UI state (`useState`, `useReducer`, refs for
  open, hover, input drafts). react-hook-form sections (`useFieldArray`, `useWatch` on a passed
  `control`) count as presentational.
- **Container**: takes data or causes effects from outside: service hooks (`@/api/services`), app
  context hooks (`@/app/providers`), router state (`use*` hooks, `Routes` and `Outlet` from
  `react-router-dom`), or our hooks built on them. Other router components (`Link`, `NavLink`,
  `Navigate`) do not count: a view rendering them stays presentational, and its story wraps it in a
  `MemoryRouter`.
- Practical test: can a story render it with props only (plus a router around it for links), with no
  provider, API or router hook?

Rules:

1. **A component with its own visual has a sibling `.stories.tsx`.** Enforced by the story report of
   `scripts/check-siblings.ts`: every `.tsx` under `src/` that is not a container needs one (tests,
   stories, `src/index.tsx`, `src/test/**` and `base/` primitives excepted; a primitive's story is
   catalog only and the gate does not demand it). The script resolves each import to its real
   path (relative or `@/`) and treats a file as a container when it imports `@/api/services`,
   `@/app/providers`, or a `use*` hook, `Routes` or `Outlet` from `react-router-dom` (a namespace,
   default or `export *` import of it counts too), directly or through one of our `.ts` modules built
   on them (followed transitively). Importing only other router components (`Link`, `NavLink`) does
   not count. Importing a component does not count: rendering a container does not make the parent
   one.
2. **A container renders only components.** It fetches and passes down. Any intrinsic HTML element
   (`div`, `span`, `form`, `img`…; fragments are fine) in a container file fails the same report,
   naming the file and the elements. Split it: the container keeps the hooks and effects and renders
   the view; the view (`XxxView.tsx` or a name by role) renders from props and gets the story.
   Providers and roots that render only components pass as they are.
3. Never look for a way around the gate (moving markup into a callback, an untyped wrapper, a hook
   that returns JSX). A container that composes only components passes; its children carry the stories.
4. Which stories run as tests and which are catalog only: `frontend-testing`.

```tsx
// SummaryCards.tsx: presentational, story required
export function SummaryCards({ summary }: SummaryCardsProps) {
  return (…);
}

// OverviewPage.tsx: container, fetches and passes down
export function OverviewPage() {
  const { data: summary } = useGetDashboardSummary(filter);
  return <SummaryCards summary={summary} />;
}
```

---

## Shared components: families and `base/`

`src/components/` is organised by family. A family folder holds its primitives and the compositions
built on them:

```
src/components/
  button/
    base/Button.tsx           primitive (from shadcn/Base UI)
    base/buttonVariants.ts
  input/
    base/Input.tsx, Field.tsx, InputGroup.tsx, …
    CurrencyInput.tsx         composition over Input
  typography/
    base/Heading.tsx, Text.tsx, typographyVariants.ts
  form/
    FormField.tsx, FormSheet.tsx
```

- The primitive pieces of a family (code that came from shadcn or Base UI) live in `<family>/base/`.
- **Primitives are ours and editable, for changes that apply to the whole app only**: tokens, variants,
  loading state, accessibility fixes (`Button` `isLoading` and the `Badge` families are such changes).
  Domain or screen behaviour goes into a composition outside `base/`. Review enforces the split.
- `base/` files never import `@/features/*`, `@/app/*` or `@/api/*`, and no file in `src/components/`
  imports `@/features/*`. Enforced by lint `no-restricted-imports`; the full layer table is in
  `feature-structure`.
- Primitives in `base/` keep their own built-in text styles (see Typography).

### Adding a primitive

1. Check the shadcn registry (Base UI flavour), then Base UI (see "Before writing a component").
2. Install with a pinned CLI from `findraco/web/`: `pnpm dlx shadcn@<exact version> add <name>` (last used:
   `shadcn@4.21.5`), never `@latest`, so a registry change cannot alter what an install produces.
   `components.json` says `"style": "base-nova"`, the Base UI flavour (`new-york` resolves the Radix
   one), and points `utils` at `@/lib/mergeClasses`, `css` at `src/index.css` and `ui` at
   `@/components`.
   - The registry emits `import { cn } from "cn"` and adds the npm `cn` package. Change the import to
     `@/lib/mergeClasses` and revert that dependency; the same applies to a snippet pasted from the
     shadcn docs.
   - shadcn has no number field. Compose Base UI's `NumberField` instead (`input/base/NumberField.tsx`).
3. Move the files into `<family>/base/` (the CLI writes flat files), e.g. `toggleGroup/base/ToggleGroup.tsx`,
   and fix the imports.
4. Convert to the project's style: `function` declarations, `type` instead of `interface`, PascalCase
   file names, non-component exports (variants) in a sibling `.ts`, raw palette colours replaced by
   tokens. Lint fails until this is done.
5. Add a catalog story: the meta's `tags` hold `"!test"` (`frontend-testing`).

---

## Use the shared piece

| Need | Use | Not |
| --- | --- | --- |
| Single-choice segmented control | `ToggleGroup` (`tone`: primary, destructive, success; `chip` variant) | hand-built buttons with an active class |
| Debit/credit choice | `TransactionTypeToggle` (composition of `ToggleGroup`) | a new toggle |
| Integer input | `NumberField` (Base UI composed; `min`, `step`; binding in `form-creation`) | a text input filtering digits |
| Money input | `CurrencyInput` (see `form-creation`) | `maskCurrency`, parsing strings |
| Money display | `Money` (a figure) or `formatMoney` (inside a sentence; see Money) | `Intl.NumberFormat`, `toLocaleString`, `formatMoney` as a JSX child |
| Marker on a row or a card | `Badge` in its family (see Badges) | `outline` or `secondary` by habit, or a class override |
| Page title | `PageHeader` (`title`, `context`, `actions`; no description; see Page shell) | a styled `<h1>` |
| Section title | `SectionHeader` | a styled `<span>` |
| Field help text | `FieldDescription` | `<p className="text-muted-foreground text-xs">` |
| Sheet form skeleton | `FormSheet` (see `form-creation`) | Sheet + footer rebuilt per form |
| Empty state, bottom sheet, list row | shadcn `Empty`, `Drawer`, `Item` (install first) | hand-built equivalents |

**Repeated patterns: two occurrences are enough to extract.** When the same visual pattern or
skeleton appears a second time, extract one composition and use it in both places; split it later if
the cases diverge. Why: a later change (a sheet becoming a bottom drawer on mobile) then happens once.
Keep the shared piece to what the cases share; per-case props piling up is the signal to stop.

---

## Typography

Text is sized and weighted only through `Heading` and `Text` (`src/components/typography/base/`).
Enforced outside `**/base/**` by lint `no-restricted-syntax`:

- no raw `<p>` or `<h1>`–`<h6>`;
- no font-size classes (`text-xs`…`text-9xl`, arbitrary `text-[…]`, undefined ones like `text-md`) and
  no font-weight classes (`font-thin`…`font-black`) in any string, `cn()` arguments included.

Alignment (`text-left`, `text-center`, `text-right`) and `tabular-nums` stay allowed (a figure that
must line up takes the `numeric` flag instead). Colour stays free but token-only (see Colour).

- `<Heading level={1..6} variant="…">`: `level` picks the tag from the document outline, `variant`
  picks the look from the design role. They are separate on purpose; never pick a level for its size.
- `<Text variant="…" as="p">`: `as` picks the tag, default `span` (a `p` default would break HTML inside
  buttons, labels and other paragraphs).

| Variant | Classes | Used for |
| --- | --- | --- |
| `display` | decorative large numeral (`text-[10rem]`, responsive) | the 404 numeral |
| `headline` | `text-2xl font-bold` | page titles, wordmark, the headline metric figure |
| `figure` | `text-xl font-bold` | compact metric figures (the phone card's Income and Expense) |
| `title` | `text-base font-semibold` | section titles, compact figures, period label |
| `label` | `text-sm font-medium` | row titles, option labels |
| `body` | `text-sm font-normal` | default text |
| `secondary` | `text-sm font-normal text-muted-foreground` | descriptions, metric labels |
| `caption` | `text-xs font-normal text-muted-foreground` | metadata, subtitles, group and column headers |

```tsx
// Wrong: raw tag, size and weight classes (lint error)
<p className="text-sm font-medium text-muted-foreground">{subtitle}</p>

// Right
<Text variant="secondary" as="p">{subtitle}</Text>
<Heading level={2} variant="title">Spending by category</Heading>
```

- Variants carry the tone their role implies (`secondary` and `caption` are muted). Override colour with
  a token class when needed (`<Text variant="label" className="text-destructive">`).
- **A variant names a role, never a screen** (no `summaryCardBigNumberMobile`). A case that fits no
  variant gets a new role variant in `typographyVariants`, never a one-off class. Review enforces it.
- Non-HTML targets (an SVG `<text>` tick in a chart) use the exported scale:
  `className={cn(typographyVariants({ variant: "caption" }), "fill-muted-foreground")}`.
- Page titles go through `PageHeader`, section titles through `SectionHeader`, field help text through
  `FieldDescription`.
- Primitives in `base/` (`Label`, `Button`, `Badge`, `FieldDescription`, inputs, `Sheet`/`Dialog`
  titles) keep their own text styles. Never nest `<Text>` in them. A button label is plain text, not a
  `<p>`; a different weight comes from a `Button` variant.
- Text rendered by libraries (Recharts labels, toast content) is out of the linter's reach: pass tokens
  or `typographyVariants` there.

---

## Colour

**Colour that carries meaning comes from a theme token, never from the raw palette.** Tokens define
each meaning once, for both themes: `text-destructive`, `text-success`, `text-warning`, `bg-primary`,
`text-muted-foreground`, `border-border`, and their `-foreground` pairs.

Enforced everywhere, `base/` included, by lint `no-restricted-syntax`: a class such as
`text-amber-600`, `bg-green-100` or `border-red-500` in a string or `cn()` argument is an error whose
message points to the tokens. A missing meaning gets a new token in `src/index.css` (both themes), never
a palette class.

---

## Badges

A badge says what kind of thing it marks, through its `variant` family (`Badge` renders it as
`data-variant`, and the tone of a status as `data-tone`). Enforced by review and by the stories that
read the attributes.

| Family | Marks | Look |
| --- | --- | --- |
| `status` + `tone` (`neutral`, `warning`, `success`, `destructive`) | the state of the thing: forecast, pending, an invitation's status | tinted background, no border, an icon when the state has one |
| `tag` | a category, and nothing else | outline, no tint, no icon |
| `meta` | a quiet fact: role, count, kind, series, owner, "ongoing" | muted fill |

- A removable filter chip is a `meta` badge; `tag` is reserved for categories.
- A marker shared by a table and a phone list lives in one component (`TransactionBadges`), so the two
  never disagree.
- Never override a badge's colour with classes: a missing meaning is a new family or tone.

---

## Touch tier

Below `sm` (640 px) every control is a 44 px target; from `sm` up it keeps its desktop height. The tier
sits inside each primitive's size variant, as `max-sm:h-11` (`max-sm:size-11` for icon sizes) before
the desktop height: `Button`, `Toggle`, `Input`, `InputGroup`, `NumberField`, the `Select` trigger and
the Combobox fields. A hard-coded `h-7` on a call site does not undo it. Why: the controls grow visibly,
so neighbouring targets never overlap, which an invisible hit area cannot promise. A new control
primitive gets the tier in its own variants. Enforced by the `Touch Targets` stories.

**The one exception is a chip** (the `Toggle` `chip` variant and a removable filter chip): a pill that
is 44 px tall looks swollen, so below `sm` it is 32 px visible (`max-sm:h-8`) with a 44 px hit area from
a pseudo-element: `relative` plus `max-sm:after:absolute max-sm:after:inset-x-0 max-sm:after:-inset-y-[6.5px]`
(7.5 px when the chip or its remove button has a 1 px border, which the pseudo's containing block excludes). The element's
own box stays 32 px, and `document.elementFromPoint` 6 px above or below it lands on the chip. A chip
that holds a button (the filter chip's remove button) keeps the area behind its content (`isolate`,
`after:-z-10`) so the pseudo never covers the button, and the button carries its own. Chips in a wrapped
row get `max-sm:gap-y-3.5` (14 px, more than the two 6.5 px extensions), so the areas of two rows never
overlap: the `chip` `ToggleGroup` carries it, and a hand-built chip row adds it. Enforced by the
`Chip Size`, `Wrapped Rows Phone`, `Wrapped Presets Phone` and `Filter Chip Remove Target` stories.

---

## Page shell

Each destination renders `<PageHeader title context actions />` as its first child: the `h1` is the
navigation label, `context` holds what frames the data (period, member filter) and `actions` the page's
creates and tools. A page has no description under its title. The actions stay on the title's row at
every width (the title truncates before they wrap), so the phone's 44 px action and the title share one
row; a page with several tools folds them into one `⋯` menu (`DropdownMenu`) with an `aria-label`. A
status that needs the user (movements to review) is a notice above the list, with a dot on the menu. The layout (`MainLayoutView`) gives the content one `max-w-7xl` cap, centred,
so the edge does not jump between tabs; a page never sets its own width. A page create (new category, new
plan) is an `outline` button in `actions`: the global add in the tab row is the only filled primary
button on a page. Dialogs and sheets keep their own filled primary.

---

## Money

- Display a standalone figure with `<Money value={signed} tone variant />`: the pt-BR format, a negative
  with the typographic minus U+2212 ("−R$ 1.234,50"), tabular digits in the app typeface, never wrapped.
  `value` is signed; `tone` is `income` (green), `expense` (red), `bySign` (green from zero up, as the
  figure shows it, red below) or `default`; `variant` is a step of the type scale. A transaction row
  uses `TransactionAmount` (`amount`, `type`), which signs a debit and tones it by sign.
- A sentence that carries an amount stays one translated string with `formatMoney(value)` inside, in a
  `Text` at 14 px or more with `numeric`: splitting it around a component breaks word order across
  languages. `formatMoney(value, { compact: true })` serves chart axes. Lint refuses `formatMoney(...)`
  as a JSX child outside `components/money/`.
- A money figure or percentage reads at 14 px or more (`secondary`, `body`, `label` or larger), never
  `caption`.
- Never call `Intl.NumberFormat` or `toLocaleString`, and never write a locale or currency code, in a
  screen. Why: locale and currency come from one source in `money.ts`, so internationalisation changes
  that module and no screen.
- Compare or sum money through `toCents(value)` from the same module. Why: reais as floats can be off by
  0.00000001, which breaks comparisons such as "items ≤ total".

Enforced by lint (`formatMoney` as a JSX child) and review; `money.ts` and the components built on it
carry the tests.

---

## Role checks

Role-dependent UI reads capabilities from `usePlanPermissions()` (`@/hooks/usePlanPermissions`):
`canCreateTransactions`, `canAttributeToOthers`, `canManageCategories`, `canManagePlan`. Never compare
`myRole` in a component. Why: the rules mirror `PlanAuthorization.java` in one tested place, and every
capability is `false` while the plan or role is loading, so no screen handles that state itself.
Enforced by review.

---

## Compound components

**Static siblings**, when parts share no state:

```tsx
type CardProps = React.ComponentProps<"div">;

export function Card({ className, ...props }: CardProps) {
  return <div className={cn("bg-card rounded-lg border p-4", className)} {...props} />;
}

export function CardContent({ className, ...props }: CardProps) {
  return <div className={cn("pt-2", className)} {...props} />;
}
```

**Context-based**, only when children need the root's data: follow the provider pattern in
`feature-structure` (context object and throwing hook in `useXxx.ts`, components in `Xxx.tsx`). Parts
are individual named exports (`TableRow`), not `Table.Row`.

---

## Multi-mode overlay state

When a Sheet/Dialog/Drawer opens in several modes (create, edit, duplicate), hold its state in one
discriminated union declared at module scope, not in separate `useState` calls. Why: separate states
(`isOpen`, `mode`, `editingItem`) can diverge (`mode === "edit"` with no item) and TypeScript will not
notice; the union makes that state unrepresentable.

```tsx
type DrawerState =
  | { open: false }
  | { open: true; mode: "create" }
  | { open: true; mode: "edit" | "duplicate"; item: Item };

export function ItemsPage() {
  const [drawerState, setDrawerState] = useState<DrawerState>({ open: false });

  function handleEdit(item: Item) {
    setDrawerState({ open: true, mode: "edit", item });
  }
  // …
}
```

Use it when the overlay has 2+ modes that differ in title, submit label, initial values or mutations.
A single-purpose overlay (a confirm dialog) keeps a plain `useState`. The form side (required `mode`
prop) is in `form-creation`.

---

## Container choice

Pick by the form's size, nesting and flow, not by whether the action is create or edit:

| Container | When |
| --- | --- |
| **Dialog** | Confirmations, small auxiliary actions, small forms (a couple of fields, no nested data) |
| **Sheet** | Create/edit forms with simple to moderate fields (through `FormSheet`) |
| **Page** | Forms with many fields, nested data or steps |
| **Popover** | Anchored contextual overlays (filter panels, pickers, quick actions) |

A one-field "create plan" form is correct as a Dialog.

---

## Code style for every frontend file

These apply to `.ts` modules and hooks as much as to components.

- **`type`, never `interface`**, DTOs included. Enforced by lint
  `@typescript-eslint/consistent-type-definitions: "type"`. Why: interfaces merge silently, and `type`
  covers objects, unions, intersections and the discriminated unions the code relies on.
  The one exception is augmenting a library's types (`declare module "axios" { interface … }`), which
  only an `interface` can do: it lives in a `*.d.ts` file (`src/api/clients/axios.d.ts`), where the rule
  is off.
- **No `any`, no forced `as`.** Enforced by lint (`@typescript-eslint/no-explicit-any`) and review. Use
  generics or narrowing.
- **Comments explain why.** Enforced by review (the Verifier), since lint cannot judge content.
  - JSDoc documents what is exported: the contract.
  - `//` only for a reason: a constraint, a non-obvious consequence, a decision someone might
    "simplify" and break. Write the context ("if this changes, X breaks"), not a label.
  - A comment that narrates what the code does is replaced by a better name or an extraction.
  - No spec or requirement IDs (`CAT-15`, `UX-02 AC 5`) in comments or JSDoc. Traceability lives in test
    names: the colocated test cites the AC and breaks when behaviour changes; a comment never does.

```ts
// Wrong: narrates what, cites an ID
// Show the error toast (AUTH-07)
if (showErrorToast) toast.error(message);

// Right: explains why the condition exists
// A failed renewal already showed the session-expired message.
if (showErrorToast && !(error instanceof SessionExpiredError)) toast.error(message);
```

### Lint policy: no bypass, rules change for everyone

- Lint is green on every commit of `main`.
- `eslint-disable` comments do nothing: `linterOptions.noInlineConfig: true` makes ESLint ignore them.
- `@ts-ignore`, `@ts-expect-error` and `@ts-nocheck` are lint errors (`@typescript-eslint/ban-ts-comment`).
- If a rule is wrong, change it in `eslint.config.js` for the whole codebase, in the same commit that
  fixes every violation it creates. No per-file exception. Why: lint is a signal only without
  exceptions; before this policy it was red with 66 errors and ignored.
