# Hackathon Platform — Admin UI Mocks & Decision Log

Status: living log, last updated 2026-12-31 (entries added through #44 — UI/UX review pass: accessibility, tokens fed to
Aura, responsive rules, page titles, with its open decisions, entry #44; earlier through #43 — REST API & Spring
Security shape reserved,
entry #37; fully separate UI/API processes considered and rejected, entry #38; Dockerfile vs. compose.yaml decided,
entry #39; Aura's `font-smoothing: antialiased` found to thin sidebar text vs. the static mock, reset to browser default
app-wide, entry #40; shell borders removed and content-area background bumped to `#F2F2F4` for background-only zone
separation, with an outer-rounded-shell idea considered and explicitly reversed, entry #41; sidebar active-item shape
rounded to match the recipe, and the left accent bar explored at length then dropped entirely — tint + accent-colored
text/icon alone now signal "active", entry #42; sidebar/shell spacing, type-scale and glyph-alignment pass built and
confirmed — consistent row heights, asymmetric section-label spacing, Manrope for the brand wordmark and page H1,
normalized icon boxes, entry #43). Earlier note, preserved for history: after the process-discovery round, the user
confirmed the Admin flow (not the new Panel/AI surface) is the priority: finish closing its remaining open questions
before starting any Panel-facing work; that round (2026-12-23) resolved all eight of those.

Companion to `claude/architecture-proposal.md` (system architecture) and `hackathon-platform-brief.md` (original brief).
This doc tracks **what's been mocked, in what order, and why** — the reasoning behind every design call, so the "why"
isn't lost once the pixels are forgotten.

For actual visual styling (not covered here — these mocks are deliberately low-fidelity/unstyled by design) see
`claude/visual-direction-reference.md`, a separate artifact exploring color/type/component treatment for the Create
Hackathon screen.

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
low-fidelity by design (the real build will use the user's own Vaadin/Frost "Bad Programmer" design system — see
`/areas/bad-programmer-design-system.md` — not styled to match here). The 13 artboards: Mock 0 (Hackathons list/home,
entry point) + the 6-step Admin wizard (Mocks 1–6, with 3a/3b as branch alternates = 7 boards) + 5 standalone
reference-data/template-library screens (Settings — Skill Clusters, Venues, Panel Directory, Rubric Templates, Problem
Statement Library).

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

**What's updated to match:** the visual-direction stepper (`claude/visual-direction-reference.md` /
`claude/visual-direction-source-snapshot.md`, boards 01 & 02) and the working prototype
(`claude/working-prototype-reference.md`) both now reflect this order — routes, step numbers, and the `currentStep`
advance logic were all re-pointed and verified in the artifact emulator. **Not updated, and out of this round's scope:**
the original low-fidelity "Admin UI Mocks" 13-artboard canvas — the `## The 6-step Admin flow` table just below, and its
`Admin-2/3a/3b/4/5/6-*.dc.html` file names, still reflect the old order. Treat that table as a historical record of how
the mocks were built, not the current canonical order; this section is canonical until the mocks canvas itself is
reordered (not asked for yet).

**Consequence for the type-lock rule:** the existing "type locks once step 3 is first reached" rule (below, under Mock
1's resolved open questions, and under "Wizard progress") was anchored to a step *number* that has since changed
meaning. The rule itself is unaffected — it was always really about Candidate Intake specifically (type-lock makes sense
once squads start forming, not at some arbitrary step index) — it now locks once **Candidate Intake (now step 5)** is
first reached, not step 3.

## Global Admin navigation shell — spec (decided 2026-12-24, not yet built)

Raised as a real gap, not a cosmetic one: across all 13 mock artboards and the working prototype, there is currently
**no persistent navigation at all** — every screen shares only a plain top bar (logo, breadcrumb, Admin badge). The 6
reference/template screens (Skill Clusters, Venues, Panel Directory, Stage Types, Rubric Templates, Problem Statement
Library) are reachable only two ways today: a "Manage X →" drawer-link from *inside* a wizard step, or Mock 0's own
buttons — there is no way for an admin to go manage, say, Venues on an ordinary day with no hackathon open. User asked
to design this properly rather than "laying it out here and there," and explicitly asked for a check against current
(2026) UI/UX practice before committing to a shell, not just a default guess.

**Research done before deciding:** a December 2026 survey of 133 live SaaS dashboards found 84% use a vertical sidebar,
15% top-nav only, and only 7% of sidebars collapse to icons by default; the standard guidance is sidebar for 7+
sections/deep hierarchy, top bar only for 3–6 primary areas — we have 7 (Hackathons + 6 Reference Data screens), past
the top-bar threshold. Considered and rejected: a command palette (⌘K) as the *primary* nav — genuinely standard in 2026
SaaS, but suited to daily power users (Linear-style); our admin opens this occasionally, not all day, so a scannable
persistent menu matters more than keystroke speed (palette left as an optional v2 addition, not designed in now); a
two-level icon-rail + expanded panel — the right tool for deep, multi-level hierarchy, which we don't have (one flat
list, one divider); an "intent-based"/chat-only shell with no persistent nav — wrong fit for a compliance-flavored,
multi-step setup flow (type-locks, weight-sum enforcement, audit logs) where visible, predictable structure beats
conversational speed.

**Decided shell — persistent left sidebar, present on every Admin screen (Hackathons list, the wizard, and all Reference
Data screens alike):**

```
[H] Hackathon Platform

▸ Hackathons                    ← home/default route (today's Mock 0)

  REFERENCE DATA
▸ Skill Clusters
▸ Venues
▸ Panel Directory
▸ Stage Types
▸ Rubric Templates               ⧉ small clone-glyph badge on icon
▸ Problem Statement Library       ⧉ small clone-glyph badge on icon

  (reserved vertical space, not a visible item yet — for a future
   Panel-facing section, once that work is picked up)
```

- **Label confirmed by the user:** "Reference Data" (not Settings/Library/Setup).
- **"Hackathons" stays the literal home item** — no separate "Dashboard" concept; it's already both the list and the
  resume-from-draft landing page.
- **Two sub-groups under Reference Data — originally cued by a thin divider, later changed to a badge instead (see
  chronological entry #31):** Skill Clusters / Venues / Panel Directory / Stage Types are flat pick-from-a-list master
  data; Rubric Templates / Problem Statement Library are the clone-then-edit template pattern — different enough in
  behavior once opened to warrant *some* visual cue, not different enough to earn two separate top-level sections. The
  divider was removed and replaced with a small clone/duplicate glyph badge on just those two items' icons, since the
  user felt a full divider was a heavier break than the distinction warranted.
- **No collapse-to-icon-rail in v1** — only 7 destinations, no deep nesting, and collapsed icon rails are the minority
  pattern (7% of surveyed sidebars) for exactly this scale; revisit only if the item count grows materially.
- **Sidebar stays visible during the wizard** — consistent with the already-decided drawer-overlay pattern for Reference
  Data access from inside a wizard step (nothing should navigate away). Refined active-state behavior: while any wizard
  step is open, the sidebar keeps **"Hackathons" highlighted as active** (not cleared to nothing) — the wizard is
  structurally a sub-route of Hackathons, which matches the existing top-bar breadcrumb every wizard mock already shows
  ("Hackathon Platform / New hackathon"). Opening a Reference Data screen via its in-wizard drawer does not change the
  sidebar's active state either, since the drawer doesn't navigate away from the wizard route.
- **Active/hover states, per the already-locked "quiet by default" visual recipe:** active item gets a left accent bar +
  a faint accent-tinted background + bold label, using the board's own accent (indigo on 01); hover (non-active) gets a
  neutral gray tint only, never the accent color — accent is reserved for "active," consistent with the rest of the
  recipe (no gradient, no gloss, brand color used sparingly). Section label ("REFERENCE DATA") is static, muted,
  small-caps, never clickable or highlighted.
- **Width:** ~248px expanded, within the typical 220–280px range for this pattern; no responsive/mobile variant
  designed — this is an internal desktop admin tool, flagged as an assumption, correct me if that's wrong.
- **Icons:** one thin-stroke line icon per item (1.8px stroke, matching the existing stepper icon language), for
  scannability — new icons needed for Stage Types, Rubric Templates, Problem Statement Library specifically, since those
  didn't need icons before.

**Status: built (samples: boards 01 and 00, plus the first Reference Data screen).** `HybridBaseline.dc.html` and
`HackathonsList.dc.html` carry the sidebar shell, and `Settings-SkillClusters.dc.html` (board 02) is the first Reference
Data screen to get it — see entry #33. Explicitly still NOT done: Venues, Panel Directory, Stage Types, Rubric
Templates, and Problem Statement Library still have no styled/nav-shelled board. (Board 02's deep-violet namesake was
retired 2026-12-24 — see entry #30 — freeing up the board-02 slot for this new screen. The Hackathons list gained its
own styled, nav-shelled board in entry #32 below.)

**Reference Data screens — build plan (decided 2026-12-24).** The 6 Reference Data screens (Skill Clusters, Venues,
Panel Directory, Stage Types, Rubric Templates, Problem Statement Library) get the same treatment board 00 got: a new
styled board per screen in the visual-direction artifact (`cd39ff23-48f2-4cc0-b3f8-3b2d50a4f45b`), applying the
Hybrid/indigo recipe + nav shell, with content mirroring the matching low-fi mock already built in the separate "Admin
UI Mocks" canvas (`Settings-SkillClusters.dc.html`, `Settings-Venues.dc.html`, `Settings-PanelDirectory.dc.html`, and
the "Stage Types" screen described in entry #25, `Settings-RubricTemplates.dc.html`,
`Settings-ProblemStatementLibrary.dc.html` — none of those originals are edited). Built **one at a time, in sidebar
order** (Skill Clusters → Venues → Panel Directory → Stage Types → Rubric Templates → Problem Statement Library), each
one discussed/confirmed per this project's standing "stop and ask" protocol before moving to the next. The combined
single-file HTML preview (see "How the user reviews visual work" above) grows to include each new screen as it's built,
with working same-page nav wired to it from the sidebar — one running file covering every screen built so far, not a
separate file per screen. **1 of 6 built (Skill Clusters) — see entry #33 below.**

### Hackathons-list entry point — "+ New Hackathon" button (decided 2026-12-24)

Raised as a real gap once the nav shell made "Hackathons" a clickable home destination: nothing in any mock or doc said
how a brand-new hackathon actually gets created from that screen — the existing `Admin-0-Hackathons.dc.html` description
only covers existing rows (Draft/Active/Completed with their own resume/report/results actions), not a create entry
point.

**Alternatives considered** (not just placement — these differ in actual scope):

1. **Plain header button** — `+ New Hackathon`, always visible, no added scope. Standard SaaS-list convention.
2. **Button + dedicated empty-state CTA** — same button, plus a large centered prompt when the list is genuinely empty.
   Better first-use onboarding; two states to design instead of one.
3. **Button with a "start from scratch / duplicate an existing hackathon" dropdown** — ties into a real pattern from the
   process-discovery conversation (the same college/office often hosts a near-identical hackathon repeatedly), but is
   materially more scope than a button.
4. **Per-row "Duplicate" action** instead of a global dropdown — same idea as #3, opt-in per row.

**Decided: option 1, the plain header button** — no added scope beyond the button itself; #3/#4's real value (cloning a
past hackathon's setup) is worth doing deliberately later, not folded in as a side effect of this question.

**Placement — not the global sticky top bar.** That bar is reserved for persistent, app-wide chrome (breadcrumb, status
chip, Admin identity — and more may land there later, e.g. notifications), so it should not also carry a page-specific
primary action; a crowded top bar was flagged directly as a concern. **The button lives in the page's own content
header, next to the "Hackathons" `<h1>`**, inside the scrollable content area — the same place Mock 1's own primary
action (the "Continue to venues" button) lives with its own card, not in the top bar. This keeps the top bar's job fixed
regardless of what any individual page needs.

## The 6-step Admin flow (historical — reflects the original build order; see reorder section above for the current order)

| #  | Mock file                           | Screen                               | What it configures                                                                                                                                      |
|----|-------------------------------------|--------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------|
| 1  | `Main.dc.html`                      | Create Hackathon                     | Name, type (College / Internal-Open), start/end dates, visibility (Private/Public), status (derived)                                                    |
| 2  | `Admin-2-Venues.dc.html`            | Venues & Institutions                | Venue list; for College-type hackathons, participating institutions                                                                                     |
| 3a | `Admin-3a-RosterImport.dc.html`     | Candidate Intake — College Roster    | Bulk roster import + squad formation (College-type path)                                                                                                |
| 3b | `Admin-3b-RegisterAssign.dc.html`   | Candidate Intake — Register & Assign | Live walk-up registration + squad assignment (Internal-Open-type path)                                                                                  |
| 4  | `Admin-4-PanelAssignment.dc.html`   | Panel Assignment                     | Add panel members, tag their expertise, assign to squads (manual or auto-assign)                                                                        |
| 5  | `Admin-5-StagesRubric.dc.html`      | Stages & Rubric                      | Define stages, stage order/weighting, scoring rubric per stage                                                                                          |
| 6  | `Admin-6-ProblemStatements.dc.html` | Problem Statements                   | Upload/author the problem-statement pool per Skill Cluster. **The actual last setup step** — finishing here is what moves the hackathon Draft → Active. |

Mocks 3a and 3b are alternates for the same step (3), branching on the hackathon's `type`: College hackathons get a bulk
roster import + manual squad assignment; Internal/Open-Invite hackathons get live walk-up registration with assignment
happening at the point of registration.

## Core design decisions (cumulative, across all mocks)

These are the standing decisions a future screen — or future-you — should treat as settled, not re-litigate:

1. **Venue lives on `Squad`, not on `HackathonEvent`.** A hackathon's venues are implied by its squads (one venue per
   squad), not a separate list field on the event. (`architecture-proposal.md`'s old `venue list` field on
   `HackathonEvent` was a holdover from before this was decided — now corrected there too.)
2. **Skill Cluster is one shared taxonomy**, not per-screen tag sets. The same `SkillCluster` master-data list is used
   for: a squad's cluster, a panel member's expertise tags, a rubric's scope, and a problem statement's grouping.
   Free-text tags (the original Panel Assignment mock used them) were replaced with this shared vocabulary. **Updated
   this round** — see core decision #13 below: the list is now the org's own fixed 10-value Java taxonomy, not a 3-value
   broad sample.
3. **Draft → Active is an explicit action, not a derived state.** Finishing the Problem Statements step (step 6) is what
   flips the hackathon from Draft to Active — not "whenever a stage opens for submissions" (an earlier, inconsistent
   version of Mock 1's status hint said this; corrected).
4. **A squad's "needs a remote-capable panelist" requirement is derived, not stored.** It's computed from whether any
   `SquadMembership` under that squad has `attendance_mode = REMOTE`. Auto-assign (round robin) must honor this derived
   requirement — prioritizing a remote-capable panelist onto a squad that needs one — and flags (rather than silently
   fails) a squad it can't fully satisfy automatically.
5. **Stage weighting and rubric-criteria weighting are two different levels.** `Stage.weight_pct` distributes 100%
   *across* stages (how much each stage counts toward the overall hackathon score — e.g. Problem Selection is 0%/not
   scored, Design Doc 25%, Code Submission 45%, Demo & Interview 30%). Rubric criteria weights distribute 100% *within*
   a single stage's own scoring. Both are configurable; neither is enforced to sum to 100% yet (open question — see
   below).
6. **Problem statements are admin-authored per Skill Cluster, not per squad.** Admin uploads/authors multiple
   `ProblemStatement` rows tagged to a Skill Cluster (not to an individual squad). Any squad in that cluster can then
   pick one. This supports "comparable but not identical" use cases across squads sharing a cluster — e.g. the brief's
   own example pairing, "Order Management REST Service" vs. "Leave Management REST Service," both layered Spring Boot
   REST services of comparable scope.
7. **The actual pick-a-problem-statement screen is Candidate/Squad-facing and out of scope here.** Mock 6 only covers
   the Admin side (building the pool). The pick itself (`SquadProblemSelection`) happens on a screen that hasn't been
   designed yet.
8. **Visibility (Public/Private) was added to `HackathonEvent`** as a simple toggle; what "Public" actually unlocks
   (open leaderboard? public landing page?) is explicitly **not yet designed** — flagged as an open question, not
   quietly assumed.
