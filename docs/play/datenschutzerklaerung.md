> **Hinweis vor Veröffentlichung**: Dieser Entwurf enthält Platzhalter in eckigen Klammern (Name/Firma, Kontakt, Datum). Vor Veröffentlichung ausfüllen und juristisch prüfen lassen — dies ersetzt keine Rechtsberatung.

# Datenschutzerklärung — ScreenLock

Stand: [Datum]

## 1. Verantwortlicher

[Vor- und Nachname / Firmenname]
[Anschrift]
E-Mail: [Kontakt-E-Mail]

## 2. Grundsatz: lokale Datenverarbeitung

ScreenLock wurde so gebaut, dass sämtliche Nutzungsdaten **ausschließlich lokal auf Ihrem Gerät** gespeichert werden (in einer lokalen Datenbank und lokalen Einstellungsspeichern der App). Es findet **keine Übertragung an Server des Anbieters** statt. Es gibt keine Nutzerkonten, keine Cloud-Synchronisierung und keine Analyse- oder Tracking-Software (SDKs) in der App.

Die App ist kostenlos und enthält keine In-App-Käufe und keine Werbung. Die Daten sind auch von der Android-Cloud-Sicherung und vom Geräte-Transfer ausgeschlossen.

## 3. Nutzung des Bedienungshilfen-Dienstes (Accessibility Service)

### 3.1 Was der Dienst tut

ScreenLock enthält einen Bedienungshilfen-Dienst (Accessibility Service), der technisch notwendig ist, um die **Kernfunktion der App** — das Sperren ausgewählter Apps und die Durchsetzung selbst gesetzter Zeitlimits — überhaupt umzusetzen. Android stellt Drittanbieter-Apps keinen anderen zuverlässigen Mechanismus zur Verfügung, um zu erkennen, welche App gerade im Vordergrund geöffnet wird.

Konkret wertet der Dienst das Systemereignis "Fenster-/App-Wechsel" aus und liest dabei **ausschließlich den Paketnamen der aktuell geöffneten App** (z. B. `com.beispiel.socialapp`) — nicht mehr. Erkennt die App, dass die geöffnete App auf Ihrer selbst festgelegten Sperrliste steht oder ein von Ihnen gesetztes Zeitlimit erreicht ist, zeigt sie einen Reflexions- oder Sperrbildschirm. Bei Apps mit Zeitlimit speichert sie außerdem Beginn und Ende der Nutzung auf Ihrem Gerät. Daraus entsteht Ihre Statistik.

### 3.2 Was der Dienst ausdrücklich nicht tut

- Der Dienst liest **keine Bildschirminhalte, Texteingaben, Passwörter, Nachrichten oder sonstige Inhalte** anderer Apps aus. Die technische Berechtigung dafür (`canRetrieveWindowContent`) ist in der App-Konfiguration bewusst **deaktiviert**.
- Der Dienst protokolliert **keine Tastatureingaben** und greift nicht in andere Apps ein (kein Auto-Klicken, kein Ausfüllen von Formularen, keine automatisierten Aktionen in fremden Apps).
- Die erfassten Paketnamen werden **nicht an Server des Anbieters, Werbenetzwerke oder sonstige Dritte übertragen**. Sie verbleiben ausschließlich lokal auf Ihrem Gerät und dienen einzig der App-eigenen Sperr-/Zeitlimit-Logik sowie der lokalen Nutzungsstatistik innerhalb der App.
- Der Dienst wird nicht zu Werbezwecken, Profilbildung, Analyse Ihres allgemeinen App-Nutzungsverhaltens für Dritte oder zur Kontoverwaltung eingesetzt.

### 3.3 Warum diese Berechtigung erforderlich ist

Ohne den Bedienungshilfen-Dienst könnte ScreenLock ihre zentrale Funktion — Sie beim bewussteren Umgang mit Bildschirmzeit zu unterstützen — nicht erfüllen. Es handelt sich um eine bewusste, zweckgebundene Nutzung im Sinne der App-Funktionalität, nicht um eine allgemeine Zugriffsberechtigung. Vor der Aktivierung erklärt die App die Funktionsweise und bittet um Ihre Zustimmung. Ohne Zustimmung wertet der Dienst nichts aus. Sie können ihn jederzeit über die Android-Systemeinstellungen (Einstellungen → Bedienungshilfen) wieder deaktivieren.

