# Hackathon Platform — Initial Architecture Proposal

Status: draft for discussion, v1.13 (2026-12-28) — reconciles this doc with the user's own local working copy by
restoring three items that had dropped out of this project doc though already decided: the reference-data module-split
(Section 1's modules list), the "wired in the first vertical slice" build conventions (Section 1a), and `SkillCluster`'s
full column/constraint/migration detail (Section 3). Also updates section 1e: `open-java-format` evaluated and rejected
(no chain-alignment option, non-configurable by design); IntelliJ's own built-in Java formatter adopted instead for
stream/method-chain alignment, with a CI-enforcement gap flagged as open. `mise` still noted, not yet adopted. Carried
from v1.11/v1.10: sections 1a (tech stack finalized, 2026-12-25), 1b (REST API & Spring Security shape reserved,
2026-12-26), 1c (fully separate UI/API processes considered and rejected, 2026-12-26), and 1d (Dockerfile for
production, compose.yaml for local dev only, 2026-12-26). The admin UI's visual direction is now confirmed: Frost ("Bad
Programmer") was evaluated and did not suit this app; the "Hybrid" system from the dedicated visual-direction artifact
(see `claude/visual-direction-reference.md`) is the design system going forward, final unless the user says otherwise.
Section 2 below updated accordingly. Carried over from the prior round: the working prototype implements the full 6-step
Admin wizard end to end, including `PanelAssignment` (many-to-many panel↔squad, honoring the derived remote-capable
requirement, with reassignment/swap audit-logged to `AuditLog` per the already-confirmed core decision). This round also
split `StageType` out as its own reference-data entity (name, is_scored), reusable across hackathons like
`SkillCluster`, rather than a hardcoded enum on `Stage` — `is_scored` is what now decides whether a stage counts toward
the hackathon's weighted score and needs a rubric, replacing a hardcoded list of "which stage types are scored" that
used to live in code. Carried over from the prior round: squad lead dropped from scope, roster re-upload is merge/upsert
by email, stage- and rubric-weight totals are structurally enforced at 100%, unplaced auto-assign candidates
stop-and-flag, per-candidate stage scores roll up to a squad ranking by averaging, problem-statement pool is
shared/first-come across squads in a cluster, and a statement locks once any squad has picked it. Carried over from
before that: `Institution` is dropped as a separate entity (merged into `Venue`), `Submission` gains a design-stage-only
review/retry loop, `ScoreEntry` gains per-entry notes, `AIReview` is restructured around what panel members actually
need and may now seed a draft `ScoreEntry` for a human to confirm, `Candidate` gains a final selection decision, and a
new `PanelDiscussionMeeting` entity covers remote sessions (see `claude/hackathon-mocks-and-decisions.md` for the full
discussion log).

## 1. Shape of the system

**Modular monolith, not microservices.** Load is bounded (a handful of concurrent hackathons, tens of squads, low
hundreds of candidates at once) and the team is small. A single deployable Spring Boot app with clean module boundaries
(package-by-feature) gets the maintainability benefits of separation without the operational tax of a distributed
system. **Spring Modulith is deferred, not adopted up front**: package-by-feature is enforced by convention first;
Modulith is introduced only once there's a concrete need for `ApplicationModules.verify()` (a test that fails the build
on a cross-feature boundary violation) or the event-publication registry — both bolt on cleanly later without
restructuring, since they verify boundaries that already exist rather than impose new ones. The one piece that's a
natural candidate to split out later is the **AI evaluation pipeline** — it's async, potentially slow (LLM calls, static
analysis runs), and has a different scaling profile than the CRUD/reporting core. Design it as a separate module with
its own job queue from day one so it can be pulled into its own service later without a rewrite.

Modules:

- `identity` — users, roles (Admin/Panel/Candidate), auth
- `hackathon-core` — events, squads, candidates, panel assignments, use cases/problem statements
- `submissions` — versioned design-doc and repo-link submissions, file storage
- `scoring` — rubrics, stage weightages, score entries, audit trail
- `ai-evaluation` — pluggable pipeline (static analysis + LLM review + AI-content heuristics), async, produces advisory
  `AIReview` records
- `github-integration` — read-only repo metadata, commits, per-contributor stats
- `reporting` — the three report views + exports
- `notifications` — email/in-app, deadlines and score publication

Reference data (decided 2026-12-26): each reference-data screen owns its own module, created when the screen is built —
`skillclusters`, `venues`, `panels`, `stagetypes`, `rubrictemplates`, `problemstatements` (the library). Shared UI lives
in `base`. Java package names drop the hyphens of the module names above (`hackathoncore`, `aievaluation`,
`githubintegration`).

## 1a. Tech stack — finalized (2026-12-25)

Confirmed for the real implementation (moving out of this claude.ai Project into an IntelliJ IDEA + Claude Code build):
**Vaadin Flow 25.4.0, Spring Boot 4.2.0, Java 21, Maven 3.10.3, PostgreSQL 19, Flyway, Docker, Testcontainers, JUnit 6,
Mockito** — all current, shipped releases at decision time, not pre-release versions. Package-by-feature enforced from
day one; Spring Modulith deferred per 1 above.

**Persistence: Spring Data JPA (write side) + jOOQ (read side), not Spring Data JDBC.** Discussed and reconsidered twice
before landing here:

- Spring Data JDBC was initially proposed as the default — no persistence context means no lazy-loading/detached-entity
  trap against Vaadin's `Grid`/`Binder`, and its stricter tree-shaped-aggregate model fits package-by-feature (and
  eventual Modulith) better than JPA's bidirectional-relation convenience, which can quietly let an entity reference
  cross a feature boundary.
- User correctly pushed back on an initial framing that leaned on "never worked with Spring Data JDBC" as a reason to
  avoid it — that's not a technical argument, and was retracted as one. The real, framework-level trade-off (confirmed
  against Spring Data Relational's own docs, not assumption): on every `save()` of an existing aggregate, Spring Data
  JDBC deletes all of that aggregate's referenced child-collection rows and reinserts them from scratch — there is no
  diffing, by design, because the framework holds no previous-state snapshot to diff against. For flat, childless
  reference-data aggregates (Skill Cluster, Venue, Stage Type, Panel Directory) this is irrelevant. For
  `RubricTemplate`/`Rubric` and `ProblemStatement` — which do have editable child rows (criteria, line items) — it's a
  real, permanent cost, not a learning-curve problem: every save rewrites every child row even if only one changed.
