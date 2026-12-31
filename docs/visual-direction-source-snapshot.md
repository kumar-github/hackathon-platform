# Admin Visual Direction — Source Snapshot (current state only)

> **Superseded in places (2026-12-26):** this snapshot is the original mock markup and is kept as-is. The real build
> deliberately differs on page padding, header anatomy and spacing, grid/card treatment, the quick-add row, accent
> mapping, copy and validation messages. Where this file and `visual-direction-reference.md` § "Real-build conventions"
> disagree, **that section wins**.

**Why this doc exists:** `visual-direction-reference.md` records the decisions and the recipe in words; this doc is the
actual markup for the **current, settled** boards only, embedded as text so the design survives independently of the
live claude.ai Project artifact it came from. This is the exact, working, visually-verified state of all 3 current
boards as of **2026-12-25**, including the Manrope typography change, the left-anchored (not centered) content wrapper
fix, and the full-page-height (`min-height:100vh`) fix.

**Note on scope:** per the project's own decision that early mock/trial-and-error material is unnecessary to carry
forward, this export deliberately excludes: the retired deep-violet alternate board (`Hybrid.dc.html`), the frozen
GUVI/HCL pixel-match reference board (`GuviSurfaces.dc.html`), the historical 3-board `canvas.json`, and the rejected
typography candidates (A/C/D/E, which exist only as a one-off comparison board, not as part of this snapshot). Only the
settled, current direction travels into the real build.

## canvas.json (current, 3 boards)

```json
{
  "v": 3,
  "attachments": {},
  "boards": {
    "HackathonsList.dc.html": {
      "expand": "fill",
      "h": 900,
      "title": "00 — Hackathons list (home/default route)",
      "w": 1360,
      "x": -1440,
      "y": 0
    },
    "HybridBaseline.dc.html": {
      "expand": "fill",
      "h": 840,
      "title": "01 — Hybrid, Baseline identity (flat bordered card + stepper A) — the confirmed, go-forward direction",
      "w": 1360,
      "x": 0,
      "y": 0
    },
    "Settings-SkillClusters.dc.html": {
      "expand": "fill",
      "h": 1560,
      "title": "02 — Skill Clusters (Reference Data)",
      "w": 1360,
      "x": 1440,
      "y": 0
    }
  },
  "createdOnFiles": {
    "at": "2026-12-24T00:00:00Z",
    "v": 1
  },
  "designSystems": [],
  "launch": {
    "view": "canvas"
  },
  "notes": {
    "title1": {
      "kind": "title1",
      "maxW": 6000,
      "text": "Admin wizard — Create Hackathon (step 1), plus the global nav shell sample. Board 01 (Hybrid, Baseline identity — indigo) is the confirmed go-forward visual direction; all future admin-UI visual work happens here only. Board 00 is the Hackathons list/home screen, now styled with the same recipe and nav shell, with its own \"+ New Hackathon\" entry point into board 01. Board 02 is the first of the 6 Reference Data screens being restyled with the same recipe + nav shell, mirroring the low-fidelity \"Admin UI Mocks\" canvas content. The earlier deep-violet alternate and the frozen GUVI reference board have been retired now that the direction is settled.",
      "w": 240,
      "x": -1440,
      "y": -220
    }
  },
  "order": [
    "HackathonsList.dc.html",
    "HybridBaseline.dc.html",
    "Settings-SkillClusters.dc.html"
  ],
  "pages": [],
  "title": "Hackathon Platform — Admin Visual Direction"
}
```

## 00 — HackathonsList.dc.html (Hackathons list / home screen)

