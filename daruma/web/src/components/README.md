# Daruma design system

Everything the screens are built from. Storybook is the living catalog (`pnpm storybook`, port 6007): every
component below has a story, and each story runs in Chromium with axe in error mode. A component is never
styled by a screen; a screen composes components and picks a tone, a variant or a role.

## Rules

1. One primary button per screen. The rest are outline; danger only destroys.
2. The role decides the font. Pixelify Sans carries only the roles at 24 px and up; every smaller role is Nunito.
3. Colour by meaning, never by looks: classes name a use (`bg-action`, `text-ink-muted`), never a palette value.
4. Spacing comes from the scale below; an off-scale step is a lint error.
5. Text never sits on a colour it was not measured against: `tokens.test.ts` holds the contrast pairs.

## Colour tokens

Two layers in `src/index.css`. The `--pal-*` primitives are the only raw values and no component reads them.
The semantic tokens each carry one meaning and are what Tailwind exposes (`bg-action`, `text-ink`).

| Token | Meaning |
| ----- | ------- |
| `background` | the night page |
| `surface` | parchment panel |
| `surface-sunken` | meter track, disabled button |
| `foreground`, `foreground-muted` | text on the night |
| `ink`, `ink-muted` | text on parchment |
| `border` | pixel outline and raised shadow |
| `border-on-night` | outline of controls sitting on the night |
| `ring` | focus outline |
| `action`, `action-foreground` | the primary button |
| `danger`, `danger-foreground` | destroy, failure |
| `accent`, `accent-foreground` | selected, active tab, reward |
| `health` | Saúde |
| `energy` | Energia |
| `habit` | habit and attribute progress |
| `good` | goal reached, success, the good end of a scale |
| `bad` | Fadiga, Estresse |
| `sleep` | Sono on the agenda |

`muted` is the one context token: secondary text is `foreground-muted` on the page and `ink-muted` inside a
`pixel-panel`. The `secondary` and `caption` roles use it, so they read right on both surfaces.

## Type roles

Declared as data in `typography/typeScale.ts`, as `--text-<role>` tokens in `index.css`, and kept in step by
`typeScale.test.ts`. Use them through `Text` (`as`, `variant`, `numeric`) and `Heading` (`level`, `variant`).

| Role | Font | Size / line | Use |
| ---- | ---- | ----------- | --- |
| `display` | pixel | 48 / 48 | the login brand only |
| `headline` | pixel | 32 / 36 | the page title (`PageHeader`) |
| `title` | pixel | 24 / 28 | panel titles |
| `stat` | pixel | 24 / 24, tabular | hero numbers |
| `option` | Nunito 800 | 18 / 24, tabular | rating digits |
| `body` | Nunito | 16 / 24 | running text |
| `label` | Nunito 700 | 15 / 20 | field labels, row labels, buttons |
| `secondary` | Nunito | 14 / 20 | captions of rows, in the muted colour |
| `tab` | Nunito 700 | 13 / 16 | navigation tabs |
| `caption` | Nunito | 12 / 16 | anchors, axis ends, in the muted colour |

`numeric` adds tabular digits and never changes the font.

## Spacing

The 4 px Tailwind scale, steps 0, 1, 2, 3, 4 and 6 only (0, 4, 8, 12, 16 and 24 px). Roles: 4 inside an item
(`gap-1`), 12 between items (`gap-3`), 16 between blocks and the panel padding (`gap-4`, `p-4`), 24 between
panels (`gap-6`). Arbitrary values stay for safe-area math.

## The pixel unit and elevation

`--px` is 2 px: a border is one `--px`, the raised foot is two. Utilities, all built from `--px`:

- `pixel-border`: the outline.
- `pixel-raised`: the outline plus a hard foot; the control stands on the page.
- `pixel-pressed`: the foot is gone, the top edge is inset and the control sinks two `--px`; used by an active
  button and a chosen rating.
- `pixel-panel`: the parchment surface with the gold inset, `color-scheme: light` for native glyphs and the
  `muted` switch. `--panel-inset` recolours the inset (`Panel` tone).

## Icons

`icon/icons.ts` draws each icon as rects on an 8 by 8 grid: `chevron-left`, `chevron-right`, `chevron-down`,
`check`, `x`, `arrow-left`. `Icon` renders them at 16 or 24 px, in the colour of the text around, hidden from
assistive technology unless it has a `label`.

## Components

| Component | Props | Use it for |
| --------- | ----- | ---------- |
| `Button`, `LinkButton` | `variant` primary / outline / danger, `block`, `disabled` | an action, or a link that looks like one; disabled is `surface-sunken`, never opacity |
| `Panel` | `title?`, `tone` default / danger / success | every block of content; the title names the section |
| `Notice` | `tone` success / error, `title`, `detail?` | what just happened; success is a status, error an alert |
| `EmptyState` | `message`, `action?` | a place with nothing in it yet and the way to fill it |
| `LoadingState` | none | a screen waiting for data: the cat, blinking |
| `LoadFailedView` | `onRetry` | a screen whose data did not arrive |
| `Companion` | `animal`, `mood`, `scale?` | the animal in its mood; a missing sprite falls back to the normal one |
| `Meter` | `label`, `caption`, `value?`, `max?`, `tone` energy / health / habit / bad | a bar; a habit at its target turns good |
| `HabitList` | `habits` | each habit's week against its target |
| `MaturityList` | `maturity`, `canAddFocus`, `focus` | each habit's stage and what is left to the next, the foci first with Focar and Tirar foco |
| `FormField`, `SelectField`, `TimeField` | `control`, `name`, `label`, `disabled?` | text, choice and time inputs on parchment |
| `RatingField` | `max`, `anchors`, `goodEnd` min / max | a numbered scale; the good end is written green with its words |
| `YesNoField` | `label` | a two-choice question |
| `CheckToggle` | `label`, `checked`, `onChange`, `disabled?` | a 44 px square, raised off and pressed with a check on, for something done |
| `PageHeader` | `title`, `back?` | the page h1 and the way back when the screen is a child |
| `NavBar`, `activeTab` | `tabs`, `activeTo`; `activeTab(pathname)` | the fixed bottom tabs; child routes light their parent tab |
| `ActionRow` | `to`, `label`, `detail?`, `status` done / todo, `secondaryAction?` | one thing to do today; the whole row is the link |
| `Sparkline`, `trimSeries` | `label`, `points`, `format` | a stepped pixel chart with its first and last value written |
| `Icon` | `name`, `size`, `label?` | a pixel icon |
| `Text`, `Heading` | `variant`, `numeric`, `level` | all text |