9. **A placeholder reference-data glyph (stacked-layers icon) replaces "— reference data" / "— master data" text
   throughout the app.** Used in three places, consistently: Settings screen headers (next to the H1), in-wizard drawer
   links ("[glyph] Manage venues →"), and in-wizard reference-data section headers ("All venues [glyph]"). No new
   color — deliberately reuses the existing neutral stroke so it doesn't compete with the app's semantic colors (blue =
   what happens next, gray-dashed = open questions, green = carried over/resolved, amber = flagged for review).
   **Explicitly a placeholder** — a real glyph is still to be designed; this is a stand-in so the pattern is consistent
   everywhere in the meantime.
10. ~~Institution is its own first-class reference-data entity, distinct from Venue.~~ **Reversed this round** — see
    core decision #16 below. The original decision was made to resolve a labeling inconsistency ("reference data" vs.
    "master data" wording), not from how hackathons actually run; a later process-discovery conversation found venue and
    institution are never two separate facts in real practice, and merged them back into one `Venue` entity.
11. ~~Candidate gained an informational-only "Skill" field, separate from Skill Cluster.~~ **Superseded this round** —
    see core decision #13: that separate field is retired now that Skill Cluster itself is the fine-grained taxonomy.
12. **Panel Member gained a required SAP ID (internal employee ID) field.** Scoped to Panel Member only for now, since
    all panelists are internal employees; Candidate has no equivalent field.
13. **Skill Cluster replaced with the org's own fixed 10-value Java taxonomy** (plus 2 still-broad non-Java values — 12
    total), and the earlier separate per-candidate "Skill" field retired. The sample 3-value broad list ("Java + Spring
    Boot" / "C# + Angular" / "React + Node.js") was never meant to be the real taxonomy — the user clarified their org
    maintains a fixed list every candidate is classified into, and the earlier 2-level split (broad Skill Cluster for
    squad formation + a separate granular "Skill" field) was a workaround for not having that real list yet. The 10
    confirmed Java values: Java + Spring Boot + REST, + Cloud, + DevOps, + Cloud + DevOps, + React, + Angular, +
    Microservice, + Messaging, Java + Python + Spring Boot, Java + SQL. C# + Angular and React + Node.js remain single
    broad values — the user will supply their fine-grained lists for those stacks later. All content previously tagged
    under the old broad "Java + Spring Boot" bucket (2 squads, 2 panelists' expertise tags, 2 problem statements, 1
    rubric template) was remapped to "Java + Spring Boot + REST" as a one-time default, per the user's explicit pick.
    `Admin-3a-RosterImport.dc.html`'s separate "Skill Cluster (from file)" and "Skill (info)" columns were merged into
    one column, since the two-tier split no longer serves a purpose once Skill Cluster itself is fine-grained.
14. **Rubric criteria confirmed generic within a skill cluster, not authored per problem statement**, and
    `scored_against` (SQUAD | CANDIDATE) confirmed to be about *real-signal availability*, not a free authoring choice.
    Grounded in screenshots of a comparable tool already in real use: a design-stage rubric for "Java + Spring Boot +
    REST" (Architecture and layering, Data model and relationships, API design, Handling of business rules, Clarity of
    presentation — 10 points each, 50 total) was clearly generic to the skill cluster, not written for the specific use
    case shown ("Online Order Management"); a code-stage rubric for the same squad (Functionality, Code structure, Data
    integrity, Testing and pipeline, README — out of 100) differed by stage, as `Rubric` already modeled.
    Individual-vs-squad scoring resolved the same way: the design-stage submission gave every team member the identical
    score (no per-person signal exists in a shared doc), while the code-stage submission gave four different scores,
    driven by each person's share of lines added. So individual differentiation isn't a mode to pick — it happens only
    where a real signal exists.
