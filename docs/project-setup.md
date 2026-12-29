# Projekt-Setup ScreenLock

Stand: 29.12.2026, Etappe 6 (Release) und Korrekturen aus dem ersten Gerätetest. Dieses Dokument beschreibt den Code im Repo. Es ersetzt die Fassung vom 27.08.2026.

Kostenlose Android-App gegen Mindless Scrolling und Prokrastination. Kein Trial, keine Paywall, keine Werbung, kein Tracking. Alle Daten bleiben auf dem Gerät.

## Stack

- Kotlin, Jetpack Compose, Material 3, Gradle Kotlin DSL mit Version Catalog (`gradle/libs.versions.toml`)
- minSdk 26, compileSdk und targetSdk 36, Package `com.stephan.screenlock`
- AGP 9.5 mit eingebautem Kotlin (kein `kotlin-android`-Plugin), Gradle 9.6.1 über Wrapper, KSP
- Room, DataStore Preferences, Navigation Compose, core-splashscreen
- Die AndroidX-Versionen sind die jüngsten Linien, die mit compileSdk 36 bauen. Neuere verlangen compileSdk 37.

Build und Prüfung: `./gradlew assembleDebug bundleRelease lintDebug testDebugUnitTest`. Die CI (`.github/workflows/ci.yml`) führt das bei jedem Pull Request aus. Komponententests laufen mit Robolectric auf der JVM und legen Bilder unter `app/build/reports/components` und `app/build/reports/screens` ab.

Release: `./gradlew bundleRelease`. Der Upload-Key kommt aus `keystore.properties` (nicht im Repo) oder aus Umgebungsvariablen, siehe `docs/play/checkliste.md`. Ohne Key entsteht ein unsigniertes Bundle. R8 ist aus.

## Design

Maßgeblich ist `design_handoff_screenlock_glas/README.md` (Richtung "Glas", Screens 3a bis 3k). Der Screen 3k (Pro freischalten) entfällt. Tokens liegen nur in `ui/theme`:

| Datei | Inhalt |
| --- | --- |
| `ScreenLockPalette.kt` | Basiswerte, vier Presets, `Default` |
| `ScreenLockColors.kt` | daraus berechnete Farbrampe |
| `ScreenLockTheme.kt`, `MaterialScheme.kt` | Theme, Zuordnung zu Material 3 |
| `Dimens.kt`, `Shape.kt` | Abstände, Radien (`GlasDimens`) |
| `GlassSurface.kt`, `GlassMotion.kt` | Glasflächen, die vier erlaubten Bewegungen |
| `Type.kt` | Inter (Variable Font, OFL in `docs/Inter-OFL.txt`), Tabellenziffern |

Festlegungen:

- Standardpalette ist "Repo-Tokens" statt "Nocturne". Nur dieses Preset hat Terrakotta als Warnfarbe. Die übrigen Presets bleiben in den Einstellungen wählbar.
- `progress` (Sage) ist in jeder Palette gleich und nur für Fortschritt und Erfolg: Ringe, Fortschrittslinien, Serie, eingehaltene Limits. Aktionen, Links und Nutzungsbalken nutzen `accent`.
- Die App ist immer dunkel. Dynamic Color ist nicht eingebaut.
- Glasflächen haben keinen Weichzeichner, laut Handoff die vorgesehene erste Fassung. Die Tab-Leiste ist deshalb deckend, sonst scheint die Liste lesbar durch.
- "Ton aus" in der Atem-Session (3h) entfällt, es gibt keine Tondatei.
- Icon und Splash folgen `icon-splash-concept.md`. Geändert: Verlauf über Koordinaten statt `android:angle` (wird in Vector Drawables ignoriert), Splash-Grund immer dunkel, Startdrehung nur ab API 31.

## Stand der Bereiche

| Bereich | Stand |
| --- | --- |
| Gradle-Wrapper, SDK 36, CI, Theme, Icon, Splash | fertig |
| Billing, PremiumGate, TrialStatus, Paywall | entfernt |
| AccessibilityService | fertig: Sperrliste und Limits aus Room, Limit-Prüfung alle 30 s, Hinweis bei fehlendem Nutzungszugriff |
| LockScreen, LockScreenViewModel | fertig: Countdown vor Freigabe der Aktionen |
| `ui/components/glass` | fertig: Card, List Row, Progress Ring, Progress Bar, Pill Toggle, Slider, Outlined Button, Tab Bar, Glow, Segmented Control, Wochendiagramm |
| Onboarding, ROOT-Gate, App-Auswahl, Limits, Einstellungen, BatteryOptimizationCard | fertig |
| Zustimmung zur Bedienungshilfe | fertig: eigener Screen vor jedem Weg in die Systemeinstellungen |
| Fokus, Atem-Session, Gewohnheiten, Wochenbericht | fertig |
| Statistik | fertig: Sitzungen, Woche und Monat mit Vergleich, Serie, Diagramm, Tagesdetail |
| Room | fertig: Version 3, Migration von 2, Schemas in `app/schemas` |
| Foreground Service, Akku-Ausnahme | gegen Play-Richtlinien geprüft und entfernt, siehe `docs/play/deklarationen.md` |
| AAB, Store-Texte, Deklarationen | fertig, offen sind Upload-Key, Grafiken und die Schritte in der Play Console (`docs/play/checkliste.md`) |

