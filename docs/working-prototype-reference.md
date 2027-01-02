# Working Prototype — Reference

This describes the functional (unstyled) click-through prototype that was built to nail down flow, data model, and
business rules before any real implementation — a single-file hash-router SPA (plain HTML/CSS/JS, no framework), with
its data persisted to `localStorage`. Deliberately unstyled — it is **not** the visual spec (see
`visual-direction-reference.md` for that); it is the **flow/field/business-rule spec**, now superseded in authority by
`architecture-proposal.md` for the real build but kept here as a working reference for exact screen-by-screen behavior.

## What it is

A single-file hash-router SPA (plain HTML/CSS/JS, no framework), with `DB` persisted to `localStorage`. Deliberately
unstyled/bare — the point of this prototype was to nail down **flow, data model, and business rules**, not visuals.

## Screens built (all functional, all verified)

**Admin — full 6-step setup wizard, in real order:**

1. Create Hackathon
2. Venues
3. Stages & Rubric — stage CRUD with 100%-enforced weights, rubric criteria editor with 100%-enforced weights,
   clone-from-template
4. Problem Statements — shared/first-come pool per skill cluster, locks on first pick, clone-from-library
5. Candidate Intake (two variants: College Roster import, and Internal/Open-Invite register-and-assign)
6. Panel Assignment — many-to-many panel↔squad, round-robin auto-assign grouped by skill cluster with remote-capable
   gating, swap vs. remove vs. assign each separately audit-logged. Final step — "Finish setup" (Draft → Active) lives
   here.

**Reference-data library screens (Settings):**

- Skill Clusters (fixed 12-value org taxonomy) — **built in the real app (2026-12-26)**: list with quick-add, rename
  (dialog) and remove (confirm). Names are unique ignoring case and are trimmed; a blank name is rejected. Seeded with
  the
  12 org values. Rename and remove are unrestricted until other records reference clusters (open questions in
  `hackathon-mocks-and-decisions.md`). See `visual-direction-reference.md` § "Real-build conventions" for how it differs
  from the mock.
- Venues — **built in the real app (2027-01-02)**: quick-add row (name, kind College / Office / Remote, optional city
  and state) above a list with an "Edit" dialog (all four fields) and remove (confirm). Names are unique ignoring case
  and are trimmed. City and state are required for a College or an Office (marked required, error "City is required."),
  optional for Remote. Same open question as Skill Clusters: removal is
  unrestricted until squads reference venues.
- Panel Directory (includes "can judge remote" checkbox)
- Stage Types (reusable `{name, isScored}` reference data — not a hardcoded enum)
- Rubric Templates (library, grouped by scored Stage Type)
- Problem Statement Library (templates to clone from)

**Not yet built/mocked at all:** Panel/Judge scoring screens, AI-review briefing, Candidate-facing screens (pick a
problem statement, submit), the three reporting views.

## Key structural/business rules baked into the prototype

- Stage weights and rubric criteria weights are both **structurally blocked at 100%**, not soft warnings.
- A squad's "needs a remote-capable panelist" flag is **derived** (any member `attendanceMode === 'REMOTE'`), never
  stored.
- Panel members are **global reference data**, not hackathon-scoped; `PanelAssignment` is the per-hackathon join.
- Swap is a **single audited action**, distinct from remove+assign.
- A `ProblemStatement` **locks the instant any squad picks it**; the pool is shared/first-come, duplicate picks before
  lock are fine.
- Auto-assign only ever fills a squad with **zero** panelists — never overwrites a manual assignment.
- `StageType.isScored` (not a hardcoded list) decides whether a stage needs a rubric and counts toward the weighted
  score.

For the full entity-level detail these screens should map to in the real build, see `architecture-proposal.md` section 3
(Core data model) — that doc is the authoritative data model going forward; this prototype predates and informed it, and
its screen order/business rules above still describe the correct behavior to replicate in Vaadin.