```html
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <title>Hybrid — Baseline identity — Hackathons</title>
</head>
<body>
<div>
    <link rel="stylesheet"
          href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;family=Manrope:wght@700;800&amp;display=swap">
    <style>
        html, body {
            height: 100%;
            margin: 0
        }

        * {
            font-family: 'Inter', ui-sans-serif, system-ui, sans-serif;
        }

        .hb-btn {
            font-weight: 600;
            font-size: 14.5px;
            border-radius: 9px;
            padding: 11px 18px;
            border: none;
            cursor: pointer;
            background: #4F46E5;
            color: #fff;
            display: inline-flex;
            align-items: center;
            gap: 8px;
            box-shadow: 0 1px 2px rgba(16, 24, 40, .05), 0 2px 8px rgba(79, 70, 229, .28)
        }

        .hb-chip {
            font-size: 11px;
            font-weight: 700;
            padding: 3px 9px;
            border-radius: 6px;
            background: #E6E5FB;
            color: #4F46E5;
            letter-spacing: .01em;
            white-space: nowrap
        }

        .hb-chip-green {
            font-size: 11px;
            font-weight: 700;
            padding: 3px 9px;
            border-radius: 6px;
            background: #E3F6EA;
            color: #187A43;
            letter-spacing: .01em;
            white-space: nowrap
        }

        .hb-chip-neutral {
            font-size: 11px;
            font-weight: 700;
            padding: 3px 9px;
            border-radius: 6px;
            background: #F2F3F5;
            color: #63666F;
            letter-spacing: .01em;
            white-space: nowrap
        }

        .hb-typetag {
            font-size: 12px;
            color: #63666F
        }

        .hb-row {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 24px;
            padding: 18px 24px;
            border-bottom: 1px solid #F2F3F5
        }

        .hb-row:last-child {
            border-bottom: none
        }

        .hb-rowname {
            font-size: 14.5px;
            font-weight: 600;
            color: #13151A;
            margin-bottom: 3px
        }

        .hb-rowmeta {
            font-size: 12.5px;
            color: #63666F;
            display: flex;
            align-items: center;
            gap: 8px
        }

        .hb-rowmeta .dot {
            width: 3px;
            height: 3px;
            border-radius: 50%;
            background: #C7C9CF
        }

        .hb-progress-track {
            width: 140px;
            height: 5px;
            border-radius: 3px;
            background: #ECEDF0;
            overflow: hidden;
            margin-top: 8px
        }

        .hb-progress-fill {
            height: 100%;
            background: #4F46E5;
            border-radius: 3px
        }

        .hb-rowaction {
            font-size: 13px;
            font-weight: 600;
            color: #4F46E5;
            text-decoration: none;
            white-space: nowrap
        }

        .hb-rowright {
            display: flex;
            flex-direction: column;
            align-items: flex-end;
            gap: 6px;
            flex-shrink: 0
        }

        .hb-navitem {
            display: flex;
            align-items: center;
            gap: 10px;
            margin: 0 8px;
            padding: 9px 12px;
            border-radius: 8px;
            font-size: 13.5px;
            font-weight: 500;
            color: #13151A;
            text-decoration: none;
            cursor: pointer
        }

        .hb-navitem svg {
            flex-shrink: 0;
            width: 17px;
            height: 17px;
            color: #63666F
        }

        .hb-navitem span {
            flex: 1;
            min-width: 0
        }

        .hb-navitem:hover:not(.hb-navitem-active) {
            background: #F2F3F5
        }

        .hb-navitem-active {
            background: #E6E5FB;
            color: #4F46E5;
            font-weight: 600;
            border-radius: 0 8px 8px 0;
            position: relative
        }

        .hb-navitem-active svg {
            color: #4F46E5
        }

        .hb-navitem-active::before {
            content: "";
            position: absolute;
            left: 0;
            top: 0;
            bottom: 0;
            width: 3px;
            background: #4F46E5;
            border-radius: 0 2px 2px 0
        }

        .hb-navsection {
            margin: 16px 20px 6px;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: .05em;
            text-transform: uppercase;
            color: #A0A4AD
        }

        .hb-navitem .hb-navicowrap {
            position: relative;
            display: flex;
            flex: none;
            min-width: 0
        }

        .hb-clonebadge {
            position: absolute;
            bottom: -3px;
            right: -4px;
            width: 11px;
            height: 11px;
            border-radius: 3px;
            display: flex;
            align-items: center;
            justify-content: center;
            background: #ffffff
        }

        .hb-clonebadge svg {
            width: 7.5px;
            height: 7.5px;
            color: #A0A4AD
        }

        .hb-navitem:hover:not(.hb-navitem-active) .hb-clonebadge {
            background: #F2F3F5
        }

        .hb-navitem-active .hb-clonebadge {
            background: #E6E5FB
        }
    </style>
    <div style="display:flex;min-height:100vh;background:#F7F7F8;box-sizing:border-box;color:#13151A">

        <aside style="width:248px;flex-shrink:0;background:#ffffff;border-right:1px solid #ECEDF0;display:flex;flex-direction:column;padding:20px 0">
            <div style="display:flex;align-items:center;gap:10px;padding:0 20px 20px">
                <div style="width:26px;height:26px;border-radius:7px;background:#4F46E5;display:flex;align-items:center;justify-content:center;color:#fff;font-weight:700;font-size:13px;flex-shrink:0">
                    H
                </div>
                <span style="font-weight:600;font-size:14px;letter-spacing:-.01em">Hackathon Platform</span>
            </div>
            <nav style="flex:1;display:flex;flex-direction:column;gap:2px">
                <a class="hb-navitem hb-navitem-active" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <path d="M3.5 10.5 12 3l8.5 7.5"></path>
                        <path d="M5.5 9v10a1 1 0 0 0 1 1h4v-6.5h3V20h4a1 1 0 0 0 1-1V9"></path>
                    </svg>
                    <span>Hackathons</span>
                </a>

                <div class="hb-navsection">Reference Data</div>

                <a class="hb-navitem" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <path d="M20.5 13.3 13.3 20.5a2 2 0 0 1-2.8 0L2.5 12.5V2.5h10l8 8a2 2 0 0 1 0 2.8Z"></path>
                        <circle cx="7.3" cy="7.3" r="1.4"></circle>
                    </svg>
                    <span>Skill Clusters</span>
                </a>
                <a class="hb-navitem" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <path d="M12 21s7-7.5 7-12a7 7 0 1 0-14 0c0 4.5 7 12 7 12Z"></path>
                        <circle cx="12" cy="9" r="2.3"></circle>
                    </svg>
                    <span>Venues</span>
                </a>
                <a class="hb-navitem" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <circle cx="9" cy="7" r="3"></circle>
                        <path d="M15.5 3.2a3.2 3.2 0 0 1 0 6.1"></path>
                        <path d="M2.5 19v-1a4 4 0 0 1 4-4h5a4 4 0 0 1 4 4v1"></path>
                        <path d="M19.5 19v-1a4 4 0 0 0-2.7-3.8"></path>
                    </svg>
                    <span>Panel Directory</span>
                </a>
                <a class="hb-navitem" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <rect x="4" y="4" width="16" height="4.2" rx="1"></rect>
                        <rect x="4" y="9.9" width="16" height="4.2" rx="1"></rect>
                        <rect x="4" y="15.8" width="16" height="4.2" rx="1"></rect>
                    </svg>
                    <span>Stage Types</span>
                </a>

                <a class="hb-navitem" href="#">
        <span class="hb-navicowrap">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
               stroke-linejoin="round"><path d="m4 6 1.8 1.8L9.5 4"></path><path d="M13 6.5h7"></path><path
                  d="m4 13 1.8 1.8L9.5 11"></path><path d="M13 13.5h7"></path><path d="m4 20 1.8 1.8L9.5 18"></path><path
                  d="M13 20.5h7"></path></svg>
          <span class="hb-clonebadge"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4"
                                           stroke-linecap="round" stroke-linejoin="round"><rect x="8" y="8" width="12"
                                                                                                height="12"
                                                                                                rx="2"></rect><path
                  d="M4 16V6a2 2 0 0 1 2-2h10"></path></svg></span>
        </span>
                    <span>Rubric Templates</span>
                </a>
                <a class="hb-navitem" href="#">
        <span class="hb-navicowrap">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
               stroke-linejoin="round"><path
                  d="M12 5.5c-1.8-1.3-4.2-1.8-6.5-1.3a1 1 0 0 0-.8 1v12.6a1 1 0 0 0 1.2 1c2-.4 4.1 0 5.6 1.2"></path><path
                  d="M12 5.5c1.8-1.3 4.2-1.8 6.5-1.3a1 1 0 0 1 .8 1v12.6a1 1 0 0 1-1.2 1c-2-.4-4.1 0-5.6 1.2"></path><path
                  d="M12 5.5v13.6"></path></svg>
          <span class="hb-clonebadge"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4"
                                           stroke-linecap="round" stroke-linejoin="round"><rect x="8" y="8" width="12"
                                                                                                height="12"
                                                                                                rx="2"></rect><path
                  d="M4 16V6a2 2 0 0 1 2-2h10"></path></svg></span>
        </span>
                    <span>Problem Statement Library</span>
                </a>

                <div style="flex:1"></div>
            </nav>
        </aside>

        <div style="flex:1;display:flex;flex-direction:column;min-width:0">

            <div style="display:flex;align-items:center;justify-content:flex-end;padding:14px 40px;background:rgba(255,255,255,.95);backdrop-filter:blur(6px);-webkit-backdrop-filter:blur(6px);border-bottom:1px solid rgba(236,237,240,.85);position:sticky;top:0;z-index:10">
                <div style="display:flex;align-items:center;gap:8px;border:1px solid #ECEDF0;border-radius:8px;padding:5px 11px">
                    <div style="width:6px;height:6px;border-radius:50%;background:#4F46E5"></div>
                    <span style="font-size:12px;font-weight:600;color:#63666F">Admin</span>
                </div>
            </div>

            <div style="max-width:1040px;margin:0;padding:40px 40px 56px;width:100%;box-sizing:border-box">

                <div style="display:flex;align-items:flex-start;justify-content:space-between;gap:20px;margin-bottom:28px">
                    <div>
                        <h1 style="margin:0 0 8px;font-size:28px;font-weight:700;letter-spacing:-.015em;font-family:'Manrope',sans-serif">
                            Hackathons</h1>
                        <p style="margin:0;font-size:14.5px;color:#63666F;max-width:480px;line-height:1.6">Every
                            hackathon you manage — college and internal, in setup, running, or finished.</p>
                    </div>
                    <button class="hb-btn" type="button" style="flex-shrink:0">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                             stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M12 5v14M5 12h14"></path>
                        </svg>
                        New Hackathon
                    </button>
                </div>

                <div style="background:#ffffff;border:1px solid #ECEDF0;border-radius:12px">

                    <div class="hb-row">
                        <div>
                            <div class="hb-rowname">College · FY28 Techblazer — Vijayawada</div>
                            <div class="hb-rowmeta"><span>College</span><span
                                    class="dot"></span><span>Private</span><span class="dot"></span><span>Step 3 of 6 — Stages &amp; Rubric</span>
                            </div>
                            <div class="hb-progress-track">
                                <div class="hb-progress-fill" style="width:42%"></div>
                            </div>
                        </div>
                        <div class="hb-rowright">
                            <span class="hb-chip">Draft</span>
                            <a class="hb-rowaction" href="#">Resume setup →</a>
                        </div>
                    </div>

                    <div class="hb-row">
                        <div>
                            <div class="hb-rowname">Internal · Credit Card Application Hackathon</div>
                            <div class="hb-rowmeta"><span>Internal · open-invite</span><span class="dot"></span><span>Private</span><span
                                    class="dot"></span><span>Step 5 of 6 — Candidate Intake</span></div>
                            <div class="hb-progress-track">
                                <div class="hb-progress-fill" style="width:75%"></div>
                            </div>
                        </div>
                        <div class="hb-rowright">
                            <span class="hb-chip">Draft</span>
                            <a class="hb-rowaction" href="#">Resume setup →</a>
                        </div>
                    </div>

                    <div class="hb-row">
                        <div>
                            <div class="hb-rowname">College · FY28 Techblazer — Hyderabad</div>
                            <div class="hb-rowmeta"><span>College</span><span
                                    class="dot"></span><span>Public</span><span class="dot"></span><span>18 squads · 6 panelists</span>
                            </div>
                        </div>
                        <div class="hb-rowright">
                            <span class="hb-chip-green">Active</span>
                            <a class="hb-rowaction" href="#">Open reporting view →</a>
                        </div>
                    </div>

                    <div class="hb-row">
                        <div>
                            <div class="hb-rowname">Internal · Spring Boot Microservices Challenge</div>
                            <div class="hb-rowmeta"><span>Internal · open-invite</span><span class="dot"></span><span>Private</span><span
                                    class="dot"></span><span>9 squads · 4 panelists</span></div>
                        </div>
                        <div class="hb-rowright">
                            <span class="hb-chip-green">Active</span>
                            <a class="hb-rowaction" href="#">Open reporting view →</a>
                        </div>
                    </div>

                    <div class="hb-row">
                        <div>
                            <div class="hb-rowname">College · FY27 Campus Hackathon — Vizag</div>
                            <div class="hb-rowmeta"><span>College</span><span
                                    class="dot"></span><span>Public</span><span class="dot"></span><span>Completed 11 Mar 2026</span>
                            </div>
                        </div>
                        <div class="hb-rowright">
                            <span class="hb-chip-neutral">Completed</span>
                            <a class="hb-rowaction" href="#">View results →</a>
                        </div>
                    </div>

                </div>

            </div>
        </div>
    </div>
</div>
</body>
</html>
```

