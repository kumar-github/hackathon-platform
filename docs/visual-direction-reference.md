# Admin Visual Direction — Reference

This doc is about the visual-styling exploration for the Admin UI — color, type, card/shadow treatment, component
styling. It does NOT cover flow or data model — those are in `architecture-proposal.md` and
`hackathon-mocks-and-decisions.md`.

The live, multi-board Design-canvas artifact these decisions were worked out in is a claude.ai Project artifact (not
carried into this export — only the settled recipe and current markup travel; see `visual-direction-source-snapshot.md`
in this same docs folder for the actual current HTML/CSS). The retired boards (an earlier deep-violet alternate
identity, and a frozen GUVI/HCL pixel-match reference board) and the rejected typography candidates are intentionally
NOT included here — they were superseded trial-and-error, not part of the settled direction.

## Typography — Manrope for headings, Inter for everything else (2026-12-25)

Five candidates were compared against the brief "non invasive, non distractive, soft, non overwhelming, readable, clear,
simple and best": A Inter alone, B Manrope headings + Inter body, C Public Sans alone, D IBM Plex Sans alone, E
system-ui native stack. E was rejected outright; A–D were close enough that a recommendation was requested rather than a
pick made directly. **B won** — the only candidate that actually delivers "soft" (Manrope's rounded terminals, applied
only at heading size where the character registers) without touching anything small, so body/labels/table text/captions
all stay exactly as they were.

**Standing rule:** any H1/H2/H3-level heading (page titles, and section/card titles once a screen has them as distinct
elements, not just bold list/row text) uses Manrope (weights 700/800, loaded via Google Fonts alongside Inter); body,
labels, table/list text, captions, and buttons stay Inter.

## Current state: 3 boards

| Board | File                             | Role                                                                                                                                          |
|-------|----------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------|
| 00    | `HackathonsList.dc.html`         | **Hackathons list / home screen** — same indigo identity and nav shell as board 01, with a "+ New Hackathon" entry point.                     |
| 01    | `HybridBaseline.dc.html`         | **Create Hackathon (wizard step 1)** — the original go-forward design. All wizard-visual work happens here.                                   |
| 02    | `Settings-SkillClusters.dc.html` | **Skill Clusters (Reference Data)** — first of the 6 Reference Data screens, same recipe + nav shell, "Skill Clusters" active in the sidebar. |

See `visual-direction-source-snapshot.md` for the exact current HTML/CSS of all three boards.

## The "Hybrid" recipe (what all three boards implement)

- **Flat, bordered card — no box-shadow.** `border:1px solid`, ~12px radius, sectioned interior with `border-bottom`/
  `border-top` divider lines between fields, rather than one padded block.
- **Stepper "A"**: custom inline-SVG icon per step (flag/map-pin/users/clipboard-check/list-check/file-text) inside a
  circular badge, with a small numbered corner-badge pill (bottom-right) — active step solid-filled with a contrasting
  badge, inactive steps white/bordered with a neutral badge. **Connector line is dotted and progress-aware**: a
  `radial-gradient`-repeated dot pattern, not a flat solid line — the stretch between two already-completed steps
  renders in the accent color (`.hb-line-done`), the stretch ahead of the current step renders in a faint neutral dot
  (`.hb-line-ahead`). No gradient fill and no arrowhead/animation on the line itself.
- **Colored-ring segmented control** (Type, Visibility toggles): the selected option gets accent-colored text + a thin
  accent-colored ring (`box-shadow: 0 0 0 1px rgba(accent,.16)`), not a plain neutral/white highlight.
- **Flat (non-gradient) buttons everywhere** — no glossy/gradient CTA anywhere in the final direction.
- **Tint-scale accent system** — a light tint of the board's accent (computed by mixing the accent ~14% into white;
  indigo → `#E6E5FB`) used for a small status chip, not just one flat accent color everywhere. Chip text uses the raw
  accent color directly (contrast-checked: ≥5:1 against its own tint, passes WCAG AA for small text).
