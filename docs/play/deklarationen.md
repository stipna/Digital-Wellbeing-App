# Deklarationen in der Play Console

Stand: 29.12.2026, passend zu Manifest und Code der Version 1.0.

## Berechtigungen im Manifest

| Berechtigung | Zweck | Deklaration |
| --- | --- | --- |
| Bedienungshilfe (`BIND_ACCESSIBILITY_SERVICE`) | App-Wechsel erkennen | Formular Accessibility API, siehe unten |
| `PACKAGE_USAGE_STATS` | Tagesnutzung für Zeitlimits | kein eigenes Formular bekannt, nach dem Upload in App-Inhalte prüfen |
| `POST_NOTIFICATIONS` | Hinweise zur App-Sperre | keine |

Geprüft und entfernt:

- **Foreground Service (`specialUse`)**: Er lief dauerhaft und fragte alle 15 s ab, ob die Bedienungshilfe aktiv ist. Play erlaubt Foreground Services nur, wenn sie vom Nutzer ausgelöst oder wahrnehmbar sind, sich beenden lassen und nur so lange laufen wie nötig, und verlangt dafür Deklaration und Video. Den Hinweis löst jetzt der Bedienungshilfen-Dienst selbst aus, wenn Android ihn trennt. Android startet den Dienst nach einem Neustart von selbst, daher entfällt auch `RECEIVE_BOOT_COMPLETED`.
- **`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`**: Play erlaubt die direkte Ausnahme nur wenigen App-Arten (Messenger ohne FCM, Sicherheit, Automatisierung, Begleit-Apps). Die Akku-Karte öffnet jetzt die Systemliste, wofür keine Berechtigung nötig ist.
- `INTERNET` und `QUERY_ALL_PACKAGES` sind nicht enthalten. Die App-Liste nutzt `<queries>` mit Launcher-Intent.

## Accessibility API

Die App ist kein Bedienungshilfen-Tool im Sinne von Play. `isAccessibilityTool` ist nicht gesetzt.

**Kernfunktion**

> ScreenLock hilft Nutzern, Mindless Scrolling zu unterbrechen. Nutzer wählen selbst Apps aus, die sie sperren oder pro Tag zeitlich begrenzen. Der AccessibilityService empfängt nur das Ereignis TYPE_WINDOW_STATE_CHANGED und liest daraus den Paketnamen der App, die in den Vordergrund kommt. Steht sie auf der lokalen Liste des Nutzers, zeigt ScreenLock einen eigenen Reflexionsbildschirm. Bei Apps mit Zeitlimit speichert die App zusätzlich Beginn und Ende der Nutzung lokal für die Statistik des Nutzers. Bildschirminhalte und Eingaben werden nicht gelesen (canRetrieveWindowContent=false). Die App hat keine INTERNET-Berechtigung und überträgt keine Daten.

**Warum keine Alternative genügt**

> Die Sperre muss in dem Moment erscheinen, in dem die App geöffnet wird. UsageStatsManager liefert App-Wechsel nur auf Abfrage und verzögert, dafür müsste ein dauerhaft laufender Dienst ständig abfragen. Ein eigener Launcher oder Geräteadministrator-Rechte griffen weit stärker in das Gerät ein als nötig. Der AccessibilityService führt keine Aktionen in anderen Apps aus und verhindert weder das Abschalten des Dienstes noch die Deinstallation. Systemeinstellungen, Telefon und Startbildschirm lassen sich nicht sperren.

**Video**, eine Aufnahme ohne Schnitt:

1. App öffnen, Einführung bis zum Bildschirm „ScreenLock braucht deine Zustimmung“
2. Text ganz zeigen, „Nicht jetzt“ antippen: „Heute“ erscheint, der Dienst ist aus
3. Karte „App-Sperre aktivieren“ antippen, derselbe Bildschirm erscheint
4. „Zustimmen und Einstellungen öffnen“, ScreenLock in den Bedienungshilfen einschalten
5. Gesperrte App öffnen: Der Reflexionsbildschirm erscheint

## Datensicherheit

- Erhebt oder teilt die App Nutzerdaten? **Nein.** „Erheben“ heißt bei Play Übertragung vom Gerät. Die App hat keinen Internetzugriff.
- Folgefragen zu Verschlüsselung und Löschung entfallen damit.

## Weitere Angaben

| Formular | Antwort |
| --- | --- |
| Datenschutzerklärung | öffentliche URL mit dem Text aus `datenschutzerklaerung.md` |
| Werbung | nein |
| App-Zugriff | alle Funktionen ohne Anmeldung |
| Altersfreigabe (IARC) | Kategorie Dienstprogramm, alle Inhaltsfragen nein, keine Käufe |
| Zielgruppe | ab 18, nicht für Kinder. Vorschlag, die Entscheidung trifft der Anbieter |
| Nachrichten-App, Finanzfunktionen, Behörden-App | nein |
| Gesundheits-Apps | Digital Wellbeing und Atemübung angeben, falls das Formular danach fragt |

## Quellen

- [AccessibilityService API](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en)
- [Foreground Services: Anforderungen](https://support.google.com/googleplay/android-developer/answer/16559646?hl=en) und [Deklaration](https://support.google.com/googleplay/android-developer/answer/13392821?hl=en)
- [Akku-Ausnahme, zulässige Fälle](https://developer.android.com/training/monitoring-device-state/doze-standby.html)
- [Geschlossener Test für neue private Konten](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
- [Grafiken im Store-Eintrag](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en-GB)