- User's own prior assumption, JPA + jOOQ, is the better fit given that cost: JPA's dirty-checking handles incremental
  child-collection edits for free; jOOQ (free under its Open Source Edition for PostgreSQL, Apache 2.0, since the Open
  Source Edition covers the *latest* version of supported open-source databases and PostgreSQL 19 is current) covers
  exactly the complex-read/reporting gap this project needs anyway (dashboards, assessment rollups).
- **Final split:** one JPA `@Entity` aggregate + `JpaRepository` per feature for writes (create/update/delete, through
  the service layer only); jOOQ-generated, type-safe queries for everything Vaadin reads from — every `Grid`, dashboard,
  and report. **Standing rule: JPA entities never reach a Vaadin view.** `Grid`/`Binder` bind only to jOOQ records or
  plain DTOs/records that the service layer produces; this is what keeps the lazy-loading/detached-entity pitfall
  structurally out of the picture despite using JPA, without needing Spring Data JDBC's stricter model to enforce it.
- Build-order consequence: Flyway migrations come first (schema is the source of truth), jOOQ code generation runs
  against that schema as a build step (Maven plugin, typically against a Testcontainers-started or dev Postgres
  instance) — this needs to be wired up in the very first vertical slice, not added later once the pattern has to be
  retrofitted across features.

**Wired in the first vertical slice, Skill Clusters (2026-12-26) — the conventions every later feature repeats:**

- **Migrations:** `src/main/resources/db/migration`, `V<n>__<snake_case_description>.sql`. Schema changes and reference
  seed data are separate migrations (`V1__skill_cluster.sql`, `V2__seed_skill_clusters.sql`).
- **jOOQ codegen:** `org.testcontainers:testcontainers-jooq-codegen-maven-plugin` (0.0.5, matches jOOQ 3.21 and
  Testcontainers 2.x) at `generate-sources`. It starts a throwaway `postgres:19`, applies the Flyway migrations from
  `src/main/resources/db/migration`, and generates into `target/generated-sources/jooq`, package
  `dev.badprogrammer.jooq`. **Docker must be running for any Maven build.** Generated code is not committed. A new
  migration is picked up by the next build with no extra step.
- **Feature layout:** `dev.badprogrammer.<feature>` holds the package-private JPA entity + `JpaRepository`, the public
  `@Service` and the public read record(s); `dev.badprogrammer.<feature>.ui` holds the views. Views depend only on the
  service and the read records. Packages are `@NullMarked` (`package-info.java`).
- **Reads vs writes:** the service writes through JPA and reads through jOOQ (`DSLContext`) into a plain record. Writes
  `flush()` before returning so a jOOQ read in the same transaction sees them.
- **Tests:** a `@SpringBootTest` + `@Transactional` service test (rolled back, real Postgres via Testcontainers) and a
  browserless view test per feature, written as use cases.

## 1b. REST API & Spring Security — reserved now, built later (2026-12-26)

**A REST API will eventually be needed** — a webhook receiver for GitHub, a possible mobile or external consumer,
something not yet concrete. The decision here is not to build it now (there's no real consumer yet, and designing a
public contract against an imagined client wastes the work when the actual need looks different), but to reserve its
shape now, since retrofitting a path/security split onto an app that assumed it would never need one is the expensive
direction. Nothing in this section is implemented yet — it's a standing constraint on how the rest of the app is built,
so adding the API later is cheap.

**Path split.** Vaadin UI keeps its existing routes; every REST endpoint, whenever built, lives under `/api/**`
(versioned, e.g. `/api/v1/...`). Per Vaadin's own docs, a custom base path like `/api/` plus a separate security
configuration is normally sufficient to avoid Vaadin's own route matching competing with REST endpoints — no need to
change `vaadin.url-mapping` away from its default unless a real path collision shows up later.

**Spring Security — two filter chains, not one.** This is a documented Vaadin pattern (Spring's `SecurityFilterChain`
beans, ordered):

```java
@Bean
@Order(0)
SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
    http.securityMatcher("/api/**")
        .sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth.requestMatchers("/api/v1/**")
                                           .authenticated());
    // token/API-key auth filter goes here — not session + CSRF
    return http.build();
}

@Bean
@Order(1)
SecurityFilterChain vaadinFilterChain(HttpSecurity http) throws Exception {
    return http.with(VaadinSecurityConfigurer.vaadin(), c -> {
                   c.loginView(LoginView.class);
               })
               .build();
}
```

Spring Security tries filter chains in `@Order` — lowest first. The API chain has a `securityMatcher` so it only claims
`/api/**`; Vaadin's own chain matches *every* request, so it has to come last (unordered or the highest `@Order`), or it
swallows API requests before they reach the other chain. The two chains diverge for a real reason, not just
organization: the API is stateless (token/API-key auth, no session), Vaadin is stateful (session + CSRF, since it's a
real browser session driving server-side UI state) — sharing one chain between them is the trap this avoids.

