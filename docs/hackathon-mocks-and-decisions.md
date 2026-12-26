# Hackathon Platform — Admin UI Mocks & Decision Log

Status: living log, last updated 2026-12-26 (entries added through #38 — REST API & Spring Security shape reserved,
entry #37; fully separate UI/API processes considered and rejected, entry #38)

Companion to `architecture-proposal.md` (system architecture) and `hackathon-platform-brief.md` (original brief). This
doc tracks **what's been mocked, in what order, and why** — the reasoning behind every design call, so the "why" isn't
lost once the pixels are forgotten.

For actual visual styling (not covered here — these mocks are deliberately low-fidelity/unstyled by design) see
`visual-direction-reference.md`, a separate artifact exploring color/type/component treatment for the Create Hackathon
screen.

**How the user reviews visual work (decided 2026-12-24):** the user does not open the Claude Design-canvas artifact
viewer inside the Claude app to look at boards, and never will. Every time visual-direction boards are built or changed,
the deliverable is a single self-contained `.html` file — no `support.js`/`x-dc` runtime dependency, no Design-canvas
type files — combining all current boards with simple same-page JS navigation between them (buttons/links that actually
switch which board is shown, standing in for the boards' otherwise-static `href="#"` nav), sent directly as a file. This
file is produced fresh after every visual change and is the user's one and only way of checking the work — not a "just
in case" extra. The artifact itself (the Design-canvas, multi-board, multi-file project) is still built, published, and
verified in the artifact emulator as before, since that's what keeps `canvas.json`/the boards/the docs consistent and
gives a way to verify rendering without the user's involvement — the combined single-file export is an additional,
always-produced output layered on top of that, not a replacement for the underlying artifact workflow.

**Live artifact:** "Hackathon Platform — Admin UI Mocks" — a Claude Design-type (canvas) artifact, 13 artboards,
low-fidelity by design (the real build will use the user's own Vaadin/Frost "Bad Programmer" design system — not styled
to match here). The 13 artboards: Mock 0 (Hackathons list/home, entry point) + the 6-step Admin wizard (Mocks 1–6, with
3a/3b as branch alternates = 7 boards) + 5 standalone reference-data/template-library screens (Settings — Skill
Clusters, Venues, Panel Directory, Rubric Templates, Problem Statement Library).

## How this is organized

The mocks cover the **Admin setup flow**, in the fixed order an admin actually walks through it, plus the surrounding
screens that flow needed once it stopped being a single, self-contained wizard: a Hackathons list to land on and resume
from, and standalone reference-data/template screens reached from the wizard via drawer links. Each wizard step is shown
on a 6-step progress strip on every wizard screen; completed steps are now clickable with a one-line summary (see
"Wizard progress" below). Candidate-facing and Panel-facing screens (viewing a use case, submitting a doc, scoring a
squad) are out of scope for this mock set and not yet designed.

## Admin wizard step order — reordered (2026-12-24)

The 6 admin setup steps are no longer in the order the original mocks (table just below) and the working prototype were
first built in. Confirmed order now:

1. Create Hackathon
2. Venues
3. **Stages & Rubric** (moved up from 5)
4. **Problem Statements** (moved up from 6)
5. **Candidate Intake** (moved down from 3)
6. **Panel Assignment** (moved down from 4)

**Why:** the only two steps with a genuine data dependency on something earlier are Candidate Intake (needs Venues,
since a squad needs a venue) and Panel Assignment (needs squads, which only exist once Candidate Intake has formed
them) — so those two must stay in that relative order. Stages & Rubric and Problem Statements have no hard dependency on
candidates or squads at all; they define the shape of judging and the content pool, not who's competing or judging.
Moving them earlier groups "what is this hackathon" ahead of "who's in it," which is what felt off about the original
order.

**Consequence for the type-lock rule:** the existing "type locks once step 3 is first reached" rule was anchored to a
step *number* that has since changed meaning. The rule itself is unaffected — it was always really about Candidate
Intake specifically (type-lock makes sense once squads start forming, not at some arbitrary step index) — it now locks
once **Candidate Intake (now step 5)** is first reached, not step 3.

## Core design decisions (cumulative, across all mocks)

1. **Venue lives on `Squad`, not on `HackathonEvent`.** A hackathon's venues are implied by its squads (one venue per
   squad), not a separate list field on the event.
2. **Skill Cluster is one shared taxonomy**, not per-screen tag sets — a 12-value org-maintained Java-stack taxonomy (10
   fine-grained + 2 broad), used for a squad's cluster, a panel member's expertise tags, a rubric's scope, and a problem
   statement's grouping.
3. **Draft → Active is an explicit action, not a derived state.** Finishing the Problem Statements step is what flips
   the hackathon from Draft to Active.
4. **A squad's "needs a remote-capable panelist" requirement is derived, not stored.** Computed from whether any
   `SquadMembership` has `attendance_mode = REMOTE`. Auto-assign must honor this.
5. **Stage weighting and rubric-criteria weighting are two different levels**, both structurally enforced to sum to 100%
   (stage weights across stages; rubric criteria weights within a stage).
6. **Problem statements are admin-authored per Skill Cluster, not per squad.** Any squad in that cluster can pick any
   statement from the shared pool (first-come, duplicates allowed); a statement locks (read-only) the instant any squad
   picks it.
7. **The actual pick-a-problem-statement screen is Candidate/Squad-facing and out of scope** for the Admin mocks — only
   the Admin pool-authoring side is built.
8. **Visibility (Public/Private) is a simple toggle on `HackathonEvent`**; what "Public" actually unlocks is explicitly
   not yet designed.
9. **A placeholder reference-data glyph (stacked-layers icon)** marks reference-data screens/links app-wide — explicitly
   a placeholder, to be replaced later.
10. **`Institution` is merged into `Venue`** (with a `kind: COLLEGE | OFFICE | REMOTE` field) — a College hackathon has
    exactly one venue for its whole run, and that venue *is* the college; confirmed against real practice after an
    earlier (reversed) decision kept them separate.
11. *(superseded — see #13)*
12. **Panel Member has a required SAP ID (internal employee ID) field**, scoped to Panel Member only.
13. **Skill Cluster replaced with the org's own fixed 12-value taxonomy** (10 fine-grained Java values + 2 still-broad
    non-Java values), retiring the earlier 3-value sample list and the separate per-candidate "Skill" field.
14. **Rubric criteria are generic within a skill cluster, not authored per problem statement**, and `scored_against`
    (SQUAD | CANDIDATE) reflects real-signal availability, not a free authoring choice — grounded in screenshots of a
    comparable tool already in real use.
15. **`AIReview` is an active co-pilot, not a passive advisory note** — it may seed a draft, editable `ScoreEntry`, and
    its authorship/AI-detection output is three separate balanced evidence lists, never a single confidence score.
16. *(see #10 — Institution merged into Venue)*
17. **New entities from a process-discovery conversation:** `Candidate.final_decision` (Selected/Not Selected, a
    separate holistic call from the numeric scores), `Submission.review_status` (a design-stage-only
    Review→Retry→Accept/Reject loop), and `PanelDiscussionMeeting` (a bare meeting link + reminder, no calendar/video
    integration).
18. **Squad-lead dropped from scope.** No concrete use for it yet.
19. **Six Admin-flow gaps resolved in one pass:** (a) re-uploaded College roster is a merge/upsert by email; (b) stage
    and rubric-criteria weights are both structurally blocked at 100%; (c) unplaced auto-assign candidates stop and flag
    rather than auto-creating a squad; (d) panelist reassignment/swap is audit-logged; (e) a CANDIDATE-scored stage
    rolls up into squad ranking as a plain average; (f) the problem-statement pool is shared/first-come, locking on
    first pick.

## Reference data vs. hackathon-scoped data — redesign direction

Skill Cluster, Venue, and Panel Member are reusable master data — standalone CRUD/directory screens outside the wizard,
with an inline picker + "+ Quick add" escape hatch from wizard steps. Rubric and Problem Statement use a **template
library + per-event clone-and-edit** pattern: a global template/library entity (`RubricTemplate`,
`ProblemStatementTemplate`) plus a per-hackathon instance with a nullable `cloned_from_template_id`, cloned then freely
edited (snapshot, not a live link). Candidate stays inline/hackathon-scoped — a fresh roster each event, not a reusable
pool.

Navigation between the wizard and reference-data views uses an **in-place modal/drawer** (not a new tab, not full-page
navigation with wizard draft-autosave), reusing the same list+form component the standalone reference page uses.

## Wizard progress — auto-save, resume, and visual flow

`HackathonEvent.current_step` (or `furthest_step_reached`) backs resume; most of "auto-save" falls out of each step
persisting its own entities immediately. The Hackathons list/home screen shows Draft (with a progress indicator and
"Resume setup →"), Active, and Completed hackathons. The progress strip is a clickable stepper with a one-line
status/summary badge per completed step (e.g. "Venues — 3 added"). `type` (College vs. Internal-Open) locks once
Candidate Intake is first reached, resolving the earlier "type-lock timing" question as a side effect.

## Status: built in the working prototype

The full 6-step Admin wizard is built end-to-end in a separate working-prototype artifact (plain HTML/CSS/JS,
`localStorage`, no backend) — see `working-prototype-reference.md` for the complete screen list and structural rules
baked into it. The Design-canvas low-fidelity mock set (13 artboards) and a separate, styled "visual direction" artifact
(see `visual-direction-reference.md`) also both exist, covering the same screens at different fidelity levels, built and
refined across many rounds of discussion documented in the full chronological log kept in this project's claude.ai
workspace.

## Chronological decision log — summary

The full, detailed chronological log (36 entries) covering every design round — the initial 6-mock build, the
full-review gap-closing pass, the reference-data-vs-inline redesign, wizard reorder, rendering-bug fixes, the Skill
Cluster taxonomy replacement, the working-prototype build (all 6 wizard steps, Stage Types as its own reference entity,
Panel Assignment with audit-logged swap/remove and remote-capable-aware auto-assign), the visual-direction styling work
(stepper redesign, nav-shell sample, board retirement, content-wrapper centering fix, Manrope typography decision), and
finally the tech-stack finalization and real-implementation handoff — lives in this project's claude.ai workspace copy
of this file. The key outcome relevant to the real build is **entry #36**, reproduced below in full since it's the
decision this export bundle exists to carry forward:

---

**36. Tech stack finalized for the real implementation, and the move out of this claude.ai Project into IntelliJ IDEA +
Claude Code begun.** User confirmed the full stack: Vaadin Flow 25.4.0, Spring Boot 4.2.0, Java 21, Maven 3.10.3,
PostgreSQL 19, Flyway, Docker, Testcontainers, JUnit 6, Mockito — all verified as current, already-shipped releases, not
assumptions. Three follow-up questions resolved in sequence:

- **Spring Modulith timing** — confirmed deferred, not adopted up front: package-by-feature enforced by convention
  first, Modulith introduced later only once `ApplicationModules.verify()` or the event-publication registry is actually
  needed (both bolt on without restructuring).
- **Early mock/trial-and-error material** — confirmed unnecessary to carry into the new project. Only the settled state
  travels: the recipe in `visual-direction-reference.md`, the *current* (non-retired) board markup in
  `visual-direction-source-snapshot.md`, the decision log in this file, and the combined preview HTML — the retired
  deep-violet board, the frozen GUVI reference, and the four rejected typography candidates (A/C/D/E) are explicitly
  left behind as archive-only, not re-read for the real build.
- **Persistence model** — Spring Data JPA vs. Spring Data JDBC vs. plain JDBC, then narrowed to JPA+jOOQ vs. Spring Data
  JDBC once the user named their original assumption. First pass leaned on the user's unfamiliarity with Spring Data
  JDBC as a factor; user correctly called this out as not a technical argument, and it was retracted. Re-examined on
  merits alone, including a direct Context7 check against Spring Data Relational's own docs: Spring Data JDBC deletes
  and reinserts an aggregate's entire child collection on every save (no diffing — confirmed in the framework's own
  docs, not assumption), a real and permanent cost for `RubricTemplate`/`Rubric` and `ProblemStatement`'s editable child
  rows (criteria, line items), though irrelevant for flat reference-data aggregates. **Decided: Spring Data JPA (
  writes) + jOOQ (reads), the user's original instinct** — JPA's dirty-checking handles incremental child-collection
  edits for free; jOOQ (free, Apache 2.0, under its Open Source Edition for PostgreSQL) covers the reporting/Grid-read
  side. Standing rule to carry into the real build: **JPA entities never reach a Vaadin view** — `Grid`/`Binder` bind
  only to jOOQ records or DTOs, which keeps Vaadin's classic lazy-loading/detached-entity pitfall out of the picture
  without needing Spring Data JDBC's stricter aggregate model to enforce it. See `architecture-proposal.md` section 1a
  for the full writeup.
- Export/migration plan discussed (how to carry the docs + preview HTML into the new repo's `/docs` folder and a root
  `CLAUDE.md` so Claude Code in IntelliJ has this project's context) — this export bundle is that plan, carried out.

---

**37. REST API and Spring Security reserved for later, not built now.** Prompted by a question about why some sample
Vaadin apps show a separate API port (8081) alongside the UI port (8080), and others don't — clarified first that a
plain Vaadin Flow app (ours) has no separate API by design: the server renders components and talks to the browser over
its own protocol in the same JVM, so "one port, no explicit API" is the normal case; a split 8080/8081 sample is either
a Hilla app in dev mode or a deliberately separate REST module, neither of which is what we're building. Follow-up: a
real REST API will eventually be needed (webhooks, possibly external/mobile consumers), and it needs its own paths
(`/api/**` vs. the Vaadin app), its own Spring Security configuration, and proper request/response DTOs rather than a
"backend for frontend." Confirmed as the right instinct to reserve now rather than retrofit later. Verified against
Vaadin's own docs (via Context7, not assumed): a custom `/api/` base path plus a separate security configuration is
normally sufficient without changing `vaadin.url-mapping`, and the standard coexistence pattern is two ordered
`SecurityFilterChain` beans — a stateless, token-authenticated chain matched to `/api/**` at a lower `@Order` (tried
first), and Vaadin's own stateful, session/CSRF chain left unordered so it matches everything else last. The actual fix
for "backend for frontend" is a service-layer rule, not a routing one: the application/service layer stays UI-agnostic
(no `Grid`-shaped or screen-shaped return types), so Vaadin views and REST controllers can each map the *same* service
calls into their own edge-specific DTOs — extending "JPA entities never reach a Vaadin view" to "JPA entities never
cross either edge." Also answered directly: the current design is not architecturally a backend-for-frontend (no
separate frontend process, no HTTP hop between UI and backend), but the service layer could still behave like one if
left unchecked — which the UI-agnostic rule prevents. **Status: decided and recorded (`architecture-proposal.md` section
1b) — nothing built yet.** No REST controllers, token-auth mechanism, or DTOs exist; only the two-filter-chain shape and
the service-layer rule are locked in as constraints on how the rest of the app gets built.

---

**38. Fully separate UI/API processes considered and explicitly rejected (not just deferred).** Following entry #37,
user shared a screenshot of a stronger separation: a root Maven project building two independent Spring Boot processes —
the Vaadin UI module with no direct access to the service/persistence layer at all, reaching the database only via REST
calls (Spring `RestClient`) to a separate API module that alone talks to Postgres, with its own UI-side DTOs for that
contract. Evaluated directly rather than adopted on the strength of the diagram: it's a genuinely stronger enforcement
of "no backend-for-frontend" (a real network boundary instead of a service-layer convention), but it reopens the
already-decided "modular monolith, not microservices" call in `architecture-proposal.md` Section 1 — the same
bounded-load/small-team reasoning there still argues against it. Concretely rejected because every Vaadin screen
interaction (every `Grid` load, every form save, every wizard step) would become a network round-trip rather than an
in-process call, there's no shared transaction boundary across the two processes (a problem for wizard steps that write
several related rows atomically, e.g. Stages & Rubric), it doubles the deployables to run and keep in lockstep, and —
until a second real consumer exists — it would actually make the Vaadin module *more* of a backend-for-frontend, not
less, just behind a formal wire. User agreed the trade-off is too much for this app. **Decision: stay with the
single-process, two-filter-chain shape from entry #37/`architecture-proposal.md` section 1b; the rejected two-process
architecture is recorded in full (with pros/cons) in a new section 1c of the same doc, explicitly as a
reconsider-if-needed option** — e.g. if a concrete second consumer or an independent-scaling need for the API shows up
later — not as something to build speculatively now.