## Datenhaltung

- Room `screenlock.db`: `blocked_apps` (packageName), `app_limits` (packageName, dailyLimitMinutes; keine Zeile bedeutet kein Limit), `usage_sessions` (packageName, Start, Ende), `bypass_events` (packageName, Zeitpunkt).
- DataStore `settings`: Onboarding, Zustimmung zur Bedienungshilfe, Countdown (Standard 8 s), Freigabe trotz Sperre und deren Dauer, Palette, beste Streak.
- Schemaänderungen brauchen eine höhere Version und eine Migration in `AppDatabase`. Eine destruktive Migration gibt es nicht. Version 1 ist im Repo nicht belegt, sie muss neu installiert werden.
- Cloud-Backup und Geräte-Transfer sind ausgeschlossen (`allowBackup=false`, `data_extraction_rules.xml`). Folge: Nach Gerätewechsel oder Neuinstallation beginnt die App leer.

## Sperr-Regeln

Die Regeln stehen in `service/LockRules.kt` und sind dort ohne Android testbar.

| Fall | Beim Öffnen | Während der Nutzung |
| --- | --- | --- |
| Gesperrte App | Reflexionsbildschirm, nach dem Countdown "Trotzdem öffnen" (abschaltbar) | erneute Sperre, wenn die Freigabezeit (Standard 5 min) endet |
| App mit Zeitlimit, Limit nicht erreicht | Reflexionsbildschirm, nach dem Countdown "Weiter zur App" | Prüfung alle 30 s |
| Limit erreicht | Sperre ohne Freigabe bis Mitternacht, auch bei laufender Freigabezeit | Sperre |

"Zurück" und die Zurück-Geste führen zum Startbildschirm. Der Platz für den zweiten Button ist während des Countdowns reserviert, damit "Zurück" nicht verrutscht. Ohne Nutzungszugriff zeigt der Startscreen der App immer eine Karte. Beim Öffnen einer App mit Zeitlimit kommt eine Benachrichtigung dazu.

## Statistik-Regeln

Die Auswertung steht in `data/repository/UsageHistory.kt` und ist ohne Android testbar.

- Aufgezeichnet werden nur Apps mit Zeitlimit, aus den Ereignissen der Bedienungshilfe. Die Limit-Prüfung nutzt dagegen `UsageStatsManager`.
- Sitzungen über Mitternacht werden beim Schreiben geteilt (`data/usage/SessionSplit.kt`). Bricht Android den Prozess hart ab, fehlt die laufende Sitzung.
- Ein Limit gilt als erreicht, sobald die auf ganze Minuten gerundete Nutzung es erreicht. Dann greift auch die Sperre.
- Die Serie zählt ab gestern rückwärts, frühestens ab dem ersten aufgezeichneten Tag. Ohne Limits ist sie 0. Frühere Limits sind nicht gespeichert, für vergangene Tage gilt das aktuelle.
- Woche und Monat sind rollierend (7 und 30 Tage) und enthalten den laufenden Tag. Der Vergleich erscheint erst, wenn der Zeitraum davor aufgezeichnet ist.
- Nicht enthalten: Wochenziele, eigene Gewohnheiten und die Sonntags-Benachrichtigung aus dem Handoff.

## Zustimmung und App-Auswahl

- `AccessibilityConsentScreen` nennt Daten, Zweck und Speicherort. Startkarte, Einstellungen, Onboarding-Ende und die Benachrichtigung bei abgeschalteter Bedienungshilfe führen über die App dorthin. Nur "Zustimmen und Einstellungen öffnen" gilt als Zustimmung.
- Ohne gespeicherte Zustimmung wertet der `AppLockAccessibilityService` keine Ereignisse aus, auch wenn er direkt im System eingeschaltet wurde.
- Startbildschirm, Telefon-App, Systemeinstellungen und ScreenLock selbst stehen nicht zur Auswahl. Notrufe, Abschalten und Deinstallieren bleiben möglich.
- Pro App ist entweder ein Zeitlimit (5 bis 180 min) oder die Sperre aktiv. Das globale Tageslimit aus 3e gibt es nicht, der Code kennt nur Limits pro App.

## Dienste

- `AppLockAccessibilityService`: nur `typeWindowStateChanged`, `canRetrieveWindowContent=false`. Ereignisse von Benachrichtigungsleiste, Tastatur und eigenem Sperrbildschirm beenden keine Sitzung. Bildschirm aus beendet sie, nach dem Entsperren wird neu geprüft.
- Trennt Android den Dienst und ist er in den Einstellungen aus, meldet er das einmalig per Benachrichtigung. Einen Foreground Service gibt es nicht. Nach einem Neustart bindet Android die Bedienungshilfe selbst wieder.
- `UsageStatsRepository`: Tagesnutzung aus `UsageStatsManager.queryEvents` seit lokaler Mitternacht.