- **Status chip component** — a small pill (pale tint bg + accent text), shown next to the breadcrumb (e.g. "Draft").
  Reusable pattern for hackathon/candidate/panel status elsewhere in the app.
- **Sticky, translucent header** — `position:sticky;top:0`, `background:rgba(255,255,255,.95)`,
  `backdrop-filter:blur(6px)`.
- **Slightly tightened geometry** vs. a looser baseline — card radius, button/field/segment radii and paddings nudged
  down one notch, deliberately not matched to a denser reference's full compactness — a middle point between airy and
  dense.
- **Global Admin navigation shell**: a 248px-wide persistent left sidebar (brand header, "Hackathons" as the active home
  item, a "Reference Data" section with 6 items: Skill Clusters, Venues, Panel Directory, Stage Types, Rubric Templates,
  Problem Statement Library). Active/hover states: active item gets a left accent bar + a faint accent-tinted
  background + bold label; hover (non-active) gets a neutral gray tint only, never the accent color. Two of the six
  Reference Data items (Rubric Templates, Problem Statement Library) carry a small (11px) clone/duplicate glyph badge on
  their icon, cueing the clone-then-edit template-library pattern vs. the other four's flat pick-from-a-list pattern. No
  collapse-to-icon-rail. Width ~248px, no responsive/mobile variant (internal desktop admin tool). Icons: one
  thin-stroke line icon per item (1.8px stroke).
- **Content wrapper anchors left** (`margin:0`, not `margin:0 auto`) — every screen anchors to the sidebar at a fixed
  offset regardless of window width or its own max-width; `margin:0 auto` was tried first and discarded because it
  produced inconsistent-looking gaps across screens with different max-width values at real (non-ultrawide) window
  widths.
- Outer page wrapper uses `min-height:100vh` (not a hardcoded pixel height) plus `html,body{height:100%}`, so the
  background and sidebar genuinely fill whatever height the page is given.
- A placeholder reference-data glyph (stacked-layers icon, no new color — reuses the existing neutral stroke) marks
  reference-data screens/links app-wide; explicitly a placeholder, to be replaced with something more considered later.

## Real-build conventions — these supersede the mocks wherever they differ (2026-12-26)

The first real screen (Skill Clusters) was built and reviewed in the running app. Several measurements and patterns
changed from the mocks/snapshot once seen at real size. **Every later screen follows the values below, not the numbers
in `visual-direction-source-snapshot.md`** (which stays as the original reference markup). The implementation lives in
`page.css`, `tokens.css` and `base/ui/PageHeader`.

### Page frame

| Thing                     | Mocks / snapshot     | Real build                                | Why                                                                                                                                                                               |
|---------------------------|----------------------|-------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Page padding (`.hb-page`) | 40px 40px 56px       | **24px 32px 56px** (top / sides / bottom) | The sticky top bar already separates the page from the top edge; 40px on top of it read as a gap. 32px sides pair better with 24px on top and keep the page close to the sidebar. |
| Max content width         | 980px (per screen)   | 1040px, same on every screen              | One width, set once in `.hb-page`, instead of per-screen values.                                                                                                                  |
| Page title (H1)           | Manrope 26px / 700   | Manrope **28px** / 700                    | Reads better as the only large element on a page without a description.                                                                                                           |
| Gap between stacked cards | ~22px                | 22px (`.hb-card` margin-bottom)           | unchanged                                                                                                                                                                         |
| Header → first card       | ~36px (title + 28px) | **24px**                                  | The gap was sized for a title plus a description; without a description it was too large.                                                                                         |

### Page header (`PageHeader`)

Anatomy, top to bottom: optional **eyebrow**, **title** (H1, Manrope 28/700) with an optional **glyph** beside it,
optional **description**. An action button, when present, sits on the right.

- **Eyebrow:** 11px, weight 700, uppercase, 0.05em tracking, `--hb-text-muted`, 6px above the title. Names the section
  the page belongs to — every Reference Data screen uses "Reference Data".