**Service layer stays UI-agnostic — this is the actual fix for "backend for frontend."** The existing rule ("JPA
entities never reach a Vaadin view," section 1a) extends one level further: the application/service layer itself must
not be shaped around any one edge — it shouldn't return anything built for a specific `Grid` or screen. Concretely:

- Vaadin views call application services and map the results into jOOQ read-records or small presentation DTOs for the
  UI.
- REST controllers (whenever built) call the *same* application services and map results into their own request/response
  DTOs, treated as a versioned public contract (`/api/v1/...`) with its own stability guarantees — independent of
  however the Vaadin-facing DTOs evolve.
- JPA entities never cross either edge.

One shared service core; two edges, each with its own DTOs and its own security chain, neither shaping the other. This
is also the honest answer to "is this currently a backend-for-frontend": architecturally no — Vaadin Flow has no
separate frontend process or HTTP boundary between UI and backend, so the term doesn't literally apply — but the service
layer could still *behave* like a BFF in spirit if it were allowed to grow screen-shaped methods now. This rule is what
prevents that.

**What NOT to build yet:** no REST controllers, no token-auth mechanism, no DTOs for hypothetical consumers. Only the
two-filter-chain shape and the UI-agnostic service-layer rule are locked in now.

## 1c. Considered and rejected: fully separate UI/API processes (2026-12-26)

A stronger version of the separation in 1b was considered: **two independent Spring Boot processes** (two JARs, two
running JVMs, built by the same root Maven project), where the Vaadin UI module has no direct access to the
service/persistence layer at all — it only reaches the database through REST calls (e.g. Spring `RestClient`) to a
separate API module, which is the only thing that talks to Postgres. The UI module would carry its own DTOs for that
contract.

**Why this is attractive:** it enforces the "no backend-for-frontend" rule structurally rather than by convention. No
amount of "keep the service layer UI-agnostic" discipline is as strong as a real network boundary that makes it
*impossible* for a Vaadin view to reach into the service/persistence layer directly. It also means the REST API is a
fully real, independently deployable thing from day one, not a set of controllers bolted onto an existing app later.

**Why it's rejected for this app, for now:**

- It directly reopens the "modular monolith, not microservices" call in Section 1 above — this *is* that distributed
  system, just with two nodes instead of many. The reasoning there (bounded load — a handful of concurrent hackathons,
  tens of squads, low hundreds of candidates at once — and a small team) still holds and argues against it.
- Every single Vaadin screen interaction (every `Grid` load, every form save, every wizard step) would become a network
  hop + serialization round-trip to the other process, not an in-process method call — a real latency and complexity
  cost on the hot path of an internal admin tool, paid on every interaction, not just for the REST API's eventual real
  consumers.
- Two deployables instead of one, in dev and in production: two Spring Boot apps to run, configure, and keep in
  version-lockstep, on top of Postgres (and Testcontainers in tests).
- No shared transaction boundary between the two processes. A wizard step that writes several related rows atomically
  (e.g. Stages & Rubric) would need to do that through the API with no cross-process transaction, which means designing
  for partial failure and idempotency — real new scope this app doesn't currently need.
- It would, somewhat ironically, make the Vaadin module *more* of a backend-for-frontend in the near term, not less:
  until a second real consumer of the REST API exists, that API's only caller would be this one Vaadin app — a dedicated
  backend behind a formal wire for a single frontend, just with the DTO discipline enforced by the wire instead of by
  convention.

**Decision: stay with the single-process shape in 1b** — one JVM, Vaadin calling the service layer in-process (fast,
transactional, no serialization), with the service-layer-stays-UI-agnostic rule as the (convention-enforced, not
wire-enforced) boundary. **Revisit the two-process split if a concrete need for independent deployability or scaling of
the API shows up** — e.g. a real second consumer with its own load/availability requirements, or the API needing to
scale or deploy independently of the UI — rather than building it speculatively now.

## 1d. Containerization — Dockerfile for production, compose.yaml for local dev only (2026-12-26)

**These are not alternatives — they solve different problems, and the project needs both.** Prompted by the
Vaadin-generated project's default Dockerfile and a question of whether to replace it with a Compose file.

**Dockerfile — builds the deployable production image.** Confirmed against Vaadin's own documented production pattern
(via Context7, not assumption): a multi-stage build that extracts the Spring Boot JAR into layers, so the
dependency/Vaadin layer (changes rarely) is cached separately from the application layer (changes often) — faster
rebuilds and pulls after an ordinary code change.

```dockerfile
FROM eclipse-temurin:25-jre AS builder
WORKDIR /builder
COPY target/*.jar application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted

FROM eclipse-temurin:25-jre
RUN useradd --system app
USER app
WORKDIR /application
COPY --from=builder /builder/extracted/dependencies/ ./
COPY --from=builder /builder/extracted/spring-boot-loader/ ./
COPY --from=builder /builder/extracted/snapshot-dependencies/ ./
COPY --from=builder /builder/extracted/application/ ./
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "application.jar"]
```

`-XX:MaxRAMPercentage=75` matters: without it the JVM sizes its heap off the host's memory rather than the container's
limit. Run with `docker run -p 8080:8080 -m 2g -e SPRING_PROFILES_ACTIVE=prod my-app` — the `-m` memory limit is
required for the above to size the heap correctly.

**compose.yaml — local development convenience only, never a deployment mechanism.** Spring Boot's
`spring-boot-docker-compose` dev-services module (current for Spring Boot 4.x, confirmed via Context7) auto-runs
`docker compose up` against a discovered Compose file on application start and `docker compose stop` on shutdown, wiring
a service-connection bean (e.g. for Postgres) automatically — no manual datasource config needed for a local run. Add it
as `optional`/`developmentOnly` so it's excluded from the repackaged production JAR by default (Maven:
`<optional>true</optional>`; Gradle: `developmentOnly(...)`).

**File name: `compose.yaml`, not `docker-compose.yml`.** Confirmed via Context7 against both Docker Compose's own docs
and Spring Boot's `DockerComposeFile` API docs: Docker Compose's own quick-start and default lookup (with no `-f` flag)
both point to `compose.yaml` as the current convention — `docker-compose.*` is the legacy v1 naming. Spring Boot's
dev-services module searches, in this exact priority order: `compose.yaml`, `compose.yml`, `docker-compose.yaml`,
`docker-compose.yml` — so `compose.yaml` is both the tool's own preferred name and the first thing Spring Boot looks
for, no extra config needed.

**Division of labor, carried into the real build:**

- `compose.yaml` (Postgres for local dev) sits beside **Testcontainers**, not in place of it — `compose.yaml` backs
  `mvn spring-boot:run`/IDE runs; Testcontainers stays the mechanism for `mvn test`.
- The Dockerfile remains the only thing that produces the actual deployable image; nothing about adding `compose.yaml`
  changes it.
