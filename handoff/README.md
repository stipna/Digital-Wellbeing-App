# Handoff: ScreenLock — Glas-Direction, elf Screens

## Overview

A complete visual direction for ScreenLock, a German-language digital wellbeing app for Android (Jetpack Compose). Eleven screens: onboarding, today dashboard, statistics, active focus session, limits and blocking, the limit-reached reflection screen, habits and streak, a breathing session, the weekly report, settings, and the lifetime paywall.

The direction is called **Glas**: a dark ground with translucent, blurred cards floating above two soft accent glows. Depth and precision carry the "futuristic" feel — there is no neon, no gradient wash, no decorative color. The accent appears as a ring, a line or a glow, never as a filled area.

## About the design files

`ScreenLock App.dc.html` in this bundle is a **design reference created in HTML** — a prototype showing intended look and behavior. It is not production code to copy. The task is to recreate these screens in the existing Compose codebase (`app/src/main/java/com/stephan/screenlock/`) using its established patterns: `MaterialTheme`, the existing `ui/theme/` files, the existing navigation graph, and the existing ViewModels.

Open the file in a browser. It contains three turns, newest first:

- **Turn 3 (`#3a`–`#3k`)** — the eleven screens to build. This is the deliverable.
- **Turn 2 (`#2a`–`#2c`)** — the three home-screen directions the choice was made from. `2b` is the one that became turn 3. Reference only.
- **Turn 1 (`#1a`–`#1c`)** — the same three directions on the repo's original color tokens. Reference only.

The page has a Tweaks panel that recolors turns 2 and 3 live (presets and a Custom mode). That mechanism is itself part of the spec — see **Theming** below.

## Fidelity

**High-fidelity.** Colors, typography, spacing, radii and copy are final. Recreate pixel-faithfully at 390 × 844 dp using Compose primitives. Motion is specified but subtle by design — do not add motion beyond what is listed.

## Design tokens

Everything derives from **five base values**. Do not hand-pick any other color; compute the rest.

| Token | Value | Role |
| --- | --- | --- |
| `ground` | `#161826` | Page background |
| `surface` | `#232532` | Card fill (before alpha) |
| `text` | `#e9e9ed` | Primary text |
| `accent` | `#9184d9` | Rings, lines, glows, active nav, links |
| `warn` | `oklch(0.734 0.125 68)` ≈ `#D19A4E` | Limit exceeded only |

Derived values — in the HTML these are `color-mix(in oklab, …)`; in Compose use `Color.lerp(a, b, fraction)` on the same pairs. `mix(a, p, b)` below means "p % of a blended into b".

| Derived token | Formula | Approx. value (default theme) |
| --- | --- | --- |
| `track` | `mix(text, 10%, ground)` | `#2A2C39` |
| `accent-300` | `mix(accent, 42%, text)` | `#C4BEE8` |
| `accent-400` | `mix(accent, 68%, text)` | `#AAA1E0` |
| `accent-600` | `mix(accent, 72%, ground)` | `#7168AF` |
| `accent-700` | `mix(accent, 50%, ground)` | `#544E80` |
| `accent-800` | `mix(accent, 30%, ground)` | `#3A3757` |
| `accent-900` | `mix(accent, 16%, ground)` | `#28283D` |
| `neutral-500` | `mix(text, 56%, ground)` | `#9A9BA9` |
| `neutral-600` | `mix(text, 42%, ground)` | `#7C7D8E` |
| `neutral-700` | `mix(text, 30%, ground)` | `#63647A` |
| `neutral-800` | `mix(text, 20%, ground)` | `#4B4C64` |
| `neutral-900` | `mix(text, 12%, ground)` | `#383A52` |
| `warn-300` | `mix(warn, 42%, text)` | `#DFC79A` |
| `warn-700` | `mix(warn, 50%, ground)` | `#75593A` |
| `warn-900` | `mix(warn, 16%, ground)` | `#332E2C` |

Rules that must survive implementation:

- `warn` appears **only** on over-limit states (3b TikTok row, 3c Thursday bar, 3f the whole reflection screen, 3i the Thursday tick, 3j the missing permission). Nowhere else.
- No pure black, no pure white.
- The accent is never a large filled area. Its largest use is a 6–8 dp ring stroke.
- Dynamic Color / Material You stays **disabled**.

