# Hackathon Platform

This is the real implementation of the Hackathon Management & Evaluation Platform. The full design history
(brainstorming, mocks, architecture decisions, visual direction) was worked out in a separate claude.ai Project before
this repo existed. That settled context is exported into `docs/` — **read it before writing code**, especially before
the first vertical slice.

## Read these first, in this order

1. `docs/hackathon-platform-brief.md` — the original project brief: what this platform is for, who uses it, the core
   workflow, non-goals.
2. `docs/architecture-proposal.md` — **the authoritative technical spec.** Module boundaries, the finalized tech stack
   (section 1a), the full core data model (section 3), the AI evaluation pipeline design, open questions. When in doubt
   about an architectural decision, this doc wins.
3. `docs/hackathon-mocks-and-decisions.md` — the condensed decision log: why each data-model and flow choice was made
   the way it was. Useful when a design choice looks surprising and you want the reasoning.
4. `docs/working-prototype-reference.md` — the screen-by-screen flow and business-rule spec (from an earlier throwaway
   HTML/JS prototype). Use this as the functional spec for each wizard screen and reference-data screen.
5. `docs/visual-direction-reference.md` — the visual design system ("Hybrid" recipe): colors, card/button/stepper
   treatment, the nav shell, typography (Manrope headings + Inter body). Implement the real Vaadin theme against this.
6. `docs/visual-direction-source-snapshot.md` — the exact current HTML/CSS markup for the 3 styled reference screens
   (Hackathons list, Create Hackathon, Skill Clusters), as plain markup to translate into real Vaadin components — not
   meant to be used as-is. **Original mock: its spacing, header and form-row numbers are superseded by the "Real-build
   conventions" section of doc 5** (see "Conventions from the first slice" below).
7. `docs/hackathon-platform-preview.html` — open this directly in a browser for a single-file, clickable preview of the
   current visual direction across all 3 built screens. It shows the original mock spacing, not the real build's.

## Tech stack (finalized, do not re-litigate without a strong reason)

- **Vaadin Flow 25.4.1** (Java, server-driven UI) on **Spring Boot 4.2.1**, **Java 21**
- **Maven 3.10.3**, **PostgreSQL 19**, **Flyway** (schema source of truth), **Docker**, **Testcontainers**, **JUnit 6**,
  **Mockito**
- **Package-by-feature** module structure under `dev.badprogrammer`:
    - platform modules: `identity`, `hackathoncore`, `submissions`, `scoring`, `aievaluation`, `githubintegration`,
      `reporting`, `notifications`
    - reference-data modules, each created when its screen is built: `skillclusters`, `venues`, `panels`, `stagetypes`,
      `rubrictemplates`, `problemstatements`
    - `base` for shared UI (`MainLayout`/`@Layout`, `PageHeader`)

  **Spring Modulith is deliberately deferred** — do not add it until there's a concrete need for
  `ApplicationModules.verify()` or the event-publication registry.
- **Styles** live in `src/main/resources/META-INF/resources/`: `styles.css` only imports; put rules in `tokens.css`
  (colors and fonts, `--hb-*`), `base.css`, `shell.css` (`MainLayout`) or `page.css`.
- **Persistence: Spring Data JPA (writes) + jOOQ (reads) — not Spring Data JDBC.** One JPA `@Entity` aggregate +
  `JpaRepository` per feature for writes, through the service layer only. jOOQ-generated, type-safe queries for
  everything a Vaadin `Grid`/dashboard/report reads. **Standing rule: JPA entities never reach a Vaadin view** — bind
  `Grid`/`Binder` only to jOOQ records or plain DTOs/records from the service layer. See `docs/architecture-proposal.md`
  section 1a for the full reasoning (Spring Data JDBC's delete-and-reinsert-children behavior on every save was the
  deciding factor).
- **Build order matters**: Flyway migrations first, then jOOQ code generation as a build step against that schema (Maven
  plugin, typically against a Testcontainers-started or dev Postgres instance) — wire this up in the very first vertical
  slice, not later.
- **Base theme: Aura, not Lumo.** The Hybrid visual recipe overrides at the raw-CSS/`::part()` level, so it sits on top
  of either theme unaffected — but use Aura for new project setup per Vaadin's current guidance. Never mix `--aura-*`
  and `--lumo-*` custom properties in the same stylesheet.

## Conventions from the first slice (Skill Clusters) — follow these, don't redo them

The Skill Clusters screen is the reference implementation. Each later reference-data screen copies its shape:

- **Look and spacing:** `docs/visual-direction-reference.md` § "Real-build conventions" **overrides the mocks and
  `visual-direction-source-snapshot.md`** where they differ (page padding 24/32/56, header anatomy and gaps, grid in a
  card, quick-add row, accent mapping, copy and error wording). Read it before styling any screen.
- **Page header:** `new PageHeader(title).eyebrow("Reference Data")` (no title glyph; `.icon(...)` exists but is
  unused); add a
  description only when something non-obvious needs saying.