### 3.4 Deaktivierung

Sie können den Dienst jederzeit unter Android-Systemeinstellungen → Bedienungshilfen → ScreenLock deaktivieren. Damit entfallen sämtliche Sperr- und Zeitlimit-Funktionen der App, bis Sie den Dienst erneut aktivieren.

## 4. Nutzungsstatistik-Zugriff (Usage Access)

Um zu berechnen, wie viel Zeit Sie heute bereits in einer App mit Zeitlimit verbracht haben, greift die App zusätzlich auf die Android-Systemfunktion "Nutzungsdatenzugriff" (`PACKAGE_USAGE_STATS`) zu. Auch diese Auswertung erfolgt **ausschließlich lokal auf Ihrem Gerät**; es werden keine Nutzungsdaten an den Anbieter oder Dritte übertragen. Die Berechtigung wird ebenfalls freiwillig über die Android-Systemeinstellungen erteilt und kann dort jederzeit widerrufen werden.

## 5. Lokal gespeicherte Daten im Einzelnen

Folgende Daten verbleiben lokal in der App-Datenbank bzw. den lokalen Einstellungen Ihres Geräts:

- von Ihnen ausgewählte gesperrte Apps (Paketnamen)
- von Ihnen gesetzte Zeitlimits pro App
- Beginn und Ende der Nutzung von Apps mit Zeitlimit (zur Statistik-Anzeige)
- Zeitpunkt und App, wenn Sie den Reflexionsbildschirm bestätigen und die App öffnen (für den Wochenbericht)
- App-Einstellungen (z. B. Dauer des Countdowns, Abschluss der Einführung, Ihre Zustimmung zur Bedienungshilfe) und Ihre beste Serie

Diese Daten werden bei Deinstallation der App vollständig von Ihrem Gerät entfernt. Da keine Server-seitige Speicherung erfolgt, ist kein gesondertes Löschverfahren gegenüber dem Anbieter erforderlich.

## 6. Rechtsgrundlage

Die Verarbeitung der in Abschnitt 3–5 genannten Daten erfolgt ausschließlich lokal auf Ihrem Gerät zur Erfüllung des mit Ihnen bestehenden Nutzungsvertrags über die App-Funktionen (Art. 6 Abs. 1 lit. b DSGVO), soweit man hier überhaupt von einer datenschutzrechtlich relevanten Verarbeitung im Sinne der DSGVO durch den Anbieter spricht, da keine Übermittlung an den Anbieter stattfindet. Die Aktivierung der Bedienungshilfen- und Nutzungszugriffs-Berechtigung erfolgt zusätzlich auf Grundlage Ihrer ausdrücklichen Einwilligung (Art. 6 Abs. 1 lit. a DSGVO), die Sie in der App und in den Android-Systemeinstellungen erteilen.

## 7. Ihre Rechte

Da keine personenbezogenen Daten an den Anbieter übertragen werden, bestehen praktisch keine beim Anbieter gespeicherten Daten, auf die sich Auskunfts-, Berichtigungs- oder Löschungsansprüche beziehen könnten. Für Rückfragen erreichen Sie den Anbieter unter der in Abschnitt 1 genannten Kontaktadresse. Sie haben zudem das Recht, sich bei einer Datenschutzaufsichtsbehörde zu beschweren.

## 8. Kinder

ScreenLock richtet sich nicht gezielt an Kinder unter [Altersgrenze festlegen, z. B. 13] Jahren.

## 9. Änderungen dieser Datenschutzerklärung

Diese Datenschutzerklärung kann bei Weiterentwicklung der App angepasst werden, insbesondere falls künftig zusätzliche Funktionen (z. B. Analyse- oder Cloud-Sync-Funktionen) hinzukommen. Die jeweils aktuelle Fassung ist unter [URL] abrufbar.