### Spacing (0.7× density scale)

`space-2 = 8dp`, `space-3 = 12dp`, `space-4 = 14dp`, `space-6 = 20dp`, `space-8 = 28dp`. Phone side padding is `space-6` (20 dp) on card screens, `space-8` (28 dp) on full-bleed text screens (3a, 3d, 3h, 3k).

### Radii

`sm = 5dp` (small chips), `md = 8dp` (buttons, app tiles), `lg = 14dp` (cards), `18dp` (the floating tab bar), `999dp` (pills, toggles).

### Elevation

Elevation on this ground is **an edge plus ambient darkness**, never a heavy drop shadow.

| Token | Compose equivalent |
| --- | --- |
| `shadow-sm` | 1 dp border at `mix(text, 20%, ground)` |
| `shadow-md` | 1 dp border at `mix(text, 30%, ground)` + `0 6dp 18dp rgba(0,0,0,.55)` |
| `shadow-lg` | 1 dp border at `mix(text, 40%, ground)` + `0 16dp 40dp rgba(0,0,0,.65)` |

### Typography — Inter throughout

| Use | Size / weight / line-height |
| --- | --- |
| Display number (3d timer) | 62sp / 300 / 1.0, letter-spacing −0.03em |
| Hero number (3b, 3c totals) | 30–34sp / 300 / 1.0 |
| Screen title | 22sp / 400 |
| Onboarding / paywall headline | 26–30sp / 400 / 1.25 |
| Card title | 13–14sp / 500 |
| Body | 12.5–13.5sp / 400 / 1.6–1.7 |
| Row label | 13sp / 400 |
| Secondary / meta | 11–12sp / 400 |
| Section label | 11sp / 400, uppercase, letter-spacing 0.10em, `neutral-600` |
| Tab label | 10sp / 400 (500 when active) |

**Every number that can change — times, counts, percentages — uses tabular figures.** In Compose: `TextStyle(fontFeatureSettings = "tnum")`. This is not optional; the ring labels and lists jitter without it.

### Glass surfaces

Cards are `surface` at reduced alpha over the ground, with a blur behind them:

| Level | Alpha | Blur | Used for |
| --- | --- | --- | --- |
| Primary card | 72 % | 18 dp | The one hero card per screen |
| Secondary card | 60–62 % | 14–16 dp | Action cards, grouped settings |
| List row | 55 % | none | Repeating rows |
| Tab bar | 82 % | 20 dp | The floating bottom bar |

Compose has no `backdrop-filter`. Use `Modifier.graphicsLayer { renderEffect = BlurEffect(...) }` on a background copy (API 31+), or — the pragmatic route — approximate with a flat `surface.copy(alpha = …)` fill plus the `shadow-sm` edge. The alpha and the edge carry most of the effect; the blur is a refinement, not the point. Ship the flat version first.

### Glows

Each screen has one or two radial glows behind the content, `accent` at 14–26 % opacity, 280–460 dp across, blurred 24–36 dp, positioned half off-screen. They are decoration and must not intercept touches. In Compose: a `Canvas` with `Brush.radialGradient` in the `Box` background layer.

### Icons

**Phosphor Icons, regular weight**, at 19 sp in the tab bar, 15 sp in the status bar, 24 sp for transport controls, 40 sp for the onboarding lock. Names used: `house`, `sliders-horizontal`, `target`, `repeat`, `chart-bar`, `battery-high`, `lock-simple`, `pause`. Add the Phosphor Android artifact or import the SVGs as vector drawables.

## Theming

The five base values are a runtime theme, not constants. Settings (3j) exposes a theme picker to the end user, and the design file's Tweaks panel demonstrates it: change `accent` and every ring, line, glow, active tab and link follows; change `ground` and every surface, track and border follows.

Implement as a `data class ScreenLockPalette(val ground, val surface, val text, val accent, val warn)` provided through a `CompositionLocal`, with all derived values computed in the theme layer via `Color.lerp`. Presets shipped in the design file: **Nocturne** (default, above), **Repo-Tokens** (`#15171A` / `#1C1F23` / `#EDEBE6` / `#A3C6DE` / `#C48178` — the original palette from `claude/design-system.md`), **Mint**, **Amber**, plus Custom.

