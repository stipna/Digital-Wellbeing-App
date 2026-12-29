# Projekt-Setup ScreenLock

Stand: 29.12.2026, Etappe 2 (Sperr-Kern). Dieses Dokument beschreibt den Code im Repo. Es ersetzt die Fassung vom 27.08.2026.

Kostenlose Android-App gegen Mindless Scrolling und Prokrastination. Kein Trial, keine Paywall, keine Werbung, kein Tracking. Alle Daten bleiben auf dem Gerät.

## Stack

- Kotlin, Jetpack Compose, Material 3, Gradle Kotlin DSL mit Version Catalog (`gradle/libs.versions.toml`)
- minSdk 26, compileSdk und targetSdk 36, Package `com.stephan.screenlock`
- AGP 9.5 mit eingebautem Kotlin (kein `kotlin-android`-Plugin), Gradle 9.6.1 über Wrapper, KSP
- Room, DataStore Preferences, Navigation Compose, core-splashscreen
- Die AndroidX-Versionen sind die jüngsten Linien, die mit compileSdk 36 bauen. Neuere verlangen compileSdk 37.

Build und Prüfung: `./gradlew assembleDebug lintDebug testDebugUnitTest`. Die CI (`.github/workflows/ci.yml`) führt das bei jedem Pull Request aus.

## Design

Maßgeblich ist `design_handoff_screenlock_glas/README.md` (Richtung "Glas", Screens 3a bis 3k). Der Screen 3k (Pro freischalten) entfällt. Tokens liegen nur in `ui/theme`:

| Datei | Inhalt |
| --- | --- |
| `ScreenLockPalette.kt` | Basiswerte, vier Presets, `Default` |
| `ScreenLockColors.kt` | daraus berechnete Farbrampe |
| `ScreenLockTheme.kt`, `MaterialScheme.kt` | Theme, Zuordnung zu Material 3, Kanten und Schatten |
| `Dimens.kt`, `Shape.kt` | Abstände, Radien (`GlasDimens` für Glas-Screens) |
| `GlassSurface.kt`, `GlassMotion.kt` | Glasflächen, die vier erlaubten Bewegungen |
| `Type.kt` | Inter (Variable Font, OFL in `docs/Inter-OFL.txt`), Tabellenziffern |

Festlegungen:

- Standardpalette ist "Repo-Tokens" statt "Nocturne". Nur dieses Preset hat Terrakotta als Warnfarbe. Die übrigen Presets bleiben in den Einstellungen wählbar.
- `progress` (Sage) ist in jeder Palette gleich und nur für Fortschritt und Erfolg gedacht. Die Screens nutzen dafür teils noch `accent`, das ändert Etappe 3.
- Die App ist immer dunkel. Dynamic Color ist nicht eingebaut.
- Icon und Splash folgen `icon-splash-concept.md`. Geändert: Verlauf über Koordinaten statt `android:angle` (wird in Vector Drawables ignoriert), Splash-Grund immer dunkel, Startdrehung nur ab API 31.

## Stand der Bereiche

| Bereich | Stand | Offen in Etappe |
| --- | --- | --- |
| Gradle-Wrapper, SDK 36, CI, Theme, Icon, Splash | fertig | |
| Billing, PremiumGate, TrialStatus, Paywall | entfernt | |
| AccessibilityService | fertig: Sperrliste und Limits aus Room, Limit-Prüfung alle 30 s, Hinweis bei fehlendem Nutzungszugriff | |
| LockScreen, LockScreenViewModel | fertig: Countdown vor Freigabe der Aktionen | |
| `ui/components/glass` | Card, List Row, Ring, Toggle, Button, Tab Bar, Glow, Segmented Control, Wochendiagramm | 3: Abgleich mit Handoff |
| Onboarding, ROOT-Gate, Limits, Einstellungen, BatteryOptimizationCard | vorhanden | 4: Erklärung mit aktiver Zustimmung vor den Bedienungshilfen-Einstellungen |
| Fokus, Atem-Session, Gewohnheiten, Wochenbericht | vorhanden | 3 bis 5: Abgleich, Wochenziel-Schaltfläche ohne Funktion |
| Statistik | Sessions limitierter Apps, Wochenvergleich, Streak, Diagramm vorhanden | 5: Aufteilung über Mitternacht, Detail-Popup, Tests |
| Room | Version 3 mit destruktiver Migration | 6 |
| Foreground-Service-Typ, Akku-Ausnahme, AAB, Store-Texte | offen | 6 |

## Datenhaltung

- Room `screenlock.db`: `blocked_apps` (packageName), `app_limits` (packageName, dailyLimitMinutes; keine Zeile bedeutet kein Limit), `usage_sessions` (packageName, Start, Ende), `bypass_events` (packageName, Zeitpunkt).
- DataStore `settings`: Onboarding, Countdown (Standard 8 s), Freigabe trotz Sperre und deren Dauer, Palette, beste Streak.
- Cloud-Backup und Geräte-Transfer sind ausgeschlossen (`allowBackup=false`, `data_extraction_rules.xml`). Folge: Nach Gerätewechsel oder Neuinstallation beginnt die App leer.

## Sperr-Regeln

Die Regeln stehen in `service/LockRules.kt` und sind dort ohne Android testbar.

| Fall | Beim Öffnen | Während der Nutzung |
| --- | --- | --- |
| Gesperrte App | Reflexionsbildschirm, nach dem Countdown "Trotzdem öffnen" (abschaltbar) | erneute Sperre, wenn die Freigabezeit (Standard 5 min) endet |
| App mit Zeitlimit, Limit nicht erreicht | Reflexionsbildschirm, nach dem Countdown "Weiter zur App" | Prüfung alle 30 s |
| Limit erreicht | Sperre ohne Freigabe bis Mitternacht, auch bei laufender Freigabezeit | Sperre |

"Zurück" und die Zurück-Geste führen zum Startbildschirm. Ohne Nutzungszugriff erscheinen eine Benachrichtigung und eine Karte auf dem Startscreen der App.

## Dienste

- `AppLockAccessibilityService`: nur `typeWindowStateChanged`, `canRetrieveWindowContent=false`. Ereignisse von Benachrichtigungsleiste, Tastatur und eigenem Sperrbildschirm beenden keine Sitzung. Bildschirm aus beendet sie, nach dem Entsperren wird neu geprüft.
- `WellbeingForegroundService`: Typ `specialUse`, prüft alle 15 s, ob die Bedienungshilfe aktiv ist, und meldet einmalig, wenn sie abgeschaltet wurde.
- `BootCompletedReceiver`: startet den Dienst nach Neustart, sofern die Bedienungshilfe aktiv ist.
- `UsageStatsRepository`: Tagesnutzung aus `UsageStatsManager.queryEvents` seit lokaler Mitternacht.