- Not adopted now, and not needed for this app's scale: using `compose.yaml` to orchestrate app+db together as a
  deployment mechanism (relevant only for a non-Kubernetes deploy target, which isn't the current plan).

## 1e. Dev tooling — formatter decided, `mise` still pending (2026-12-28)

**`open-java-format` (https://openjavaformat.dev) — evaluated, rejected.** Deterministic, zero-config Java formatter
(120-char lines, matches palantir-java-format 2.98.0 conventions), with a Maven `check` goal and an IntelliJ plugin.
Rejected specifically because it breaks a long method/stream chain one call per line at a single fixed indent, with no
option to align the dots in a column — confirmed both from the tool's own docs ("no line-length setting, no indentation
setting and no per-team dialect... one style, nothing to tune") and from a real formatted sample, which showed
`.filter(...)`/`.map(...)`/`.collect(...)` each flush at one indent level, not aligned under the receiver's dot. No
suppression/off-on mechanism was checked before moving on, since the non-configurable design made that moot for routine
use.

**Decision: use IntelliJ's own built-in Java formatter instead**, specifically for dot-aligned chains. Settings →
Editor → Code Style → Java → Wrapping and Braces → **Chained method calls: "Wrap always"**, plus **"Align when
multiline"** ticked — this reformats a stream chain to:

```java
people.stream()
      .

filter(person ->person.

getAge() >30)
        .

map(person ->person.

getName())
        .

collect(Collectors.toList());
```

This setting applies to constructor-builder chains too, not just plain method chains.

**Open item — CI enforcement gap.** IntelliJ's formatter only runs inside the IDE (reformat shortcut), unlike
`open-java-format`'s Maven `check` goal, which was command-line/CI-runnable. There is currently no build-level guarantee
that committed code matches this style. Two directions, undecided: (a) export the IntelliJ code style as an
`.editorconfig` and find/accept a CI formatter that honors it, or (b) accept CI as lint-only (no auto-reformat),
trusting the IDE setting plus code review. Revisit once the first vertical slice exists and this starts mattering in
practice, not before.

**`mise` (https://mise.jdx.dev) — still noted, not yet adopted.** A dev-tool version manager + task runner + env-var
loader (asdf-style). Would pin Java 21 and Node (Vaadin's frontend/Vite build already auto-installs its own private Node
under `~/.vaadin` even with none on PATH — `mise` would just make that version explicit and reproducible instead of
silently auto-selected) per-repo, and could load per-environment env vars (DB URL, ports) without a hand-rolled `.env`
/export script. Not a replacement for Testcontainers/Docker (Postgres stays there) or Maven's own build lifecycle. Add
if/when toolchain drift across machines becomes a problem worth solving — not before.

## 2. Frontend recommendation

**Vaadin Flow (Java, server-driven UI) on Spring Boot**, not a separate SPA. Reasoning:

- The team is Java-only; Vaadin avoids a second stack (TypeScript/React build pipeline, API versioning between front and
  back) for what is fundamentally a forms-and-tables admin/reporting tool.
- **Styling: not Frost.** Frost ("Bad Programmer," the user's reusable Vaadin design system) was tried for this app's
  admin UI and explicitly did not suit it. The confirmed visual direction is instead the "Hybrid" system worked out in a
  dedicated styling artifact — flat/bordered cards (no shadow), a branded accent with a light tint scale, a status-chip
  pattern, a top bar (translucent in the mock; a plain surface in the real build), and a custom icon+badge stepper — in
  an indigo or deep-violet identity. See
  `claude/visual-direction-reference.md` for the full spec; implement the real Vaadin theme against that, not Frost.
- **Base theme: Aura, not Lumo.** Vaadin now points new projects at Aura as its current base theme; Lumo remains
  supported but is the older of the two. This is a pure substitution with no risk to the Hybrid visual direction: both
  themes work by setting CSS custom properties on `html` (`--aura-*` or `--lumo-*`), which components read to paint
  their defaults, while the Hybrid recipe overrides at the raw-CSS/`::part()` level (hex values, flat borders, no
  shadow) rather than by setting either theme's variables — so it sits on top of whichever base theme is loaded,
  unaffected by the choice. Aura's flatter, less-rounded default geometry is if anything a closer starting point for
  Hybrid's flat/bordered look than Lumo's softer defaults. One consequence: Lumo Utility Classes (`lumo-*` helpers) are
  Lumo-only and won't be available under Aura — not a loss here, since markup is being built against our own `.hb-*`
  classes rather than theme utility classes. Standing rule: never mix `--aura-*` and `--lumo-*` custom properties in the
  same stylesheet (confirmed in Vaadin's own theming docs); stick to one theme's variables wherever the real Vaadin
  `AppLayout`/components are left to use their own default styling (e.g. focus rings, default form-field chrome) rather
  than fully overridden by Hybrid CSS. **Known gotcha, hit and fixed during the first vertical slice:** Aura turns on
  `-webkit-font-smoothing: antialiased` globally, which renders text visibly thinner/lighter on macOS Chromium browsers
  than the browser's own default smoothing the static design mocks were viewed with — same font, same weight, same size,
  genuinely different-looking strokes. Reset to the browser default app-wide — now through Aura's documented
  `--aura-font-smoothing: auto` in `tokens.css` (it was first a universal-selector override in `base.css`); see
  `claude/hackathon-mocks-and-decisions.md` entry #40 for the full investigation and pixel-level before/after
  confirmation. Check this first if a future screen's text looks "off" against its mock despite matching `font-weight`/
  `font-family`. **Theme wiring (2026-12-31):** `tokens.css` hands the brand colours, font and accent to Aura
  (`--aura-background-color-light`, `--aura-neutral-light`, `--aura-app-background`, `--aura-font-family`,
  `--aura-accent-color-*`), and component styling prefers documented `--vaadin-*`/`--aura-*` properties over `::part()`
  overrides; see `visual-direction-reference.md` § "Tokens fed to Aura". Fonts are self-hosted (no external requests),
  and a `PageTitleGenerator` bean adds the app name to every tab title. **Second known gotcha:** the Vaadin-generated
  `AppLayout` shell initially carried its own hand-written
  borders on the drawer and navbar parts (`border-inline-end` on the drawer, `border-bottom` on the navbar) — these met
  at a mismatched seam at the sidebar/navbar corner. Fixed by removing both border declarations and separating
  sidebar/navbar (white) from content (`--hb-background`, bumped to `#F2F2F4`) by background contrast alone, with no
  border anywhere in the shell; see `claude/hackathon-mocks-and-decisions.md` entry #41 for the full comparison process
  and the objective reasoning for `#F2F2F4` over the original `#F7F7F8`. An outer rounded "app in a frame" shell was
  also explored and explicitly rejected — it costs real width on this app's many wide `Grid`/table screens and
  contradicts the full-bleed `min-height:100vh` rule above; stay full-bleed, edge-to-edge. **Third known gotcha:**
  `vaadin-side-nav-item[current]::part(content)` originally rounded only its outer-right corners
  (`border-radius: 0 8px 8px 0`), squaring off the left edge where a `box-shadow: inset 3px 0 0 var(--hb-accent)` accent
  bar sat — fixed by rounding all four corners (`border-radius: 8px`, matching the item's own inactive-state radius).
  The accent bar itself was then dropped entirely, not fixed further: an inset `box-shadow` is always clipped to its own
  element's `border-radius`, so once the pill rounded, the bar curved around the corners instead of staying a short flat
  mark, and getting the originally-wanted short/flat bar would need a real DOM anchor (e.g. wrapping each `SideNavItem`
  in a plain `Div` in the Java layout code) since neither a shadow-part pseudo-element (`::part(content)::before`) nor a
  host-level one (`vaadin-side-nav-item::before`) reliably renders on this component — confirmed by trying both against
  the real app. Active state is now signaled by `background`/`color` (tint + accent-colored text) alone; see
  `claude/hackathon-mocks-and-decisions.md` entry #42 for the full attempt-by-attempt trail and the final `shell.css`
  rule. **Shell spacing/type/glyph pass — built and confirmed (2026-12-31):** nav-item row height fixed at 36px (was
  inconsistent, varying with each row's own content), "Reference Data" section-label gap changed to 16px above / 8px
  below (was ~18px/4px), brand wordmark and page `<h1>` moved to Manrope 800 (was Inter/Manrope 700, completing the
  Manrope-for-headings rule in entry #35 for these two elements), and nav icons given a fixed 20×20 alignment box via
  `.hb-navicowrap` (icons themselves stay 17×17/1.8px-stroke; `MainLayout.java` gained a plain `navIcon(String)` helper
  alongside the existing badge-carrying `templateIcon(String)`, used for the 5 non-templated nav items). No
  background-color or component change (two-zone white-chrome/`#F2F2F4`-content system from entry #41 is untouched; no
  new chip/card/avatar). See `claude/hackathon-mocks-and-decisions.md` entry #43 for the full comparison process, exact
  values, and the final `shell.css`/`page.css`/`MainLayout.java` diff — confirmed against a screenshot of the real
  running app.
- The real nav shell is a single `@Layout`-annotated `AppLayout` subclass (`MainLayout`), not per-view duplicated
  markup — unlike the Design-canvas mockup boards, which necessarily repeat the sidebar/topbar HTML in every `.dc.html`
  file because the canvas tool has no shared-layout concept. `@Layout` makes one `MainLayout` the automatic parent of
  every `@Route` view; the sidebar becomes a `SideNav`/`SideNavItem` tree (Vaadin's own equivalent of our `.hb-navitem`
  list, with built-in active-route highlighting) placed via `addToDrawer(...)`, and the sticky top bar's content goes
  via `addToNavbar(...)`. The mockup boards remain the authoritative visual/content spec for that one real component,
  not a second thing to keep in sync by hand. Two items the mockups don't cover and that need an explicit call when
  `MainLayout` is built: (1) the clone-glyph badge on Rubric Templates/Problem Statement Library icons isn't a
  `SideNavItem` built-in — it's a small custom icon component slotted in, same as designed; (2) `AppLayout`'s default
  responsive drawer-collapse (to a hamburger menu) is left in place unless the user says otherwise, since no
  responsive/mobile variant was designed for this admin tool and the default behavior is harmless on desktop-only
  usage — worth a one-line override only if the user wants the sidebar to never collapse.
- Candidate-facing screens (view use case, upload a doc, submit a repo link) are simple enough that Vaadin's component
  set (Upload, forms, grids) covers them without needing SPA-level interactivity.
- Downside to accept: Vaadin server-side state means slightly higher server memory per session and less natural if you
  ever want a public marketing-style candidate site — but that's not what's being built here.

If venue connectivity for the candidate-facing views turns out to be flakier than expected, the fallback is a thin,
separate static page for just candidate self-service, talking to the same backend over REST — worth flagging as a
phase-2 decision point rather than deciding now.

## 3. Core data model

Entities (simplified, FK relationships implied):

- `HackathonEvent` (name, type: COLLEGE | INTERNAL_OPEN, visibility: PUBLIC | PRIVATE, status — derived: moves Draft →
  Active when the admin finishes the full setup flow (the Problem Statements step), not from any stage's own open date;
  start/end, notes). No `venue list` field — a hackathon's venues are implied by its squads (venue now lives on `Squad`,
  one per squad).
- `SkillCluster` (id bigint identity, name — non-blank, unique ignoring case via an index on `lower(name)`) — reusable
  master data; shared vocabulary across `Squad`, `PanelMember` expertise, `Rubric`, and `ProblemStatement` — one
  taxonomy, not separate tag sets per screen. **Now the org's own fixed, externally-maintained list**, not sample
  values: 10 fine-grained Java-stack values ("Java + Spring Boot + REST", "+ Cloud", "+ DevOps", "+ Cloud + DevOps", "+
  React", "+ Angular", "+ Microservice", "+ Messaging", "Java + Python + Spring Boot", "Java + SQL") plus 2 values that
  remain broad for now pending their own fine-grained lists ("C# + Angular", "React + Node.js") — 12 total. Existing
  content previously tagged under the old broad "Java + Spring Boot" bucket was remapped to "Java + Spring Boot + REST"
  as a one-time default. Seeded by migration `V2__seed_skill_clusters.sql`. Rename is allowed (also when in use);
  removal is unrestricted until referencing tables exist, after which it must be blocked or re-pointed (still open).
- `Venue` (name, kind: COLLEGE | OFFICE | REMOTE, city, state — both required for COLLEGE and OFFICE, null only for REMOTE, enforced by the service and a CHECK constraint, decided 2027-01-02) — reusable master data, reused across
  hackathons by name only (nothing else currently hangs off a specific venue — no contact person, no per-venue notes —
  so it stays a simple reusable label, not a richer profile). **`Institution` has been dropped as a separate entity.** A
  College-type hackathon has exactly one venue for its whole duration, and that venue *is* the college — confirmed
  against real practice: venue and institution are never two separate facts, always one college per hackathon. A fully
  remote squad still gets a `Venue` row (kind `REMOTE`, name like "Vijayawada — Remote") rather than a null venue, since
  nothing else about the process changes for a remote squad. `Squad.venue_id` is the only place venue is actually used
  operationally (see `Squad` below); `HackathonEvent` itself still carries no venue field.
- `Candidate` (name, email, phone, attendance_mode: ON_SITE | REMOTE, reported_skill_cluster_id nullable,
  final_decision: SELECTED | NOT_SELECTED | nullable) — `institution_id` is dropped along with the `Institution` entity
  (see `Venue` above); a College candidate's institution is simply their hackathon's one `Venue`.
  `reported_skill_cluster_id` holds this candidate's own value as read from the import/batch file, used only to detect a
  mismatch against their squad's `skill_cluster_id`. `final_decision` is the panel's end-of-day holistic call, confirmed
  as a genuinely separate judgment from the numeric scores, not derived from them — selection may be all, some, or none
  of a squad, decided on everything observed through the day. It's what HR actually acts on, recorded alongside — not
  instead of — the stage scores and notes.
- `Squad` (hackathon_id, venue_id, name, capacity, skill_cluster_id) ←→ `Candidate` (many-to-many via
  `SquadMembership`) — **no squad-lead flag**: a squad-lead concept was considered and explicitly dropped from scope for
  now, since there's no concrete use for it yet. A squad's venue and skill cluster are fixed at formation (a fully
  remote squad gets a `Venue` row of kind `REMOTE` just like an on-site one, never a null venue); a squad's "needs a
  remote-capable panelist" requirement is *derived* from whether any member's `attendance_mode` is REMOTE, not stored
  directly. For a College hackathon, `Squad.name` commonly comes straight from the roster-import file rather than being
  admin-authored: the import preserves whatever squad names the institution already assigned (e.g. "Code Rangers"),
  auto-creating a squad on first sight of a new name and auto-assigning any row with a blank squad name into an existing
  or new squad without exceeding capacity. A named squad that would exceed capacity, or whose members disagree on
  `skill_cluster_id` (derived as the majority value among that squad's imported rows), is flagged for manual admin
  resolution rather than silently split, capped, or guessed at. **A re-uploaded College roster file is a merge/upsert,
  not a replace or a blind append**: rows are matched to existing candidates by email — a match updates that candidate's
  fields (name, squad name, skill cluster, etc.) in place; an unmatched row is inserted as new; an existing candidate
  not present in the new file is left untouched (never silently removed) — this is the correction path a college sending
  a cleaned-up roster actually needs. For an Internal/Open-Invite hackathon, squads are instead built up through
  repeated batch uploads (no squad-name column in that file — there's no external roster to preserve) plus an occasional
  manual add; a lightweight `RegistrationBatch` (hackathon_id, uploaded_at, candidate_count) record backs the one-line
  "last batch / batch count" indicator on that screen, and `Candidate` carries a nullable `batch_id` (or a "manual"
  source tag) rather than a full per-batch audit log. **If a batch's auto-assign run leaves candidates unplaced because
  every squad is full, it stops and flags them** (a visible "N unplaced" indicator) rather than auto-creating a new
  squad — the admin resolves it manually, either by adding a squad or waiting for capacity in the next batch.
- `PanelMember` — **reusable master data, not hackathon-scoped** (no `hackathon_id`): name, sap_id — required,
  internal-employee ID, scoped to Panel Member only for now; `Candidate` has no equivalent field, email,
  expertise_skill_cluster_ids[] — same `SkillCluster` reference data as `Squad`/`Rubric`, not free text, home_venue_id
  nullable/informational only, can_judge_remote: bool. Reused across hackathons via a standalone Panel Directory, the
  same pattern as `Venue` and `SkillCluster`.
- `PanelAssignment` (hackathon_id, squad_id, panel_member_id) — the per-hackathon many-to-many join between `Squad` and
  the global `PanelMember` directory. Confirmed that a single panelist is routinely assigned to more than one squad (
  "one panel to multiple squads" is the norm, not an edge case), so no 1:1 cap is enforced. Auto-assign (round robin,
  grouped by skill cluster so repeat assignments spread across the matching panelist pool rather than always picking the
  same one) honors the squad's derived remote-capable requirement above — it won't silently leave that requirement
  unmet; a squad it can't fully satisfy automatically is flagged for manual resolution, and auto-assign only ever fills
  a squad that currently has zero panelists, never silently overwriting a manual assignment. **Reassigning or swapping a
  panelist on a squad is audit-logged**, the same `AuditLog` that already covers scoring changes (actor, before/after
  panelist, timestamp) — assignment changes matter for the same "who did what, when" reasons scoring ones do.
  Implemented in the working prototype as a one-click "Swap" (pick the replacement, one combined audit entry) distinct
  from a plain "Remove" + separate "+ Assign" (each its own audit entry), since the decision specifically calls out swap
  as its own flow, not just remove-then-add.
- `ProblemStatement` (hackathon_id, skill_cluster_id, title, summary, business_context, objectives[], domain_data_spec,
  file_ref nullable, locked: bool — default false) — admin uploads or authors multiple per Skill Cluster (e.g. a
  comparable-but-distinct pair like "Order Management REST Service" / "Leave Management REST Service" for Java + Spring
  Boot); any squad in that cluster can pick any statement — **the pool is shared, first-come, and duplicate picks across
  squads are fine** (no 1:1 reservation, no requirement that pool size track squad count). `SquadProblemSelection`
  (squad_id, problem_statement_id, selected_at) — the actual pick, recorded on a later Candidate/Squad-facing screen
  (not yet mocked; the Admin flow only covers authoring the pool). **A statement becomes locked (read-only) the moment
  any squad selects it** — `locked` flips to true on the first `SquadProblemSelection` row created against it, so the
  admin can't edit or remove a statement out from under a squad that's already seen and picked it; an unpicked statement
  in the same pool can still be freely edited or removed.
- `StageType` (name, is_scored: bool) — reusable master data, the same shape of reuse as `SkillCluster`: a small,
  admin-managed list of the kinds of stage a hackathon can have (e.g. Problem Selection, Form Submission, Demo /
  Interview), open to the org adding new kinds over time rather than a hardcoded enum. `is_scored` is now itself a field
  on the reference record, not a separate hardcoded list in code — it decides whether a `Stage` of this type counts
  toward the hackathon's weighted score and needs a `Rubric`; Problem Selection, for instance, is `is_scored: false`.
  `RubricTemplate` (see the reference-data-library direction in `claude/hackathon-mocks-and-decisions.md`) is grouped by
  `StageType` the same way, via `stage_type_id`.
- `Stage` (hackathon_id, name, stage_type_id — FK to `StageType`, submission_level: enum{Team, Individual}, order,
  weight_pct — this stage's share of the overall hackathon score; a 0%-weight stage like Problem Selection runs but
  doesn't count, opens_after_stage_id nullable, show_ai_advisory: bool, locked_at nullable — set once scoring starts,
  status-lifecycle config) — stage *lifecycle* is config, not a hardcoded enum baked into logic, so new stage types
  don't require a schema change (see `StageType` above). **Stage weights must sum to exactly 100% across a hackathon's
  stages before the admin can leave the Stages & Rubric step** — structurally blocked, not a dismissible warning; the
  running-total badge turns from amber to green only at 100%, and the step's "Continue" action stays disabled until
  then.
- `Submission` (stage_id, squad_id or candidate_id, version, artifact_refs[], repo_url, submitted_at, review_status:
  nullable, only meaningful for the design-doc stage — REVIEW | RETRY | REJECTED | ACCEPTED) — append-only versions,
  never overwritten; "current" is the latest version per (stage, submitter). The design stage alone has a confirmed
  real-world retry loop: the panel can set `RETRY` as many times as needed within the design window, the squad fixes and
  resubmits a new version, and `REJECTED`/`ACCEPTED` are both terminal for that stage. The code-submission stage is
  one-shot by contrast — the day's time constraints don't allow for it — so `review_status` simply stays unused there.
  What a mid-day `REJECTED` design actually does to a squad's day (stop there vs. continue to implementation regardless)
  is still open — see Section 7.
- `Rubric` (stage_id, skill_cluster_id, criteria: [{ name, weight_pct, scored_against: SQUAD | CANDIDATE }]) —
  configurable per stage/skill-cluster, not fixed. This is a separate, finer-grained weighting from `Stage.weight_pct`
  above: criteria weights distribute 100% *within* a stage's own score; stage weight_pct distributes 100% *across*
  stages for the overall hackathon score. Confirmed against a comparable tool already in real use: criteria genuinely
  differ by stage and are generic within a skill cluster rather than authored per problem statement, and
  `scored_against` is what decides whether the panel sees one shared number for the whole squad or a number per
  candidate — candidates are only meaningfully differentiated where a real per-person signal exists (see `ScoreEntry`
  and `AIReview` below), not by default. **Rubric criteria weights are structurally enforced to 100% within a stage**,
  the same as `Stage.weight_pct` above — same blocking rule, same running-total badge pattern, one badge per level.
  **Rollup for a CANDIDATE-scored stage into the squad's overall ranking is a simple average of that stage's member
  scores** — straightforward, explainable, and consistent with everything else here being a plain, auditable number
  rather than a weighted or best-of calculation.
- `ScoreEntry` (stage_id, submission_version_id, scorer_id, scored_entity: squad_id or candidate_id per the rubric
  criterion's `scored_against`, criterion scores, total, notes: text nullable, timestamp) — append-only; a "revise
  score" action inserts a new row and flips a `superseded_by` pointer rather than updating in place, so the audit trail
  is structurally impossible to lose. `notes` is the panel's own written justification, confirmed as something panel
  members actually need rather than optional polish — without it, a bare number is hard to defend later. It's filled
  progressively through the day (jotted after each phase) with the numeric criterion scores only locked in once, at
  day's end — matching how this is actually done today, on paper/Excel.
- `AIReview` (submission_version_id, kind: {DesignReview, CodeReview}, payload: structured JSON, generated_at,
  draft_score_entry_id nullable) — generated the moment a submission comes in, not on demand, so it's ready before the
  panel sits down with the squad. Payload shape differs by kind, grounded in a comparable tool already in real use:
    - **Both kinds**: `assessment` (a short, problem-statement-aware paragraph), `what_to_improve[]` (specific,
      actionable points — the panel's probe list), `strengths[]`.
    - **CodeReview only**: `authorship_signals` — not a single confident verdict, but three separate evidence lists:
      `may_indicate_assistance[]` (each item: evidence + an explicit non-proof caveat, e.g. a large single-commit code
      dump), `style_observations[]` (explicitly non-authoritative on their own), `iterative_development[]`
      (counter-evidence of genuine incremental human work) — deliberately balanced rather than a verdict, since this
      kind of detector's reliability is still unproven even in the tool used as a reference; plus `tech_stack_breakdown`
      and `contribution_by_candidate[]` (% of lines added per matched GitHub identity) — the real signal that lets
      individual `ScoreEntry` rows differ at the code stage.
    - Both kinds may also produce a **draft `ScoreEntry`** (one shared draft for a SQUAD-scored stage, one per candidate
      for a CANDIDATE-scored stage where `contribution_by_candidate` gives a basis to differ), pre-filled against the
      stage's rubric criteria. **This is a deliberate change from this proposal's original advisory-only, no-write-path
      design.** The panel reviews, edits, or accepts each draft rather than entering numbers from scratch — explicitly
      what was asked for: not having to check everything personally, just the points the tool surfaces. The draft never
      becomes a real `ScoreEntry` until a human panel member confirms it; it stays marked `draft: true` until then, and
      `AuditLog` records who converted it.
- `PanelDiscussionMeeting` (squad_id, stage_id, meeting_link, scheduled_at nullable, reminder_sent_at nullable) —
  deliberately lightweight: no calendar/video integration. The admin/panel pastes a link to a meeting already created
  elsewhere (Teams or similar); the platform's only job is to hold that link, show a schedule prompt until it's set, and
  fire a reminder before the scheduled time. Needed only for the remote case — an on-site squad has no equivalent
  record.
- `AuditLog` (actor, action, entity, before/after, timestamp) — covers scoring changes and anything else that needs "who
  did what, when"

## 4. AI evaluation pipeline

Pluggable, interface-first, since the brief calls for swappable providers:

```
interface SubmissionAnalyzer {
    AnalysisResult analyze(SubmissionContext ctx);
}

// implementations composed, not inherited:
StaticAnalysisAnalyzer   // complexity, duplication, lint signals (SonarQube API or equivalent)
AiContentHeuristicsAnalyzer // commit cadence, stylistic uniformity, boilerplate signatures
LlmReviewAnalyzer        // sends design doc + curated repo subset to an LLM behind a ProviderClient interface
```

An orchestrator runs these (in parallel where possible) the moment a design or code submission comes in — not on
demand — writes an `AIReview` record, and, per the updated `AIReview` design in Section 3, may also write a draft
`ScoreEntry` per scored entity, explicitly marked `draft: true` until a human panel member reviews and confirms it.
Trigger via Spring's `@Async` + a durable job table (or a lightweight queue like a DB-backed outbox) rather than an
in-memory queue, so a crash mid-analysis doesn't silently drop a review — panel members are relying on this briefing
before they sit down with a squad.

`LlmReviewAnalyzer` takes a provider interface so the LLM vendor is a config choice, not a code dependency. Curating
"repo contents" for the LLM call matters more than it sounds: send commit history + diffs + key files, not a full repo
dump, both for cost and because dumping everything degrades review quality.

The authorship/AI-detection output deliberately avoids a single confidence score or verdict — it surfaces balanced
evidence instead (see `AIReview`'s `authorship_signals` in Section 3), because this kind of detection is still unproven
enough, even in tools already piloted for the same purpose, that a bare verdict would invite more trust than it's
earned. The evidence-based framing is intentional design, not a placeholder for a future verdict feature.

## 5. GitHub integration

Read-only, via the GitHub REST/GraphQL API: repo metadata, commit list, per-contributor line/commit stats (to support
the individual-contribution interview in stage 4). Use **scheduled polling** as the primary mechanism (every few minutes
during active code-submission windows) rather than relying solely on webhooks — venue networks are the unreliable leg
here, and a webhook delivery that's missed because of a flaky connection is invisible; polling self-heals. Webhooks can
still be layered on as a low-latency optimization where connectivity allows.

## 6. Deployment

- Containerized Spring Boot app + Postgres (relational fit for the versioned/audited data above) + object storage
  (S3-compatible) for uploaded design docs/PPTs.
- No offline-first design (per brief), but reporting views should be cacheable server-side so a brief connectivity drop
  during a demo doesn't blank the panel member's screen mid-session — read-through cache on report queries, not a hard
  requirement for v1.
- CI/CD: straightforward given existing team tooling (GitHub Actions).

## 7. Open questions carried over from the brief (unresolved, need a decision before Phase 1 locks in)

- Rubric structure: fixed vs fully configurable per event/use-case — resolved to configurable per stage/skill-cluster
  (see `Rubric` above); still needs sign-off since it affects UI complexity.
- Problem-statement authoring is resolved at the data-model level (admin uploads multiple `ProblemStatement` rows per
  Skill Cluster, squad picks one); same-cluster reuse, and locking on pick, are now resolved too (see `ProblemStatement`
  above) — the one sub-question left open is whether a minimum statement-count-per-cluster is enforced before the admin
  can finish setup.
- What "Public" visibility on a `HackathonEvent` actually unlocks (an open leaderboard, a public landing page, something
  else) — not yet designed.
- Candidate visibility into their own scores — affects `ScoreEntry` read-permission design now rather than later.
- Calendar integration (Outlook/Google) vs in-platform slot picker for call scheduling.
- Data retention policy for college-hackathon candidate data.
- Multi-tenancy: single deployment with `hackathon_id` partitioning (assumed above) vs per-event isolation.
- AI-evaluation pipeline configuration per hackathon (explicit Admin permission in the brief) — deferred past the
  current mock set; phased to Phase 3 below.
- What actually happens to a squad's day when their design submission is `REJECTED` mid-day — stop there, or continue to
  implementation regardless since the schedule has to keep moving? Genuinely undecided even by the team today, not just
  by this proposal.
- Whether a hackathon running the same calendar day across multiple cities/venues should ever be visually or
  operationally grouped under a lightweight "program" label, even though no data needs to roll up between them —
  considered and explicitly not needed for now (each city's visit is its own self-contained hackathon record; any
  cross-event rollup is a manager's own manual work), but worth revisiting if reporting needs change later.

## 8. Phasing (matches brief Section 8)

1. **Foundation**: identity, hackathon-core, submissions (basic), Vaadin admin shell + candidate self-service views.
2. **Scoring & reporting core**: rubrics, scoring with audit trail, the three report views, exports.
3. **AI evaluation layer**: pipeline above, surfaced as advisory panel briefing.
4. **Polish & scale**: call scheduling, notifications, cross-hackathon analytics.