15. **`AIReview` restructured from a passive advisory note into an active co-pilot**, and may now seed a draft
    `ScoreEntry`. The original design ("advisory, no write path into ScoreEntry") came from a cautious instinct to keep
    scoring human-authoritative; the actual want, confirmed directly ("I as a panel don't have to check everything
    instead focus only on the points mentioned by the tool") and by the same reference-tool screenshots, is for the AI
    to read a submission the moment it's uploaded and hand the panel a ready probe list *and* a pre-filled, editable
    score — not just commentary. Authorship/AI-detection (whether code looks human- or AI-written) was confirmed as
    wanted but explicitly not fully trusted yet ("the feedback is more generic... the creators tell that it will
    improve") — modeled as three separate balanced evidence lists (may-indicate-assistance, style observations,
    iterative-development signs), never a single confidence score, so the panel weighs it rather than defers to it. See
    `architecture-proposal.md`'s `AIReview` entity for the full payload shape.
16. **`Institution` dropped; merged into `Venue` with a `kind` field (College / Office / Remote).** A College hackathon
    has exactly one venue for its whole run, and that venue *is* the college — confirmed directly ("for us, venue and
    institution are never two facts... it's always one college, one hackathon"). A fully remote squad still gets a
    `Venue` row (e.g. "Vijayawada — Remote"), not a null — remote changes nothing else about the process. No richer
    per-venue profile is needed for now (nothing besides the name is reused across events).
17. **New: `Candidate.final_decision` (Selected / Not Selected), `Submission.review_status` (design-stage-only Review →
    Retry → Accept/Reject loop), and `PanelDiscussionMeeting`** (a bare link + reminder, no calendar/video integration —
    meetings are created manually in Teams elsewhere). All three came directly out of walking through how a hackathon
    day actually runs and concludes; see the chronological entry below and `architecture-proposal.md` Section 3 for the
    exact fields.
18. **Squad-lead dropped from scope.** No concrete use for it yet; `Squad`'s `SquadMembership` no longer carries an
    `is_lead` flag. Mock 3a's squad-lead checkbox column (and the open question of giving Mock 3b the same affordance)
    are both retired along with it, not merely left unresolved.
19. **Six more Admin-flow gaps resolved in one pass**, all confirmed directly by the user: (a) a re-uploaded College
    roster is a **merge/upsert by email** — matched rows update in place, unmatched existing rows are left alone, new
    rows are inserted; (b) stage weights and rubric-criteria weights are both **structurally blocked at 100%**, not a
    dismissible warning — the "Continue" action on Mock 5 stays disabled below 100%; (c) a batch auto-assign run that
    leaves candidates unplaced **stops and flags them** rather than spinning up a new squad automatically; (d) panelist
    reassignment/swap **is audit-logged**, the same `AuditLog` used for scoring changes; (e) a CANDIDATE-scored stage
    rolls up into the squad's ranking as a **plain average of member scores**; (f) the problem-statement pool is
    **shared and first-come** across squads in the same Skill Cluster (duplicate picks are fine, no reservation), and a
    statement **locks (read-only) the instant any squad picks it**. See `architecture-proposal.md`'s `Squad`,
    `PanelMember`, `ProblemStatement`, `Stage`, and `Rubric` entities for the exact field-level changes.

## Items explicitly deferred (flagged, not forgotten)

- ~~Squad-lead affordance symmetry between Mock 3a and Mock 3b.~~ **Moot** — squad-lead was dropped from scope entirely
  this round (see core decision #18), not just made symmetric.
- **"+ Add squad" inline-form parity** — Mock 3b has a fully fleshed-out "+ New squad" form; Mock 3a's "+ Add squad" has
  no inline form. Acknowledged gap, no fix requested yet.
- **Doc sync**: `architecture-proposal.md` and `hackathon-platform-brief.md` lag behind mock-level decisions by design —
  they get batched updates (like this one) rather than being edited after every single mock tweak.
- **AI-evaluation pipeline configuration per hackathon** — an explicit Admin permission named in the brief, phased to
  Phase 3 in the architecture proposal. Not in any mock yet; intentionally absent from the current 6-step flow.

## Full open-questions list (by mock, all "not yet decided" unless resolved)

**Mock 1 — Create Hackathon**

- ~~Type-lock timing: can `type` (College / Internal-Open) be changed after creation, or is it locked immediately?~~
  **Resolved** — `type` locks once Candidate Intake is first reached (step 3 at the time this was resolved; step 5 after
  the 2026-12-24 reorder — see "Admin wizard step order — reordered" above), not at creation. (See "Wizard progress"
  section below.)
- Start/end date automation: do stage dates derive from these, or are they independently configured later?
- Can a stage span multiple days?
- **What does "Public" visibility actually unlock?** (new, added with the visibility field)

**Mock 2 — Venues & Institutions**

- Does venue *kind* restrict which hackathon *type* can use it?
- Bulk-import institution-matching: fuzzy match against existing institutions, or always create new?
- Shared-venue edit propagation: if a venue is edited, does that ripple to all hackathons using it?
- Inline-institution duplicate detection on manual entry?
- ~~Why is "Institution" different from "Venue," and why does a separate "+ Add institution" exist when the venue
  quick-add already lets you create one inline?~~ **Resolved, then reversed** — originally resolved by keeping
  Institution as its own entity; a later process-discovery conversation (see core decision #16) found this didn't match
  real practice and merged it back into `Venue` with a `kind` field.

**Mock 3a — Candidate Intake (College Roster)**

- ~~Squad-lead decision logic: who decides, and on what basis?~~ **Moot** — squad-lead dropped from scope (core decision
  #18).
- ~~Roster re-upload merge semantics: does a second upload merge, replace, or append?~~ **Resolved** — merge/upsert by
  email (core decision #19a).
- Is a candidate's skill-cluster match to their squad enforced, or just suggested?
- ~~Candidate names not visible at the squad level; squad formation assumed fully admin-driven rather than reading squad
  names/skill cluster from the file.~~ **Resolved** — squads now form from the file's own Squad Name column (colleges
  often pre-name teams), with blank-name rows auto-assigned under capacity; squad skill cluster is derived from the
  majority of per-candidate Skill Cluster values in the file; squad rows are expandable (collapsed by default — Option
  B, chosen over always-visible after a side-by-side mockup comparison) to show member names without doubling table
  height. A capacity-overflow squad and a within-squad skill-cluster mismatch are both flagged for manual resolution,
  not auto-resolved.
- New: does the overflow/mismatch flag on an import-formed squad get resolved right on this screen, or does it route to
  a dedicated "resolve import issues" view? *(Resolved inline, not via a question: kept on-screen — a dedicated issues
  view would be premature for the current flag volume.)*

**Mock 3b — Candidate Intake (Register & Assign)**

- ~~Squad-lead decision logic.~~ **Moot** — squad-lead dropped from scope (core decision #18).
- ~~Screen assumed manual one-by-one candidate entry only, with no bulk-upload path.~~ **Resolved** — reframed entirely
  around how HR actually runs an open-invite desk: repeatable batch upload (Excel/CSV, no Squad Name column) is the
  primary intake path; one-by-one manual entry is demoted to a secondary "a few stragglers" action, collapsed by
  default. Each batch needs an explicit "Auto-assign this batch" press (user's call: explicit action, not automatic on
  upload). A lightweight one-line indicator ("Last batch: 24 candidates · uploaded 12 min ago · 3 batches so far, 67
  total") tracks batch recency/count — a full per-batch audit log was considered and rejected as over-engineering for
  what's needed now (user delegated this call: "not sure. i will leave it to you").
- ~~If a batch's auto-assign run leaves a few candidates unplaced (every squad full), does it stop and flag them, or
  create a new squad automatically?~~ **Resolved** — stop and flag only (core decision #19c).

**Mock 4 — Panel Assignment**

- ~~Panelist reassign/swap flow, and whether it's audit-logged.~~ **Resolved** — audit-logged, same `AuditLog` as
  scoring changes (core decision #19d).
- ~~Panel members have no employee-ID field.~~ **Resolved** — added a required SAP ID field (all panelists are internal
  employees), Panel-Member-only for now.

**Mock 5 — Stages & Rubric**

- ~~Weight-sum enforcement (stage weights and rubric-criteria weights): structurally blocked until it totals 100%, or
  just a dismissible warning?~~ **Resolved** — structurally blocked (core decision #19b).
- ~~Individual-score-to-squad-ranking rollup method, where a stage is individually scored but squads still need a
  comparative ranking.~~ **Resolved** — plain average of member scores (core decision #19e).
- AI-advisory toggle (`show_ai_advisory`) scope: per-stage, or one hackathon-wide switch?

**Mock 6 — Problem Statements**

- ~~Same-Skill-Cluster statement reuse: can two squads sharing a cluster pick the same statement, or must the pool keep
  pace with squad count in that cluster?~~ **Resolved** — shared pool, first-come, duplicates fine (core decision #19f).
- ~~Editing or removing a statement after a squad has already picked it — what happens to that squad's selection?~~
  **Resolved** — locked (read-only) the instant any squad picks it; an unpicked statement in the pool stays freely
  editable (core decision #19f).
- Is a minimum statement-count-per-cluster enforced before the admin can finish setup?

## Reference data vs. hackathon-scoped data — redesign direction (decided, **not yet implemented in mocks**)

Raised as a concern: Venues, Panel Members, Candidates, Problem Statements, Rubrics, and Skill Clusters are all
currently authored *inline*, inside the per-hackathon Admin wizard (Mocks 2–6) — is that cluttering the wizard with
what's really standing reference data? Worked through entity by entity, since the right answer differs per entity rather
than being uniform:

| Entity                | Reused across hackathons?                                                                                                                          | Direction                                                                                                                                                                                                                                                                            |
|-----------------------|----------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Skill Cluster**     | Yes — the shared taxonomy everything else keys off                                                                                                 | **Standalone CRUD screen**, outside the wizard. Highest-priority of the three — it's load-bearing; if it drifts, Rubric/Panel-expertise/Squad/Problem-Statement all drift with it.                                                                                                   |
| **Venue**             | Yes — same campus/office buildings, event after event                                                                                              | **Standalone CRUD screen**, outside the wizard.                                                                                                                                                                                                                                      |
| **Panel Member**      | Yes — SMEs judge repeatedly; email/expertise/home-venue are the *person's* durable attributes, not this event's                                    | **Standalone directory**, outside the wizard.                                                                                                                                                                                                                                        |
| **Rubric**            | Partially — the *shape* (criteria, scoring approach) is reusable; weights often get tuned per event                                                | **Template library + per-event clone-and-edit.** Needs a two-tier model: a template/library entity (no `hackathon_id`) plus the per-hackathon instance (hackathon-scoped, with a nullable `cloned_from_template_id`), cloned then freely edited. **Confirmed direction by user.**    |
| **Problem Statement** | Partially — content like "Order Management REST Service" is genuinely reusable next year, but it's also where unique per-event writing effort goes | Same template-library pattern as Rubric. **Confirmed direction by user.**                                                                                                                                                                                                            |
| **Candidate**         | No, generally — a fresh roster/registration is the normal case each event, not a pool to draw from                                                 | **Stays inline, hackathon-scoped — no change.** Different category: not reference data in the same sense as the others. (Future nice-to-have, not a current gap: a lightweight person-directory if the same student recurs across events and cross-event analytics start to matter.) |

For Skill Cluster / Venue / Panel Member, the wizard screens that reference them (Mocks 2, 3a, 3b, 4) change from
*authoring* to *picking*: a searchable select against the directory, with a "+ Quick add" inline escape hatch for the
rare mid-setup case — so the wizard never forces a context-switch away to a separate screen, but master data stops
silently proliferating as near-duplicates (typo'd venues, the same panelist re-entered with a different email each
time). **Built** as three standalone artboards — `Settings-SkillClusters.dc.html`, `Settings-Venues.dc.html`,
`Settings-PanelDirectory.dc.html` — each with a quick-add row, a table showing "used by"/"in use by" counts, and a green
"Reached from the wizard" note naming which mock's drawer link opens it.

**Added idea — two-way navigation between the wizard and the reference-data views, not just quick-add.** From a wizard
step (e.g. the Venue step), the admin should be able to jump to the full standalone reference-data view for that entity
(e.g. "Manage venues →") — not only add a quick inline record, but also edit/deactivate/bulk-manage existing ones, for
cases quick-add doesn't cover.

**Navigation pattern — decided: in-place modal/drawer**, not a new browser tab and not full-page navigation with a
wizard draft-autosave. Reasoning:

- A new tab is cheapest but has a real functional gap: a venue added in the new tab leaves the wizard tab's dropdown
  stale with no natural refresh trigger, and a second tab is a real UI-session concern in a Vaadin Flow app, not just a
  browser convenience.
- Full-page navigation with the wizard autosaved as a resumable draft is the most powerful option but oversized for the
  actual job — it would require the wizard to grow a legitimate "partially-filled, abandoned mid-way" state (new
  validation and data-model surface area) just to support what's usually a quick fix-a-typo/add-two-venues task.
- The drawer avoids both problems: nothing navigates away, so there's no stale-list issue and no need for wizard-draft
  semantics — closing the drawer just re-queries the picker's list in the same page/session.
- **Implementation detail to carry forward**: the drawer should reuse the *same* list+form component the standalone
  reference page uses, rather than a separate "mini" version — one component, two containers, no duplicated logic.
- **Kept as a later, secondary option, not required for v1**: a small "Open full manager in new tab" link inside the
  drawer, for the rare case an admin wants to do heavy bulk work (deactivating a dozen stale entries, browsing) without
  the wizard in the way at all.

**Status: built (as drawer-link affordances).** Mocks 2, 3a, 3b, 4, 5, 6 each carry a "Manage X →" / "Use a
template →" / "Pick from library →" link pointing at the matching standalone screen. The mocks illustrate the
destination screens and the link text/placement; the actual drawer-overlay interaction (vs. full navigation) is a
frontend-implementation detail not simulated in this low-fidelity canvas — noted here so it isn't mistaken for a
reversal of the decision.

For Rubric / Problem Statement, this is a real data-model addition (template entity + instance entity) — now built.
**`RubricTemplate { stage_type, name, criteria: [...] }`** and
**`ProblemStatementTemplate { skill_cluster_id, title, summary, business_context, objectives[], domain_data_spec, file_ref }`**,
both global (no `hackathon_id`); a hackathon's own `Rubric`/`ProblemStatement` gains a nullable
`cloned_from_template_id`, set at clone time. Two organization-axis and clone-semantics questions that were open before
implementation were resolved with explicit default calls, made unilaterally and flagged in-mock for review rather than
left blocking:

- **Rubric templates are organized by stage type** (Form Submission, Demo / Interview, …), not by Skill Cluster —
  reasoning recorded on `Settings-RubricTemplates.dc.html`: a stage's scoring criteria (code quality, test coverage,
  architecture) tend to differ by the *nature of the stage* far more than by tech stack.
- **Problem Statement templates are organized by Skill Cluster** — matching how Mock 6 already groups statements, and
  the natural reuse axis for statement content.
- **Cloning is a snapshot, not a live link**, for both — editing a template afterward never retroactively changes
  rubrics/statements already cloned from it into a hackathon.

Each is reachable from the wizard: Mock 5's rubric editor gets a "Use a template →" picker scoped to that stage's type;
each Skill Cluster group on Mock 6 gets a "Pick from library →" option alongside "+ Add statement." Still genuinely open
(flagged in-mock, not resolved): whether a template should also optionally scope by the other axis (Skill Cluster for
rubrics, stage-type for statements); whether a cloned rubric/statement should show visible lineage back to its template;
whether a one-off hackathon-specific rubric/statement can be promoted *into* a template (the reverse direction).

**Status: built.** `Settings-RubricTemplates.dc.html` and `Settings-ProblemStatementLibrary.dc.html` are live artboards;
Mocks 5 and 6 link to them.

## Wizard progress — auto-save, resume, and visual flow (recorded, **recommendation given, not yet implemented**)

Raised: with 6 steps (7 counting the 3a/3b branch), the setup flow needs (1) auto-save + exact resume, with incomplete
hackathons visually distinguishable, and (2) a more natural visual treatment of the multi-step process than a plain
strip.

**Auto-save & resume — key observation before deciding anything:** because each step already persists its own entities
as soon as they're created (adding a venue, assigning a panelist, defining a stage, authoring a problem statement all
save immediately — nothing in the current mock set shows a single final "save everything" action), most of "auto-save"
is already implied by the existing data model. The genuinely new pieces are:

1. A `current_step` (or `furthest_step_reached`) field on `HackathonEvent`, updated as each step completes, so
   "resume" = look up this value and land the admin on that screen, pre-populated from whatever's already saved under
   that `hackathon_id`.
2. A **Hackathons list/home screen** — this doesn't exist anywhere in the current 7-artboard mock set (all 7 are the
   wizard itself; nothing shows "all your hackathons" as a landing/entry page). This is the natural, and only sensible,
   place to show Draft (in-progress) vs Active vs Completed, with Draft entries visually distinct — e.g. a "Step 3 of 6"
   indicator or a progress %, plus a "Resume setup →" action instead of opening the same way as an Active hackathon.
   **Flagging this as a net-new mock needed, not an edit to an existing one.**
3. Optional, lower-priority, separate decision: finer field-level autosave (debounced draft-save while typing) for the
   handful of genuinely long free-text fields — a Problem Statement's business context/objectives, a squad's notes —
   where losing a half-typed textarea to a crash is a real loss, unlike the list-style actions above that already save
   atomically per action. Not recommended for every field — just the long-form ones.

**Cross-cutting conflict with an existing open question — resolved:** "resume exactly where you left off" implies being
able to jump back to a completed step to review or edit it. That collided with Mock 1's open question, "type-lock
timing" — if `type` (College vs. Internal-Open) could still change after Squads have been formed via 3a or 3b, switching
it would orphan that candidate/squad data. **Confirmed:** `type` locks once Candidate Intake is first reached (not just
at creation) — this resolves that older open question as a side effect of this one. (Candidate Intake was step 3 when
this was decided; it's step 5 after the 2026-12-24 reorder — the rule follows the screen, not the number.)

**Visual flow — recommendation:** evolve the existing horizontal progress strip (already on every mock) into a
**clickable stepper with a one-line status/summary badge per step**, rather than a different visual paradigm (kanban
board, branching flowchart diagram, etc.):

- Completed steps become clickable, jumping back to review/edit (subject to the type-lock rule above).
- Each reached step shows a short inline summary, not just a checkmark — e.g. "Venues — 3 added," "Candidate Intake — 12
  candidates, 4 squads," "Panel Assignment — 5 panelists," "Stages & Rubric — 4 stages, 100%." This is what turns a
  progress strip from passive signaling into an at-a-glance summary — the actual thing a long, data-heavy wizard needs,
  without the risk of a bigger paradigm change.
- For the branching step (3a vs 3b), show which branch was taken as a small subtitle once reached (e.g. "Candidate
  Intake — College Roster") so a returning admin can re-orient without opening the step.

**Status: built.** `Admin-0-Hackathons.dc.html` is live (5 example rows — 2 Draft with progress bars and "Resume
setup →", 2 Active with "Open reporting view →", 1 Completed with "View results →"). Every wizard mock's progress strip
now renders completed steps as clickable buttons with a one-line summary underneath (e.g. "3 venues added," "12
candidates · 4 squads," "4 stages · 100%"); Mock 1 additionally gained an "ILLUSTRATING: New draft / Reopened from
stepper" toggle so both the fresh-create and the resumed-and-type-locked states can be reviewed side by side.
`HackathonEvent.current_step` is recorded in Mock 1's and Mock 0's data-model notes. The type-lock-at-step-3 rule is
implemented in Mock 1 (type buttons disable and the hint text changes when `viewMode = reopened`) and the dangling
"type-lock timing" open question under Mock 1 above is now struck through accordingly.

## Chronological decision log

A condensed trail of the actual back-and-forth that produced the current design, in order:

1. **Initial build** — Mocks 1–5 built in sequence, mocking the Admin setup flow screen by screen, each one discussed
   and confirmed before moving to the next (per the established "discuss gaps before implementing" protocol for this
   project).
2. **Full review requested** — user asked to "revisit everything once again. check if anything missing or any gaps etc."
   A full re-read of all 6 then-existing mocks plus both project docs surfaced 9 gaps:
    1. Problem Statement / Use Case assignment missing entirely from the Admin flow.
    2. Stage-level weighting missing (only within-stage rubric-criteria weights existed).
    3. Inconsistent Draft→Active trigger across Mock 1 and Mock 5.
    4. Public/private visibility field (named in the brief) missing from Mock 1.
    5. Panel expertise tags (free text) vs. the Skill Cluster entity used elsewhere — mismatched vocabularies; also
       whether auto-assign respects the remote-capable gate.
    6. Mock 3a's "+ Add squad" has no inline form, unlike 3b's.
    7. Squad-lead affordance exists only in Mock 3a, not 3b.
    8. `architecture-proposal.md` still listed a `venue list` field on `HackathonEvent`, contradicting the decided
       design (venue lives on Squad).
    9. AI-evaluation pipeline configuration per hackathon — missing from any mock, flagged as intentionally absent for
       now.
3. **User's resolutions:**
    - **Item 1** — conceptual design given directly: "the admin uploads multiple problem statements per Skill Cluster
      and the squad member can choose any one and proceed with that." Placement/sequencing explicitly delegated: *"
      Regarding when and where i am not sure. You decide based on your best knowledge."*
    - **Item 2** — "How to fix?" (delegated)
    - **Item 3** — "how to fix?" (delegated)
    - **Item 4** — "what should be done?" (delegated)
    - **Item 5** — "should share a vocabulary. auto-assign should respect remote-capable gate." (design given directly)
    - **Items 6, 7** — "ok" (acknowledged, deferred — no fix requested)
    - **Item 8** — "ok. we will update later" (acknowledged, deferred — now actioned in this doc round)
    - **Item 9** — "will pick it up later" (deferred)
4. **Proposed resolutions for the delegated items**, confirmed with "proceed":
    - Problem Statements became a new Mock 6, inserted after Stages & Rubric and before the real Draft→Active
      transition; the "Finish setup" action moved there.
    - Stage-level `weight_pct` added to the `Stage` entity and surfaced as a Weight column + running total badge in
      Mock 5.
    - Draft→Active reworded to be an explicit action on the final step's button, not derived from any stage's own open
      date.
    - A minimal Visibility (Private/Public) toggle added to Mock 1, without over-building what "Public" unlocks.
5. **Implementation** — all 6 pre-existing mocks updated (new 6th progress-strip node everywhere; targeted content
   changes in Mocks 1, 4, 5), new Mock 6 built, `canvas.json` updated, all published together and visually verified
   artboard-by-artboard in the artifact emulator (clean — no layout/contrast/overflow errors).
6. **Doc sync actioned** — `architecture-proposal.md` updated to match (Section 3 data model revised: `HackathonEvent`
   loses `venue list` and gains `visibility`; new `SkillCluster` entity; `Squad`, `PanelMember`, `Stage`, `Rubric`
   fields updated; `ProblemStatementTemplate`/`Variant` replaced with `ProblemStatement`/`SquadProblemSelection`;
   Section 7 open questions updated), and this log created as the detailed companion record.
7. **Reference-data-vs-inline concern raised** — user questioned whether Venue/Panel/Candidate/Problem
   Statement/Rubric/Skill Cluster being authored inline inside the hackathon-creation wizard was the right call, or
   whether it should move to separate standalone views. Worked through per-entity (see section above): Skill Cluster,
   Venue, and Panel Member confirmed as standalone directories with an inline picker + quick-add in the wizard; Rubric
   and Problem Statement confirmed as a template-library pattern (clone into a per-hackathon instance, then edit);
   Candidate confirmed to stay inline/hackathon-scoped, as it doesn't fit the "reused across events" pattern the others
   do. **Explicitly recorded as a direction only — no mocks or data model changed yet; more to be added before
   implementation.**
8. **Two-way navigation between wizard and reference-data views raised and decided** — in-place modal/drawer, reusing
   the same list+form component as the standalone reference page (not a separate mini version), with "open full manager
   in new tab" kept as an optional, later, secondary affordance rather than the primary pattern. Rejected: a plain new
   tab (stale-dropdown problem, awkward in a Vaadin Flow session model) and full-page navigation with a wizard
   draft-autosave (oversized engineering for what's usually a quick fix).
9. **Auto-save/resume and wizard visual-flow raised** — recommendation given (see section above): most of "auto-save"
   already falls out of each step persisting its own entities immediately; the real gaps are a `current_step` resume
   pointer on `HackathonEvent` and a net-new Hackathons list/home screen to surface Draft-vs-Active and a Resume action
   (doesn't exist in the mock set yet). Progress-visual recommendation: evolve the existing strip into a clickable,
   per-step-summarized stepper rather than a different visual paradigm. Flagged a cross-cutting conflict with the
   existing "type-lock timing" open question, with a proposed resolution (lock `type` once step 3 is first reached).
10. **Confirmed** — user agreed with all of the above: the auto-save/resume approach, the net-new Hackathons list/home
    screen, the clickable/summarized stepper, and locking `type` at step 3 (which also resolves Mock 1's older
    "type-lock timing" open question). **Status (at the time): agreed direction, not yet implemented in any mock or in
    the data model.**
11. **"I don't have anything to add more. Proceed."** — full implementation of everything confirmed-but-not-built above,
    in one batch: new `Admin-0-Hackathons.dc.html` (Hackathons list/home); clickable, per-step-summarized stepper
    retrofitted onto all 7 wizard mocks; Mock 1's new-draft/reopened illustration toggle and type-lock-at-step-3
    behavior; two new default design calls made unilaterally and flagged in-mock for review (Rubric Templates organized
    by stage type, Problem Statement Library organized by Skill Cluster, both snapshot-clone) to unblock the
    template-library build; five new standalone reference-data/template screens (`Settings-SkillClusters.dc.html`,
    `Settings-Venues.dc.html`, `Settings-PanelDirectory.dc.html`, `Settings-RubricTemplates.dc.html`,
    `Settings-ProblemStatementLibrary.dc.html`); drawer-link affordances added to Mocks 2, 3a, 3b, 4, 5, 6 pointing at
    the matching reference/template screen. All 13 artboards published together and visually verified in the artifact
    emulator across two passes — the second pass fixed a frame-overflow on Mock 0 and Mock 1 and several low-contrast
    stepper-summary/filter-tab text instances the first pass's check caught. **Status: built**, all items above now
    marked accordingly.
12. **New discussion round, "do not implement yet" protocol followed explicitly** — user opened with "Do not implement
    or modify anything yet. I have some questions. we will discuss one by one and move forward. Finally we decide and
    proceed with the implementation," then raised five questions in sequence, each discussed and confirmed before moving
    to the next:
    - **Reference-data visual cue** — asked for a glyph/icon instead of repeated "reference data" text, consistent
      app-wide. Proposed a placeholder stacked-layers glyph (no new color) in three spots (Settings headers, drawer
      links, in-wizard section headers); user confirmed it's a placeholder for now, to be replaced with something real
      later (see core decision #9).
    - **Institution vs. Venue terminology** — user noticed "All venues — reference data" vs. "Institutions — master
      data" wording drift and asked why a separate "+Add institution" exists alongside the venue quick-add's inline
      institution creation. Flagged that an earlier pass had regressed Institution to a bare free-text field on
      `Settings-Venues.dc.html`, undermining Mock 3a's institution-keyed import; recommended restoring it as its own
      entity. User: "makes sense." (See core decision #10.)
    - **Mock 3a redesign** — user feedback: colleges usually already name squads in the roster file (preserve them,
      auto-assign blanks); candidate names aren't visible at squad level; need a candidate-level skill field. Discussed
      capacity-overflow handling (user: "You suggestion make sense" — flag, don't auto-split), moved skill-cluster
      tagging from a manual post-import step to a per-candidate import column with majority-derived squad cluster and
      mismatch flagging (user: "why can't it come from the excel itself... mostly it will be same for the entire
      squad"), and resolved the squad-name-visibility question with a Visualizer side-by-side comparison of
      always-visible vs. expandable rows — user picked expandable ("lets go with option#B"). Candidate skill clarified
      as informational-only, with the full Java-variant list supplied directly by the user. (See core decisions #10–11.)
    - **Mock 3b redesign** — user initially described it as missing a bulk-upload path, then supplied the real
      operational picture: HR collects registrations live, batches them into Excel once a reasonable count is reached (~
      30 as an example, not a system rule), uploads, and repeats — with manual add only for a handful of stragglers.
      This reframed the screen from live one-by-one registration to repeated batch imports as the primary path. User
      confirmed explicit per-batch auto-assign (not automatic on upload) and delegated the batch-history-UI question
      entirely ("not sure. i will leave it to you"), resolved as a lightweight one-line indicator rather than a full
      audit log.
    - **Mock 4 SAP ID** — user: panel members need their employee ID ("SAP ID"). Clarified as required (all panelists
      are internal employees) and Panel-Member-only for now.
    - User's final instruction — "Thats all i have for now. update the necessary docs as needed and proceed" —
      authorized implementation of all five items above.
13. **Implementation of round 12** — all five items built: reference-data glyph applied across all 11 mock files that
    previously used "— reference data"/"— master data" text or needed a drawer-link prefix (`Admin-2-Venues.dc.html`,
    `Settings-Venues.dc.html`, `Settings-SkillClusters.dc.html`, `Settings-PanelDirectory.dc.html`,
    `Settings-RubricTemplates.dc.html`, `Settings-ProblemStatementLibrary.dc.html`, `Admin-3a-RosterImport.dc.html`,
    `Admin-3b-RegisterAssign.dc.html`, `Admin-4-PanelAssignment.dc.html`, `Admin-5-StagesRubric.dc.html`,
    `Admin-6-ProblemStatements.dc.html`); `Settings-Venues.dc.html` restructured to restore Institution as a full entity
    (own quick-add row, own table) alongside Venues, with the venue quick-add's institution field changed from free text
    to a select; `Admin-3a-RosterImport.dc.html` reworked per the discussion (Squad Name + Skill Cluster import columns,
    squad-formation-from-file with overflow/mismatch flagging, expandable squad rows, informational Skill column);
    `Admin-3b-RegisterAssign.dc.html` reworked (batch-upload primary flow with preview + explicit auto-assign, manual
    add demoted to a collapsed secondary section, cumulative registered-candidates table with a Source column, one-line
    batch indicator); SAP ID added to `Admin-4-PanelAssignment.dc.html` and `Settings-PanelDirectory.dc.html` (table +
    add-form + data-model box, both places). All touched files plus `canvas.json` (heights adjusted for 3a/3b's growth
    and 2/Venues' shrinkage after the Institution-table restructure) published together; verified in the artifact
    emulator — two further height corrections made after the first post-publish check (Admin-2-Venues over-tall,
    Admin-3b under-tall), low-contrast `.field-hint` findings on Main/Admin-5/Admin-6/Settings-Venues left as-is (same
    pre-existing `#8a8f98`-on-`#f5f5f5` convention used throughout the whole mock set since the first build phase, not a
    regression from this round). `architecture-proposal.md` and this log updated to match. **Status: built.**
14. **Rendering bug found and fixed: `<sc-if cond=...>` vs. the Design-canvas type's real `<sc-if value=...>` syntax.**
    User reported "Candidate Intake — Register & Assign — does not have any register and assign button," then after
    further testing: "i clicked the 'Add a candidate manually' button but did not see anything except the button is
    changed to 'Hide'" — the toggle button's own state and label worked, but the gated content never rendered. Root
    cause, confirmed by reading the Design type's own authoring instructions: this canvas type's conditional-render tag
    takes a `value=` attribute, not `cond=` — `cond=` is silently ignored at runtime, so content gated by it never shows
    after a false→true state change, with no error anywhere. A project-wide audit found 3 of 13 files built with the
    wrong attribute: `Admin-3b-RegisterAssign.dc.html` (5 occurrences — the originally-reported bug),
    `Admin-4-PanelAssignment.dc.html` (1 — "+ Add panel member"), `Admin-6-ProblemStatements.dc.html` (1 — "+ Add
    statement"). Fixed with a global `cond=` → `value=` replace in all three; the fix was verified by directly driving
    the live emulator (click the toggle, confirm the form actually appears), not just a static screenshot — a
    meaningfully more rigorous check than the project's earlier screenshot-only verification passes. No data-model or
    design implication; purely an authoring-syntax bug in three files.
15. **Skill Cluster taxonomy replacement (round confirmed via a back-and-forth clarifying the exact list) —
    implemented.** User pushed back on the sample 3-value Skill Cluster list after reviewing Mock 3a: "i might have
    given some sample values but it is not a concrete meaningful values. The skill cluster list which i have sent is a
    fixed list which we maintain inside the org." Offered three options via a card (replace everywhere / keep both
    lists / something else); user picked **"Replace Skill Cluster everywhere."** Follow-up answers: other stacks'
    fine-grained lists to come later ("i will upload the skill clusters for other stacks later" — so C# + Angular and
    React + Node.js stay broad, uneven granularity accepted for now), and existing "Java + Spring Boot"-tagged content
    should remap to **"Java + Spring Boot + REST"** ("yes. pick Java + Spring Boot + REST"). The full 10-value Java list
    was assembled across two more rounds — 6 values recalled from the related `course-rollout-plan` work (confirmed by
    the user as "the same list"), then 2 more explicitly supplied ("Java-Spring Boot-REST-Messaging, Java-Python-Spring
    Boot") to reach the full 10 the user had referenced. Display format (hyphenated codes vs. spaced "+" form) was the
    user's call ("pick the better one") — resolved to the spaced "+" form, matching the existing "C# + Angular" /
    "React + Node.js" convention already used throughout the mocks. See core decision #13 for the full value list and
    what was remapped. Implemented across every file that referenced the old 3-value list or a "Java + Spring Boot" tag:
    `Settings-SkillClusters.dc.html` (full 12-row table, 9 of the 10 Java values shown unused),
    `Admin-3a-RosterImport.dc.html` (merged Skill Cluster + Skill columns, per-candidate values updated),
    `Admin-3b-RegisterAssign.dc.html` (squad chips + "+ New squad" cluster select), `Admin-4-PanelAssignment.dc.html`
    (table tags + 12-checkbox expertise list), `Admin-5-StagesRubric.dc.html` (rubric-editor cluster dropdown),
    `Admin-6-ProblemStatements.dc.html` (cluster-group label), `Settings-PanelDirectory.dc.html` (quick-add select +
    table chips), `Settings-ProblemStatementLibrary.dc.html` (group label). All published together, canvas.json heights
    adjusted (Admin-3a grew, Admin-4 shrank, Settings-SkillClusters grew to fit the longer list), and verified in the
    artifact emulator. **Status: built.**
16. **A working HTML prototype built as a separate artifact ("Hackathon Platform — Working Prototype"), alongside the
    Design-canvas mocks, not replacing them.** The user felt the static mocks had stopped being useful for a decision
    they were stuck on ("i am not able to move forward") — static pictures can't show behavior, only shape. Agreed as a
    throwaway, in-browser-data-only prototype (plain HTML/CSS/JS, `localStorage`, no backend), scoped to reference data
    (Skill Clusters, Venues, Panel Directory) plus the wizard backbone (Hackathons list → Create → Venues → Candidate
    Intake 3a/3b), stopping before Panel Assignment/Stages/Problem Statements since those still carried open decisions.
    Built, verified error-free and functionally (nav, computed skill-cluster usage counts, live venue-directory wiring
    into the wizard) in the artifact emulator.
17. **Process-discovery conversation — the user proposed it directly** ("lets have a conversation where i explain the
    past hackathon process and you ask questions... May be we will understand the problem better"), prompted by
    continued unease with the Institution/Venue split surfaced while using the prototype. Walked through, in order, with
    the user answering and the assistant asking targeted follow-ups each round:
    - **College hackathon day-of process**: panel arrives at one college (of 4–5 in a city they have a standing
      relationship with); squads are pre-formed and physically present; use-case pick → ~1–1.5hr design discussion
      (doc/slide, reviewed by the assigned panelist, can go through several Review/Retry rounds) → implementation (split
      work, own machines, merge to one repo) → demo + team and individual Q&A → selection, recorded as feedback +
      numbers + a yes/no in an Excel, handed to HR (candidates not told same-day). Single day, ~9:30am–8pm.
    - **Venue/Institution resolved**: venue and institution are the same one fact for a College hackathon, never two;
      confirmed no need for finer-than-campus location grain, and that nothing besides the name is reused across events
      (no per-venue profile needed).
    - **Hackathon scope confirmed minimal**: same-named hackathons run the same Saturday across different cities are
      separate, unlinked records — "we don't accumulate multiple hackathons of different colleges... managers may do the
      math on their own" — so no program/series rollup entity is needed.
    - **Panel:squad ratio corrected**: "my bad. one panel to multiple squads" — many-to-many, already the model, just
      confirmed as the norm rather than an edge case.
    - **Internal/Open-Invite hackathons clarified as genuinely multi-location and genuinely remote**: run across the
      org's own office campuses (5 in Hyderabad, more in other cities); a real mock run had the panelist remote from
      Hyderabad judging one on-site Vijayawada-office squad and one fully home-based Vijayawada squad — confirmed a
      remote squad still gets a venue label ("Vijayawada — remote"), with no other process difference.
    - **Scoring mechanics clarified**: criteria cover design, interaction, communication, code, demo/explanation, and
      topic-wise Q&A; the panel notes qualitative points through the day specifically to justify a number later ("if I
      just have a number, I might not remember why it is 2 and not 4"), converting to actual numbers only once, at day's
      end.
    - **Four screenshots of a comparable in-use tool (GUVI/HCL mentor portal) supplied as concrete reference** — see
      core decisions #14–15 for what they resolved: rubric-per-skill-cluster (not per use case) confirmed,
      individual-vs-squad scoring tied to real-signal availability (contribution % at code stage; uniform at design
      stage), the shape of a genuinely active AI co-pilot (assessment + what-to-improve + strengths + balanced
      authorship evidence + contribution breakdown + a draft, editable rubric score, ready the moment a submission
      lands — "before I sit down with the squad"), a lightweight meeting-link-plus-reminder feature (the tool doesn't do
      real scheduling — a Teams link is pasted in manually), and a design-stage-only Review/Retry/Reject/Accept
      resubmission loop ("fix and resubmit... retry is only for design").
    - **Final decision confirmed separate from scores**: "there will be a yes/no column on the excel" — a holistic
      per-candidate call, not derived from the numbers.
    - One point left genuinely open rather than forced: what `REJECTED` actually does to a squad's remaining day — the
      user's own answer was "not sure."
    - User's final instruction — "update all the docs (architecture, mocks/prototype) as needed" — authorized the doc
      and mock/prototype updates in this entry.
18. **Implementation of the process-discovery round** — `architecture-proposal.md` updated per core decisions #14–17
    (Venue/Institution merge, Rubric and scored_against confirmation, AIReview restructured with the draft-ScoreEntry
    write-path and balanced authorship evidence, new `PanelDiscussionMeeting` entity, `Candidate.final_decision`,
    `Submission.review_status`); this log updated to match (core decisions #10 struck through/reversed, #14–17 added,
    Mock 2's resolved open question re-opened then marked reversed). Mock-level and prototype-level updates (the
    Design-canvas Venues/Settings screens and the working prototype's Venues & Institutions page, both still showing the
    now-reversed two-entity split) were the next concrete step, completed immediately after (Venue/Institution merge
    propagated through `Admin-2-Venues.dc.html`, `Settings-Venues.dc.html`, `Admin-3a-RosterImport.dc.html`, and the
    working prototype; published, verified clean in the emulator).
19. **Scope check: Admin flow vs. the new Panel-facing surface.** The process-discovery round had surfaced a real,
    sizeable gap — a whole Panel-facing surface (AI-review display, draft-score review/override, meeting-link
    scheduling, design-stage retry-status UI, final Selected/Not-Selected field) that exists in neither the mocks nor
    the prototype. Floated as the natural next step; user pushed back: "We do it by the flow of the tool. We decided to
    do the Admin flow first and the AI related stuff are not Admin specific i guess. We complete the Admin flow then
    discuss about other flows." Confirmed and agreed — Panel/AI work is out of scope until the Admin flow's own
    remaining gaps are closed.
20. **Admin-flow gap-closing round.** Re-surfaced the 8 outstanding open questions still sitting *inside* the Admin flow
    itself (not Panel/AI): squad-lead decision logic, roster re-upload merge semantics, stage/rubric weight-sum
    enforcement, unplaced-candidate handling after auto-assign, panelist reassignment audit-logging, individual-to-squad
    score rollup, problem-statement reuse across squads, and statement edit-after-pick. Put to the user as two batches
    of targeted multiple-choice questions; all eight resolved in one pass — see core decisions #18–19 above for the
    resolutions. User's final instruction: "yes proceed" — authorizing the doc, mock, and prototype updates that follow
    in this entry. Implemented across both docs, all 5 touched mock files (`Admin-3a-RosterImport.dc.html`,
    `Admin-3b-RegisterAssign.dc.html`, `Admin-4-PanelAssignment.dc.html`, `Admin-5-StagesRubric.dc.html`,
    `Admin-6-ProblemStatements.dc.html`), and the working prototype. Published and visually verified in the artifact
    emulator (one pass found 3 artboards with a minor frame-height mismatch from the content shrinking/growing — Mock 3a
    and 3b now had empty space at the bottom, Mock 4 now scrolled past its frame — fixed via `canvas.json` height
    adjustments and republished; a second verification pass hit a transient emulator-tooling failure that a skill reload
    didn't clear, so the corrected heights were applied from the first pass's exact pixel measurements rather than
    re-confirmed visually). Pre-existing low-contrast `.field-hint` findings on Main/Admin-5/Admin-6 are the same
    convention used throughout the mock set since the first build phase, not a regression from this round. The working
    prototype only needed the squad-lead-drop and merge/upsert/stop-and-flag portions applied (`isLead` field removed
    project-wide; `importRoster()` now merges/upserts by email instead of always inserting; `autoAssign()` now persists
    an `unplaced` flag per candidate, shown as "— unplaced ⚠" in the Registered table, instead of only a transient
    alert) — Panel Assignment, Stages & Rubric, and Problem Statements were never built in the prototype (out of scope
    per entry #16), so the audit-logging, weight-enforcement, rollup, and problem-statement-pool decisions have no
    prototype screens to apply to. **Status: built — docs, mocks, and (to the extent in scope) the prototype are all up
    to date with this round's 8 decisions.**
21. **Reference-data gap check for the prototype's pending views.** User asked what's still missing from the prototype
    beyond the Admin wizard's unbuilt steps (Panel Assignment / Stages & Rubric / Problem Statements). Identified that
    only two things are genuinely new reference data not yet in the prototype — **Rubric Templates** (library of
    reusable rubric shapes, organized by stage type) and **Problem Statement Library** (library of reusable statements,
    organized by Skill Cluster) — since Panel Assignment needs no new reference data (it just reads the existing Panel
    Directory). Flagged a related open item in passing: Mock 5's data-model notes mention stage types/submission levels
    come from "a configurable list, not a hardcoded enum," implying a possible third *Stage Types* reference list that
    was never resolved into its own Settings screen in the mocks — left genuinely open, not blocking. User confirmed the
    build order (Rubric Templates and Problem Statement Library before their respective wizard screens, since each
    wizard screen's "pick from library" picker needs something to pick from) with "lock in and proceed."
22. **Rubric Templates and Problem Statement Library built in the working prototype**, seeded with the exact example
    content from the corresponding Design-canvas mocks (`Settings-RubricTemplates.dc.html`,
    `Settings-ProblemStatementLibrary.dc.html`) so the two artifacts stay consistent. Rubric Templates: grouped by stage
    type (Form Submission / Demo / Interview), add/edit/remove a template with a name, stage type, and a
    line-per-criterion textarea (`Name | Weight % | SQUAD or CANDIDATE`); criteria weights are **structurally blocked at
    100%** on save — reusing the same rule already confirmed for a hackathon's own stage/rubric weights (core decision
    #19b) — with a live running-total readout. Problem Statement Library: grouped by Skill Cluster, add/edit/remove a
    statement (title, cluster, summary, optional business context/objectives); "Used in N hackathons" is seeded, static
    display data for now, since nothing in the prototype actually clones from these libraries yet (the wizard screens
    that would do that cloning aren't built). Both screens note plainly, in an on-page banner, that the "pick from
    library" wiring into Stages & Rubric / Problem Statements isn't live yet, since those wizard screens don't exist in
    this prototype. Verified in the emulator: both screens render correctly with the seeded data, and the 100%-weight
    save-block was directly exercised (an 80%-total save was silently rejected — template count stayed unchanged — while
    a 100%-total save correctly added a new row). Published. **Status: built.**
23. **Stages & Rubric wizard screen built in the working prototype** — user confirmed the locked-in order ("lock in and
    proceed") and specifically asked to start here next. A flow gap surfaced during implementation, not previously
    discussed: the real wizard order is Candidate Intake (3) → Panel Assignment (4) → Stages & Rubric (5), and Panel
    Assignment isn't built in this prototype. Resolved with a reversible, clearly-labeled default rather than stopping
    to ask (low-stakes prototype-labeling call): the stepper keeps the real step numbers (1–5) and shows step 4, Panel
    Assignment, as a visibly skipped, dashed, non-clickable entry labeled "(not in this prototype)" — not renumbered
    away, so it stays accurate once Panel Assignment does get built. `HackathonEvent.currentStep` jumps from 3 to 5
    directly when the admin clicks "Continue to Stages & Rubric →" from either Candidate Intake screen (3a/3b); the seed
    hackathon's `currentStep` was bumped to 5 so "Resume setup" lands straight on this screen. Built: a stages table
    (name, type, submission level, weight %, opens-after, reorder via up/down, edit, remove) with the same
    structurally-enforced-100% running total used elsewhere; a rubric editor keyed by (stage × skill-cluster actually
    used by this hackathon's squads), with "Clone: <template name>" buttons scoped to the selected stage's type pulling
    live from the Rubric Templates library (snapshot clone, no live link back, matching core decision #19b/Rubric
    Templates' own behavior), and the same line-per-criterion textarea + 100%-enforced save as Rubric Templates. Seeded
    with the hackathon's existing example data (the 4-stage Problem Selection/Design Doc/Code Submission/Demo &
    Interview sequence from the mocks, weights summing to 100%, plus one seeded rubric for Demo & Interview × Java +
    Spring Boot + REST matching Mock 5's screenshot exactly). The stale Hackathons-list banner (which still said
    Stages & Problem Statements "aren't built") was caught and corrected in the same pass. Verified directly in the
    emulator: the seeded rubric loads correctly when its stage is selected, running totals render green/amber correctly,
    the clone-from-template action correctly fills the criteria textarea and tags the rubric as cloned, and the
    "Continue to Stages & Rubric →" button correctly advances `currentStep` and navigates. Published. **Status: built.**
24. **Problem Statements wizard screen built in the working prototype (step 6, the final screen)** — the second screen
    unblocked by the reference-data libraries, per the locked-in order, built on the user's "Proceed." Grouped by skill
    cluster actually used by this hackathon's squads: a table per cluster (statement title + summary, "picked by N
    squads", locked status, Edit/Remove), a "Clone: <statement>" set of buttons pulling live from the Problem Statement
    Library (snapshot copy, same pattern as Rubric Templates/Stages & Rubric), and a scoped "+ Add statement" form.
    Directly exercises the shared/first-come pool with lock-on-first-pick (core decision #19f): since the real
    candidate/squad-facing picking screen isn't built in this prototype, a "Simulate: a squad picks this (demo)" button
    stands in for it — the first simulated pick sets the statement's `locked` flag (blocking further title/summary
    edits, with Edit/Remove disabled in the UI) while leaving `pickedByCount` free to keep incrementing on further
    simulated picks, since duplicates are explicitly allowed in the shared pool. Seeded with the same 4 example
    statements as the Problem Statement Library (cloned-in, one pre-locked with a pick count of 1, matching Mock 6's
    screenshot). A real, working "Finish setup →" button flips the hackathon from Draft to Active (the actual terminal
    action of the whole admin wizard) and returns to the Hackathons list; it does not enforce a minimum statement count
    per cluster, since that's still an open, undecided question, noted on-screen as such. The stepper now shows all 6
    real steps, with step 4 (Panel Assignment) still shown as the visually-skipped "not in this prototype" entry
    introduced for the Stages & Rubric build. Verified in the emulator: cloning from the library adds a correctly-scoped
    new row; simulating a pick locks the statement and disables its Edit button, and a second simulated pick further
    increments the pick count while the lock itself doesn't block it; the "Finish setup" confirm-and-flip logic was
    confirmed correct by stubbing `window.confirm` (the emulator sandboxes real `confirm()`/`alert()` dialogs, a known
    harmless limitation, not a bug) — with it stubbed to return true, status flips to Active and the view returns to the
    Hackathons list. Published. **Status: built — this completes the full 6-step admin setup wizard in the prototype (
    Panel Assignment aside, which remains unbuilt and clearly labeled as such).**

25. **"Stage Types" turned into its own standalone reference-data entity, resolving the open item flagged in entry
    #21.** Discussed before touching anything, per the project's standing "discuss then proceed" protocol — two
    sub-questions put to the user directly: whether the org expects to add new kinds of stages over time (confirmed:
    **yes**, so this earns a real CRUD screen rather than staying a hardcoded enum — unlike, say, the SQUAD/CANDIDATE
    scoring-basis split, which is a fixed binary, not an open list); and whether "is this stage type scored" should
    become a field on the type itself rather than a hardcoded list in code (confirmed: **yes**). Implemented as a
    genuine data-model migration, not just a new screen layered on top: `Stage.type` (free-text string) and
    `RubricTemplate.stageType` (free-text string) both became `stageTypeId` (a real foreign key into a new
    `StageType { id, name, isScored }` entity) — the same reference-data pattern already used for Skill Cluster
    everywhere else. This also fixes a latent fragility: with free-text stage types, a typo on the "+ Add stage" form
    (e.g. "Demo Interview" vs "Demo / Interview") would have silently broken the Rubric Templates clone-matching with no
    error; an ID-based reference can't drift that way. `SCORED_STAGE_TYPES`, a hardcoded array that used to decide which
    stage types count toward the weighted score, is retired — "scored" is now `StageType.isScored`, read live off the
    reference record. New standalone screen `Settings — Stage Types` built, matching the Skill Clusters/Venues/Panel
    Directory pattern exactly: a table (name, Scored Y/N badge, "used by N stages · M templates" count, blocked removal
    while in use) plus an add/edit form; seeded with the 3 existing values (Problem Selection → not scored; Form
    Submission, Demo / Interview → scored). The "+ Add stage" select on Stages & Rubric and the stage-type select on
    Rubric Templates both now read live from `DB.stageTypes` instead of a hardcoded 3-option list — Rubric Templates
    further filters to only the *scored* types, since an unscored stage type (Problem Selection) was never a group there
    to begin with. `architecture-proposal.md` updated to match (new `StageType` entity, `Stage.type` reworded to
    `Stage.stage_type_id`). Verified in the emulator: existing stages/templates still resolve their type names and
    scored-ness correctly after the migration (no silent data loss); cloning a template into a hackathon's rubric still
    works correctly post-migration; a newly-added stage type ("Peer Review," scored) immediately appears in the "+ Add
    stage" dropdown with no further wiring. Published. **Status: built.**

26. **Panel Assignment (step 4) built in the working prototype — the last remaining unbuilt wizard screen, completing
    the full 6-step Admin flow end to end.** Panel members stay global reference data (no `hackathonId`, consistent with
    the earlier reference-data-vs-inline decision — Panel Directory was already built that way); the new piece is
    `PanelAssignment { hackathonId, squadId, panelMemberId }`, a per-hackathon many-to-many join. Built: a card per
    squad showing its assigned panelists as chips (🌐 marks a remote-capable panelist), an inline "+ Assign" picker (★
    flags an expertise match against the squad's skill cluster), and a per-chip "Swap" affordance that opens a one-step
    replacement picker — deliberately distinct from plain Remove + separate Assign, since core decision #19d
    specifically names swap as its own flow, and logs one combined audit entry rather than two. A new lightweight
    `DB.auditLog` backs this (actor "Admin" — there's no real identity module in this prototype — action, squad, a
    plain-English detail string, timestamp), shown as a "Recent assignment changes" feed at the bottom of the screen;
    assign/remove/swap each write their own entry, directly exercising core decision #19d (panelist reassignment is
    audit-logged, same shape as scoring changes). "Auto-assign unassigned squads" is grouped by skill cluster and
    round-robins through the matching panelist pool (so repeat assignments spread out rather than always picking the
    same person) — it only ever fills a squad with zero panelists, never touching one assigned manually, and for a squad
    whose `squadNeedsRemoteCapable()` (derived from whether any squad member's `attendanceMode` is REMOTE) comes back
    true, it filters the candidate pool to only panelists with `canJudgeRemote: true` before picking, flagging the squad
    instead of assigning a non-remote-capable panelist if none qualify — this is the exact behavior core decision #4
    calls for. Along the way, completed a small pre-existing gap rather than leaving it dangling: Panel Directory's
    add-panelist form never actually exposed a "can judge remote" checkbox (the field existed in the data model and seed
    data but was unreachable from the UI, defaulting every newly-added panelist to `false` permanently) — added the
    checkbox and a visible column on that screen, since otherwise the remote-capable gate could never be meaningfully
    exercised for anyone added after the seed data. The wizard's flow is now the real one throughout: Candidate Intake's
    "Continue" button now goes to Panel Assignment (not a skip-ahead to Stages & Rubric), and a new "Continue to
    Stages & Rubric →" button sits at the bottom of Panel Assignment itself; the stepper's dashed/disabled "(not in this
    prototype)" treatment for step 4 is retired since the step is real now. Seeded with a plausible initial assignment
    for `h1` (Code Rangers → Kavya Menon + Rahul Chandran; Danger Devs → Rahul Chandran again, demonstrating
    one-panelist-multiple-squads; Byte Benders → Priya Deshmukh), `architecture-proposal.md` updated to match
    (`PanelMember` reworded as explicitly hackathon-independent reference data; new `PanelAssignment` join entity).
    Verified directly in the emulator: swap and remove each correctly update `DB.panelAssignments` and append exactly
    one audit-log entry; auto-assign correctly no-ops when every squad already has a panelist; and — the test that
    actually matters here — auto-assign was confirmed to **correctly refuse** to assign a non-remote-capable panelist to
    a squad with a remote member (leaving it unassigned and flagged rather than silently picking someone unqualified),
    then correctly succeeded once a qualifying panelist was available. Published. **Status: built — this completes the
    full 6-step admin setup wizard in the working prototype, with no further wizard screens unbuilt.**

27. **Admin wizard step order reconsidered and changed.** User flagged two separate things in the visual-direction
    stepper (boards 01/02): the step labels had been shortened to the point of being unclear ("Intake", "Panel",
    "Rubric", "Statements" instead of their full names), and a feeling that the step order itself wasn't right ("i feel
    few things happens before or at the end... create - venue - problem statement - stages - rubric - panel -
    candidates. Not exactly this order but some steps feel good at earlier or later") without a concrete alternative in
    mind. Labels fixed first (restored to the full names — Candidate Intake, Panel Assignment, Stages & Rubric, Problem
    Statements — on boards 01/02, with the stepper columns widened and two-line wrapping added to fit). For the order,
    pointed out directly that the user's own rough sketch wasn't structurally valid: Panel Assignment can't move before
    Candidate Intake, because panelists are assigned *to squads*, and squads don't exist until Candidate Intake forms
    them — so "panel - candidates" at the end would leave Panel Assignment with nothing to assign to. Worked out which
    steps have no real dependency on anything else (Stages & Rubric and Problem Statements — neither needs candidates or
    squads to exist) and proposed moving those two ahead of the people-steps while keeping Venues → Candidate Intake →
    Panel Assignment's dependency chain intact. User confirmed this exact order via two follow-up questions (the order
    itself, and scope — "Everywhere — this stepper, the working prototype, and the docs"). Implemented: visual-direction
    artifact boards 01/02 (stepper labels + reordered icon/number columns, 03 left frozen), and the working prototype's
    routing (`stepper()`'s step array, every `advanceTo*` function's `currentStep` target and navigation destination,
    the Hackathons-list "Resume setup" destination logic, and the entry-point note text) — Panel Assignment's "Continue
    to Stages & Rubric" button became "Finish setup" (it's now the last step), and Problem Statements' "Finish setup"
    became "Continue to Candidate Intake" (it's no longer last). Verified in the artifact emulator: the visual-direction
    boards render the new labels/order cleanly, and the working prototype's seeded hackathon (`currentStep: 6`)
    correctly resumes on Panel Assignment with the new stepper showing all 6 steps in the new order and "Finish setup"
    at the bottom. Docs updated to match (see "Admin wizard step order — reordered" section above) — the original low-fi
    Admin UI Mocks canvas was explicitly left out of scope, not silently skipped. **Status: built.**

28. **Stepper connector line redesigned — dotted and progress-aware, replacing the flat solid line.** User flagged, with
    5 external reference screenshots for comparison, that the line between stepper steps on boards 01/02 felt
    underdesigned, and asked for an honest opinion on whether improving it was overkill. Assessment given directly: the
    existing line (flat 1.5px solid, same look everywhere) carried zero information — all progress signal lived in the
    step-icon fill, none in the connector — and two of the five references (a delivery tracker, a logistics tracker)
    showed a genuinely better pattern: a dotted line with the completed stretch filled in color and the remaining
    stretch left faint. Also flagged, and explicitly **not** carried over: one reference's animated gradient arrowhead
    (conflicts with the "no gradient, no gloss" rule already locked into this recipe) and another's chevron-pill step
    shape (a much bigger structural change than a line tweak — replaces the icon+line shape entirely). Recommended the
    scoped version: keep the existing circle-icon stepper, just make the connector itself dotted and progress-filled.
    User confirmed. Implemented on boards 01 and 02 as `.hb-line`/`.hy-line` (shared layout: `flex:1`, 3px tall,
    centered) with two state classes — `-ahead` (faint neutral dot, `radial-gradient` repeating pattern) and `-done`
    (same pattern in the board's own accent color, for a future screen where a step is actually behind the current one;
    on this Create Hackathon screen, step 1 is current so every segment renders `-ahead`). Board 03 (GUVI reference)
    untouched. Verified in the artifact emulator: both boards render the dotted line cleanly, no layout shift, no
    console errors. Published (version `1798109188-bbc2`). **Status: built.**

**Follow-up fix (same day):** user flagged, with a close-up screenshot, that the new dotted line looked disconnected —
"hanging in the air," not touching the step circles. Root cause: each step sits centered in an 88px-wide column around a
36px icon, leaving ~26px of empty padding on each side of the circle before the (flex:1) line div even begins — that
gap, not the line style itself, was the problem. Fixed by adding `margin-left:-26px;margin-right:-26px` to the shared
`.hb-line`/`.hy-line` base class, pulling the dotted segment in to meet the circle edges on both sides, matching the
tight connection seen in the reference screenshots. Verified in the artifact emulator on both boards — line now touches
every icon, no layout shift. Published (version `1798109601-c773`). **Status: built.**

29. **Global Admin navigation shell applied to board 01 as a single-board sample/proof-of-concept**, per the
    already-decided spec above. Scope deliberately narrow: only `HybridBaseline.dc.html` touched — board 02, board 03,
    the Hackathons list (Admin-0), and the 6 standalone Reference Data screens were explicitly left untouched, to
    validate the look before any propagation. Current live content was fetched via the artifact's `read_file` tool
    before editing (not reconstructed from the snapshot doc). Built per the decided spec: a 248px white sidebar
    (`Hackathon Platform` brand header, `Hackathons` as the active home item, a static "Reference Data" section label, 4
    flat items, a thin divider, 2 more items, reserved empty space below), wrapping the existing top bar (brand mark and
    "Hackathon Platform" text removed from it, now living in the sidebar; breadcrumb, Draft chip, and Admin badge left
    exactly as they were) and the existing stepper/form card completely unchanged. Venues and Panel Directory icons
    reuse the exact SVG paths already used for those steps in the board's own stepper, as specified. Five icons needed
    authoring from scratch (Hackathons, Skill Clusters, Stage Types, Rubric Templates, Problem Statement Library) — per
    this project's standing protocol and the task's own explicit instruction not to guess at icon meaning, the user was
    asked to pick a concept for each before building; confirmed: house/home outline (Hackathons), tag/label outline
    (Skill Clusters), layered horizontal bars (Stage Types), checklist with checkmarks (Rubric Templates), open book
    (Problem Statement Library) — all authored at the same 1.8px-stroke, no-fill line style as the existing stepper
    icons. Active/hover states, the 8px-inset rounded-row treatment, and the divider's matching inset all follow the
    locked tokens exactly; "Problem Statement Library" fit on one line at 248px width in practice, so the two-line wrap
    allowance wasn't exercised. Verified in the artifact emulator: sidebar spans the full 840px frame height, no layout
    shift or overflow, the existing stepper/form content is unaffected, boards 02/03 unchanged, and no console errors
    (the only flagged items were expected Google Fonts notices and the pre-existing `#A0A4AD`-on-white label contrast
    already used throughout this project's convention, not a regression). Published (version `1798112405-e7ec`).
    **Status: built — sample only; propagating to board 02, the Hackathons list, and the 6 Reference Data screens is a
    separate, later task.**

30. **Boards 02 and 03 retired from the visual-direction artifact — board 01 is now the sole go-forward board.** User:
    "we do not need all the three here after. they were the initial ideas and we settled to '01 — Hybrid, Baseline
    identity (flat bordered card + stepper A)'. All the future changes will be only on 01." `Hybrid.dc.html` (02, deep
    violet alternate) and `GuviSurfaces.dc.html` (03, frozen GUVI reference) were removed from the live artifact and
    `canvas.json` trimmed to list board 01 only; their markup is preserved as a frozen historical archive in
    `claude/visual-direction-source-snapshot.md` (last-known-live state, version `1798109601-c773`, predating this
    retirement and the nav-shell sample), and the full decision history behind the original 3-board exploration (the
    GUVI pixel-match reference, the indigo/violet identity split, why both existed) stays intact above and in
    `claude/visual-direction-reference.md`'s decision log — nothing about why 02/03 existed or what was learned from
    them was deleted, only the live boards themselves. Published (version `1798112862-fd21`). **Status: built — all
    future visual-direction work happens on board 01 only.**

31. **Two follow-up fixes on board 01's nav-shell sample, after the user reviewed it live in the artifact rather than
    via the artifact emulator.**
    - **Background/sidebar not filling the page.** User reported the gray background only covered "half the page," the
      stepper looked small and congested, and the form card looked like it was "hanging in the middle of the page" — "it
      does not look like a real app." First diagnosis (viewing the raw downloaded `.dc.html` file directly in a desktop
      browser, well outside the artifact's own view) was that this was purely a viewing-mode artifact, not a real bug —
      the Design-canvas editor clips the artboard to its declared 1360×840 `$preview` frame, so it looks correct there.
      User pushed back after checking in the actual live artifact page (not a raw file) and still seeing the same
      problem — correctly so: the outer wrapper's CSS was `min-height:840px`, a hardcoded frame height, not
      `height:100%`/`100vh`. The *live* artifact page (as opposed to the bounded canvas-editor view) renders at whatever
      real height the embedding panel gives it, which is routinely taller than 840px — so the gray background and
      sidebar genuinely stopped at 840px with blank page below, a real bug, not a false alarm. Fixed: outer wrapper
      changed from `min-height:840px` to `min-height:100vh`, plus `html,body{height:100%}` added so `vh` resolves
      reliably inside the artifact's iframe. Verified the sidebar/background now stretch correctly.
    - **Home/landing-screen question answered (no change needed).** User asked what the admin's home/landing screen
      should be — already decided and unchanged: **"Hackathons"** (`Admin-0-Hackathons.dc.html`), serving as both the
      entry point and the resume-from-draft landing page; see the "Global Admin navigation shell — spec" section above (
      "'Hackathons' stays the literal home item").
    - **Reference Data divider replaced with a clone-glyph badge.** User asked for the divider before Rubric Templates
      to be removed, but for the clone-then-edit distinction (Rubric Templates / Problem Statement Library vs. the 4
      flat pick-from-a-list items above them) to still be cued "in some other meaningful way like color or glyph." Per
      this project's standing protocol, the specific differentiator was put to the user as a question rather than
      guessed — four options (clone/duplicate glyph badge on the icon, muted label/icon tint, a tiny micro-caption, or
      no differentiator at all); user picked **the clone/duplicate glyph badge**. Implemented: the divider removed; a
      small (11px) clone/duplicate icon badge added to the bottom-right corner of just the Rubric Templates and Problem
      Statement Library nav icons, background-matched to each hover/active state so it reads cleanly against all three
      row backgrounds (white default, `#F2F3F5` hover, `#E6E5FB` active).
    - **Bug caught and fixed during this change, before publishing as done:** the first implementation wrapped each
      badged icon in a new `<span class="hb-navicowrap">`, which unintentionally also matched the pre-existing
      descendant-selector rule `.hb-navitem span{flex:1;min-width:0}` (meant only for the text label span) — giving the
      icon wrapper `flex:1` too, so it competed with the label for row width and caused "Rubric Templates" and "Problem
      Statement Library" to wrap onto 2–3 lines instead of one. Caught by visually checking the result in the artifact
      emulator before calling it done (not just trusting the code change), root-caused to the selector collision, and
      fixed by scoping the wrapper's rule to `.hb-navitem .hb-navicowrap{flex:none;...}` (two-class selector, high
      enough specificity to win). Re-verified in the emulator: both labels back on one line, badge renders small and
      legible at native scale.
    - Published together (version `1798117433-a738`). **Status: built.**

32. **Hackathons list built as a second, styled board in the visual-direction artifact, with the "+ New Hackathon" entry
    point.** Per the two decisions just above (plain header button; placed next to the page's own `<h1>`, not the global
    top bar). Built as a new board, `HackathonsList.dc.html`, applying the same Hybrid/indigo recipe and nav shell as
    board 01: sidebar with "Hackathons" marked active, a page header (`<h1>Hackathons</h1>` + one-line description + the
    `+ New Hackathon` button, flat indigo, same `.hb-btn` style as the wizard's own primary button), and a flat bordered
    card holding 5 example rows matching `Admin-0-Hackathons.dc.html`'s existing content shape (2 Draft with a thin
    progress bar and "Resume setup →", 2 Active with "Open reporting view →", 1 Completed with "View results →"), each
    with a status chip (new `.hb-chip-green` for Active, `.hb-chip-neutral` for Completed, reusing the existing
    indigo-tint `.hb-chip` for Draft). The global sticky top bar on this board carries only the Admin badge (no
    breadcrumb/status chip — those belong to the wizard specifically, not the list), confirming the "button lives in the
    content header, not the top bar" decision by example. Published as a second artboard (`canvas.json` updated, order
    `HackathonsList.dc.html` then `HybridBaseline.dc.html`). Verified in the artifact emulator: sidebar, header button
    placement, status chips, and progress bars all render cleanly with no console errors; the artboard's declared height
    (900px) doesn't fully contain all 5 rows in the bounded canvas-editor view, same known clipping behavior as other
    boards in this project — the live artifact page scrolls normally (board 01 already proved the `min-height:100vh`
    full-page behavior works, and this board uses the same pattern). **Status: built.** Note: this is a new, dedicated
    styled board in the *visual-direction* artifact — the original low-fidelity `Admin-0-Hackathons.dc.html` mock (in
    the separate "Admin UI Mocks" canvas) is untouched and still has no nav shell or styling; this entry doesn't change
    that doc's own status.

33. **First of the 6 Reference Data screens restyled: Skill Clusters.** Per the build plan above (sidebar order, one at
    a time, stop-and-ask protocol), board 02 (the slot freed by the deep-violet board's retirement in entry #30) was
    built as `Settings-SkillClusters.dc.html` in the visual-direction artifact, applying the Hybrid/indigo recipe and
    the nav shell exactly as built on boards 00/01, with "Skill Clusters" marked as the active sidebar item. Content
    mirrors `Settings-SkillClusters.dc.html` from the separate low-fidelity "Admin UI Mocks" canvas (that original file
    was read, not edited): the "Reference Data" eyebrow + H1 (carrying the placeholder stacked-layers reference-data
    glyph from core decision #9, restyled to the recipe's muted icon tone) and description, the quick-add card
    (cluster-name field + "Add cluster" button), the full 12-row table (Name / Used by / Edit-or-Remove, with the
    "unused" chips on the 9 not-yet-used Java values muted the same way the original mock dims them), the dashed "Open
    questions — flagged, not blocking" callout, the neutral "Data model surfaced here" callout, and the green "Reached
    from the wizard" callout — all restyled into the recipe's flat-bordered-card, no-gradient, tint-accent system (new
    recipe-consistent helper classes added for this screen: `.hb-table`, `.hb-linkbtn`/`.hb-linkbtn-danger`,
    `.hb-callout`/`-dashed`/`-neutral`/`-green`, `.hb-eyebrow-muted`, `.hb-chip-neutral` reused from board 00). Top bar
    on this screen carries only the Admin badge, same as board 00 (Hackathons), since a Reference Data screen reached
    via the sidebar isn't a wizard sub-route and needs no breadcrumb. `canvas.json` updated (board 02 slot reused,
    `h:1560`, retitled "02 — Skill Clusters (Reference Data)"); published together. Verified in the artifact emulator:
    sidebar, header glyph, quick-add card, table (all 12 rows, chip styling, Edit/Remove link-buttons), and all three
    callout cards render cleanly, all 3 boards (00/01/02) load with no console errors; the only flagged item was the
    pre-existing `#A0A4AD`-on-white "Reference Data" section-label contrast already used in the sidebar on every board
    since the nav-shell sample (entry #29) and board 00 (entry #32) — not a regression introduced here. The combined
    single-file `hackathon-platform-preview.html` was regenerated with Skill Clusters added as a third page and real
    same-page nav wired from the sidebar (Hackathons ↔ Skill Clusters ↔ Create Hackathon all clickable; the 4
    not-yet-built Reference Data items are inert links, as they have nothing to navigate to yet) and sent to the user.
    **Status: built — 1 of 6 Reference Data screens done; Venues is next.**

34. **Content-wrapper centering bug found and fixed on boards 00, 01, and 02 — content now left-anchored, not
    centered.** User reviewed the combined preview file directly in their own browser at their actual (non-ultrawide)
    laptop window width — not resized, not the artifact emulator's fixed 1360px frame — and reported two related
    symptoms in two passes: first, that the Hackathons list page's content started flush against the sidebar while the
    Create Hackathon page's content was visibly centered, which "looks odd"; then, after a side-by-side comparison file
    didn't reproduce the problem (it used one width for all three samples, missing the actual discrepancy), a
    screenshot-based report that the *gap* between the sidebar and the content title was simply a different size on the
    two pages, with no resizing involved. Root cause: all three boards used `max-width:<N>px;margin:0 auto` on their
    content wrapper, with three different N values (1040 board 00, 900 board 01, 980 board 02) — `margin:0 auto` only
    visibly centers a box when the max-width leaves real slack versus the actual available width; at the user's real
    window width, a 900–980px cap left a visible, roughly-symmetric gap on both sides, while the 1040px cap was close
    enough to the available width that centering had nothing to work with, so that page read as flush-left. This never
    surfaced in the artifact emulator, which renders at a fixed 1360px frame wide enough for every value to show visible
    centering. **Fix:** dropped `margin:0 auto` → `margin:0` on all three boards' content wrappers (keeping each one's
    existing `max-width` and left/right padding unchanged), so every screen now anchors to the sidebar with the same
    fixed padding regardless of window width or its own max-width — no more auto-centering math, no more discrepancy
    between screens. Applied to `HackathonsList.dc.html`, `HybridBaseline.dc.html`, and `Settings-SkillClusters.dc.html`
    via three small in-place edits (not full rewrites). Verified in the artifact emulator: all three boards render
    cleanly, content now starts at an identical offset from the sidebar on every board, no console errors (same
    pre-existing `#A0A4AD`-on-white "Reference Data" label contrast note as before, not a regression). The combined
    `hackathon-platform-preview.html` was updated the same way (its three content wrappers' `margin:0 auto` →
    `margin:0`) and a related small inconsistency caught while in there — the Skill Clusters page's "Venues" sidebar
    item was wired to `hbShowPage('page-hackathons')` as a leftover placeholder instead of being inert like the other
    not-yet-built items — was fixed to `onclick="return false"`, matching every other unbuilt Reference Data item.
    Regenerated and sent to the user. **Status: built — this fix applies to every future Reference Data screen too (
    Venues onward), which should use `margin:0` from the start, not `margin:0 auto`.**

35. **Typography decision: Manrope for page headings, Inter stays everywhere else.** User asked for the
    headline/title/subtitle question settled explicitly, with the brief "non invasive, non distractive, soft, non
    overwhelming, readable, clear, simple and best." Five candidates were built as a new,
    clearly-labeled-as-not-a-real-screen board, `Typography-Options.dc.html` ("Decision — Typography options"), each
    showing the same type scale (eyebrow, H1 page heading, H2 section title, H3 card title, body, form label,
    caption/meta, button) rendered in real app copy ("Create Hackathon", "Skill Clusters", "Panel Directory", etc.) so
    only the font varied: **A** Inter alone (the existing baseline); **B** Manrope for headings + Inter for body; **C**
    Public Sans alone; **D** IBM Plex Sans alone; **E** system-ui native stack (no webfont). User rejected E outright,
    then found A–D too close to call and asked for a recommendation. Given directly: **B**, on the strength of the
    user's own "soft" requirement — A/C/D are all close cousins of a neutral grotesk at this scale and don't really
    deliver "soft," while B's rounded-terminal Manrope answers that brief specifically where it matters (headings, large
    enough to register the character) without touching anything small (body, labels, table cells, captions all stay
    Inter, so nothing already built needed rework). User confirmed ("proceed"). **Scope, confirmed by inspection of all
    three built boards:** each has exactly one true heading-level element — the page `<h1>` — so Manrope was scoped
    there only; no H2/H3-equivalent elements exist yet in the built boards (`.hb-rowname` row titles and `.hb-eyebrow`
    /table-header text are left as Inter — they're list/UI text, not document headings). When a future screen introduces
    a real card-title or section-title element (H2/H3 level per the typography sheet), it should pick up Manrope too,
    consistent with this decision. Applied: `HackathonsList.dc.html` ("Hackathons"), `HybridBaseline.dc.html` ("Create
    hackathon"), and `Settings-SkillClusters.dc.html` ("Skill Clusters") each had their Google Fonts `<link>` extended
    to also load Manrope (weights 700/800) and their `<h1>` given `font-family:'Manrope',sans-serif` inline, with no
    other change. Verified in the artifact emulator: all three boards render cleanly, headings show the Manrope face, no
    console errors (same pre-existing `#A0A4AD`-on-white "Reference Data" label contrast note as before, not a
    regression). The combined `hackathon-platform-preview.html` was updated the same way (font link + the same three
    `<h1>` elements) and resent. **Status: built — standing rule for every future screen: document-level headings (H1
    page title; H2/H3 if/when they appear as real section or card titles) use Manrope, everything else (body, labels,
    table/list text, captions, buttons) stays Inter.**

36. **Tech stack finalized for the real implementation, and the move out of this claude.ai Project into IntelliJ IDEA +
    Claude Code begun.** User confirmed the full stack: Vaadin Flow 25.4.0, Spring Boot 4.2.0, Java 21, Maven 3.10.3,
    PostgreSQL 19, Flyway, Docker, Testcontainers, JUnit 6, Mockito — all verified as current, already-shipped releases,
    not assumptions. Three follow-up questions resolved in sequence:
    - **Spring Modulith timing** — confirmed deferred, not adopted up front: package-by-feature enforced by convention
      first, Modulith introduced later only once `ApplicationModules.verify()` or the event-publication registry is
      actually needed (both bolt on without restructuring).
    - **Early mock/trial-and-error material** — confirmed unnecessary to carry into the new project. Only the settled
      state travels: the recipe in `visual-direction-reference.md`, the *current* (non-retired) board markup in
      `visual-direction-source-snapshot.md`, the decision log in this file, and the combined preview HTML — the retired
      deep-violet board, the frozen GUVI reference, and the four rejected typography candidates (A/C/D/E) are explicitly
      left behind as archive-only, not re-read for the real build.
    - **Persistence model** — Spring Data JPA vs. Spring Data JDBC vs. plain JDBC, then narrowed to JPA+jOOQ vs. Spring
      Data JDBC once the user named their original assumption. First pass leaned on the user's unfamiliarity with Spring
      Data JDBC as a factor; user correctly called this out as not a technical argument, and it was retracted.
      Re-examined on merits alone, including a direct Context7 check against Spring Data Relational's own docs: Spring
      Data JDBC deletes and reinserts an aggregate's entire child collection on every save (no diffing — confirmed in
      the framework's own docs, not assumption), a real and permanent cost for `RubricTemplate`/`Rubric` and
      `ProblemStatement`'s editable child rows (criteria, line items), though irrelevant for flat reference-data
      aggregates. **Decided: Spring Data JPA (writes) + jOOQ (reads), the user's original instinct** — JPA's
      dirty-checking handles incremental child-collection edits for free; jOOQ (free, Apache 2.0, under its Open Source
      Edition for PostgreSQL) covers the reporting/Grid-read side. Standing rule to carry into the real build: **JPA
      entities never reach a Vaadin view** — `Grid`/`Binder` bind only to jOOQ records or DTOs, which keeps Vaadin's
      classic lazy-loading/detached-entity pitfall out of the picture without needing Spring Data JDBC's stricter
      aggregate model to enforce it. See `architecture-proposal.md` section 1a for the full writeup.
    - Export/migration plan discussed (how to carry the docs + preview HTML into the new repo's `/docs` folder and a
      root `CLAUDE.md` so Claude Code in IntelliJ has this project's context) — plan given, export itself not yet sent
      as of this entry.

37. **REST API and Spring Security reserved for later, not built now — prompted by a question about why some sample
    Vaadin apps show a separate API port (8081) alongside the UI port (8080), and others don't.** Clarified first: a
    plain Vaadin Flow app (ours) has no separate API by design — the server renders components and talks to the browser
    over its own protocol in the same JVM, so "no explicit API, one port" is the normal case; a split 8080/8081 sample
    is either a Hilla app in dev mode (Vite dev server + Spring Boot backend, merged into one port in production) or a
    deliberately separate REST module alongside the Vaadin UI — neither is what we're building. User then raised,
    unprompted, that a real REST API will eventually be needed (webhooks, possibly external/mobile consumers), and that
    it needs its own paths (`/api/**` vs. the Vaadin app), its own Spring Security configuration, and proper
    request/response DTOs — explicitly: *"We cannot just build a backend for frontend."* Confirmed as the right instinct
    and worth reserving now rather than retrofitting later, since the cost of reserving the shape is low and the cost of
    not reserving it compounds. Verified against Vaadin's own docs (not assumed) via Context7: a custom `/api/` base
    path plus a separate security configuration is normally sufficient without changing `vaadin.url-mapping`, and the
    standard pattern for coexistence is two ordered `SecurityFilterChain` beans — a stateless, token-authenticated chain
    matched to `/api/**` at a lower `@Order` (tried first), and Vaadin's own stateful, session/CSRF chain (via
    `VaadinSecurityConfigurer`) left unordered so it matches everything else last. The actual fix for "backend for
    frontend" is a service-layer rule, not a routing one: the application/service layer must stay UI-agnostic (no `Grid`
    -shaped or screen-shaped return types) so that Vaadin views and REST controllers can each map the *same* service
    calls into their own edge-specific DTOs — extending the existing "JPA entities never reach a Vaadin view" rule to
    "JPA entities never cross either edge." Also answered directly: is the current design already a
    backend-for-frontend? No, architecturally — Vaadin Flow has no separate frontend process or HTTP hop between UI and
    backend, so the term doesn't literally apply — but the service layer could still end up *behaving* like one if left
    unchecked, which is exactly what the UI-agnostic rule above prevents. **Status: decided and recorded (
    `architecture-proposal.md` section 1b) — nothing built. No REST controllers, token-auth mechanism, or DTOs exist
    yet; only the two-filter-chain shape and the service-layer rule are locked in as constraints on how the rest of the
    app gets built.**

38. **Fully separate UI/API processes considered and explicitly rejected (not just deferred).** Following entry #37,
    user shared a screenshot of a stronger separation: a root Maven project building two independent Spring Boot
    processes — the Vaadin UI module with no direct access to the service/persistence layer at all, reaching the
    database only via REST calls (Spring `RestClient`) to a separate API module that alone talks to Postgres, with its
    own UI-side DTOs for that contract. Evaluated directly rather than adopted on the strength of the diagram: it's a
    genuinely stronger enforcement of "no backend-for-frontend" (a real network boundary instead of a service-layer
    convention), but it reopens the already-decided "modular monolith, not microservices" call in
    `architecture-proposal.md` Section 1 — the same bounded-load/small-team reasoning there still argues against it.
    Concretely rejected because every Vaadin screen interaction (every `Grid` load, every form save, every wizard step)
    would become a network round-trip rather than an in-process call, there's no shared transaction boundary across the
    two processes (a problem for wizard steps that write several related rows atomically, e.g. Stages & Rubric), it
    doubles the deployables to run and keep in lockstep, and — until a second real consumer exists — it would actually
    make the Vaadin module *more* of a backend-for-frontend, not less, just behind a formal wire. User agreed the
    trade-off is too much for this app. **Decision: stay with the single-process, two-filter-chain shape from entry #37/
    `architecture-proposal.md` section 1b; the rejected two-process architecture is recorded in full (with pros/cons) in
    a new section 1c of the same doc, explicitly as a reconsider-if-needed option** — e.g. if a concrete second consumer
    or an independent-scaling need for the API shows up later — not as something to build speculatively now.

39. **Dockerfile vs. compose.yaml decided — not an either/or, both serve different purposes; exact file name also
    settled.** Prompted by a question about the Vaadin-generated project's default Dockerfile: should it be replaced
    with a Compose file? Clarified that these solve different problems rather than competing: the Dockerfile builds the
    deployable production image (confirmed against Vaadin's own documented multi-stage layered-JAR pattern, via
    Context7 — dependencies cached separately from app code, `-XX:MaxRAMPercentage=75` so the JVM heap sizes off the
    container's memory limit rather than the host's); a Compose file, paired with Spring Boot's
    `spring-boot-docker-compose` dev-services module (current for Spring Boot 4.x, confirmed via Context7), is a
    local-development convenience only — it auto-starts/stops a Postgres container and wires a service-connection bean
    on app startup/shutdown, with no manual datasource config needed for a local run, and is excluded from the
    production JAR by default (`optional`/`developmentOnly`). **Decision: keep the Dockerfile as the production image
    builder; add `compose.yaml` for local dev only, sitting beside Testcontainers rather than replacing it**
    (`compose.yaml` backs IDE/`spring-boot:run` sessions; Testcontainers stays the mechanism for the test suite). **File
    name confirmed as `compose.yaml`, not `docker-compose.yml`**: Context7 checks of both Docker Compose's own docs and
    Spring Boot's `DockerComposeFile` API docs confirm `compose.yaml` is Docker Compose's own current-convention default
    (`docker-compose.*` is legacy v1 naming) and the first name Spring Boot's dev-services module searches for, in order
    `compose.yaml` → `compose.yml` → `docker-compose.yaml` → `docker-compose.yml`. Not adopted: using a Compose file as
    a deployment/orchestration mechanism — not needed at this app's scale or for its planned deploy target. Recorded in
    `architecture-proposal.md` new section 1d. **Status: decided and recorded — nothing built yet; no `compose.yaml` or
    dev-services dependency exists in the project yet.**

40. **Built-app sidebar text found to render visibly lighter/thinner than the static design preview — root-caused to
    Aura's `-webkit-font-smoothing: antialiased`, not a CSS or font-loading defect.** After the first vertical slice
    (MainLayout/SideNav shell, Prompt 1) was built and running, the user compared a screenshot of it against the static
    `08-hackathon-platform-preview.html` and felt the sidebar nav text looked "slightly different," later specifically
    "odd and ugly" / bolder in the sample than the real app. Investigated methodically rather than guessed at, ruling
    out candidates in order, each confirmed or rejected with DevTools/pixel evidence rather than assumption: (1)
    `font-weight` mismatch — ruled out, `styles.css` already set `500`/`600`/`700` exactly matching the locked recipe
    (`visual-direction-source-snapshot.md`'s `.hb-navitem`/`-active`/`.hb-navsection` rules); (2) font failing to load,
    falling back to a system font — ruled out, DevTools' Computed → Rendered Fonts panel confirmed real
    `Inter-Regular_Medium` loaded from network on both the built app's and the static file's actual link element; (3) a
    missing `<span>` wrapper around the label in Vaadin's shadow DOM (noticed by the user while reading the Elements
    tree) — confirmed as real but a harmless, expected difference: Vaadin's `vaadin-side-nav-item` puts the label as a
    bare text node of `<a part="link">`, while the hand-written mock wraps it in a `<span>` purely for its own flex
    layout; since the project's CSS already targets `::part(link)` directly (not a span), this has no bearing on
    rendering. Pixel-sampled ink-darkness comparisons (identical same-browser, same-zoom, same-size crops) kept showing
    a small but real and repeatable gap even after font/weight were confirmed identical, which the user caught and
    insisted on chasing rather than accepting a "looks fine, stop worrying about it" answer. **Actual root cause, found
    by the user directly in Vaadin's Aura theme:** Aura turns on `-webkit-font-smoothing: antialiased` globally, which
    renders text with thinner, grayscale-style antialiasing on macOS Chromium-based browsers compared to the browser's
    own default (subpixel/LCD-style) smoothing the static mock was using — same font, same weight, same size, genuinely
    different-looking strokes. **Fix:** reset font-smoothing to the browser default app-wide, undoing Aura's override.
    Verified after the fix: same same-browser/same-zoom pixel-darkness comparison came back within ~2–3% (noise level),
    down from an ~18% gap beforehand. **Status: fixed.** Worth remembering for any future Aura-based Vaadin build:
    Aura's font-smoothing override is a known, easy-to-miss source of "the component text looks lighter than my mock"
    reports, and isn't caused by anything in `styles.css`'s own `font-weight`/`font-family` rules — check Aura's
    smoothing default first if this recurs on a different screen.

41. **Shell borders removed (sidebar right edge, top navbar bottom/left edge); content-area background bumped from
    `#F7F7F8` to `#F2F2F4` — background-only zone separation, no border anywhere in the shell.** User flagged, from a
    real screenshot of the running app, that the sidebar's right-edge border and the top navbar's own separate
    left+bottom border met at a visibly mismatched seam at the corner where sidebar and navbar meet — "it looks a little
    ugly or odd." Two directions were weighed before fixing it for real: (a) color-match the two separate borders so the
    seam at least reads as one continuous line, vs (b) remove the border(s) entirely and let background-color contrast
    alone separate sidebar/navbar (white) from content (grey) — matching a pattern the user pointed to directly in an
    AI-generated reference image and three of their own review comments (remove the sidebar border and let the grey
    content background create the distinction; remove the navbar's border the same way; keep the per-row/card borders
    that already exist). **(b) was chosen.** Mockups (disposable, plain HTML, each one checked by directly rendering it
    before sending, never just assumed to look right) were iterated to let the user compare directly: first a
    before/after toggle proving the seam disappears once there's no border to misalign; then, once the user couldn't
    call a winner from description alone between two content-background shades, a 3-way toggle comparing `#F2F2F4`
    against the original `#F7F7F8` side by side. `#F2F2F4` was picked, on an explicit, objective tie-breaker: it has
    roughly 60% more luminance delta from white than `#F7F7F8` does (13 points vs. 8, out of 255) — a real reason to
    prefer it given the explicit goal was background contrast doing the separating work with no border to help it.

**Outer rounded shell/backdrop — considered, then explicitly reversed; never implemented in the real app.** The same
reference image that prompted (b) above also showed the whole app floating as one rounded card on a dark backdrop; this
was built into the mockups and initially recommended as a 3-piece fix (no borders + bumped background + outer rounded
shell). The user pushed back directly, asking whether a desktop admin app should really have an app-inside-a-container
shape at all, and whether it wastes space. Re-examined on the merits rather than defended: it would cost real horizontal
width on exactly the screens this app has the most of (candidate rosters, score-entry grids, the Skill Clusters table —
all wide `Grid`/table-heavy screens per `architecture-proposal.md` Section 3); it's an unusual pattern for a dense
desktop admin tool, vs. the full-bleed convention of comparable tools (Linear, Vercel's dashboard, GitHub, Jira); and it
directly contradicts the already-locked `min-height:100vh`/full-bleed fix from entry #31, which exists specifically so
the sidebar/background fill the whole viewport with no blank space — wrapping that back in a padded outer shell reverses
that decision rather than building on it. **Decision: no outer container — stay full-bleed, edge-to-edge**, as the shell
was already built. Since this idea only ever existed in disposable mockups and was never carried into the real app's
CSS, no code change was needed to undo it.

**Fix, applied against the user's real `shell.css`/`tokens.css` — confirmed these were explicit, hand-written rules, not
Aura defaults bleeding through:**

- `shell.css`: removed `border-inline-end: 1px solid var(--hb-border);` from `.hb-shell::part(drawer)`, and removed
  `border-bottom: 1px solid rgba(236, 237, 240, .85);` from `.hb-shell::part(navbar)`. `::part(content)` already had
  `border:none`, so once these two lines were deleted there is no border anywhere in the shell.
- `tokens.css`: `--hb-background` changed from `#F7F7F8` to `#F2F2F4` — the single existing token both `base.css`
  (`html, body` background) and `shell.css`'s `::part(content)` already read from, so both stay in sync with one change;
  no new custom property was introduced.
- No change needed in `base.css`, `page.css`, or `styles.css` — the existing `@import` order (`tokens.css` before
  `shell.css`) already guarantees the new value is in place before `shell.css` reads it.

Verified by the user directly against the real running app (screenshot of `localhost:8080` after the fix, not just a
mockup): a clean break between the white sidebar/header and the `#F2F2F4` content area, no border or seam anywhere, and
the `.hb-identity` "Admin" badge in the top bar unaffected. **Status: fixed and confirmed working in the real app.**

42. **Sidebar active-item: shape rounded to match the recipe; the left accent bar explored at length, then dropped
    entirely.** User flagged, from a screenshot of the real running sidebar, that the selected item's highlight was a
    half-rounded rectangle (`border-radius: 0 8px 8px 0` on `vaadin-side-nav-item[current]::part(content)` in
    `shell.css` — square on the left where the accent bar sits, rounded only on the outer-right corners) against a
    screenshot of the design mock showing a fully rounded pill. Confirmed via mockup comparison this was a real
    inconsistency worth fixing, not a nitpick — every other surface in the app (cards, buttons, chips) is already
    10–12px-radius soft, so the sharp-left selection pill was the one hard edge left in the shell.

**Getting the shape right — straightforward, one line.** `vaadin-side-nav-item::part(content)`'s own *inactive*-state
rule already used `border-radius: 8px` (all four corners) two rules above; the active-state override just needed to
match it instead of carving the left corners off. Changed `border-radius: 0 8px 8px 0` → `border-radius: 8px` in
`shell.css`. Confirmed by the user against the real app: the pill is now fully rounded.

**The accent bar — several real attempts, each checked against the real app or a mockup, all ultimately rejected; final
call is to drop the bar, not fix it further:**

- *Attempt 1 — do nothing extra.* The existing bar technique, `box-shadow: inset 3px 0 0 var(--hb-accent)` on the same
  `[current]::part(content)` rule, was left in place alongside the rounding fix. Predicted this would be fine since the
  rounding was the only visible issue; wrong — an inset `box-shadow` is always clipped to its own element's
  `border-radius` by the browser, so once the pill rounded, the bar automatically curved around the top-left and
  bottom-left corners too, reading as a continuous curved left edge rather than a short vertical mark. Confirmed against
  a real screenshot of the running app. **User's honest call: looks harder/busier, not better — rejected.**
- *Attempt 2 — a short, flat, inset bar via a pseudo-element on the shadow part*
  (`vaadin-side-nav-item[current]::part(content)::before`, positioned absolute, inset top/bottom to stop before the
  curve). Technically unsound: a pseudo-element cannot be generated on top of a CSS Shadow Part (`::part()` exposes a
  style hook, not a real DOM node to anchor generated content to) — confirmed by the user, who applied it and saw
  nothing render at all.
- *Attempt 3 — the same short flat bar, anchored to the host element instead* (`vaadin-side-nav-item::before`, host
  given `position: relative`). Also didn't render. Likely cause: `vaadin-side-nav-item` has its own shadow root, and a
  host's generated `::before` content only paints if the shadow template includes a catch-all slot for it — Vaadin's
  side-nav-item template almost certainly only slots the specific things it expects (label, icon), so the generated box
  has nowhere to be projected. Confirmed by the user ("I do not have `.hb-shell vaadin-side-nav-item` either" / "it is
  confusing") — flagged directly as a wrong, unverified guess rather than defended.
- Getting the exact short/flat bar the mock showed would require an actual DOM element to anchor it to (e.g. wrapping
  each `SideNavItem` in a plain `Div` in the Java-side layout code, which has no shadow root and so can reliably take a
  `::before`) — a real code change beyond CSS, not a one-line fix. **User explicitly declined to touch the DOM for
  this** ("i do not want to touch the dom for this").

**Final decision: remove the accent bar entirely.** With the curved version rejected and a DOM change ruled out, the bar
isn't worth pursuing further. `box-shadow: inset 3px 0 0 var(--hb-accent)` deleted from `[current]::part(content)`,
leaving only `background: var(--hb-accent-tint)` and `color: var(--hb-accent)` (plus the rounded `border-radius: 8px`)
to signal the active item. Verified this is sufficient: the nav icon already goes accent-colored on the active item via
the existing `vaadin-side-nav-item[current] vaadin-icon` rule (unrelated to the bar, unaffected by its removal), and —
confirmed directly against a real screenshot — this same rule's descendant selector, by CSS specificity, already reaches
into and accent-colors the small clone/duplicate badge glyph on Rubric Templates/Problem Statement Library too, with no
extra rule needed. A proposal to additionally swap the active icon for a filled/solid glyph (rather than the current
recolored-outline treatment) was considered via a side-by-side mockup and declined: every icon in the sidebar was
deliberately authored as outline-only (1.8px stroke, no fill, entry #29), and maintaining a second filled variant of
each icon (now and for every future nav item) is a real ongoing cost for a state already clearly signaled by tint +
color alone.

**Final `shell.css` state for the active item** (replacing the `[current]::part(content)` rule from entry #41 and
earlier):

```css
.hb-shell vaadin-side-nav-item[current]::part(content) {
    background: var(--hb-accent-tint);
    color: var(--hb-accent);
    border-radius: 8px;
}
```

No other rule changed — `[current]::part(link)` (color/font-weight) and `[current] vaadin-icon` (color) are untouched
and still correctly tint the label/icon indigo; `.hb-navicowrap`/`.hb-clonebadge` are independent of this change.
Verified by the user directly against the real running app. **Status: fixed and confirmed working in the real app — the
accent-bar idea is closed, not deferred; any future revisit would need the DOM-wrapper approach above, which the user
has declined.**

43. **Sidebar/shell spacing, type-scale, and glyph-alignment pass — decided via a disposable-mockup round, not yet
    applied to the real `shell.css`.** User asked to improve the shell's own UI/UX (layout, spacing, color, fonts,
    glyphs) before building further functionality — explicitly scoped, after a few rounds of back-and-forth, to the
    shell's own structural properties only: **no new components** (a placeholder brand badge, a status chip, a card, an
    avatar shape are all component-level decisions to be made when each component is actually needed, not "shell
    improvement") and **no background-color changes** (the existing two-zone white-chrome/`#F2F2F4`-content system,
    settled in entry #41, stays exactly as is).

**Process:** three initial directions (A — rhythm/hierarchy, B — color depth, C — typographic/micro-detail) were mocked
and compared; B was tried with an intentional three-tier background variant (B2) which the user correctly flagged as
reading like an accidental inconsistency rather than a deliberate design (three near-identical pale tints, hard to tell
apart) — rejected, confirming background stays two-zone only. A left accent bar on content cards (carried over from the
original B mock) was also rejected outright as a premature component decision. The user then asked why A/B1/C looked
basically identical to the real app — correctly, since A was deliberately built as the "safe, minimal" option; this led
to narrowing the whole exercise down to a direct **"Today" vs. "Refined"** comparison covering only spacing, type scale,
and glyph treatment, with every component-level choice stripped out.

**Changes identified and confirmed, with exact before/after values:**

- **Font family** — changed in exactly two places: the brand wordmark ("Hackathon Platform") and the page `<h1>`, both
  moved from Inter 700 to **Manrope 800** (the heading face already locked in by entry #35, just not yet applied to
  these two elements in the real app). Nav item labels, the "Reference Data" section label, and top-bar text all stay
  Inter, unchanged.
- **Font size** — unchanged everywhere. The spacious feeling is not from larger type.
- **Row height** — every sidebar row (brand row + each nav item) now gets a single, consistent fixed height, replacing
  rows whose height previously varied slightly with each item's own content/font metrics.
- **Icon alignment** — every nav icon sits inside a fixed 20×20 alignment box, so icons of different natural shapes (a
  circle vs. a flag vs. a stack of bars) line up identically regardless of their own bounding geometry. Icon stroke
  style/weight (1.8px, no fill) is unchanged.
- **"Reference Data" section-label spacing** — made asymmetric on purpose (more space above than below), so it reads as
  "grouping the items below it" rather than a divider sitting equidistant from both sides.

**Spacing-value iteration — three numeric options discussed, "Option 3" chosen:** the first pass (row height 40px, label
gap 24px-above/8px-below) was flagged by the user as noticeably more open than the current packed app — not bad, but
worth questioning given it costs ~88px of additional sidebar vertical real estate for the same 7 nav items, a real (if
currently affordable) tradeoff if Reference Data ever grows past ~6 items or the app runs in a shorter viewport. Three
numeric options were built and compared side by side, all keeping the "every row gets one consistent height" principle
intact, just at different magnitudes:

|                       | Row height | Reference Data gap (above / below) |
|-----------------------|------------|------------------------------------|
| Option 1              | 36px       | 24px / 8px                         |
| Option 2              | 40px       | 16px / 8px                         |
| **Option 3 (chosen)** | **36px**   | **16px / 8px**                     |

**Option 3 confirmed** — recovers about 40px of the ~88px growth versus the fully spacious first pass (landing close to
halfway between the original packed layout and the fully-open one), while keeping every row at one fixed, consistent
height and the section label still visibly asymmetric, just by a smaller amount.

**Status: built and confirmed working in the real app.** Decided via disposable HTML mockups
(`shell-structure-only.html`, `shell-spacing-options.html`, `shell-refined-sample.html` — none of these are real app
files), then applied to the real `shell.css`, `page.css`, and `MainLayout.java` as an exact line-by-line diff against
the user's own pasted files (matching this project's established practice — see entry #42), rather than guessed at.
Final implementation, confirmed via a screenshot of the running app:

- `shell.css`: `.hb-shell vaadin-side-nav-item::part(link)` — `padding: 9px 12px` →
  `min-height: 36px; padding: 0 12px; align-items: center; ...; white-space: nowrap` (fixed 36px row height for every
  nav item, no text-wrap risk on long labels like "Problem Statement Library").
- `shell.css`: `vaadin-side-nav [slot='label']` — `margin: 18px 20px 4px` → `margin: 16px 20px 8px` (the asymmetric
  Reference-Data gap, Option 3's value).
- `shell.css`: `.hb-brand` — added `font-family: var(--hb-font-heading)` and changed `font-weight: 600` → `800` (brand
  wordmark now Manrope 800, matching entry #35's heading rule).
- `shell.css`: `.hb-navicowrap` — added `align-items: center; justify-content: center; width: 20px; height: 20px` (the
  20×20 icon alignment box); icons themselves stay 17×17/1.8px-stroke, unchanged.
- `page.css`: `.hb-page-header h1` — `font-weight: 700` → `800` (page H1 now Manrope 800; it already had
  `font-family: var(--hb-font-heading)` from entry #35, just not yet at the heavier weight).
- `MainLayout.java`: added a `navIcon(String)` helper (plain 20×20-wrapped icon, no clone badge) alongside the existing
  `templateIcon(String)`, and switched the 5 non-templated `SideNavItem` calls (Hackathons, Skill Clusters, Venues,
  Panel Directory, Stage Types) from the bare `icon(name)` to `navIcon(name)`; the 2 templated items (Rubric Templates,
  Problem Statement Library) were already wrapped and untouched.
- A CSS-inspection warning ("Font property font-family does not have generic default") on the two
  `font-family: var(--hb-font-heading)` lines (one new, in `.hb-brand`; one pre-existing, in `.hb-page-header h1`) was
  identified as a false positive — the linter can't resolve custom-property contents, and `tokens.css`'s
  `--hb-font-heading: 'Manrope', sans-serif` already ends in a valid generic. Left as a cosmetic, optional cleanup
  (`font-family: var(--hb-font-heading), sans-serif`), not applied, since the user didn't ask for it to be fixed.

44. **UI/UX review pass over the first slice (Skill Clusters + shell) — what changed, what was decided against, and what
    is still open (2026-12-31).** A read-only review of the CSS, `MainLayout`, `PageHeader`, `Toast` and the Skill
    Clusters view against the Vaadin 25.4 docs was followed by fixes in this order, each committed on branch
    `ui-ux-improvements`: **(1) accessibility and flows** — `--hb-text-muted` darkened from `#A0A4AD` (2.5:1) to
    `#686C75`
    (5.3:1 on white) and secondary text to `#555861`, which retires the "pre-existing `#A0A4AD`-on-white label contrast"
    note carried in entries around #27–#31; the three focus-ring suppressions in `base.css` removed (they hid the ring
    from
    keyboard users, including on the destructive default button of the remove confirmation); row buttons given
    `aria-label`s that name the row, a visually hidden "Actions" column header, a labelled drawer toggle and main nav,
    `aria-hidden` on the brand mark; the "Admin" chip lost its button-like border; Enter handled with `keydown`, Enter
    saves in dialogs, errors clear on typing, `maxLength(100)`, focus returns to the field after an add; grid empty
    state. **(2) Aura token alignment** — `tokens.css` now feeds Aura (`--aura-background-color-light`,
    `--aura-neutral-light`, `--aura-app-background`, `--aura-font-family`, `--aura-font-smoothing: auto`), the side nav
    and
    app layout use their documented properties instead of `::part()` overrides, font sizes use `--aura-font-size-*`, and
    the translucent/blurred navbar became a plain surface; the universal-selector smoothing reset from entry #40 was
    replaced by the documented property (same visual result). **(3) Responsive pass** — ≤600px rules for
    page/card/navbar
    padding, H1 size and the quick-add row wrapping; grid cells wrap instead of truncating; navbar side padding aligned
    to
    the page's 32px. **(4) Polish** — consistent add/rename/remove toasts (and none when a rename changes nothing); tab
    titles `<View> · Hackathon Platform` through an application-wide `PageTitleGenerator`; the unused `@Push` removed;
    the two Latin font files preloaded. Verified: all requests are same-origin (no Google Fonts, no Instrument Sans),
    `<html lang="en">` was already set, desktop and 390px layouts checked in the browser. **Tried and abandoned:**
    making Cancel the default focus of the `ConfirmDialog` (`setAutofocus` and a server-side
    `focus()` both lose to the component's own focus on the confirm button). **Decisions on the review's open items:**
    (a) swap the remove confirmation for a plain `Dialog` so Cancel can be the
    default — **decided: no, keep `ConfirmDialog`** (it is Vaadin's component for this and defines the dialog's look; a
    hand-built one would drift from it and need re-matching for every future confirmation; Enter on the focused Remove
    button confirming is the standard behaviour, now with a visible focus ring, and an undo toast is the better
    safeguard
    if one is wanted); (b) centre or
    widen the left-anchored 1040px column on very wide screens — **decided: keep it left-anchored at 1040px**, revisit
    only when a screen that needs more width (wizard steps, panel directory, reports) exists; (c) keep or drop the
    page-header glyph that repeats the
    eyebrow — **decided: dropped** (`PageHeader.icon(...)` stays in the API, unused). *(A fourth item, (d) raise
    `--hb-border` contrast, was closed by the user on review: card edges are
    decorative, not controls, and faint borders with background-only zone separation are the settled direction of
    entries #41–#42; the earlier wording that called the 1.17:1 card border an accessibility gap overstated it, and the
    visual-direction doc now records it as deliberate.)* **Done afterwards, one item at a time:** brand
    block is now a link home; the clone badge is `aria-hidden` and the two template nav items have a tooltip explaining
    it; the dead `setPartNameGenerator("row-actions")` was removed; the rename dialog no longer closes on an outside
    click; the two remaining `VaadinIcon`s (Add button, toast) became our own SVGs; nav items of unbuilt screens carry a
    "Soon" `Badge` (derived from `PlaceholderView`). The tag narrowed the label of "Problem Statement Library" until it
    was cut off with an ellipsis; widening the 248px drawer was rejected, so nav labels now wrap instead of truncating.
    **Rename dialog width regression, found and fixed (2026-12-31/2027-01-01):** the responsive pass changed the dialog
    field from `setWidth("24em")` to `min(24em, 100%)`; the percentage depends on the dialog, which sizes itself from
    the
    field, so the dialog collapsed to the field's default width and clipped long names. It went unnoticed because only
    the
    main page was checked at desktop and phone widths, not the dialogs, and no test covers dialog size. Fixed with a
    fixed
    24em plus a separate `setMaxWidth("100%")` (verified by the user at desktop and phone width); a test pins both
    values. **Lesson:** after any sizing change, open every dialog at desktop and phone width. **Icon row actions,
    redone (2027-01-01):** the first attempt (hand-drawn icons, muted colours, and a dialog width
    workaround) was reverted in full and redone step by step: Lucide `pencil`/`trash` downloaded with its licence, then
    the buttons swapped (user checked both dialogs at desktop and phone width), then a soft hover tint. Colours stay as
    the
    text buttons had them; muted-at-rest was offered and declined. **Postponed, not decided:** a narrower column (about
    720px) for Skill Clusters only, via a view-scoped modifier class (generic `.hb-page` untouched). Revisit once at
    least one more reference-data screen exists to compare widths
    against; the open concern is the width jumping between sidebar items and the empty space growing on wide screens.
    **Follow-ups (2027-01-02):** dark tooltips (Aura's documented tooltip properties in `tokens.css`), tooltips above
    the
    row icons, autofocus on the quick-add field on every device (a desktop-only version was built and dropped), a red
    1px
    focus ring on destructive confirm buttons (Vaadin draws the ring on programmatic focus even after a mouse click),
    and
    focus restored to the renamed row's button after a rename and to the name field after a remove. Details in
    `visual-direction-reference.md`. **Sort order (2027-01-02):** the Skill Clusters grid is sorted by name, A to Z,
    ignoring case (`ORDER BY LOWER(name)`, then
    id), not by creation order, so related clusters ("Java + Spring Boot + REST" and its variants) sit together and a
    new one
    lands in a predictable place. Considered and not chosen: creation order (keeps the seed's plain-to-specialised
    progression), newest first, and usage (needs tables that don't exist yet). Side effect handled: a new row can land
    off-screen
    on a long list, so after an add the page scrolls to it (`scrollIntoView(Block.NEAREST)` on its Rename button, so it
    only
    moves if the row is off-screen). `grid.scrollToIndex` doesn't work here because the grid shows all its rows.
    **Confirm-dialog copy, done last:** the remove confirmation now reads “<name>” will be removed from the taxonomy.
    This can’t be undone. (typographic quotes and apostrophe, written as `\u` escapes in the source so the file encoding
    can't mangle them). **Not done, deliberately:** a sentence on what happens to hackathons/problem statements that use
    the cluster, which can't
    be written until those tables exist (the architecture proposal lists "cluster in use" as an open question), and an
    "Undo" toast action, which is a separate design choice. Deriving
    `--hb-border`/`--hb-hover` from Aura was dropped along with (d): it would only risk changing the approved look.
    **Status: decided and built for items 1–4; the open list above is worked through one item at a time.**