- **Glyph:** 16px, `--hb-text-muted`, 9px right of the title text, vertically centered. Reference Data screens use the
  stacked-layers glyph `icons/reference-data.svg` (the mock's placeholder reference-data glyph, now a real file).
- **Description is optional and off by default.** The mock's long explanatory paragraph under the title was dropped on
  Skill Clusters — the screen explains itself and the paragraph added noise. Add one only when something genuinely
  non-obvious needs saying. When present: 14.5px, `--hb-text-secondary`, max 480px, 8px below the title.
- **Spacing:** title block → first card is 24px (`.hb-page-header` margin-bottom). The title's own 8px bottom margin
  only
  applies when a description follows it (`h1:last-child` has none).
- **API:** `new PageHeader("Skill Clusters").eyebrow("Reference Data").icon("icons/reference-data.svg")`. The
  `(title, description)` and `(title, description, action)` constructors still exist for screens that need them.

### Cards, grids and tables

- A list is a Vaadin `Grid` inside a `.hb-card` (flat, 1px `--hb-border`, 12px radius, 8px 14px padding) — not the
  mock's hand-built `.hb-table`.
- **Aura paints a `Grid` with its own surface**, which shows as a grey tint inside a white card. `::part(cell)`
  background overrides do **not** fix it. Set the three documented properties on `.hb-card vaadin-grid`:
  `--vaadin-grid-background`, `--vaadin-grid-row-background-color`, `--vaadin-grid-cell-background-color`, all
  `transparent`.
- Row actions are tertiary `Button`s ("Rename" where the only editable thing is the name, "Edit" where there are more
  fields; "Remove" with the error variant), not the mock's link-buttons.

### Quick-add row (inline "add one" form above a list)

Used by the reference-data screens. A `.hb-card.hb-quick-add` with a labelled text field and a primary button.

- Card padding is 16px 20px 12px (a notch less vertically than at the sides; the label line adds its own air above the
  text).
- **The button is top-aligned**, offset by the label height (`.hb-quick-add-button`, `margin-top: 24px`) so it lines up
  with the input. Do not bottom-align it: an inline error under the field grows the field and pushes a bottom-aligned
  button down.
- **The field reserves the error's room while valid** (the `hb-reserve-error` class, `base.css`: `margin-bottom: 23px`
  while not `[invalid]` — the error line's 16px glyph + 4px gap + 3px extra), so
  showing or hiding the error never moves the card or anything below it. The button's 24px offset is the label height —
  change
  it if the label font changes; the 23px reserve must equal the error message's height (see below).
- **Error glyph alignment (global, in `base.css`):** Aura sizes the warning glyph as `1lh` and aligns it to the top of
  the
  message line, against the field, with the text baseline below the glyph's bottom edge. The rule on every field's
  `::part(error-message)` fixes the glyph at 16px, sets `align-items: flex-end` and a 13px `line-height` so the text
  baseline meets the glyph's bottom line, and adds 3px of top margin so the glyph sits slightly below the field. It
  applies to fields in dialogs and any future form automatically. The message is 23px tall (16px glyph + 4px field gap +
  3px). To stop an error from resizing its container, add the `hb-reserve-error` class to the field: the quick-add
  field and the fields in dialogs (e.g. the rename dialog) use it. Fields in a layout that may grow don't need it.
- **Confirm dialogs:** `base.css` zeroes `--vaadin-focus-ring-width` on a `ConfirmDialog`'s confirm button. Vaadin
  focuses it
  on open and shows the ring even after a mouse click, which looks wrong on the red button. Cancel and all other buttons
  keep their keyboard focus ring.
- **Row action buttons:** give Rename/Edit/Remove-style tertiary buttons in a grid row the `hb-row-action` class
  (`base.css` zeroes
  `--vaadin-focus-ring-width`), so closing their dialog with Escape doesn't leave a ring on the row. Also give the
  actions column
  `setPartNameGenerator(row -> "row-actions")`: `base.css` hides the grid cell's focus box for that part, so Escape
  doesn't draw
  one box around both buttons. Data cells keep the grid's cell focus ring.
- **Notifications:** show them with `Toast.success(message)` (`base/ui`): top right, 5 s, `SUCCESS` variant and a
  check-circle glyph
  in green before the message. `tokens.css`
  sets `--aura-notification-color-scheme: dark`, so every notification is a dark card that stands out against the light
  UI.
- Enter in the field submits, same as the button.

### Accent color

Aura's accent is mapped to the project's indigo in `tokens.css` (`--aura-accent-color-light/-dark: var(--hb-accent)`).
Without it, primary buttons, tertiary button text and focus rings render in Aura's default blue instead of the Hybrid
indigo. Use Aura's theme-neutral button variants (`PRIMARY`, `TERTIARY`, `ERROR`), not the `LUMO_*`/`AURA_*` ones.

### Copy and validation messages

- Names say exactly what they act on: field "New skill cluster name", button "Add skill cluster" — not "Add" or "Add
  cluster". Field labels use sentence case.
- Validation is **inline under the field**, one line, and tells the user what to enter with a real example from the
  org's own data: `Enter a name, e.g. Java + Spring Boot + REST`. Duplicates: `A skill cluster named "X" already
  exists`. Keep messages short enough not to wrap in the field's width.
- Toasts are for confirmations, not corrections. An alternative considered and not adopted: disable the add button until
  the field has text, and keep the inline message only for duplicates.

### Left out of the mock on purpose (Skill Clusters)

- The three trailing callouts ("Open questions", "Data model surfaced here", "Reached from the wizard") are design
  commentary, not product UI. The open questions are carried in `hackathon-mocks-and-decisions.md` instead.
- The "Used by" column and the "unused" chips are deferred until the referencing tables exist (squads, panel members,
  rubrics, problem statements). Until then remove always succeeds; once references exist, removal must be blocked or
  re-pointed (still an open question).
- The "Manage skill clusters →" drawer on the wizard steps is built with those wizard screens.

## Base theme guidance (for the real Vaadin build)

**Base theme: Aura, not Lumo.** Vaadin now points new projects at Aura as its current base theme. This is a pure
substitution with no risk to the Hybrid visual direction: both themes work by setting CSS custom properties on `html`
(`--aura-*` or `--lumo-*`), which components read to paint their defaults, while the Hybrid recipe overrides at the
raw-CSS/`::part()` level (hex values, flat borders, no shadow) rather than by setting either theme's variables — so it
sits on top of whichever base theme is loaded, unaffected by the choice. Aura's flatter, less-rounded default geometry
is if anything a closer starting point for Hybrid's flat/bordered look than Lumo's softer defaults. Standing rule: never
mix `--aura-*` and `--lumo-*` custom properties in the same stylesheet.

The real nav shell is a single `@Layout`-annotated `AppLayout` subclass (`MainLayout`), not per-view duplicated markup —
`@Layout` makes one `MainLayout` the automatic parent of every `@Route` view; the sidebar becomes a `SideNav`/
`SideNavItem` tree (Vaadin's own equivalent of the mockups' `.hb-navitem` list, with built-in active-route highlighting)
placed via `addToDrawer(...)`, and the sticky top bar's content goes via `addToNavbar(...)`. Two items the mockups don't
cover: (1) the clone-glyph badge on Rubric Templates/Problem Statement Library icons isn't a `SideNavItem` built-in —
needs a small custom icon component slotted in; (2) `AppLayout`'s default responsive drawer-collapse is left in place
unless told otherwise.

## Scope note

**Create Hackathon (step 1)**, the **Hackathons list/home screen**, and the first Reference Data screen (**Skill
Clusters**) have been explored visually; Skill Clusters is now also built in the real app, and its measurements are in
"Real-build conventions" above. The other 5 wizard steps and the remaining 5 reference-data/template-library
screens (Venues, Panel Directory, Stage Types, Rubric Templates, Problem Statement Library — all already built
functionally in the working prototype) have **not** been restyled with this Hybrid recipe yet — that work continues in
the real Vaadin build now, using this recipe as the spec.