## 01 — HybridBaseline.dc.html (indigo identity — Create Hackathon, the go-forward direction)

```html
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <title>Hybrid — Baseline identity — Create Hackathon</title>
</head>
<body>
<div>
    <link rel="stylesheet"
          href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;family=Manrope:wght@700;800&amp;display=swap">
    <style>
        html, body {
            height: 100%;
            margin: 0
        }

        * {
            font-family: 'Inter', ui-sans-serif, system-ui, sans-serif;
        }

        .hb-field {
            width: 100%;
            box-sizing: border-box;
            height: 42px;
            padding: 0 14px;
            border-radius: 9px;
            border: 1px solid #E2E4E9;
            background: #ffffff;
            color: #13151A;
            font-size: 14px;
            accent-color: #4F46E5
        }

        .hb-field::placeholder {
            color: #A0A4AD
        }

        .hb-field:focus {
            outline: none;
            border-color: #4F46E5;
            box-shadow: 0 0 0 3.5px rgba(79, 70, 229, .14)
        }

        .hb-label {
            display: flex;
            align-items: center;
            gap: 6px;
            font-size: 12px;
            font-weight: 600;
            letter-spacing: .01em;
            color: #4B4E57;
            margin-bottom: 8px
        }

        .hb-label svg {
            color: #A0A4AD
        }

        .hb-seg {
            display: inline-flex;
            border-radius: 9px;
            background: #F2F3F5;
            padding: 3px;
            gap: 2px
        }

        .hb-seg label {
            position: relative
        }

        .hb-seg input {
            position: absolute;
            opacity: 0;
            width: 1px;
            height: 1px
        }

        .hb-seg span {
            display: block;
            padding: 7px 14px;
            font-size: 13px;
            font-weight: 600;
            color: #63666F;
            cursor: pointer;
            border-radius: 6px;
            white-space: nowrap
        }

        .hb-seg input:checked + span {
            background: #ffffff;
            color: #4F46E5;
            box-shadow: 0 0 0 1px rgba(79, 70, 229, .16), 0 1px 2px rgba(16, 24, 40, .04)
        }

        .hb-btn {
            font-weight: 600;
            font-size: 14.5px;
            border-radius: 9px;
            padding: 11px 18px;
            border: none;
            cursor: pointer;
            background: #4F46E5;
            color: #fff;
            display: inline-flex;
            align-items: center;
            gap: 8px;
            box-shadow: 0 1px 2px rgba(16, 24, 40, .05), 0 2px 8px rgba(79, 70, 229, .28)
        }

        .hb-eyebrow {
            font-size: 12px;
            font-weight: 600;
            letter-spacing: .04em;
            color: #4F46E5;
            text-transform: uppercase
        }

        .hb-step-ico {
            width: 36px;
            height: 36px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-shrink: 0;
            position: relative
        }

        .hb-step-label {
            font-size: 11.5px;
            font-weight: 600;
            text-align: center;
            margin-top: 8px;
            line-height: 1.25
        }

        .hb-badge {
            position: absolute;
            bottom: -4px;
            right: -9px;
            min-width: 19px;
            height: 16px;
            border-radius: 8px;
            font-size: 9px;
            font-weight: 700;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 0 3px
        }

        .hb-chip {
            font-size: 11px;
            font-weight: 700;
            padding: 3px 9px;
            border-radius: 6px;
            background: #E6E5FB;
            color: #4F46E5;
            letter-spacing: .01em
        }

        .hb-line {
            flex: 1;
            margin-top: 18px;
            height: 3px;
            margin-left: -26px;
            margin-right: -26px;
            background-repeat: repeat-x;
            background-position: center
        }

        .hb-line-ahead {
            background-image: radial-gradient(circle, #CDD0D6 1.1px, transparent 1.2px);
            background-size: 7px 3px
        }

        .hb-line-done {
            background-image: radial-gradient(circle, #4F46E5 1.1px, transparent 1.2px);
            background-size: 7px 3px
        }

        .hb-navitem {
            display: flex;
            align-items: center;
            gap: 10px;
            margin: 0 8px;
            padding: 9px 12px;
            border-radius: 8px;
            font-size: 13.5px;
            font-weight: 500;
            color: #13151A;
            text-decoration: none;
            cursor: pointer
        }

        .hb-navitem svg {
            flex-shrink: 0;
            width: 17px;
            height: 17px;
            color: #63666F
        }

        .hb-navitem span {
            flex: 1;
            min-width: 0
        }

        .hb-navitem:hover:not(.hb-navitem-active) {
            background: #F2F3F5
        }

        .hb-navitem-active {
            background: #E6E5FB;
            color: #4F46E5;
            font-weight: 600;
            border-radius: 0 8px 8px 0;
            position: relative
        }

        .hb-navitem-active svg {
            color: #4F46E5
        }

        .hb-navitem-active::before {
            content: "";
            position: absolute;
            left: 0;
            top: 0;
            bottom: 0;
            width: 3px;
            background: #4F46E5;
            border-radius: 0 2px 2px 0
        }

        .hb-navsection {
            margin: 16px 20px 6px;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: .05em;
            text-transform: uppercase;
            color: #A0A4AD
        }

        .hb-navitem .hb-navicowrap {
            position: relative;
            display: flex;
            flex: none;
            min-width: 0
        }

        .hb-clonebadge {
            position: absolute;
            bottom: -3px;
            right: -4px;
            width: 11px;
            height: 11px;
            border-radius: 3px;
            display: flex;
            align-items: center;
            justify-content: center;
            background: #ffffff
        }

        .hb-clonebadge svg {
            width: 7.5px;
            height: 7.5px;
            color: #A0A4AD
        }

        .hb-navitem:hover:not(.hb-navitem-active) .hb-clonebadge {
            background: #F2F3F5
        }

        .hb-navitem-active .hb-clonebadge {
            background: #E6E5FB
        }
    </style>
    <div style="display:flex;min-height:100vh;background:#F7F7F8;box-sizing:border-box;color:#13151A">

        <aside style="width:248px;flex-shrink:0;background:#ffffff;border-right:1px solid #ECEDF0;display:flex;flex-direction:column;padding:20px 0">
            <div style="display:flex;align-items:center;gap:10px;padding:0 20px 20px">
                <div style="width:26px;height:26px;border-radius:7px;background:#4F46E5;display:flex;align-items:center;justify-content:center;color:#fff;font-weight:700;font-size:13px;flex-shrink:0">
                    H
                </div>
                <span style="font-weight:600;font-size:14px;letter-spacing:-.01em">Hackathon Platform</span>
            </div>
            <nav style="flex:1;display:flex;flex-direction:column;gap:2px">
                <a class="hb-navitem hb-navitem-active" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <path d="M3.5 10.5 12 3l8.5 7.5"></path>
                        <path d="M5.5 9v10a1 1 0 0 0 1 1h4v-6.5h3V20h4a1 1 0 0 0 1-1V9"></path>
                    </svg>
                    <span>Hackathons</span>
                </a>

                <div class="hb-navsection">Reference Data</div>

                <a class="hb-navitem" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <path d="M20.5 13.3 13.3 20.5a2 2 0 0 1-2.8 0L2.5 12.5V2.5h10l8 8a2 2 0 0 1 0 2.8Z"></path>
                        <circle cx="7.3" cy="7.3" r="1.4"></circle>
                    </svg>
                    <span>Skill Clusters</span>
                </a>
                <a class="hb-navitem" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <path d="M12 21s7-7.5 7-12a7 7 0 1 0-14 0c0 4.5 7 12 7 12Z"></path>
                        <circle cx="12" cy="9" r="2.3"></circle>
                    </svg>
                    <span>Venues</span>
                </a>
                <a class="hb-navitem" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <circle cx="9" cy="7" r="3"></circle>
                        <path d="M15.5 3.2a3.2 3.2 0 0 1 0 6.1"></path>
                        <path d="M2.5 19v-1a4 4 0 0 1 4-4h5a4 4 0 0 1 4 4v1"></path>
                        <path d="M19.5 19v-1a4 4 0 0 0-2.7-3.8"></path>
                    </svg>
                    <span>Panel Directory</span>
                </a>
                <a class="hb-navitem" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <rect x="4" y="4" width="16" height="4.2" rx="1"></rect>
                        <rect x="4" y="9.9" width="16" height="4.2" rx="1"></rect>
                        <rect x="4" y="15.8" width="16" height="4.2" rx="1"></rect>
                    </svg>
                    <span>Stage Types</span>
                </a>

                <a class="hb-navitem" href="#">
        <span class="hb-navicowrap">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
               stroke-linejoin="round"><path d="m4 6 1.8 1.8L9.5 4"></path><path d="M13 6.5h7"></path><path
                  d="m4 13 1.8 1.8L9.5 11"></path><path d="M13 13.5h7"></path><path d="m4 20 1.8 1.8L9.5 18"></path><path
                  d="M13 20.5h7"></path></svg>
          <span class="hb-clonebadge"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4"
                                           stroke-linecap="round" stroke-linejoin="round"><rect x="8" y="8" width="12"
                                                                                                height="12"
                                                                                                rx="2"></rect><path
                  d="M4 16V6a2 2 0 0 1 2-2h10"></path></svg></span>
        </span>
                    <span>Rubric Templates</span>
                </a>
                <a class="hb-navitem" href="#">
        <span class="hb-navicowrap">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
               stroke-linejoin="round"><path
                  d="M12 5.5c-1.8-1.3-4.2-1.8-6.5-1.3a1 1 0 0 0-.8 1v12.6a1 1 0 0 0 1.2 1c2-.4 4.1 0 5.6 1.2"></path><path
                  d="M12 5.5c1.8-1.3 4.2-1.8 6.5-1.3a1 1 0 0 1 .8 1v12.6a1 1 0 0 1-1.2 1c-2-.4-4.1 0-5.6 1.2"></path><path
                  d="M12 5.5v13.6"></path></svg>
          <span class="hb-clonebadge"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4"
                                           stroke-linecap="round" stroke-linejoin="round"><rect x="8" y="8" width="12"
                                                                                                height="12"
                                                                                                rx="2"></rect><path
                  d="M4 16V6a2 2 0 0 1 2-2h10"></path></svg></span>
        </span>
                    <span>Problem Statement Library</span>
                </a>

                <div style="flex:1"></div>
            </nav>
        </aside>

        <div style="flex:1;display:flex;flex-direction:column;min-width:0">

            <div style="display:flex;align-items:center;justify-content:space-between;padding:14px 40px;background:rgba(255,255,255,.95);backdrop-filter:blur(6px);-webkit-backdrop-filter:blur(6px);border-bottom:1px solid rgba(236,237,240,.85);position:sticky;top:0;z-index:10">
                <div style="display:flex;align-items:center;gap:10px">
                    <span style="color:#C7C9CF;font-size:13px">/</span>
                    <span style="color:#63666F;font-size:13px">New hackathon</span>
                    <span class="hb-chip">Draft</span>
                </div>
                <div style="display:flex;align-items:center;gap:8px;border:1px solid #ECEDF0;border-radius:8px;padding:5px 11px">
                    <div style="width:6px;height:6px;border-radius:50%;background:#4F46E5"></div>
                    <span style="font-size:12px;font-weight:600;color:#63666F">Admin</span>
                </div>
            </div>

            <div style="max-width:900px;margin:0;padding:40px 40px 56px;width:100%;box-sizing:border-box">

                <div style="display:flex;align-items:flex-start;margin-bottom:34px">
                    <div style="display:flex;flex-direction:column;align-items:center;width:88px">
                        <div class="hb-step-ico" style="background:#4F46E5;color:#fff">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                 stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M5 3v18M5 4h11l-2 4 2 4H5"></path>
                            </svg>
                            <span class="hb-badge"
                                  style="background:#3730A3;color:#fff;box-shadow:0 0 0 2px #F7F7F8">1</span>
                        </div>
                        <div class="hb-step-label" style="color:#13151A">Create</div>
                    </div>
                    <div class="hb-line hb-line-ahead"></div>
                    <div style="display:flex;flex-direction:column;align-items:center;width:88px">
                        <div class="hb-step-ico" style="background:#ffffff;border:1.5px solid #E2E4E9;color:#63666F">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                 stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M12 21s7-7.5 7-12a7 7 0 1 0-14 0c0 4.5 7 12 7 12Z"></path>
                                <circle cx="12" cy="9" r="2.3"></circle>
                            </svg>
                            <span class="hb-badge"
                                  style="background:#F7F7F8;color:#63666F;box-shadow:0 0 0 2px #F7F7F8,0 0 0 1.5px #E2E4E9">2</span>
                        </div>
                        <div class="hb-step-label" style="color:#63666F">Venues</div>
                    </div>
                    <div class="hb-line hb-line-ahead"></div>
                    <div style="display:flex;flex-direction:column;align-items:center;width:88px">
                        <div class="hb-step-ico" style="background:#ffffff;border:1.5px solid #E2E4E9;color:#63666F">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                 stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <path d="m3 7 2.5 2.5L8 7"></path>
                                <path d="m3 15 2.5 2.5L8 15"></path>
                                <path d="M12 8h9M12 16h9"></path>
                            </svg>
                            <span class="hb-badge"
                                  style="background:#F7F7F8;color:#63666F;box-shadow:0 0 0 2px #F7F7F8,0 0 0 1.5px #E2E4E9">3</span>
                        </div>
                        <div class="hb-step-label" style="color:#63666F">Stages &amp; Rubric</div>
                    </div>
                    <div class="hb-line hb-line-ahead"></div>
                    <div style="display:flex;flex-direction:column;align-items:center;width:88px">
                        <div class="hb-step-ico" style="background:#ffffff;border:1.5px solid #E2E4E9;color:#63666F">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                 stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M14 2H7a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8Z"></path>
                                <path d="M14 2v6h6"></path>
                                <path d="M9 13h6M9 17h6"></path>
                            </svg>
                            <span class="hb-badge"
                                  style="background:#F7F7F8;color:#63666F;box-shadow:0 0 0 2px #F7F7F8,0 0 0 1.5px #E2E4E9">4</span>
                        </div>
                        <div class="hb-step-label" style="color:#63666F">Problem Statements</div>
                    </div>
                    <div class="hb-line hb-line-ahead"></div>
                    <div style="display:flex;flex-direction:column;align-items:center;width:88px">
                        <div class="hb-step-ico" style="background:#ffffff;border:1.5px solid #E2E4E9;color:#63666F">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                 stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <circle cx="9" cy="7" r="3"></circle>
                                <path d="M15.5 3.2a3.2 3.2 0 0 1 0 6.1"></path>
                                <path d="M2.5 19v-1a4 4 0 0 1 4-4h5a4 4 0 0 1 4 4v1"></path>
                                <path d="M19.5 19v-1a4 4 0 0 0-2.7-3.8"></path>
                            </svg>
                            <span class="hb-badge"
                                  style="background:#F7F7F8;color:#63666F;box-shadow:0 0 0 2px #F7F7F8,0 0 0 1.5px #E2E4E9">5</span>
                        </div>
                        <div class="hb-step-label" style="color:#63666F">Candidate Intake</div>
                    </div>
                    <div class="hb-line hb-line-ahead"></div>
                    <div style="display:flex;flex-direction:column;align-items:center;width:88px">
                        <div class="hb-step-ico" style="background:#ffffff;border:1.5px solid #E2E4E9;color:#63666F">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                 stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <rect x="5" y="4" width="14" height="17" rx="2"></rect>
                                <path d="M9 2.5h6v3H9z"></path>
                                <path d="m9 13 2 2 4-4"></path>
                            </svg>
                            <span class="hb-badge"
                                  style="background:#F7F7F8;color:#63666F;box-shadow:0 0 0 2px #F7F7F8,0 0 0 1.5px #E2E4E9">6</span>
                        </div>
                        <div class="hb-step-label" style="color:#63666F">Panel Assignment</div>
                    </div>
                </div>

                <div class="hb-eyebrow">Step 1 of 6</div>
                <h1 style="margin:6px 0 8px;font-size:28px;font-weight:700;letter-spacing:-.015em;font-family:'Manrope',sans-serif">
                    Create hackathon</h1>
                <p style="margin:0 0 32px;font-size:14.5px;color:#63666F;max-width:480px;line-height:1.6">Name it,
                    choose its type, and set visibility and dates — everything else in the wizard builds on this.</p>

                <div style="background:#ffffff;border:1px solid #ECEDF0;border-radius:12px">

                    <div style="padding:18px 24px;border-bottom:1px solid #F2F3F5">
                        <label class="hb-label" style="margin-bottom:8px" for="hb-name">Hackathon name</label>
                        <input class="hb-field" id="hb-name" type="text" placeholder="e.g. College · FY28 Techblazer">
                    </div>

                    <div style="padding:20px 24px;border-bottom:1px solid #F2F3F5;display:flex;gap:28px;flex-wrap:wrap">
                        <div style="flex:1;min-width:220px">
                            <span class="hb-label">Type</span>
                            <div class="hb-seg">
                                <label><input type="radio" name="hb-type" checked=""><span>College</span></label>
                                <label><input type="radio" name="hb-type"><span>Internal · open-invite</span></label>
                            </div>
                        </div>
                        <div style="flex:1;min-width:180px">
                            <span class="hb-label">Visibility</span>
                            <div class="hb-seg">
                                <label><input type="radio" name="hb-vis" checked=""><span>Private</span></label>
                                <label><input type="radio" name="hb-vis"><span>Public</span></label>
                            </div>
                        </div>
                    </div>

                    <div style="padding:20px 24px 24px;display:flex;gap:20px">
                        <div style="flex:1">
                            <label class="hb-label" for="hb-start">Start date</label>
                            <input class="hb-field" id="hb-start" type="date">
                        </div>
                        <div style="flex:1">
                            <label class="hb-label" for="hb-end">End date</label>
                            <input class="hb-field" id="hb-end" type="date">
                        </div>
                    </div>

                    <div style="padding:16px 24px;border-top:1px solid #F2F3F5;display:flex;justify-content:flex-end">
                        <button class="hb-btn" type="button">
                            Continue to venues
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                 stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <path d="M5 12h14"></path>
                                <path d="M13 6l6 6-6 6"></path>
                            </svg>
                        </button>
                    </div>
                </div>

            </div>
        </div>
    </div>
</div>
</body>
</html>
```

