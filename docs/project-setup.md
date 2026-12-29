# Projekt-Setup ScreenLock

Stand: 29.12.2026, Etappe 1 (Basis). Dieses Dokument beschreibt den Code im Repo. Es ersetzt die Fassung vom 27.08.2026, die Lieferungen außerhalb des Repos mitbeschrieb.

Kostenlose Android-App gegen Mindless Scrolling und Prokrastination. Kein Trial, keine Paywall, keine Werbung, kein Tracking. Alle Daten bleiben auf dem Gerät.

## Stack

- Kotlin, Jetpack Compose, Material 3, Gradle Kotlin DSL mit Version Catalog (`gradle/libs.versions.toml`)
- minSdk 26, compileSdk und targetSdk 36, Package `com.stephan.screenlock`
- AGP 9.5 mit eingebautem Kotlin (kein `kotlin-android`-Plugin), Gradle 9.6.1 über Wrapper, KSP
- Room, DataStore Preferences, Navigation Compose, core-splashscreen
- Die AndroidX-Versionen sind die jüngsten Linien, die mit compileSdk 36 bauen. Neuere verlangen compileSdk 37.

Build und Prüfung: `./gradlew assembleDebug lintDebug testDebugUnitTest`. Die CI (`.github/workflows/ci.yml`) führt das bei jedem Pull Request aus.

## Design

Maßgeblich ist `handoff/README.md` (Richtung "Glas", Screens 3a bis 3k). Tokens liegen nur in `ui/theme`:

| Datei | Inhalt |
| --- | --- |
| `Palette.kt` | Basiswerte |
| `Color.kt` | daraus berechnete Farbrampe (`mix` = `Color.lerp`) |
| `Dimens.kt`, `Shape.kt` | Abstände, Radien |
| `Elevation.kt` | Kante plus weicher Schatten in drei Stufen |
| `Type.kt` | Inter (Variable Font, OFL in `docs/Inter-OFL.txt`), Tabellenziffern |
| `Theme.kt` | `ScreenLockTheme`, Zuordnung zu Material 3 |

Festlegungen:

- Palette "Repo-Tokens" statt der Handoff-Vorgabe "Nocturne". Nur sie erfüllt die Regel Sage für Fortschritt und Terrakotta für Fehler und Limit-Überschreitung. Der Handoff nennt genau diesen Weg.
- `progress` (Sage) ist ein eigener Basiswert neben `accent` (Petrol-Hellblau für Aktionen, Links, aktive Tabs).
- Die App ist immer dunkel. Dynamic Color ist nicht eingebaut.
- Icon und Splash folgen `icon-splash-concept.md`. Geändert gegenüber der Lieferung: Verlauf über Koordinaten statt `android:angle` (wird in Vector Drawables ignoriert), Splash-Grund immer dunkel, Startdrehung nur ab API 31.

## Stand der Bereiche

| Bereich | Stand | Etappe |
| --- | --- | --- |
| Gradle-Wrapper, SDK 36, CI, Theme, Icon, Splash | fertig | 1 |
| Billing, PremiumGate, TrialStatus, Paywall | entfernt | 1 |
| AccessibilityService | erkennt Vordergrund-App, Sperrliste und Limits noch nicht angebunden | 2 |
| Zeitlimit-Prüfung (30 s), Hinweis bei fehlendem Nutzungszugriff | offen | 2 |
| LockScreen | Platzhalter ohne ViewModel und Countdown | 2 |
| `ui/components` | leer | 3 |
| Onboarding, ROOT-Gate, Einstellungen, BatteryOptimizationCard | ViewModels vorhanden, Oberfläche Platzhalter | 4 |
| Statistik | Entity, DAO und Trend-Funktionen vorhanden, kein Schreiber, keine Oberfläche | 5 |
| Room | Version 2 mit destruktiver Migration | 6 |
| Foreground-Service-Typ, Akku-Ausnahme, AAB, Store-Texte | offen | 6 |

## Datenhaltung

- Room `screenlock.db`: `blocked_apps` (packageName), `app_limits` (packageName, dailyLimitMinutes; keine Zeile bedeutet kein Limit), `usage_sessions` (packageName, Start, Ende).
- DataStore `settings`: `onboarding_completed`, `countdown_seconds` (Standard 8), `best_streak_days`.
- Cloud-Backup und Geräte-Transfer sind ausgeschlossen (`allowBackup=false`, `data_extraction_rules.xml`). Folge: Nach Gerätewechsel oder Neuinstallation beginnt die App leer.

## Dienste

- `AppLockAccessibilityService`: nur `typeWindowStateChanged`, `canRetrieveWindowContent=false`.
- `WellbeingForegroundService`: Typ `specialUse`, prüft alle 15 s, ob die Bedienungshilfe aktiv ist, und meldet einmalig, wenn sie abgeschaltet wurde.
- `BootCompletedReceiver`: startet den Dienst nach Neustart, sofern die Bedienungshilfe aktiv ist.
- `UsageStatsRepository`: Tagesnutzung aus `UsageStatsManager.queryEvents` seit lokaler Mitternacht.