Note the deliberate deviation: the original `claude/design-system.md` reserves Sage `#AECAB1` for progress and success. In this direction that role is carried by the accent instead, and Sage does not appear. If the Sage rule must hold, select the Repo-Tokens preset and map progress states to Sage — the structure does not change.

## Screens

Sizes are given at 390 × 844 dp (iPhone 14 reference); the layout is fluid and needs no fixed heights on Android beyond the ones noted.

### 3a — Onboarding (`#3a`)
First run, three pages. Progress is three bars top-left (active 22 × 3 dp accent, inactive 10 × 3 dp `neutral-800`), "Überspringen" top-right. Center: a 200 dp circle containing a 1 dp accent-30 % ring, an inner dashed ring rotating once per 60 s, and a 96 dp glass tile (28 dp radius) holding a 40 sp `lock-simple`. The whole circle drifts ±6 dp on a 10 s ease-in-out loop. Below: kicker "Schritt 1 von 3" in `accent-300`, headline "Weniger Bildschirm,\nohne Verbote" at 28sp/400, body paragraph in `neutral-500`. Bottom: full-width outlined button "Weiter" (1 dp accent, 8 dp radius, 14 dp padding, `accent-300` label) and the line "Keine Anmeldung nötig" centered in `neutral-600`.

### 3b — Home / Heute (`#3b`)
The default destination. Date kicker "Fr, 28. August". Hero glass card: a 96 dp ring (6 dp stroke, `track` background, accent progress at ~74 %, rotated −90°, round cap) beside "2 h 14" at 34sp/300, "von 3 h 00 · 46 min übrig" in `neutral-500`, "6 Tage ohne Überschreitung" in `accent-300`. The card drifts ±6 dp over 9 s. Below it a secondary glass card, "Fokus starten" / "25 min, gesperrte Apps bleiben zu", with an outlined "Start" button. Then the section label "Deine Limits" with "Bearbeiten" in `accent-300`, and three rows: 30 dp app tile, name, a 3 dp progress track, and `used/limit` right-aligned with tabular figures. The TikTok row is the over-limit state: `warn-900` fill, 1 dp `warn-700` edge, `warn-700` tile, "Tageslimit erreicht" in `warn-300`.

### 3c — Statistik (`#3c`)
Title, then a Woche/Monat segmented control (3 dp padding, 10 dp radius, active pill `accent-900` with `accent-300` label). Hero glass card: "2 h 41 Ø pro Tag" left, "−18 % vs. Vorwoche" right in `accent-300`; below, a seven-bar week chart 120 dp tall, bars 5 dp radius — past days accent at 45 %, today solid accent with a 22 dp glow, the over-limit day (Do) solid `warn` with a warn glow, future days flat `track`. Then "Meiste Zeit" and three app rows with totals.

### 3d — Fokus läuft (`#3d`)
Full-screen session. A 420 dp accent glow behind everything, breathing 0.5 → 0.9 opacity over 6 s. "Schließen" left, a live pill right — 6 dp accent dot with an 8 dp glow, breathing on 3.6 s, label "Fokus aktiv". Center: a 300 dp dashed ring rotating once per 120 s and a 256 dp progress ring (8 dp stroke, `dasharray 704`, offset = `704 × (1 − elapsed/total)`). Inside: "17:32" at 62sp/300, "von 25 min", a 40 dp hairline divider, "Runde 2 von 4" in `accent-300`. Below: a glass card listing the blocked apps as 34 dp tiles plus "+5". Bottom: two outlined buttons side by side — "Pause" (neutral border) and "Beenden" (accent border).

