# Play-Console-Upload-Checkliste — Screen-Locker-App (com.stephan.screenlock)

Stand: 29.12.2026 (Etappe 6). Texte: `store-eintrag.md`, `deklarationen.md`, `datenschutzerklaerung.md`. Die App ist kostenlos, ohne In-App-Käufe und ohne Werbung.

## 0. Blocker vor jedem Upload

- [x] **Target API Level 36.** Pflicht für neue Apps und Updates seit 31.08.2026, die Verlängerungsfrist endete am 01.11.2026. `compileSdk`/`targetSdk = 36` sind gesetzt.
- [x] Gradle-Wrapper (`gradlew`) vorhanden.
- [x] App-Icon eingebaut (`ic_launcher.xml`, Foreground/Background/Monochrome).
- [ ] Signiertes Android App Bundle (`.aab`) bauen: Upload-Key wie in Abschnitt 1 anlegen, `keystore.properties` ausfüllen, `./gradlew bundleRelease`. Ergebnis: `app/build/outputs/bundle/release/app-release.aab`.
- [ ] Entwicklerkonto und Paketname `com.stephan.screenlock` in der Android-Entwicklerüberprüfung registrieren (Play Console).
- [ ] Privates Konto, erstellt nach dem 13.11.2023: Vor der Produktion geschlossener Test mit mindestens 12 Testern, 14 Tage am Stück, dann Antrag auf Produktionszugriff.

## 1. App-Signing — Play App Signing

- [ ] Play-Console-Konto (Account Owner) hat Zugriff auf **App-Integrität → App-Signing**.
- [ ] Upload-Key lokal erzeugen, außerhalb des Repos: `keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000`
- [ ] `keystore.properties` im Repo-Wurzelordner anlegen (steht in `.gitignore`) mit `storeFile`, `storePassword`, `keyAlias`, `keyPassword`. Alternativ Umgebungsvariablen `SCREENLOCK_STORE_FILE`, `SCREENLOCK_STORE_PASSWORD`, `SCREENLOCK_KEY_ALIAS`, `SCREENLOCK_KEY_PASSWORD`.
- [ ] Upload-Key **sicher sichern** (Passwort-Tresor + Backup) — Verlust erschwert künftige Updates erheblich.
- [ ] Beim Erst-Upload wird die App automatisch für Play App Signing registriert (Google verwaltet den App-Signing-Key, aktuell inkl. Quantum-Ready-Hybrid-Signing). Kein manueller Opt-out empfohlen.
- [ ] Bundle mit dem Upload-Key signieren, in der Play Console hochladen (Google signiert die Auslieferungs-APKs anschließend selbst mit dem App-Signing-Key).
- [ ] SHA-1/SHA-256-Fingerprints des App-Signing-Zertifikats notieren (nötig für spätere API-Registrierungen, z. B. falls künftig Google-Dienste mit App-Check hinzukommen).

## 2. Store-Listing-Texte (Store-Präsenz → Haupt-Store-Eintrag)

- [x] App-Name, Kurzbeschreibung und Beschreibung entworfen, siehe `store-eintrag.md`.
- [ ] Prüfen, ob der Name „ScreenLock“ im Store oder als Marke schon vergeben ist.
- [ ] **Kategorie**: z. B. "Tools" oder "Gesundheit und Fitness" wählen.
- [ ] **Kontakt-E-Mail** (Pflichtfeld, öffentlich sichtbar).
- [ ] Website/Support-URL (optional, aber empfohlen).
- [ ] Datenschutzerklärung-URL eintragen (siehe Abschnitt 4 — muss öffentlich erreichbar, nicht hinter Login liegen).

## 3. Grafik-Assets

- [ ] **App-Icon**: 512×512 px, 32-bit PNG **mit** Alpha, max. 1024 KB.
- [ ] **Feature-Grafik**: 1024×500 px exakt, JPEG oder 24-bit PNG **ohne** Alpha — Pflichtfeld für jeden Store-Eintrag.
- [ ] **Phone-Screenshots**: mind. 2, max. 8. Seitenlänge 320–3840 px, Seitenverhältnis zwischen 16:9 und 9:16 (lange Seite darf max. doppelt so lang sein wie die kurze), JPEG oder 24-bit PNG ohne Alpha, max. 8 MB/Bild. Empfohlen: 1080×1920 px (Hochformat).
- [ ] Für Featuring-Fähigkeit (Aufnahme in redaktionelle Platzierungen): mind. 4 Screenshots ≥1080 px, davon mind. 1 im Querformat ≥1920×1080 px.
- [ ] Tablet-Screenshots optional, aber empfohlen falls responsive UI vorhanden.
- [ ] Motiv-Auswahl an Design-System orientieren — Screenshots sollten Sperrbildschirm, Statistik-Screen und Onboarding zeigen.

## 4. Datenschutzerklärung (App-Content → Datenschutzerklärung)

- [ ] Datenschutzerklärung auf öffentlich erreichbarer URL hosten (eigene Domain, GitHub Pages o. ä.).
- [ ] URL in Play Console unter **App-Content → Datenschutzerklärung** eintragen.
- [ ] Text muss explizit die **Nutzung des Accessibility-Service begründen** (Abschnitt 3 des Textes) — Google prüft, ob Berechtigungsnutzung und Datenschutzerklärung inhaltlich zusammenpassen.

## 5. App-Inhalte

- [ ] Alle Formulare nach `deklarationen.md` ausfüllen: Accessibility API mit Video, Datensicherheit, Altersfreigabe, Zielgruppe, Werbung, App-Zugriff.
- [x] Zustimmungs-Bildschirm vor den Bedienungshilfen-Einstellungen vorhanden, Ablehnen möglich.
- [ ] Nach dem ersten Upload prüfen, ob die Play Console für `PACKAGE_USAGE_STATS` ein Formular verlangt.
- [ ] Ändert sich der Bedienungshilfen-Dienst, Deklaration und Video erneuern.

## 6. Preisgestaltung & Vertrieb

- [ ] Länder/Regionen für Vertrieb auswählen.
- [ ] App als kostenlos einstufen. Kein Merchant-Konto und kein In-App-Produkt nötig.

## 7. Release-Tracks

- [ ] Interner Test-Track anlegen, Tester-Liste hinterlegen, Bedienungshilfen-Flow auf echten Geräten testen.
- [ ] Geschlossener Test: Pflicht für private Konten nach dem 13.11.2023 (Abschnitt 0), sonst optional.
- [ ] Produktions-Release erst nach grünem Haken bei **allen** App-Content-Abschnitten (Play Console zeigt offene Punkte als Dashboard-Warnungen).
- [ ] Rollout-Prozentsatz bei Erst-Release ggf. gestaffelt (z. B. 20 % → 100 %) statt sofort 100 %.

Quellen stehen in `deklarationen.md`.