- **Feature layout:** `<feature>` (package-private entity + repository, public service, public read record) and
  `<feature>.ui` (views); a migration per schema change in `db/migration`; a service test and a browserless view test.
  Details in `docs/architecture-proposal.md` § 1a.
- **Naming:**
    - **Packages:** lowercase, no underscores. A reference-data package is the plural of what it manages
      (`skillclusters`, `venues`, `stagetypes`); platform modules are named for the capability (`identity`, `scoring`).
    - **Entity, repository, service:** singular, named for the entity (`SkillCluster`, `SkillClusterRepository`,
      `SkillClusterService`); the read record is `<Entity>Row`.
    - **Views:** the screen title as shown in the sidebar and `@PageTitle`, spaces removed, plus `View`
      (`SkillClustersView`, `PanelDirectoryView`, `ProblemStatementLibraryView`). Don't pluralize or singularize to
      match the package: the label decides, so class name and sidebar label can't drift apart.
    - **Routes:** the same title in kebab-case (`skill-clusters`, `panel-directory`).
    - **A view lives in its feature's `ui` sub-package.** The remaining placeholder views in `base/ui` move there when
      their screen is built.
    - **Row actions:** icon-only (Lucide pencil and trash can), via a `rowAction(...)` helper like
      `SkillClustersView`'s. The words are the tooltip and aria-label: "Rename" when the name is the only editable
      field,
      "Edit" when the record has more fields; "Remove" for delete.
- **Theme wiring and accessibility (from the UI/UX review, 2026-12-31) — details in
  `docs/visual-direction-reference.md`:**
    - `tokens.css` feeds Aura (`--aura-background-color-light`, `--aura-neutral-light`, `--aura-font-family`, …). Prefer
      a
      documented `--vaadin-*`/`--aura-*` property over a `::part()` override; use `--aura-font-size-*`, not px.
    - **Never suppress a focus ring** (`--vaadin-focus-ring-width: 0`, `outline: none`). Recolouring or thinning is
      fine:
      primary buttons get a 1px ring in their own colour, red for the error variant (`page.css`). Colours must keep ≥ 4.5:1 text
      contrast (`--hb-text-muted` is `#686C75`).
    - **Keep focus somewhere sensible after an action.** The quick-add field is autofocused on load; after an add it
      regains focus; after a rename, focus goes to the renamed row's Rename button; after a remove, to the name field.
      Refreshing a grid rebuilds its row components, so restore focus by hand (see `SkillClustersView`).
    - Repeated row buttons get `setAriaLabel("Rename " + name)`; empty or icon-only headers and buttons get an
      accessible
      name (`.hb-visually-hidden` for text).
    - Fonts are self-hosted; never add an external font, icon or script URL. Declare only `@PageTitle` on a view:
      `PageTitleConfig` appends ` · Hackathon Platform`.
    - Confirm every completed change with `Toast.success` ("Added/Renamed to/Removed X"); no toast when nothing changed.
    - Icons are SVG files in `icons/` shown via `SvgIcon`, never `VaadinIcon`; take new ones from Lucide (licence file
      is in
      `icons/`), don't hand-draw. Never load an icon from a URL. A nav item for an unbuilt screen gets its "Soon"
      tag automatically from `PlaceholderView`.
    - Narrow-viewport rules (≤600px) live in `page.css` and `shell.css`; check a new screen at 390px wide.
- **Builds need Docker running** — jOOQ code generation starts a throwaway `postgres:19` at `generate-sources`.
- **Dev loop:** use `.vaadin/vaadin-dev` (see the `vaadin-devloop` skill) rather than `spring-boot:run`; CSS applies in
  place, but a Java change that adds a method or field restarts the app.

## Suggested build order (from the architecture proposal's phasing)

1. **Foundation**: project skeleton, Flyway baseline migration + jOOQ codegen wired up, `identity` module (even if
   minimal), the real `MainLayout`/`AppLayout` nav shell built against the visual-direction spec, first reference-data
   feature (Skill Clusters is the natural first vertical slice — it's referenced by everything else).
2. **Core wizard**: Hackathons list, Create Hackathon, Venues, Stages & Rubric, Problem Statements, Candidate Intake,
   Panel Assignment — in that order, matching `docs/working-prototype-reference.md`.
3. **Scoring & reporting core**: rubrics, scoring with audit trail, the three report views, exports.
4. **AI evaluation layer**: pluggable pipeline (static analysis + LLM review + AI-content heuristics), surfaced as an
   advisory panel briefing that may seed a draft, editable score.
5. **Polish & scale**: call scheduling, notifications, cross-hackathon analytics.

## What NOT to bring forward

Early mock/trial-and-error material was deliberately left out of this export, per an explicit decision that only the
settled state should travel: an earlier deep-violet alternate visual identity, a frozen GUVI/HCL pixel-match reference
board, and four rejected typography candidates are all archive-only and not included here. If you ever need that
history, it lives in the original claude.ai Project, not in this repo.