### 3e — Limits & Sperren (`#3e`)
Title with an outlined "App hinzufügen" button. Hero glass card holds the global daily limit: label, "3 h 00" at 24sp/300 in `accent-300`, and a slider — 3 dp track, accent fill to 60 %, an 18 dp knob in `surface` with a 1.5 dp accent ring and a drop shadow, range labels "5 min" / "180 min" (the repo's existing 5–180 min range). Then "Pro App": four rows with a 38 × 22 dp pill toggle (on = `accent-700` track, `text` knob right; off = `track`, `neutral-700` knob left). The unlimited row (Reddit) sits at 55 % opacity.

### 3f — Sperre & Reflexion (`#3f`)
The screen that appears when a limit is hit — the heart of the product. A large `warn` glow at 16 %. A 132 dp countdown ring in `warn` (5 dp stroke) with "0:12" centered inside it. Kicker "Tageslimit erreicht" in `warn-300`, headline "Warum willst du TikTok jetzt öffnen?" at 24sp/400, and "Wähle einen Grund. Die Antwort bleibt auf deinem Gerät." Three full-width glass options, 20 dp padding, 8 dp apart: "Ich langweile mich", "Ich brauche eine Pause", "Ich suche etwas Bestimmtes" (the repo's three reasons). Bottom: an accent-outlined "Zurück zum Startbildschirm" and, below it, the low-emphasis text link "Trotzdem öffnen — 5 min" in `neutral-600`. The hierarchy is the point: leaving is the button, continuing is the link.

### 3g — Gewohnheiten & Streak (`#3g`)
Hero glass card, centered: "6" at 56sp/300 in `accent-300`, "Tage in Folge unter Limit", a row of seven 26 dp squares (8 dp radius — filled accent at 85 % for done days, today solid accent with a 14 dp glow, tomorrow flat `track` with a 1 dp inset edge), and "Bester Lauf: 14 Tage". The card drifts over 11 s. Then "Heute" with "Neue Gewohnheit" in `accent-300`, and three habit rows with a 24 dp check circle — done rows have an accent ring with a 10 dp accent dot and an `accent-300` sub-line.

### 3h — Atem-Session (`#3h`)
New screen; no repo equivalent. A 460 dp accent glow breathing over 8 s. Header: "Zurück", the centered kicker "Runterkommen". Center: two concentric rings (270 dp breathing, 210 dp static) around a 150 dp glass disc showing "Einatmen" and the count "4" in `accent-300`; the disc drifts on 8 s. The phase label and count are driven by a 4-4-4-4 box-breathing cycle. Below: "Box Breathing" at 22sp, the instruction line, a 3 dp progress track at 38 %, "1:54 / 5:00". Bottom: "Ton aus", a 62 dp circular outlined pause button (`pause` at 24 sp), "Beenden".

### 3i — Wochenbericht (`#3i`)
Kicker "22.–28. August" in `accent-300`, headline "Deine ruhigste Woche seit Juni" at 26sp/400 — generated from the data, so write the variants alongside the logic. Two stat cards side by side ("Gesamt 18 h 47 / −4 h 08", "Entsperrt 412× / −63×"), then a full-width card "Limits eingehalten — 6 von 7 Tagen" with seven 6 dp ticks (accent, the exceeded day `warn`). Then "Was aufgefallen ist": two insight cards with a 13sp/500 title and a 12sp/1.6 body. Bottom: outlined "Ziel für nächste Woche setzen".

### 3j — Einstellungen (`#3j`)
Three grouped glass panels under uppercase section labels, rows separated by 1 dp `neutral-900`.
- **Reflexion** — "Nachfragen beim Limit" with a toggle; "Wartezeit vor dem Öffnen — 12 Sekunden" with an "Ändern" affordance.
- **Darstellung** — "Farbthema" with four 34 dp swatches; the selected one carries a 2 dp ground gap and a 3.5 dp accent ring. Footnote "Systemfarben werden nicht übernommen." (Material You stays off.)
- **System & Berechtigungen** — "Nutzungszugriff" and "Über anderen Apps anzeigen" marked "Erteilt" in `accent-300`; "Benachrichtigungen" marked "Fehlt" in `warn-300`.
Below: a Pro row — "ScreenLock Pro / Testphase — noch 4 Tage" with an outlined "Freischalten".

### 3k — Pro freischalten (`#3k`)
"Schließen" top-right. A trial pill with the breathing accent dot: "Testphase — noch 4 Tage". Headline "Einmal zahlen,\nfür immer behalten" at 30sp/400, then the no-subscription paragraph. Three benefit rows, each a 16 dp accent ring plus a title and a "gratis" comparison line. Bottom: a glass price card — "Lifetime / Einmalig, inkl. MwSt." and "14,99 €" at 26sp/300 — an accent-outlined "Jetzt freischalten", and "Käufe wiederherstellen" in `neutral-600`. One-time INAPP purchase, matching the existing `BillingRepository`.

## Navigation

A floating glass tab bar, five destinations, 18 dp radius, inset 20 dp from the sides and 28 dp from the bottom, `surface` at 82 % with a 20 dp blur and the `shadow-md` edge. Items are a 19 sp Phosphor icon over a 10 sp label; active is `accent` icon + `accent-300` label at weight 500, inactive `neutral-600` for both.

| Destination | Icon | Screen |
| --- | --- | --- |
| Heute | `house` | 3b |
| Limits | `sliders-horizontal` | 3e |
| Fokus | `target` | 3d |
| Serie | `repeat` | 3g |
| Statistik | `chart-bar` | 3c |

Off the tab bar: 3a (first run), 3f (system overlay, triggered by the accessibility/usage service), 3h (pushed from Fokus), 3i (pushed from Statistik, and from the Sunday notification), 3j and 3k (modal, pushed from Statistik's overflow and from the Pro row).

## Interactions & motion

Subtle by instruction. Four patterns, nothing else:

| Name | Spec | Where |
| --- | --- | --- |
| Drift | translateY 0 → −6 dp → 0, 8–11 s, ease-in-out, infinite | Hero cards (3b, 3g), onboarding mark, breathing disc |
| Breathe | opacity 0.5 → 0.9 → 0.5, 3.6 s (dots) / 6–8 s (glows) | Live dots, session glows, 3h rings |
| Spin | 360° over 60–120 s, linear | Dashed orbit rings (3a, 3d) |
| Ring fill | animate the sweep on entry, 400 ms, ease-out | Every progress ring on first composition |

Screen transitions: fade + 2 % scale, 300 ms. Press states: the row or button tints to `accent-900`, 120 ms. Focus (keyboard/D-pad): a 2 dp accent outline with 2 dp offset. Disabled: 45 % opacity.

Two behaviors worth being deliberate about:

- **3f is intentionally slow.** The 12 s countdown must elapse before "Trotzdem öffnen" becomes tappable; the wait duration is configurable in 3j. Do not add a skip.
- **The over-limit state is not an error.** No alarm, no vibration, no red. The `warn` color and a plain sentence are the whole treatment.

## State

Existing ViewModels cover most of it. New state this direction introduces:

- `palette: ScreenLockPalette` — persisted user theme choice (3j), the five base values.
- `focusSession: { totalMs, elapsedMs, round, totalRounds, blockedApps, paused }` — 3d.
- `breathSession: { phase, phaseSecond, elapsedMs, totalMs, soundOn }` — 3h.
- `habits: List<Habit { id, title, doneToday, streak }>` and `weekMarks: List<Boolean>` — 3g.
- `weeklyReport: { rangeLabel, headline, totalMs, deltaMs, unlocks, deltaUnlocks, daysWithinLimit, dayMarks, insights }` — 3i. The headline and insights are generated; keep that generation in one place and write it as copy, not as string templates with numbers jammed in.

## Assets

No image assets. App icons in every list are placeholders — pull the real ones from `PackageManager` at runtime and render them in the 26–34 dp rounded tile. Icons are Phosphor (regular). Inter is the only typeface.

## Copy

All copy in the design is German and final; the strings come from or extend the repo's existing German copy. Use the exact text shown and move it into `strings.xml` — do not paraphrase, and do not translate.

## Files

- `ScreenLock App.dc.html` — the design. Turn 3 (`#3a`–`#3k`) is the spec; turns 2 and 1 are the direction exploration and can be ignored when building.
- `github.md` — the screen-to-source map tying each design screen back to the Compose file it was derived from.

## Build order

1. Theme layer: the five base values, the derived ramp, `CompositionLocal`, tabular figures, Phosphor. Nothing else works until this is right.
2. Shared pieces: glass card, list row, progress ring, pill toggle, outlined button, the tab bar, the glow layer.
3. 3b Home, then 3e Limits and 3c Statistik — these three exercise every shared piece.
4. 3f Reflexion — the behavior matters more than the pixels here.
5. 3a, 3j, 3k — flows that already exist in the repo, restyled.
6. 3d, 3g, 3h, 3i — the new surfaces.
