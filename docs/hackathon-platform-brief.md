# Project Brief: Hackathon Management & Evaluation Platform

## 1. Context

We (HCLTech's technical hiring/training function) run structured hackathons as a hiring and assessment mechanism:

- **College hackathons**: final-year students, conducted on-site at the college itself (potentially across multiple
  college locations under one hackathon event, as seen in reference screenshots showing different cities per squad).
- **Internal hackathons**: experienced candidates, conducted at our company campus.

Candidates are organized into **squads of 3–5**, each squad assigned a distinct use case. We are a panel that travels to
the venue and runs the hackathon in person — **this platform does not make the hackathon remote**. Its purpose is to
bring every artifact, score, and decision into one transparent, auditable system instead of scattered spreadsheets,
emails, and verbal scoring.

**Goal**: a structured, transparent, streamlined process for organizing, evaluating, and reporting on hackathons — not
full automation of judgment. AI assists the panel (speeds up first-pass review, surfaces what to dig into); humans make
the calls that matter (scores, selection decisions).

**Reference material**: a set of screenshots from a similar existing tool (GUVI/HCL) was reviewed during scoping,
showing a panel-member view of a live hackathon (hackathon list, per-stage reports, an overall per-squad report, and a
participant report). Treat these as a useful reference for UI patterns and data shape, not as a spec to copy verbatim —
our requirements (below) extend beyond what was shown there, especially around the AI evaluation layer.

## 2. Non-Goals (explicitly out of scope)

- Not a remote/virtual hackathon platform — panel and candidates are physically present; the platform supports, not
  replaces, in-person facilitation.
- Not an autonomous evaluator — AI output is advisory input to panel members, never a final score or decision on its
  own.
- Not a general LMS or training platform (that's a separate system in our org already).

## 3. Core Workflow (stages — extend as needed, don't treat as fixed/final)

Each stage has a **type** (e.g., `Problem Selection`, `Form Submission`, `Demo/Interview`), a **submission level** (team
vs individual), and its own status lifecycle (`Not Started` → `In Review`/`Submitted` → `Accepted`/`Rejected`, or
similar — make this configurable, not hardcoded).

1. **Problem statement selection** (type: Problem Selection, team submission): squad is assigned — or selects from a
   small pool — a use case. Reference screenshots show each squad's problem statement is a **rich structured document**,
   not just a title: a short title and one-line summary, then **Business Context**, **Objective** (bullet list of
   functional requirements), and **Domain Data & Build Scenario** (explicit technical specs: language/version,
   framework, persistence, validation, testing approach). This suggests problem statements should be authored (or
   AI-assisted-generated) as structured content with these sections, and that **different squads in the same hackathon
   can get different-but-comparable use cases** (e.g., two squads both build a layered Spring Boot REST service, one for
   order management, one for leave management) — likely to deter copying while keeping evaluation apples-to-apples.
   Design the problem-statement entity to support this: a structured template + per-squad variant generation/assignment,
   administered by Admin.
2. **Solution design submission** (type: Form Submission, team submission): squad uploads a design artifact
   (PDF/PPT/Markdown) and optionally a Figma link, before coding starts.
3. **Code submission** (type: Form Submission, team submission): squad implements on individual machines; commits/merges
   to a shared GitHub repo per squad; platform links to and periodically pulls that repo (not a code hosting
   replacement — GitHub remains source of truth).
4. **Show & tell / demo** (type: Demo/Interview, individual-level assessment within a team submission): squad presents;
   panel questions individual candidates to assess individual contribution within the squad.
5. **Scoring**: panel scores at each stage per a configurable rubric; a stage starts at score `0`/unscored until the
   panel acts; running + final totals drive selection.
6. **Reporting**: per-candidate, per-squad, per-hackathon, and cross-hackathon reports for decision-makers.

## 4. AI-Assisted Evaluation (Step 1, ahead of panel review)

This is a first-pass layer that produces a **panel-facing briefing**, not a score. For both the design submission and
the code submission, generate:

- A structured summary of what was submitted and against what was asked (use-case/requirement coverage, gaps,
  inconsistencies) — using the structured problem-statement sections (Objective, Domain Data & Build Scenario) above as
  the ground truth to check against.
- Specific pointers for the panel: "what to check," "where to dig deeper," "which candidate's commits touch which
  modules" (to support the individual-contribution interview).
- A **code quality overview**: structure, test coverage, obvious anti-patterns, adherence to the design doc and to the
  stated technical specs (e.g., "problem asked for Spring Boot 4 + Jakarta Bean Validation — repo uses javax.validation,
  flag as a spec deviation").
- An **AI-generated-code estimate**: rough proportion of the codebase that looks AI-generated, with a confidence
  indicator and the signals used — not a binary accusation.

**Implementation approach** (combine both, make the mix configurable per hackathon, not hardcoded):

- **LLM-based analysis**: send design doc + repo contents (or a curated subset — commit history, diffs, key files) to an
  LLM API to generate the human-readable review notes and coverage/gap analysis described above.
- **Static analysis / heuristics**: run code-quality tooling (e.g., complexity, duplication, style/lint signals —
  SonarQube-style or equivalent for a Java/Spring Boot stack) and AI-content heuristics (commit cadence/patterns,
  stylistic uniformity, boilerplate signatures) to produce the quantitative inputs that back the AI-generated-code
  estimate and feed the LLM step rather than replace it.
- Design this as a pluggable pipeline (interface + swappable implementations) so the LLM provider, static-analysis
  tooling, and AI-detection heuristics can each be upgraded or replaced independently.
- Every AI-generated output must be clearly labeled as such in the UI and must never auto-populate or override a panel
  member's score field.

## 5. Roles & Permissions (minimum set — expect more as design proceeds)

- **Admin**: manage panel members, candidates, squads, use cases, hackathon events; author/configure problem-statement
  templates and per-squad variants; configure scoring rubrics and stage weightages; full reporting access; configure the
  AI-evaluation pipeline per hackathon.
- **Panel member**: view squads assigned to them (reference screenshots show a panel member landing on "My Hackathons,"
  filtered to their own assignments); view per-stage reports and an overall per-squad report with full submission detail
  (team members incl. a designated **lead**, stage-by-stage status/score, and the squad's assigned problem statement in
  full); view AI-generated briefing for their squads; score each stage; schedule/log candidate calls; add qualitative
  notes; export reports (CSV and a downloadable formatted report, per the reference screenshots).
- **Candidate**: view assigned use case; upload design doc; submit/link GitHub repo; view their own stage status and (if
  policy allows) their own scores; request/schedule a panel call.
- Consider whether a **Squad lead** role (distinct from "a member flagged as lead," as shown in the reference
  screenshots) or a **read-only observer** (e.g., HR, hiring manager) role is needed in later phases — raise this as an
  open question rather than assuming.

## 6. Representative Functional Requirements (not exhaustive — treat the following as a floor, not a ceiling)

- CRUD for panel members, candidates, squads, use cases, hackathon events.
- Assign/reassign panel members to squads (many-to-many should be supported — a squad may need more than one panel
  member, a panel member may cover multiple squads).
- Each hackathon event tracks: active/inactive state, public/private visibility, stage count, participant count, and a
  current overall status (e.g., "Submissions Open") — matching the summary-card pattern seen in the reference homepage.
- Candidate self-service: pick up use case, upload design doc, submit repo link, request a call slot.
- Scoring entry per stage per rubric, with running totals and final ranking per hackathon.
- **Reporting views** (the reference tool's structure is a solid starting point):
    - *Per-stage report*: for a given stage, summary counters (in review / accepted / total teams / last updated) plus a
      filterable, exportable team list with status and (where applicable) score.
    - *Overall report*: per-squad drill-down showing team roster (with lead flag and email), a stage-summary table
      (stage name, type, submission level, status, score), and full expandable detail per stage (for Problem Selection:
      the complete assigned problem statement; for Form Submission stages: submitted artifacts, submitter, timestamp,
      score).
    - *Participant report*: one row per candidate, with configurable/selectable columns (team, location, per-stage
      status/score/submission-timestamp/artifact links), searchable and exportable.
    - Cross-hackathon trends (e.g., by college, by use-case domain, by band for internal hackathons) as a later-phase
      addition.
- Audit trail: who scored what, when, and any score changes — transparency is a stated goal, so scoring history should
  not be silently overwritable.
- Notifications: candidates/panel notified on stage deadlines, call scheduling, score publication (channel — email vs
  in-app — to be decided in design).

## 7. Technical Direction

- **Stack**: Java + Spring Boot backend (matches existing team expertise and tooling). Frontend framework open to
  recommendation in the design phase, but should integrate cleanly with a Spring Boot backend (e.g., Thymeleaf for
  server-rendered simplicity, or a separate SPA if the UI complexity warrants it — propose and justify a choice rather
  than defaulting silently).
- **Deployment**: cloud-hosted, assumes reasonably reliable venue connectivity (college Wi-Fi/mobile hotspot or company
  network). Do not design for offline-first operation, but do consider graceful degradation (e.g., read-only cached
  views) if connectivity drops briefly during a demo session — flag this as a nice-to-have, not a hard requirement.
- **Data model**: must support many-to-many panel↔squad links, versioned submissions (a design doc or repo link may be
  resubmitted), a configurable rubric/weightage model per hackathon (not hardcoded stage scores) since hackathon
  structure varies by type (college vs internal) and may evolve, a structured problem-statement entity with sections
  (summary, business context, objectives, technical/domain spec) supporting per-squad variants, and a participant
  location/venue attribute (for multi-location college events under one hackathon).
- **Integrations**: GitHub (repo metadata, commits, contributor stats — read access only, via API/webhook, not a git
  host replacement) as a first-class integration; LLM API provider should be abstracted behind an interface, not
  hardcoded to one vendor.
- **Security/privacy**: candidate PII (especially for college students) and panel evaluation notes should be
  access-controlled by role; scoring data should not be editable outside an audited flow.

## 8. Suggested Delivery Phasing (even though scope below is the full spec, build in phases)

1. **Phase 1 (foundation)**: Admin + core entities (candidates, panel, squads, use cases/problem statements, hackathon
   events), squad formation, panel↔squad assignment, basic design-doc and repo-link submission by candidates.
2. **Phase 2 (scoring & reporting core)**: configurable rubric/stage scoring, running totals, the three report views in
   Section 6 (per-stage, overall, participant), audit trail, CSV/report export.
3. **Phase 3 (AI evaluation layer)**: static-analysis pipeline, LLM-based design/code review briefing, AI-generated-code
   estimate, surfaced to panel as advisory notes.
4. **Phase 4 (polish & scale)**: call scheduling, notifications, cross-hackathon analytics/trends, UI refinement.

## 9. Open Questions to Resolve During Design (do not assume answers — ask)

- Exact rubric structure: is weightage fixed across all hackathons or fully configurable per event/use-case?
- Problem-statement variants: are they authored manually per squad by Admin, generated via templates, or AI-assisted —
  and how is "comparable difficulty across variants" ensured/verified?
- Should candidates see their own scores/feedback, and if so, at what point (immediately per stage, or only after final
  selection)?
- Call scheduling: integrate with an existing calendar system (Outlook/Google Calendar) or a simple in-platform slot
  picker?
- Data retention: how long do we keep candidate submissions/scores, especially for college hackathons involving external
  students?
- Multi-tenancy: does one deployment serve all hackathons org-wide, or is per-event/per-college isolation needed?

## 10. What "Done" Looks Like for This Project

A working platform where: an admin can stand up a new hackathon end-to-end (squads, use cases, panel assignment) in
minutes; candidates self-serve their submissions; panel members get an AI-assisted briefing before they sit down with
each squad; and after the event, a transparent, exportable scoring record exists that would hold up to a challenge on
"why was this candidate selected and this one not."
