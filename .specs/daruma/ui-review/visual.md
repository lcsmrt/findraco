# Daruma UI review — Visual design and game feel lens

Scope: identity, companion, type, colour/contrast, spacing, iconography, component consistency, game-vs-form feel, motion, iPhone PWA fit. Screens referenced by screenshot file in `shots/`. Code paths are relative to `daruma/web/src`.

Headline: the design system shipped by the last review is solid and consistently applied (parchment panels, gold trim, square pixel geometry, Pixelify for titles). What keeps the app feeling like a *form app wearing a pixel skin* is that (1) the companion is a static picture that never reacts, (2) every screen is the same stack of identical parchment cards full of Nunito text, and (3) the one place where effort is logged (Registrar treino) is an endless form. Several smaller defects also break the pixel illusion (invisible outlines on the night, Unicode glyphs instead of pixel icons, the generic login).

---

## Findings

### VIS-1 — Controls placed on the night page lose their outline and foot
- Screens: `17-inicio-erro.png` (Tentar de novo), `32-treino.png` / `41-treino-apos-salvar.png` (Registrar treino), `44-semana-atual.png` (week arrows), `40-registrar-treino-pronto-full.png` (Adicionar exercício select, Salvar treino, Descartar).
- What is wrong: `buttonVariants.ts` always uses `pixel-raised`, which draws the outline and foot in `--border` (#30211f). On `--background` (#1c1626) that is a 1.14:1 contrast: the outline and the 2-px foot vanish. The result is a flat, borderless slab (see "Tentar de novo", "Descartar", the week arrows), unlike the same buttons inside a panel, which read as raised pixel buttons. The token for this case exists (`border-on-night`, gold-dim, 6.9:1) and the NavBar uses it, but no control does. The "Adicionar exercício" select on the night is the same problem (no visible border at all).
- Proposal: give controls a night context, the same way `pixel-panel` switches `--muted`: e.g. a `.on-night` scope (or the AppLayout's main) sets `--border: var(--border-on-night)` for controls outside panels; or simply never place controls on the night — wrap Tentar de novo / Registrar treino / Salvar+Descartar / week nav in a panel. Add the pair `border` × `background` to `tokens.test.ts` as a non-text (3:1) check so it cannot regress.
- Impact: high (it is on almost every screen and on the primary actions). Effort: S.

### VIS-2 — The companion never reacts: static image, no idle, no reaction to what you just did
- Screens: `18-inicio-populado.png`, `23-noite-resposta.png`, `29-checkin-resposta.png`, `43-inicio-final-full.png`.
- What is wrong: `Companion.tsx` is a plain `<img>`; the only motion in the whole app is the loading blink (`--animate-blink`). After recording the night (23) or the check-in (29), the reward is a text Notice *above* the hero, which pushes the companion down to y≈300 CSS px; the animal itself does not change, does not move, and does not acknowledge the action. "Normal" is shown as a bare Nunito label. For a game whose core loop is "do the habit, see the pet respond", this is the biggest gap in game feel.
- Proposal: (a) a 2-frame idle (breathing/blink) as a stepped CSS animation using the same `steps()` approach as `blink`, with `motion-reduce` off; (b) a one-shot reaction when the page opens with a notice (hop 2 px × 2 frames, or a sparkle/heart pixel above the head); (c) move the success notice *into* the hero as a speech bubble from the companion instead of a separate panel above it (see VIS-5). Sprites already have six moods; an idle frame per mood is 12 more small SVGs (or a single shared "blink" overlay of the eyes).
- Impact: high. Effort: M.

### VIS-3 — Registrar treino is a ~5,300 CSS px form; each set takes two rows and five outline buttons per exercise
- Screens: `35/36/39/40-registrar-treino-*-full.png`, `36-registrar-treino-meio.png`.
- What is wrong: every set repeats the two-line label "Carga (kg além da base)" / "Repetições", then a second row "Unilateral" + "Remover série". Each exercise ends with five stacked full-width outline buttons (Adicionar série, Outra máquina, Editar máquina, Trocar exercício, Remover). Visually: no hierarchy (Remover looks the same as Adicionar série), very low information density, and this is the screen used mid-workout with sweaty thumbs. The "Feita" and "Unilateral" toggles use the identical `CheckToggle` and sit stacked in the same column, so the two meanings look the same (36: gold check above, empty square below).
- Proposal: one compact row per set — `[Feita ✓] [kg] × [reps]` — with the column headers written once per exercise (table header row, `caption` role). Move Unilateral to an exercise-level toggle or a small chip, and Remover série to a small `x` icon button at the row end. Collapse the five exercise actions into one "⋯" / "Mais" disclosure, keeping "Adicionar série" visible. Done sets could tint the row (`surface-sunken` or a gold left bar) so progress through the workout reads at a glance.
- Impact: high. Effort: M.

### VIS-4 — Rating labels touch the boxes; the 0–10 effort scale breaks the 44 px tap target and overflows
- Screens: `15/26-checkin-*.png`, `20-noite-preenchida.png`, `40-registrar-treino-pronto-full.png` (Esforço).
- What is wrong: in `RatingField.tsx` the label is a `<legend>` inside a `flex flex-col gap-2` fieldset; browsers lay out the legend outside the flex flow, so `gap-2` does not apply and "Qualidade do sono", "Estresse", "Como acordou", "Esforço" sit directly on the top border of the boxes (visible in 26 and 20) — unlike every other field, which has its gap. Separately, Esforço has 11 options in one row: each box is ≈22 CSS px wide, half the 44 px target the README promises ("Every control is a 44 px touch target"), and "10" overflows its box (40).
- Proposal: render the legend as `sr-only` plus a visible `<Text>` (or wrap the content in a div and give the legend a `mb-2`). For scales over 7 options, wrap to two rows (0–5 / 6–10) or use a stepped pixel slider with a big readout in the `stat` role.
- Impact: high (check-in is daily). Effort: S.

### VIS-5 — Reward moments are a plain text box, separate from the companion
- Screens: `23-noite-resposta.png`, `29-checkin-resposta.png`.
- What is wrong: `Notice` (success) is a parchment panel with green inset and a check; it says "Energia 73 → 76", but the hero's Energia bar below just shows 76 with no change marked. The before→after delta, the single most rewarding number, is set in 14 px `secondary` grey. Nothing in the bar, the stat or the companion celebrates.
- Proposal: animate the bar fill from the old to the new value in stepped increments when the page opens with a notice (`steps()` again, one pixel column per frame), mark the gained segment in `accent` for that visit, and show "+3" in the `stat` pixel role next to the bar. Fold the notice text into a companion speech bubble (VIS-2).
- Impact: high. Effort: M.

### VIS-6 — Hero numbers use the smallest text role; the `stat` pixel role is barely used
- Screens: `18-inicio-populado.png`, `50-ficha-full.png`, `20-noite-preenchida.png` ("7 h 35").
- What is wrong: `Meter.tsx` writes the value with `variant="secondary"` (14 px, muted). On the hero, Energia/Saúde/Fadiga — the game's HP/MP — are the faintest text on the panel, while the explanatory sentence below is larger (16 px body). Ficha uses the pixel stat for "71,8" and "44,8" but inline in a Nunito sentence ("Vigor **71,8**/100 · 26 noites"), so two fonts with different x-heights and baselines share a line. The night duration "7 h 35", the most satisfying number in Noite, is a 15 px label.
- Proposal: a `Meter` option `emphasis` (or a hero variant) that writes the value in the `stat` role (24 px Pixelify, tabular) — RPG bars always show the number big. In Ficha, give each attribute a stat block: pixel number on its own line, unit and context underneath in `secondary`. In Noite, show the duration as a stat.
- Impact: medium. Effort: S.

### VIS-7 — Every screen is the same stack of identical parchment cards; nothing distinguishes the hero, lists and forms
- Screens: all; most visible in `43-inicio-final-full.png`, `50-ficha-full.png`, `56-conta-full.png`.
- What is wrong: `Panel` has one look (parchment + gold inset + foot) for the companion's home, the to-do list, conditions, a danger zone and a form. With identical weight everywhere, Início reads like a settings page. The hero panel in particular has the companion floating on empty parchment (≈60 CSS px of empty space above it in 18), with no ground, shadow or scene.
- Proposal: introduce a small set of panel *kinds* rather than tones: (1) a **scene** panel for the companion — night window / cushion / ground line drawn in pixels, companion standing on it, a 1-px drop shadow ellipse; (2) a **list** panel where rows are separated by a 1-`--px` dashed rule; (3) the existing form panel. The scene only needs one background SVG in the same rect style as the sprites.
- Impact: medium-high. Effort: M.

### VIS-8 — The Ficha sparklines render as one or two solid blocks
- Screens: `50-ficha-full.png` (Vigor, Força, Resistência).
- What is wrong: `Sparkline.tsx` stretches `points.length` columns across the full width (`preserveAspectRatio="none"`). With two points (nov, dez) the chart is two 160-px-wide rectangles; when both values are equal (VO2max 44,5 → 44,5), `heights()` sets the floor to `low - 1` so both columns are full height and the chart is a solid blue slab that says nothing. Three of four attribute panels end in a large blue block, which reads as a rendering bug.
- Proposal: fixed column width (e.g. 8–12 px per period, right-aligned, max N periods), a 1-px baseline, the last column in `accent`; below 3 points show only the "a → b" line; for a flat series draw a single-pixel line at mid-height instead of full columns.
- Impact: medium. Effort: S.

### VIS-9 — Unicode glyphs instead of the pixel icon set (Semana grid, arrows)
- Screens: `44/45/46/47/48-semana-*.png`.
- What is wrong: `features/week/utils/weekGrid.ts` writes "✓", "✗", "–" as text. They render in Nunito's thin vector strokes, next to the chunky pixel chevrons on the same row and the pixel `check` icon used for the same meaning on Início (`ActionRow`). Same meaning, two looks. Also the grid's ✓ is ink-muted while Início's check is `text-good`.
- Proposal: render the cells with `Icon` (`check`, `x`), add a `dash`/`dot` pixel icon, colour done in `good`, missed in `bad`, planned routine letter in a small `accent` pixel chip. The grid then reads as a quest log.
- Impact: medium. Effort: S.

### VIS-10 — Login and sign-out are a generic white web page
- Screens: `02-login-conta.png`, `03-login-conta-erro.png`, `58-conta-trocar-senha.png`, `60-apos-sair.png`, `61-conta-apagado.png`.
- What is wrong: the first and last screen of the app is the shared account service's light, rounded, system-font page (black button, blue links). It breaks the identity completely and also flashes white on a dark-theme PWA. The `display` type role ("the login brand only") is now unused.
- Proposal: the account service already knows `client_id=daruma`; let it take a per-client theme (background, surface, font, button style, a brand image). Minimum: dark background `#1c1626`, the Daruma name in Pixelify, the companion sprite above the card. If the account service cannot be themed, at least a Daruma-branded interstitial ("Abrindo o Daruma…") before the redirect.
- Impact: medium. Effort: M (lives in the account service).

### VIS-11 — The loading state always shows the cat, dimmed to a muddy brown
- Screens: `01-sessao-carregando.png`, `16-inicio-carregando.png`.
- What is wrong: `LoadingState.tsx` hard-codes `animal="cat"` and the blink drops opacity to 0.4 over the night background, so the cat turns brown-grey (16). A dog owner sees a cat on every load, then their dog — the companion seems to swap.
- Proposal: cache the chosen animal locally (it is a per-device convenience; try/catch) and use it in LoadingState; fall back to a neutral pixel element (a lantern / moon / Daruma doll) when unknown. Replace the opacity blink with a 2-frame sprite (eyes closed/open or a hop), which keeps colours true.
- Impact: medium. Effort: S.

### VIS-12 — Ficha shows the companion in mood "normal" and without a name or stats beside it
- Screens: `50-ficha.png`, `51-ficha-gato.png`.
- What is wrong: `SheetView.tsx` passes `mood="normal"` regardless of the real mood; the character sheet's portrait is an empty parchment box with the sprite centred and nothing else. A character sheet in a game puts portrait + level/title + attributes together.
- Proposal: show the current mood, and lay out the portrait at the left with the four attributes (Vigor/Força/Resistência/Sabedoria) as compact stat rows to its right; the detail panels follow below.
- Impact: medium. Effort: S.

### VIS-13 — Underlined text links are the odd affordance in a pixel UI and create uneven spacing in "Hoje"
- Screens: `43-inicio-final-full.png`, `24-inicio-apos-noite.png`, `18-inicio-populado.png` (Registrar treino), `20-noite-preenchida.png` (outra noite).
- What is wrong: `ActionRow`'s `secondaryAction` is an underlined `secondary` text with `min-h-11`; with the row's own `min-h-11` and the panel `gap-3`, "Corrigir" floats ~20 CSS px below its row and ~30 px above the next, so proximity grouping is weak, and three rows in a row with "Corrigir" make the Hoje panel look like a web form with link-rows. "outra noite" in Noite has the same look and a large empty band around it.
- Proposal: a small pixel "ghost" button variant (no fill, 1-`--px` dashed outline, `label` role, 44 px tall but visually compact) for secondary in-row actions, aligned right on the same row as the label where space allows; or make the whole done row lead to the correction and drop the second link.
- Impact: medium. Effort: S.

### VIS-14 — Long lists are walls of Nunito text (Recordes, Rotinas, Força, Condições)
- Screens: `50-ficha-full.png` (Recordes 18 lines, Força 6 two-line items), `32-treino.png` (Rotinas), `43-inicio-final-full.png` (Condições).
- What is wrong: items are sentences ("Puxada frontal (Smart Fit Paulista): 62,5 kg × 11 · 09/12") wrapped arbitrarily, no columns, no separators, no icon. The numbers — the thing a player scans — are not aligned and not emphasised. The gym name repeats on most record lines.
- Proposal: a `StatRow` component: name on the left (label), value on the right (`numeric`, bold), meta underneath (caption); gym name as a group header instead of repeated. For Força, put the tier as a small pixel badge (Novato/Iniciante/Intermediário with a colour per tier). For Rotinas, a letter badge (A/B/C in a gold pixel square) per routine.
- Impact: medium. Effort: S–M.

### VIS-15 — Tiers and achievements have no visual weight
- Screens: `50-ficha-full.png` ("Bom · próximo: Ótimo", "Novato"), `43-inicio-final-full.png` (Conquistas), `44-semana-atual-full.png` ("semana boa · folga ganha").
- What is wrong: tiers, records and earned folgas — the RPG rewards — are written in the same body/caption text as everything else. "Conquistas" is two plain sentences. The orgulhoso sprite has a star (43), which is the only visual reward in the app.
- Proposal: pixel badges/medals (8×8 or 16×16 rect icons, same grid as `icons.ts`) for tier, record (trophy), folga (shield/moon). Conquistas as a row of medals with the label underneath.
- Impact: medium. Effort: M (a few icons + a Badge component).

### VIS-16 — Tab bar is text-only and the active tab is a heavy gold block
- Screens: every screen; e.g. `18-inicio-populado.png`, `36-registrar-treino-meio.png` (Ficha active on Registrar treino).
- What is wrong: `NavBar.tsx` renders four 13 px text labels; the active one is a full `bg-accent` rectangle with square edges against the 2-px gold rule, which is the heaviest element on the screen bottom and visually competes with the primary action. No icons, so there is nothing game-like in the most-seen component. Treino lighting "Ficha" is logical but, without icons, unclear.
- Proposal: 16/24 px pixel icons above the labels (house, scroll/character sheet, calendar, gear) drawn in the `icons.ts` grid; active state = icon and label in `accent` with a 2-px top marker, background stays night. Keep `min-h-12`.
- Impact: medium. Effort: S–M.

### VIS-17 — Feita check icon sits low and left in its box
- Screens: `36-registrar-treino-meio.png`, `40-registrar-treino-pronto-full.png`.
- What is wrong: the `check` icon in `icons.ts` occupies rows 2–6 and columns 0–7 with the stem low-left; in the 44 px `CheckToggle` it renders visibly off-centre (bottom-left), which in pixel art reads as a mistake.
- Proposal: re-centre the check rects on the 8×8 grid (shift up one row) or centre by bounding box in `Icon`.
- Impact: low. Effort: S.

### VIS-18 — Pressed rating and companion picker shift layout and differ in height from neighbours
- Screens: `20-noite-preenchida.png` (4 chosen), `40-registrar-treino-pronto-full.png` (8 chosen), `50-ficha.png` (Cachorro).
- What is wrong: `pixel-pressed` translates the element 2 `--px` down and replaces the foot with an inset; the unchosen neighbours have no foot (`pixel-border` only in `RatingField`), so the chosen one is *lower* than its peers instead of looking pushed into the same plane, and its bottom pokes below the row's baseline. In the companion picker the pressed "Cachorro" sits lower than "Gato", which is raised — fine for buttons, but there the raised one reads as the chosen one.
- Proposal: in RatingField give unchosen options `pixel-raised` (so all stand on a foot) and chosen `pixel-pressed`; the row then reads as a physical keypad. For the picker, show the animal sprite in each option (small, scale 1–2) with the chosen one in accent and pressed.
- Impact: low-medium. Effort: S.

### VIS-19 — Panel titles in Pixelify are fine, but long exercise names as titles get very wide and heavy
- Screens: `36-registrar-treino-meio-full.png` ("Desenvolvimento com barra"), `44-semana-atual-full.png` ("Semana passada (30/11)").
- What is wrong: 24 px Pixelify with wide letterforms nearly fills the 326 px panel; on longer exercise names (Supino inclinado com halteres) it will wrap and dominate the form. Parentheses and digits in Pixelify ("(30/11)") look rough.
- Proposal: exercise headers inside the workout use the `label`/`option` role (Nunito 800, 18 px) with a pixel letter badge, keeping Pixelify for page and section titles; keep dates out of pixel titles (put them in a caption below).
- Impact: low. Effort: S.

### VIS-20 — iPhone standalone status bar style is not declared
- Screens: n/a (device behaviour); `index.html`.
- What is wrong: `index.html` sets `apple-mobile-web-app-capable` and `theme-color` but no `apple-mobile-web-app-status-bar-style`. In standalone mode iOS may then draw the default light status bar strip above a dark app. `AppLayout` already pads with `env(safe-area-inset-top)`, so `black-translucent` would be safe.
- Proposal: add `<meta name="apple-mobile-web-app-status-bar-style" content="black-translucent">` and verify on the device that the header clears the Dynamic Island.
- Impact: low-medium (to verify on device). Effort: S.

### VIS-21 — The success colour on parchment is at the edge and used for small text
- Screens: `26-checkin-vazio.png` (anchors "muito bem", "nenhum" in green), `44-semana-atual-full.png`.
- What is wrong: `good` (#356c10) on `surface` (#f1e1bf) is 4.9:1 — it passes AA for text, but it is used at 12 px `caption` for the anchors, where it looks thin and similar to `ink-muted` at a glance. Red/green for good/bad ends also relies on hue only in the bars (Fadiga plum vs habit blue is fine).
- Proposal: anchors that carry meaning in colour also get a pixel glyph (small `check` or heart) or go to `label` weight; keep `good` for fills and icons.
- Impact: low. Effort: S.

### VIS-22 — The error and empty states are text-only on the night
- Screens: `05-sessao-erro.png`, `17-inicio-erro.png`, `09-treino-novo.png`.
- What is wrong: the failure view is a red notice + button floating at the top of an empty night page; the empty state is a sentence. These are the moments a companion could carry (a sleepy/confused pet), and the empty black below makes the page feel broken.
- Proposal: reuse the companion (mood cansado/estressado) centred above the message in LoadFailedView and EmptyState; with VIS-1 the retry button gets its outline back.
- Impact: low-medium. Effort: S.

---

## What works (keep these)

- **The token architecture**: `--pal-*` primitives vs semantic tokens, the `muted` context switch inside `pixel-panel`, contrast pairs tested in `tokens.test.ts`. Easy to extend for VIS-1 and VIS-7.
- **The `--px` pixel unit and the raised/pressed/panel utilities**: square corners everywhere (`--radius-*: 0`), notched box-shadow borders, hard foot. The buttons inside panels genuinely feel like pixel buttons.
- **Palette**: night page + parchment + gold trim + ember primary is warm, cohesive and on-brief for "cozy fantasy at bedtime". Meter colours by meaning (energy copper, health moss, bad plum, habit blue, goal green) read well (`44-semana-atual-full.png`: green when a habit hits target).
- **The sprites**: clean, readable at 160 px, consistent outline and palette between cat and dog, six moods, `image-rendering: pixelated`, integer scale. The orgulhoso star (43) shows how little it takes to make the pet feel rewarding.
- **Type split**: Pixelify only at 24 px+, Nunito for everything readable, synthetic bold off. Legible and still characterful.
- **Pixel icon set on an 8×8 grid** and the stepped (`steps()`) blink — the right motion language; extend it rather than introducing tweens.
- **Tap targets** (`min-h-11` on controls, `min-h-12` tabs) and the safe-area padding in `AppLayout`/`NavBar`; disabled = sunken fill instead of opacity (`57-conta-apagar-confirmado.png`).
- **Danger panel tone** (red inset) in Conta is clear without being loud.

## Bigger opportunities (to feel noticeably more like a cozy game)

1. **A living companion scene on Início** — a pixel "room" backdrop (window with night sky, cushion, lamp) behind the sprite, 2-frame idle per mood, a reaction animation and a speech bubble carrying the result of the last action (merges VIS-2, VIS-5, VIS-7). Cost: M — one backdrop SVG, 6–12 idle frames or an eye-blink overlay, a SpeechBubble component, a small animation state; all CSS `steps()`, no library.
2. **Ficha as a real character sheet** — portrait + title/level, four attributes as pixel stat blocks with tier badges, records as a trophy shelf, Conquistas as medals (VIS-6, VIS-12, VIS-14, VIS-15). Cost: M — Badge + StatRow components and ~6 new 8×8/16×16 icons.
3. **Workout as a quest card** — compact set rows that light up gold as each set is ticked, a progress strip "3/15 séries" at the top, and a small celebration (companion flex, +XP-style "Força +0,1" stat pop) on save (VIS-3). Cost: M–L — mostly layout of the existing form plus one completion screen.
4. **Pixel iconography everywhere** — tab icons, week-grid glyphs, badges, a lantern/moon for night, a dumbbell for treino, a book for leitura, used in Hoje rows, Semana columns and nav (VIS-9, VIS-16). Cost: S–M — ~10 icons on the existing 8×8 grid; zero new dependencies.
5. **Themed sign-in** — Daruma's night/parchment look on the account pages for `client_id=daruma`, with the companion greeting at login and waving at sign-out (VIS-10). Cost: M, in the account service.
