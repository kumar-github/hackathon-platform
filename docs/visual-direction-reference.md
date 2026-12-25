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
Clusters**) have been explored visually. The other 5 wizard steps and the remaining 5 reference-data/template-library
screens (Venues, Panel Directory, Stage Types, Rubric Templates, Problem Statement Library — all already built
functionally in the working prototype) have **not** been restyled with this Hybrid recipe yet — that work continues in
the real Vaadin build now, using this recipe as the spec.
