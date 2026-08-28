# Prompt for Claude Code

Copy everything below the line into Claude Code, with the `design_handoff_screenlock_glas/` folder placed at the root of the ScreenLock repository.

---

I'm redesigning ScreenLock. The folder `design_handoff_screenlock_glas/` at the repo root contains the new visual direction.

Read `design_handoff_screenlock_glas/README.md` first, completely, before writing any code. It is the specification: five base color values with a derived ramp, the spacing and type scales, and eleven screens described in detail. Also open `design_handoff_screenlock_glas/ScreenLock App.dc.html` in a browser and look at turn 3 (`#3a` through `#3k`) — that is the design. Turns 2 and 1 are the earlier exploration; ignore them.

The HTML is a design reference, not code to port. Rebuild these screens in this repo's existing Jetpack Compose setup: `MaterialTheme`, the files under `ui/theme/`, the existing navigation graph, the existing ViewModels and repositories. Keep the existing architecture; change the surface.

Work in this order and stop after each step so I can look:

1. **Theme layer.** A `ScreenLockPalette` data class holding the five base values (ground, surface, text, accent, warn), exposed through a `CompositionLocal`. Every other color is derived with `Color.lerp` using the formulas in the README's token table — do not hard-code the derived hex values, compute them, so a palette change propagates. Set up Inter, the 0.7× spacing scale, the radii, the three elevation levels, tabular figures as a text style, and Phosphor icons. Keep Dynamic Color disabled.

2. **Shared composables.** Glass card, list row, progress ring, pill toggle, outlined button, the five-item floating tab bar, and the background glow layer. Build them against the theme layer, not against literals.

3. **Home (3b), Limits (3e), Statistik (3c).** These three use every shared piece, so getting them right validates steps 1 and 2.

4. **Reflexion (3f).** The screen shown when a limit is hit. Behavior matters more than pixels here: the countdown must fully elapse before "Trotzdem öffnen" is tappable, and the wait duration comes from settings. Reuse the three reasons already in `LockScreen.kt`.

5. **Onboarding (3a), Einstellungen (3j), Paywall (3k).** These flows exist already — restyle them, keep the logic, keep the existing billing integration.

6. **New screens: Fokus (3d), Gewohnheiten (3g), Atem-Session (3h), Wochenbericht (3i).** These need new state; the README lists what each one holds.

Constraints that are not negotiable:

- All copy is German and final. Use the exact strings from the design, put them in `strings.xml`, do not paraphrase or translate.
- The warn color appears only on over-limit states. Nowhere else.
- The accent is a ring, a line or a glow — never a large filled area.
- No pure black, no pure white, no Material You, no colors outside the derived ramp.
- Every number that changes uses tabular figures.
- Motion is limited to the four patterns in the README (drift, breathe, spin, ring fill). Do not add more.
- If Compose can't do the backdrop blur cleanly on the minSdk we support, ship the flat translucent version with the hairline edge and tell me — don't invent a substitute effect.

Two open questions I want you to raise rather than guess at: whether the Sage `#AECAB1` progress rule from `claude/design-system.md` still applies (this direction uses the accent for progress instead), and the real Lifetime price — the design shows a placeholder.
