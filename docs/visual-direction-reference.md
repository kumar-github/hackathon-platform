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
elements, not just bold list/row text) uses Manrope (weights 700/800); body,
labels, table/list text, captions, and buttons stay Inter.

**Fonts are self-hosted (real build).** Inter and Manrope ship as woff2 files under `META-INF/resources/fonts/`
(latin and latin-ext subsets, SIL OFL licences alongside), declared in `fonts.css`. The app makes no request to Google
Fonts or any other external host — keep it that way (a screen must not add a CDN font, icon or script). The two Latin
files are preloaded from `AppShellConfig` so they start downloading with `styles.css` instead of after the `@import`
chain. Aura's own default font (Instrument Sans) is never fetched, because `--aura-font-family` is set to Inter in
`tokens.css`. The H1 and the sidebar brand use Manrope **800** (decision log entry #43).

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
  `backdrop-filter:blur(6px)`. *(Mock only. The real build uses a plain `--hb-surface` top bar with no blur: in
  `AppLayout` nothing scrolls under the navbar, so the blur had nothing to blur.)*
- **Slightly tightened geometry** vs. a looser baseline — card radius, button/field/segment radii and paddings nudged
  down one notch, deliberately not matched to a denser reference's full compactness — a middle point between airy and
  dense.
- **Global Admin navigation shell**: a 248px-wide persistent left sidebar (brand header, "Hackathons" as the active home
  item, a "Reference Data" section with 6 items: Skill Clusters, Venues, Panel Directory, Stage Types, Rubric Templates,
  Problem Statement Library). Active/hover states: active item gets a left accent bar + a faint accent-tinted
  background + bold label; hover (non-active) gets a neutral gray tint only, never the accent color. Two of the six
  Reference Data items (Rubric Templates, Problem Statement Library) carry a small (11px) clone/duplicate glyph badge on
  their icon, cueing the clone-then-edit template-library pattern vs. the other four's flat pick-from-a-list pattern. No
  collapse-to-icon-rail. Width ~248px. *(Mock had no responsive variant; the real build keeps `AppLayout`'s overlay
  drawer with a hamburger on narrow viewports and adds the ≤600px rules in "Responsive behaviour" below.)* Icons: one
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
| Page title (H1)           | Manrope 26px / 700   | Manrope **28px** / **800**                | Reads better as the only large element on a page without a description. 800 per decision log entry #43; 24px at ≤600px.                                                           |
| Gap between stacked cards | ~22px                | 22px (`.hb-card` margin-bottom)           | unchanged                                                                                                                                                                         |
| Header → first card       | ~36px (title + 28px) | **24px**                                  | The gap was sized for a title plus a description; without a description it was too large.                                                                                         |

### Page header (`PageHeader`)

Anatomy, top to bottom: optional **eyebrow**, **title** (H1, Manrope 28/800), optional **description**.
An action button, when present, sits on the right. There is no glyph by default.

- **Eyebrow:** 12px (`--aura-font-size-xs`), weight 700, uppercase, 0.05em tracking, `--hb-text-muted`, 6px above the
  title. Names the section
  the page belongs to — every Reference Data screen uses "Reference Data".
- **No title glyph by default (2026-12-31).** The mock's stacked-layers glyph beside the title was dropped: it repeated
  the eyebrow ("Reference Data") on every page and carried no information of its own. `PageHeader.icon(...)` still
  exists (16px, `--hb-text-muted`, 9px right of the title) for a page where a glyph tells the user something the
  eyebrow doesn't; `icons/reference-data.svg` is kept for that.
- **Description is optional and off by default.** The mock's long explanatory paragraph under the title was dropped on
  Skill Clusters — the screen explains itself and the paragraph added noise. Add one only when something genuinely
  non-obvious needs saying. When present: `--aura-font-size-m`, `--hb-text-secondary`, max 60ch, 8px below the title.
- **Spacing:** title block → first card is 24px (`.hb-page-header` margin-bottom). The title's own 8px bottom margin
  only
  applies when a description follows it (`h1:last-child` has none).
- **API:** `new PageHeader("Skill Clusters").eyebrow("Reference Data")`. The
  `(title, description)` and `(title, description, action)` constructors still exist for screens that need them.

### Cards, grids and tables

- A list is a Vaadin `Grid` inside a `.hb-card` (flat, 1px `--hb-border`, 12px radius, 8px 14px padding) — not the
  mock's hand-built `.hb-table`.
- **Aura paints a `Grid` with its own surface**, which shows as a grey tint inside a white card. `::part(cell)`
  background overrides do **not** fix it. Set the three documented properties on `.hb-card vaadin-grid`:
  `--vaadin-grid-background`, `--vaadin-grid-row-background-color`, `--vaadin-grid-cell-background-color`, all
  `transparent`.
- **Row actions are icon-only tertiary `Button`s (changed 2027-01-01; the text buttons were too loud and repeated on
  every row).** A pencil (`icons/pencil.svg`) for Rename/Edit and a trash can (`icons/trash.svg`) for Remove (error
  variant), built by `rowAction(...)` in `SkillClustersView`. The words move to the tooltip (`setTooltipText`: "Rename"
  where
  the only editable thing is the name, "Edit" where there are more fields, "Remove") and to the aria-label, which also
  names the row (`setAriaLabel("Rename " + row.name())`), since every row has the same icons. The tooltip opens above
  the
  icon (`.withPosition(Tooltip.TooltipPosition.TOP)`). Colours are unchanged from
  the text buttons (Rename accent, Remove red), always visible. On hover the button gets a soft 10% tint of its own
  colour (`.hb-row-icon:hover` at the end of `page.css`, background only, so size, spacing and alignment don't change);
  Aura's own tertiary hover tint is about 3%, invisible on a bare icon. A muted-at-rest / colour-on-hover variant was
  considered and not adopted. The actions column's header is a visually hidden "Actions" (`.hb-visually-hidden`), not an
  empty string.
- Use `GridVariant.WRAP_CELL_CONTENT` so long names wrap instead of truncating with "…" on a phone, and
  `setEmptyStateText(...)` so an empty list says what to do instead of showing a blank card.

### Quick-add row (inline "add one" form above a list)

Used by the reference-data screens. A `.hb-card.hb-quick-add` with a labelled text field and a primary button.

- Card padding is 16px 20px 12px (a notch less vertically than at the sides; the label line adds its own air above the
  text); 12px 12px 8px at ≤600px.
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
- **Confirmation copy.** Name the item in typographic quotes (“…”, never straight `"`) and say when an action can't be
  undone: ““Java + SQL” will be removed from the taxonomy. This can’t be undone.” Write the characters as `\u201C`/
  `\u201D`/`\u2019`
  escapes in Java source.
- **Focus rings are never suppressed.** An earlier version zeroed `--vaadin-focus-ring-width` on the confirm button,
  on `hb-row-action` buttons and on the grid's action cell to hide the ring Vaadin restores after a dialog closes. That
  also hid the ring from keyboard users (WCAG 2.4.7), including on the destructive default button, so those rules are
  gone. Do not add them back. Known limit: `ConfirmDialog` focuses its confirm button on open whatever the server asks
  (`setAutofocus` and a server-side `focus()` on a custom Cancel button were both tried and lose), so Enter on a remove
  confirmation removes. **Decided (2026-12-31): keep `ConfirmDialog` for every confirmation.** Swapping in a hand-built
  `Dialog` would drift from the component's look and from Vaadin's convention, and would have to be re-matched for each
  future confirmation. The residual risk is small: the dialog opens only after a deliberate click on Remove, and the
  focus ring now shows where Enter lands. If safer deletes are wanted later, add an "Undo" action to the removal toast
  rather than replacing the dialog.
- **Solid (primary) buttons get a light focus ring, in their own colour** (started on the destructive confirm button
  2027-01-02, made the default for every primary button the same day). Vaadin draws the focus ring on any programmatic
  focus (its focus mixin sets `focus-ring` unless `focusVisible: false` is passed, which Java can't do), and
  `ConfirmDialog` focuses its confirm button as soon as it opens, so the ring shows even after a mouse click. Aura's
  default 2px ring around a solid fill looked like a heavy block (blue on the red Remove button, even worse). `page.css`
  ends with three rules: `vaadin-button[theme~="primary"]` sets `--vaadin-focus-ring-width: 1px`, its `[focus-ring]`
  state sets `outline-offset: 1px`, and the `error` variant sets `--vaadin-focus-ring-color: var(--aura-red)`. The colour
  stays Aura's accent otherwise, so the ring matches the button's fill. Only the look changes, the ring is still clearly
  visible. Tried on the red button: 2px (too heavy), 1.5px (better, still heavy), 1px (chosen), and a 25% darker red (no
  better, reverted). Do not go below 1px or use a translucent colour (it would fall under the 3:1 non-text contrast).
  Buttons with no fill (tertiary, the row icons) keep the default ring: there is no fill for it to clash with.
- **Errors move focus, and the ring turns red (2027-01-02).** After a failed Add or Save (a required field empty, a
  duplicate name) focus goes into the first invalid field, so a keyboard or screen-reader user lands on the problem;
  every invalid field is marked at once, not one per click. An invalid field's focus ring is the error red, not the
  accent blue (`base.css`: `--vaadin-focus-ring-color: var(--aura-red)` on `[invalid]` fields), so a focused field with
  an error still reads as an error. Recoloured, never removed. Fields that are required show the required marker
  (`setRequiredIndicatorVisible`), and every text field that shows a required error uses `ValueChangeMode.EAGER` so the
  error clears as soon as the user types.
- **Notifications:** show them with `Toast.success(message)` (`base/ui`): top right, 5 s, `SUCCESS` variant and a
  check-circle glyph
  in green before the message. Every completed change confirms the same way ("Added X", "Renamed to X", "Removed X");
  a save that changes nothing (same name) just closes the dialog with no toast. `tokens.css`
  sets `--aura-notification-color-scheme: dark`, so every notification is a dark card that stands out against the light
  UI.
- **Tooltips are dark too** (added 2027-01-01): `tokens.css` sets `--vaadin-tooltip-background` to `--hb-text` and
  `--vaadin-tooltip-text-color` to `--hb-surface`, the documented Aura properties, globally, so the row-action and nav
  tooltips match. Light scheme only (see `base.css`); a dark scheme would need the values inverted.
- Enter in the field submits, same as the button (`addKeyDownListener`, not the deprecated `keypress`); Enter in a
  dialog's field triggers its primary button (`addClickShortcut(Key.ENTER)`). After a successful add, focus returns to
  the field. **Focus on load and after actions (2027-01-02):** the quick-add field is autofocused when the page loads
  (`setAutofocus(true)`), on every device. A desktop-only version (a `matchMedia('(any-hover: hover)')` check in
  `onAttach`) was built and dropped as too much code for a single line's worth of behaviour; the cost accepted is that a
  phone opens its on-screen keyboard on load and a screen reader announces the field before the page title. Refreshing
  the grid rebuilds the row buttons, so the one that opened a dialog is gone and focus would fall to the page: after
  **Rename, then Save**, focus goes to the renamed row's Rename button (`SkillClustersView.focusRenameButton`, which
  waits for the grid's next flush with `beforeClientResponse`); after **Remove**, the row is gone, so focus goes to the
  name field. Cancel needs nothing: Vaadin returns focus to the element that opened a modal dialog. The inline error
  clears as soon as the user types. Name fields have `setMaxLength(100)`. A dialog's field has a **fixed
  width** (`setWidth("24em")`): an auto-sized dialog takes its width from its content, so the field sets the dialog's
  size.
  Never put a percentage in that width (`min(24em, 100%)` was tried and collapsed the dialog to the field's default
  width, clipping long names). To fit a phone, add a separate `setMaxWidth("100%")`: a percentage `max-width` is ignored
  when the dialog sizes itself from its content and applied afterwards, so desktop stays 24em. Check it at 390px.

### Tokens fed to Aura (2026-12-31)

`tokens.css` owns the brand values (`--hb-*`) **and hands them to Aura**, so everything Aura computes (borders, field,
dialog and grid surfaces, secondary text, overlay colours) follows them instead of being overridden component by
component:

| Aura property                     | Set to            | Replaces                                          |
|-----------------------------------|-------------------|---------------------------------------------------|
| `--aura-background-color-light`   | `--hb-background` | per-component background overrides                |
| `--aura-neutral-light`            | `--hb-text`       | hardcoded body/text colour                        |
| `--aura-app-background`           | `--hb-background` | `html, body { background }` and `::part(content)` |
| `--aura-font-family`              | `--hb-font-body`  | `body { font-family }`                            |
| `--aura-font-smoothing`           | `auto`            | the `html body *` universal-selector reset (#40)  |
| `--aura-accent-color-light/-dark` | `--hb-accent`     | (unchanged)                                       |

Prefer a documented `--vaadin-*` / `--aura-*` property over a `::part()` override whenever one exists: the side nav
uses `--vaadin-side-nav-item-*`, `--vaadin-side-nav-items-gap` and `--vaadin-side-nav-label-*`, and the app layout uses
`--aura-app-layout-inset` and `--aura-app-layout-border-width`. `::part()` is kept only for states Aura exposes no
property for (nav hover/current, the 36px item height). Font sizes use Aura's rem tokens (`--aura-font-size-xs/s/m`),
not px, so they follow the user's font scaling. The app is light-scheme only (`color-scheme: light` in `base.css`), so
no dark values are set.

### Accent color

Aura's accent is mapped to the project's indigo in `tokens.css` (`--aura-accent-color-light/-dark: var(--hb-accent)`).
Without it, primary buttons, tertiary button text and focus rings render in Aura's default blue instead of the Hybrid
indigo. Use Aura's theme-neutral button variants (`PRIMARY`, `TERTIARY`, `ERROR`), not the `LUMO_*`/`AURA_*` ones.

### Accessibility conventions (2026-12-31)

- **Text contrast ≥ 4.5:1.** `--hb-text-muted` is `#686C75` (5.3:1 on white, 4.7:1 on the page background); it was
  `#A0A4AD` (2.5:1 / 2.2:1) and failed AA. `--hb-text-secondary` is `#555861`. Check any new colour against both
  `--hb-surface` and `--hb-background`. **Borders are deliberately faint.** `--hb-border` (`#ECEDF0`, 1.17:1 on white)
  is
  used only for the 1px edge of `.hb-card`; zones are told apart by background (white sidebar, navbar and cards on the
  `#F2F2F4` page) with no shell border at all (decision log entries #41–#42). The 3:1 non-text rule (WCAG 1.4.11)
  applies
  to the boundary of controls a user must find, such as input fields, and those draw their own Aura-computed borders;
  a decorative card edge is not one. Do not raise `--hb-border`, and do not add a border to the sidebar or navbar.
- **Never remove a focus ring** (see Quick-add row).
- **Repeated or icon-only controls get an accessible name:** row buttons name their row; the drawer toggle has
  `setAriaLabel("Toggle navigation")`; the empty actions header is a visually hidden "Actions"; decorative marks (the
  "H"
  brand mark, the clone badge) are `aria-hidden`. The brand block is a `RouterLink` home, named by the app's name. The
  two
  clone-then-edit template items (Rubric Templates, Problem Statement Library) carry a tooltip that says what the badge
  means, which is also announced to assistive technology; create them with `MainLayout.templateItem(...)`.
- **Landmarks are labelled:** the first `SideNav` has `aria-label="Main"`, the second is labelled by its "Reference
  Data"
  section label.
- **Controls look like what they are:** the "Admin" identity chip is plain text with a dot, not a bordered pill, because
  it is not interactive.

### Icons, dialogs and unbuilt screens (2026-12-31)

- **One icon system: stroke SVG files, shown with `SvgIcon`.** Every icon is an SVG under `META-INF/resources/icons/`
  (`currentColor`, 24×24). Our own nav/plus/check icons are drawn at 1.8px (plus 2.2px). Icons taken from an established
  set come from **Lucide** (ISC licence, Feather-derived icons MIT): the row actions `pencil.svg` and `trash.svg` are
  Lucide's, unedited at its native 2px stroke (the slight difference from our 1.8px was accepted); `LICENSE-lucide.txt`
  beside them is its full licence text and must stay. Prefer a Lucide icon to drawing one: a hand-drawn pencil and trash
  can were tried and rejected as not optically tuned. Files are saved in the project; never load an icon from a URL. Do
  not use `VaadinIcon`, so the font-icon set never mixes with ours. Lucide renames icons (`trash-2` is now `trash`), so
  check the name in its repository before downloading.
- **Grids don't select rows unless selection does something.** `grid.setSelectionMode(Grid.SelectionMode.NONE)`: the
  default single selection paints a flat, edge-to-edge highlight (square corners inside a rounded card) that implies
  rows are clickable and is announced as "selected". Turn selection on per screen only for a real purpose (picking
  members, bulk actions) and style it then. **Rows have no hover tint either (decided 2026-12-31):** the grid's
  transparent row/cell backgrounds inside the card most likely hide Aura's hover (not traced), and rows aren't
  clickable, so a tint would hint at
  a click that does nothing. Dividers separate rows. Revisit only if scanning wide rows to their buttons proves hard.
- **A dialog that holds typed input does not close on an outside click** (`setCloseOnOutsideClick(false)`); Cancel and
  Escape still close it.
- **Unbuilt screens are tagged.** `MainLayout.navItem(...)` adds a `Badge("Soon")` suffix to any nav item whose view
  extends `PlaceholderView`, so the tag goes away by itself when the screen is built and stops extending it.
- **Nav labels wrap instead of truncating.** A long label next to a tag ("Problem Statement Library") wraps to two lines
  (`white-space: normal` on the item's link part; single-line items keep their 36px height). This also keeps text
  readable at high browser zoom.

### Responsive behaviour (2026-12-31)

Desktop is the primary target, but the app must stay usable on a phone. Below `600px` (`page.css`, `shell.css`): page
padding 16/16/40px, cards 4px 8px (quick-add 12px 12px 8px), H1 24px, navbar side padding 16px, and the quick-add row
wraps so its button drops under the field at full width. On desktop the navbar's side padding is 32px so the identity
chip
lines up with the page's right edge. `AppLayout`'s own breakpoints still turn the drawer into an overlay with a
hamburger,
and Aura forces its app-layout inset to 0 below 800px wide. The content column stays left-anchored at 1040px on wide
screens: at 1920px about 40% of the content area to its right is empty, which was reviewed and accepted. If a screen
needs more width, raise it for that screen's needs (about 1200px) rather than centring: anchoring to the sidebar is the
settled direction.

### Page titles

Views declare only `@PageTitle("Skill Clusters")`. `config/PageTitleConfig` registers an application-wide
`PageTitleGenerator` bean that turns it into the tab title `Skill Clusters · Hackathon Platform`, so several open tabs
can
be told apart. Don't put the app name in a view's `@PageTitle`, and don't use `HasDynamicTitle` unless a title depends
on
data (it takes precedence over the generator).

### Copy and validation messages

- Names say exactly what they act on: field "New skill cluster name", button "Add skill cluster" — not "Add" or "Add
  cluster". Field labels use sentence case.
- Validation is **inline under the field**, one line, and says what is wrong or missing without repeating what the
  field already shows: `Skill cluster name is required.` The field's placeholder carries the example
  (`e.g. C# + Angular + ASP.NET Core`), so the message must not add a second one (changed 2026-12-31; the earlier
  wording
  put an example in both). The error stays while the field is empty or only spaces and clears on the first real
  character (Vaadin clears it on any change by itself, so `keepMissingNameErrorUntilNamed` puts it back for blanks).
  Duplicates: `A skill cluster named "X" already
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
sits on top of whichever base theme is loaded, unaffected by the choice. *(Updated 2026-12-31: the real build does set
Aura's colour, font and accent properties in `tokens.css` so Aura's computed colours follow the brand; see "Tokens fed
to Aura". It no longer overrides component by component where a documented property exists. The Hybrid look is still
flat and bordered.)* Aura's flatter, less-rounded default geometry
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