## 02 — Settings-SkillClusters.dc.html (indigo identity — first Reference Data screen)

```html
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <title>Hybrid — Baseline identity — Skill Clusters</title>
</head>
<body>
<div>
    <link rel="stylesheet"
          href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;family=Manrope:wght@700;800&amp;display=swap">
    <style>
        html, body {
            height: 100%;
            margin: 0
        }

        * {
            font-family: 'Inter', ui-sans-serif, system-ui, sans-serif;
        }

        .hb-field {
            width: 100%;
            box-sizing: border-box;
            height: 42px;
            padding: 0 14px;
            border-radius: 9px;
            border: 1px solid #E2E4E9;
            background: #ffffff;
            color: #13151A;
            font-size: 14px
        }

        .hb-field::placeholder {
            color: #A0A4AD
        }

        .hb-field:focus {
            outline: none;
            border-color: #4F46E5;
            box-shadow: 0 0 0 3.5px rgba(79, 70, 229, .14)
        }

        .hb-label {
            display: flex;
            align-items: center;
            gap: 6px;
            font-size: 12px;
            font-weight: 600;
            letter-spacing: .01em;
            color: #4B4E57;
            margin-bottom: 8px
        }

        .hb-btn {
            font-weight: 600;
            font-size: 14.5px;
            border-radius: 9px;
            padding: 11px 18px;
            border: none;
            cursor: pointer;
            background: #4F46E5;
            color: #fff;
            display: inline-flex;
            align-items: center;
            gap: 8px;
            box-shadow: 0 1px 2px rgba(16, 24, 40, .05), 0 2px 8px rgba(79, 70, 229, .28);
            white-space: nowrap
        }

        .hb-chip {
            font-size: 11px;
            font-weight: 700;
            padding: 3px 9px;
            border-radius: 6px;
            background: #E6E5FB;
            color: #4F46E5;
            letter-spacing: .01em;
            white-space: nowrap
        }

        .hb-chip-neutral {
            font-size: 11px;
            font-weight: 700;
            padding: 3px 9px;
            border-radius: 6px;
            background: #F2F3F5;
            color: #63666F;
            letter-spacing: .01em;
            white-space: nowrap
        }

        .hb-eyebrow-muted {
            font-size: 11px;
            font-weight: 700;
            letter-spacing: .05em;
            color: #A0A4AD;
            text-transform: uppercase
        }

        .hb-table {
            width: 100%;
            border-collapse: collapse
        }

        .hb-table th {
            text-align: left;
            font-size: 11.5px;
            font-weight: 700;
            color: #A0A4AD;
            text-transform: uppercase;
            letter-spacing: .03em;
            padding: 0 10px 10px
        }

        .hb-table td {
            padding: 13px 10px;
            border-top: 1px solid #F2F3F5;
            font-size: 13.5px;
            color: #13151A;
            vertical-align: top
        }

        .hb-linkbtn {
            background: none;
            border: none;
            color: #4F46E5;
            font: inherit;
            font-size: 13px;
            font-weight: 600;
            cursor: pointer;
            padding: 0
        }

        .hb-linkbtn-danger {
            background: none;
            border: none;
            color: #B42318;
            font: inherit;
            font-size: 13px;
            font-weight: 600;
            cursor: pointer;
            padding: 0
        }

        .hb-callout {
            border-radius: 12px;
            padding: 18px 20px
        }

        .hb-callout-dashed {
            background: #ffffff;
            border: 1px dashed #D7D9DE
        }

        .hb-callout-neutral {
            background: #ffffff;
            border: 1px solid #ECEDF0
        }

        .hb-callout-green {
            background: #F1FAF4;
            border: 1px solid #C7E9D1
        }

        .hb-callout-title {
            font-size: 11px;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: .04em;
            margin-bottom: 8px
        }

        .hb-navitem {
            display: flex;
            align-items: center;
            gap: 10px;
            margin: 0 8px;
            padding: 9px 12px;
            border-radius: 8px;
            font-size: 13.5px;
            font-weight: 500;
            color: #13151A;
            text-decoration: none;
            cursor: pointer
        }

        .hb-navitem svg {
            flex-shrink: 0;
            width: 17px;
            height: 17px;
            color: #63666F
        }

        .hb-navitem span {
            flex: 1;
            min-width: 0
        }

        .hb-navitem:hover:not(.hb-navitem-active) {
            background: #F2F3F5
        }

        .hb-navitem-active {
            background: #E6E5FB;
            color: #4F46E5;
            font-weight: 600;
            border-radius: 0 8px 8px 0;
            position: relative
        }

        .hb-navitem-active svg {
            color: #4F46E5
        }

        .hb-navitem-active::before {
            content: "";
            position: absolute;
            left: 0;
            top: 0;
            bottom: 0;
            width: 3px;
            background: #4F46E5;
            border-radius: 0 2px 2px 0
        }

        .hb-navsection {
            margin: 16px 20px 6px;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: .05em;
            text-transform: uppercase;
            color: #A0A4AD
        }

        .hb-navitem .hb-navicowrap {
            position: relative;
            display: flex;
            flex: none;
            min-width: 0
        }

        .hb-clonebadge {
            position: absolute;
            bottom: -3px;
            right: -4px;
            width: 11px;
            height: 11px;
            border-radius: 3px;
            display: flex;
            align-items: center;
            justify-content: center;
            background: #ffffff
        }

        .hb-clonebadge svg {
            width: 7.5px;
            height: 7.5px;
            color: #A0A4AD
        }

        .hb-navitem:hover:not(.hb-navitem-active) .hb-clonebadge {
            background: #F2F3F5
        }

        .hb-navitem-active .hb-clonebadge {
            background: #E6E5FB
        }
    </style>
    <div style="display:flex;min-height:100vh;background:#F7F7F8;box-sizing:border-box;color:#13151A">

        <aside style="width:248px;flex-shrink:0;background:#ffffff;border-right:1px solid #ECEDF0;display:flex;flex-direction:column;padding:20px 0">
            <div style="display:flex;align-items:center;gap:10px;padding:0 20px 20px">
                <div style="width:26px;height:26px;border-radius:7px;background:#4F46E5;display:flex;align-items:center;justify-content:center;color:#fff;font-weight:700;font-size:13px;flex-shrink:0">
                    H
                </div>
                <span style="font-weight:600;font-size:14px;letter-spacing:-.01em">Hackathon Platform</span>
            </div>
            <nav style="flex:1;display:flex;flex-direction:column;gap:2px">
                <a class="hb-navitem" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <path d="M3.5 10.5 12 3l8.5 7.5"></path>
                        <path d="M5.5 9v10a1 1 0 0 0 1 1h4v-6.5h3V20h4a1 1 0 0 0 1-1V9"></path>
                    </svg>
                    <span>Hackathons</span>
                </a>

                <div class="hb-navsection">Reference Data</div>

                <a class="hb-navitem hb-navitem-active" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <path d="M20.5 13.3 13.3 20.5a2 2 0 0 1-2.8 0L2.5 12.5V2.5h10l8 8a2 2 0 0 1 0 2.8Z"></path>
                        <circle cx="7.3" cy="7.3" r="1.4"></circle>
                    </svg>
                    <span>Skill Clusters</span>
                </a>
                <a class="hb-navitem" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <path d="M12 21s7-7.5 7-12a7 7 0 1 0-14 0c0 4.5 7 12 7 12Z"></path>
                        <circle cx="12" cy="9" r="2.3"></circle>
                    </svg>
                    <span>Venues</span>
                </a>
                <a class="hb-navitem" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <circle cx="9" cy="7" r="3"></circle>
                        <path d="M15.5 3.2a3.2 3.2 0 0 1 0 6.1"></path>
                        <path d="M2.5 19v-1a4 4 0 0 1 4-4h5a4 4 0 0 1 4 4v1"></path>
                        <path d="M19.5 19v-1a4 4 0 0 0-2.7-3.8"></path>
                    </svg>
                    <span>Panel Directory</span>
                </a>
                <a class="hb-navitem" href="#">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                         stroke-linejoin="round">
                        <rect x="4" y="4" width="16" height="4.2" rx="1"></rect>
                        <rect x="4" y="9.9" width="16" height="4.2" rx="1"></rect>
                        <rect x="4" y="15.8" width="16" height="4.2" rx="1"></rect>
                    </svg>
                    <span>Stage Types</span>
                </a>

                <a class="hb-navitem" href="#">
        <span class="hb-navicowrap">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
               stroke-linejoin="round"><path d="m4 6 1.8 1.8L9.5 4"></path><path d="M13 6.5h7"></path><path
                  d="m4 13 1.8 1.8L9.5 11"></path><path d="M13 13.5h7"></path><path d="m4 20 1.8 1.8L9.5 18"></path><path
                  d="M13 20.5h7"></path></svg>
          <span class="hb-clonebadge"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4"
                                           stroke-linecap="round" stroke-linejoin="round"><rect x="8" y="8" width="12"
                                                                                                height="12"
                                                                                                rx="2"></rect><path
                  d="M4 16V6a2 2 0 0 1 2-2h10"></path></svg></span>
        </span>
                    <span>Rubric Templates</span>
                </a>
                <a class="hb-navitem" href="#">
        <span class="hb-navicowrap">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
               stroke-linejoin="round"><path
                  d="M12 5.5c-1.8-1.3-4.2-1.8-6.5-1.3a1 1 0 0 0-.8 1v12.6a1 1 0 0 0 1.2 1c2-.4 4.1 0 5.6 1.2"></path><path
                  d="M12 5.5c1.8-1.3 4.2-1.8 6.5-1.3a1 1 0 0 1 .8 1v12.6a1 1 0 0 1-1.2 1c-2-.4-4.1 0-5.6 1.2"></path><path
                  d="M12 5.5v13.6"></path></svg>
          <span class="hb-clonebadge"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4"
                                           stroke-linecap="round" stroke-linejoin="round"><rect x="8" y="8" width="12"
                                                                                                height="12"
                                                                                                rx="2"></rect><path
                  d="M4 16V6a2 2 0 0 1 2-2h10"></path></svg></span>
        </span>
                    <span>Problem Statement Library</span>
                </a>

                <div style="flex:1"></div>
            </nav>
        </aside>

        <div style="flex:1;display:flex;flex-direction:column;min-width:0">

            <div style="display:flex;align-items:center;justify-content:flex-end;padding:14px 40px;background:rgba(255,255,255,.95);backdrop-filter:blur(6px);-webkit-backdrop-filter:blur(6px);border-bottom:1px solid rgba(236,237,240,.85);position:sticky;top:0;z-index:10">
                <div style="display:flex;align-items:center;gap:8px;border:1px solid #ECEDF0;border-radius:8px;padding:5px 11px">
                    <div style="width:6px;height:6px;border-radius:50%;background:#4F46E5"></div>
                    <span style="font-size:12px;font-weight:600;color:#63666F">Admin</span>
                </div>
            </div>

            <div style="max-width:980px;margin:0;padding:40px 40px 56px;width:100%;box-sizing:border-box;display:flex;flex-direction:column;gap:22px">

                <div>
                    <div class="hb-eyebrow-muted" style="margin-bottom:6px">Reference Data</div>
                    <h1 style="margin:0 0 10px;font-size:26px;font-weight:700;letter-spacing:-.015em;display:flex;align-items:center;gap:9px;font-family:'Manrope',sans-serif">
                        Skill Clusters
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#A0A4AD" stroke-width="1.8">
                            <polygon points="12 2 2 7 12 12 22 7 12 2"></polygon>
                            <polyline points="2 17 12 22 22 17"></polyline>
                            <polyline points="2 12 12 17 22 12"></polyline>
                        </svg>
                    </h1>
                    <p style="margin:0;font-size:14.5px;color:#63666F;max-width:680px;line-height:1.65">
                        One shared taxonomy, used everywhere: a squad's cluster, a panel member's expertise tags, a
                        rubric's scope, and a problem statement's grouping. Standalone on purpose — editing it here
                        keeps every dependent screen in sync, instead of each one keeping its own tag list. The 10 Java
                        values below are the org's own fixed Skill Cluster list (maintained outside this platform), not
                        sample data — every candidate, panelist, rubric and problem statement is meant to map to exactly
                        one of them. C# + Angular and React + Node.js stay single broad values for now, pending their
                        own fine-grained lists.
                    </p>
                </div>

                <div style="background:#ffffff;border:1px solid #ECEDF0;border-radius:12px;padding:18px 20px;display:flex;align-items:flex-end;gap:14px;flex-wrap:wrap">
                    <div style="flex:2 1 240px">
                        <label class="hb-label" for="hb-cname">New cluster name</label>
                        <input id="hb-cname" class="hb-field" type="text" placeholder="e.g. Java + Spring Boot + REST">
                    </div>
                    <button type="button" class="hb-btn">
                        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                             stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M12 5v14M5 12h14"></path>
                        </svg>
                        Add cluster
                    </button>
                </div>

                <div style="background:#ffffff;border:1px solid #ECEDF0;border-radius:12px;padding:8px 14px">
                    <table class="hb-table">
                        <thead>
                        <tr>
                            <th>Name</th>
                            <th>Used by</th>
                            <th style="width:70px"></th>
                        </tr>
                        </thead>
                        <tbody>
                        <tr>
                            <td style="font-weight:600">Java + Spring Boot + REST</td>
                            <td style="color:#63666F">2 squads · 2 panelists · 2 problem statements · 1 rubric
                                template
                            </td>
                            <td>
                                <button type="button" class="hb-linkbtn">Edit</button>
                            </td>
                        </tr>
                        <tr>
                            <td style="font-weight:600;color:#A0A4AD">Java + Spring Boot + REST + Cloud <span
                                    class="hb-chip-neutral" style="margin-left:6px">unused</span></td>
                            <td style="color:#A0A4AD">Not yet used by any squad, panelist, or statement</td>
                            <td>
                                <button type="button" class="hb-linkbtn-danger">Remove</button>
                            </td>
                        </tr>
                        <tr>
                            <td style="font-weight:600;color:#A0A4AD">Java + Spring Boot + REST + DevOps <span
                                    class="hb-chip-neutral" style="margin-left:6px">unused</span></td>
                            <td style="color:#A0A4AD">Not yet used by any squad, panelist, or statement</td>
                            <td>
                                <button type="button" class="hb-linkbtn-danger">Remove</button>
                            </td>
                        </tr>
                        <tr>
                            <td style="font-weight:600;color:#A0A4AD">Java + Spring Boot + REST + Cloud + DevOps <span
                                    class="hb-chip-neutral" style="margin-left:6px">unused</span></td>
                            <td style="color:#A0A4AD">Not yet used by any squad, panelist, or statement</td>
                            <td>
                                <button type="button" class="hb-linkbtn-danger">Remove</button>
                            </td>
                        </tr>
                        <tr>
                            <td style="font-weight:600;color:#A0A4AD">Java + Spring Boot + REST + React <span
                                    class="hb-chip-neutral" style="margin-left:6px">unused</span></td>
                            <td style="color:#A0A4AD">Not yet used by any squad, panelist, or statement</td>
                            <td>
                                <button type="button" class="hb-linkbtn-danger">Remove</button>
                            </td>
                        </tr>
                        <tr>
                            <td style="font-weight:600;color:#A0A4AD">Java + Spring Boot + REST + Angular <span
                                    class="hb-chip-neutral" style="margin-left:6px">unused</span></td>
                            <td style="color:#A0A4AD">Not yet used by any squad, panelist, or statement</td>
                            <td>
                                <button type="button" class="hb-linkbtn-danger">Remove</button>
                            </td>
                        </tr>
                        <tr>
                            <td style="font-weight:600;color:#A0A4AD">Java + Spring Boot + REST + Microservice <span
                                    class="hb-chip-neutral" style="margin-left:6px">unused</span></td>
                            <td style="color:#A0A4AD">Not yet used by any squad, panelist, or statement</td>
                            <td>
                                <button type="button" class="hb-linkbtn-danger">Remove</button>
                            </td>
                        </tr>
                        <tr>
                            <td style="font-weight:600;color:#A0A4AD">Java + Spring Boot + REST + Messaging <span
                                    class="hb-chip-neutral" style="margin-left:6px">unused</span></td>
                            <td style="color:#A0A4AD">Not yet used by any squad, panelist, or statement</td>
                            <td>
                                <button type="button" class="hb-linkbtn-danger">Remove</button>
                            </td>
                        </tr>
                        <tr>
                            <td style="font-weight:600;color:#A0A4AD">Java + Python + Spring Boot <span
                                    class="hb-chip-neutral" style="margin-left:6px">unused</span></td>
                            <td style="color:#A0A4AD">Not yet used by any squad, panelist, or statement</td>
                            <td>
                                <button type="button" class="hb-linkbtn-danger">Remove</button>
                            </td>
                        </tr>
                        <tr>
                            <td style="font-weight:600;color:#A0A4AD">Java + SQL <span class="hb-chip-neutral"
                                                                                       style="margin-left:6px">unused</span>
                            </td>
                            <td style="color:#A0A4AD">Not yet used by any squad, panelist, or statement</td>
                            <td>
                                <button type="button" class="hb-linkbtn-danger">Remove</button>
                            </td>
                        </tr>
                        <tr>
                            <td style="font-weight:600">C# + Angular</td>
                            <td style="color:#63666F">1 squad · 1 panelist · 1 problem statement</td>
                            <td>
                                <button type="button" class="hb-linkbtn">Edit</button>
                            </td>
                        </tr>
                        <tr>
                            <td style="font-weight:600">React + Node.js</td>
                            <td style="color:#63666F">1 squad · 1 panelist · 1 problem statement</td>
                            <td>
                                <button type="button" class="hb-linkbtn">Edit</button>
                            </td>
                        </tr>
                        </tbody>
                    </table>
                </div>

                <div class="hb-callout hb-callout-dashed">
                    <div class="hb-callout-title" style="color:#A0A4AD">Open questions — flagged, not blocking</div>
                    <ul style="margin:0;padding-left:18px;font-size:12.5px;color:#63666F;line-height:1.7">
                        <li>Can a cluster be renamed once it's in use (does that silently relabel it everywhere, which
                            could be fine — e.g. a typo fix in "Java + Spring Boot + REST"), or should renaming be
                            blocked once attached to anything?
                        </li>
                        <li>"Remove" on an unused cluster is safe — what should happen to a cluster that's in use: block
                            removal entirely, or require re-pointing every dependent record first?
                        </li>
                    </ul>
                </div>

                <div class="hb-callout hb-callout-neutral">
                    <div class="hb-callout-title" style="color:#A0A4AD">Data model surfaced here</div>
                    <div style="font-size:12.5px;color:#63666F;line-height:1.65"><code>SkillCluster { name }</code> —
                        global, no <code>hackathon_id</code>. Referenced by <code>Squad.skill_cluster_id</code>, <code>PanelMember.expertise_skill_cluster_ids[]</code>,
                        <code>Rubric.skill_cluster_id</code>, <code>ProblemStatement.skill_cluster_id</code>, and <code>RubricTemplate</code>
                        / <code>ProblemStatementTemplate</code>.
                    </div>
                </div>

                <div class="hb-callout hb-callout-green">
                    <div class="hb-callout-title" style="color:#187A43">Reached from the wizard</div>
                    <div style="font-size:12.5px;color:#2d4d37;line-height:1.65">A "Manage skill clusters →" link on the
                        Candidate Intake steps (where a squad's cluster is picked) and the Panel Assignment step (where
                        expertise is picked) opens this same screen in a drawer — same list, same quick-add row above,
                        just in an overlay so the wizard isn't left mid-step.
                    </div>
                </div>

            </div>
        </div>
    </div>
</div>
</body>
</html>
```
