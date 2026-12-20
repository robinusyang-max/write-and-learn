[English](USER_GUIDE_en.md) | [简体中文](USER_GUIDE_zh-CN.md) | [繁體中文](USER_GUIDE_zh-TW.md) | [Français](USER_GUIDE_fr.md) | **Deutsch** | [Español](USER_GUIDE_es.md) | [हिन्दी](USER_GUIDE_hi.md)

# Write & Learn Benutzerhandbuch (v1.1.0)

> **Eine zu 100 % offline nutzbare Android-Tablet-App für englische Schreibübungen, Abschreibtexte und Diktate mit verteilter Wiederholung.**  
> Keine Werbung · Kein Konto nötig · Keine Datenübertragung · Kostenlos & Open Source

---

## 1. Überblick & Highlights

**Write & Learn** verwandelt Ihr Android-Tablet in ein fokussiertes, werbefreies Übungsheft und Diktatstudio:

- **100 % Offline & Werbefrei**: Keine Anmeldung, kein Tracking, keine Abos. Alle Schreibzüge, importierten Stapel und Lernverläufe bleiben ausschließlich auf Ihrem Gerät.
- **S Pen Zeichenfläche mit 4096 Druckstufen**: Offscreen-Bitmap-Caching und quadratische Bézier-Glättung sorgen für verzögerungsfreie, saubere Linien. Unterstützt Radieren per S Pen-Seitentaste/Radiererspitze, Schwebecursor und **Nur S Pen (Handballenschutz)** (für Finger oder kapazitive Stifte jederzeit abschaltbar).
- **Wissenschaftliches Diktat mit FSRS v4.5**: Plant Wiederholungen nach dem FSRS v4.5-Algorithmus und bewertet Handschrift lokal mit Google ML Kit Digital Ink Recognition.
- **Offline-Piper-Neuralstimmen**: 4 natürliche US-englische Stimmen (`Lessac`, `Kristin`, `Bryce`, `Joe`) sind direkt im APK integriert — Vorlesen funktioniert komplett offline.
- **7 UI-Sprachen mit Sofortwechsel ohne Neustart**: Wechseln Sie jederzeit zwischen `English`, `简体中文`, `繁體中文`, `Français`, `Deutsch`, `Español` und `हिन्दी` (oder **Systemsprache**), ohne laufende Striche auf der Zeichenfläche oder Ihre aktuelle Seite zu verlieren.

---

## 2. Systemanforderungen, Installation & Upgrade von v1.0.0

### Geräte- & Systemanforderungen
- **Mindest-OS**: Android 9.0 (API 28) oder neuer, Architektur `arm64-v8a`.
- **Android 15/16-bereit**: Unterstützt die 16-KB-Speicherseitenausrichtung moderner Android-Versionen.
- **Empfohlene Hardware**: Android-Tablet ab 10 Zoll — optimiert und getestet auf **Samsung Galaxy Tab**-Geräten mit **S Pen** (z. B. Galaxy Tab S9 FE).
- **Finger- / Standardstift-Nutzer**: Öffnen Sie **Optionen → Schreiben & Darstellung** und deaktivieren Sie **Nur S Pen (Handballenschutz)**, um mit dem Finger oder jedem kapazitiven Stift zu schreiben.

### Installation & verlustfreies Upgrade von v1.0.0
1. Laden Sie `WriteAndLearn-Public-v1.1.0.apk` herunter und prüfen Sie optional die Prüfsumme mit `WriteAndLearn-Public-v1.1.0.apk.sha256.txt`.
2. Tippen Sie auf das APK zur Installation (erlauben Sie ggf. „Aus unbekannten Quellen installieren“).
3. **Upgrade von v1.0.0**: Installieren Sie direkt über Ihre bestehende **Write & Learn**-Installation (`com.writeandlearn.app`), **ohne** vorher zu deinstallieren. Lernfortschritt, Handschrift, eigene Stapel und FSRS-Zeitpläne bleiben **zu 100 % erhalten**, und das integrierte 52-Seiten-Übungsbuch wird **nicht** dupliziert.

---

## 3. Schnellstart: App-Sprache wechseln

**Write & Learn** bietet **7 integrierte Sprachen** (`English`, `简体中文`, `繁體中文`, `Français`, `Deutsch`, `Español`, `हिन्दी`) sowie **Systemsprache**.

Sie können die Sprache jederzeit über zwei Wege ändern:
1. **Schnellauswahl in der oberen Leiste**: Tippen Sie rechts neben **Sprache** auf das Globus-Symbol mit Sprach-Badge (`EN` / `简` / `繁` / `FR` / `DE` / `ES` / `हिं`).
2. **Über die Optionen**: Gehen Sie zu **Optionen → Schreiben & Darstellung → App-Sprache → Sprache wählen** (oder **Systemsprache**).

### Verhalten & Kompatibilität
- **Sofortwechsel ohne Neustart**: Die Oberfläche wechselt unmittelbar ohne App-Neustart. Aktive Pinselstriche und die geöffnete Seite bleiben erhalten, während Statusbanner, Sprachhinweise, Diktatdiagnosen und FSRS-Intervallvorschauen sofort angepasst werden.
- **System-Synchronisation**: Ab Android 13 Zwei-Wege-Synchronisation mit den System-App-Sprachen; unter Android 9–12 automatische lokale Speicherung.
- **Lokalisiertes Standard-Übungsbuch**: Titel, Einheiten und alle 52 Anleitungsseiten von *Schreibübungsbuch: Alphabet, Zahlen & Symbole (Aa–Zz)* passen sich dynamisch an die gewählte Sprache an.

---

## 4. Leitfaden für die fünf Hauptmodule

Die obere Leiste bietet direkten Zugriff auf **Start**, **Nachspuren**, **Diktat**, **Texte**, **Optionen**, **Sprache** und **Beenden**.

### 4.1 Startseite (`Mein Regal`)
Vier Echtzeit-Zähler zeigen Ihren Lernstand:
- **Neu**: Noch nicht geübte Einträge.
- **Fällig**: Heute gemäß FSRS zur Wiederholung anstehende Einträge.
- **Schwierig**: Markierte oder fehleranfällige Einträge.
- **Heute**: Gesamtzahl der heute geübten Einträge.

**Wichtige Aktionen:**
- **Üben** (oben rechts): Startet direkt eine gezielte Wiederholung für schwierige/fällige Wörter.
- **Importieren**: Öffnet den Multi-Format-Importdialog.
- **Regal-Karten**: Jede Karte bietet drei direkte Zugänge — **Abpausen**, **Diktat** und **Kopie**.
- **Schutz des integrierten Buchs**: Das *Schreibübungsbuch: Alphabet, Zahlen & Symbole (Aa–Zz)* (52 Seiten mit `A–Z`, `a–z`, verwechselbaren Paaren, Ziffern `0–9`, Satzzeichen und Pangrammen) ist dauerhaft angepinnt und vor versehentlichem Löschen geschützt. Selbst importierte Stapel können jederzeit gelöscht werden.

### 4.2 Nachspuren (`Nachspuren`)
- **Automatisches Lesezeichen**: Speichert automatisch die zuletzt geübte Seite pro Stapel.
- **Sprachausgabe (`Lesen`)**: Liest den aktuellen Eintrag offline mit den 4 Piper-Neuralstimmen (`Lessac`, `Kristin`, `Bryce`, `Joe`) vor.
- **6 Schreibschriften (`Schrift`)**: *Andika* (Druckschrift), *Patrick Hand*, *Kalam*, *Caveat*, *Dancing Script* (Schreibschrift) und *Indie Flower*.
- **4 Papiervorlagen (`Papier`)**: **4-Linien** (mit roter englischer Grundlinie), **Liniert**, **Punktraster** und **Blanko**.
- **Untere Werkzeugleiste**:
  - **4 Tintenfarben**: Schneller Farbwechsel.
  - **Radierer**: Manuell radieren oder S Pen-Seitentaste / Radiererspitze nutzen.
  - **Rückgängig** & **Leeren**: Letzten Strich zurücknehmen oder Seite leeren.
  - **Anpassen**: **Vorlagen-Deckkraft (`0 %–60 %`)**, **Schriftgröße (`28–78 sp`)** und **Strichstärke (`3–16 px`)** einstellen oder direkt einen **eigenen englischen Text** zum Nachspuren eingeben.

### 4.3 Wissenschaftliches FSRS-Diktat (`Diktat`)
- **FSRS v4.5-Priorisierung**: Sortiert automatisch **Fällig**, **Schwierig** und **Neu** für optimale Merkleistung.
- **Diktat-Steuerung**:
  - **Lesen**: Zielwort oder -satz erneut anhören.
  - **Beispiel**: Kontext-Beispielsatz anzeigen oder vorlesen lassen.
  - **Hinweis** / **Verberg.**: Visuelle Hilfen ein- oder ausblenden.
  - **Prüfen**: Handschriftliche Antwort offline mit Google ML Kit Digital Ink bewerten.
- **Diagnosekarte & manuelle Korrektur**:
  - Nach **Prüfen** zeigt die Diagnosekarte einen zeichengenauen Soll-Ist-Vergleich.
  - War Ihre Handschrift inhaltlich richtig (z. B. trotz eigenwilliger Schreibschrift), tippen Sie auf **War richtig**, um das Ergebnis fair zu korrigieren.
- **4-stufige FSRS-Bewertung mit Intervallvorschau**: Bewerten Sie mit **Nochmal**, **Schwer**, **Gut** oder **Leicht** — jede Taste zeigt das exakt berechnete nächste Wiederholungsintervall.

### 4.4 Texte & Untertitel-Abschreibheft (`Texte`)
Ideal für längere englische Artikel, zweisprachige Notizen, Filmdialoge und Songtexte:
- **Fortschrittsspeicherung**: Merkt sich automatisch Ihre aktuelle Position in langen Texten.
- **Inhaltsverzeichnis-Schublade**: Direkt zu jedem beliebigen Satz oder Absatz springen.
- **Vorlage / Frei wechseln**: Wechseln Sie nahtlos zwischen **Vorlage** (halbtransparente Schreibvorlage) und **Frei** (freies Abschreiben nach der Textzeile oben).
- **Schnellimport**: Importieren Sie neue `.txt`-, `.srt`- oder `.lrc`-Dateien direkt über die Werkzeugleiste.

### 4.5 Eigene Lernmaterialien importieren (`Importieren`)
Startbar über **Mein Regal → Importieren**, **Texte → Importieren** oder **Optionen → Erkennung & Bibliothek**. Die App nutzt das Android-Systemauswahlfenster **SAF (Storage Access Framework)** — **ohne umfassende Speicherberechtigung** — oder direktes Einfügen von Text.

- **5 unterstützte Formate**:
  - **`.json`**: Strukturierte Stapel mit optionalen Feldern (`translation`, `phonetic`, `exampleSentence`, `note`, `cefrLevel`) oder einfachen String-Arrays.
  - **`.txt`**: Zweisprachige Zeilen mit `|`, `｜` oder `Tab` getrennt, oder englische Absätze mit automatischer Satztrennung.
  - **`.csv`**: Vokabeltabellen (mit oder ohne Kopfzeile).
  - **`.srt`**: Film-/Serien-Untertitel — entfernt Zeitstempel und HTML-Tags und trennt zweisprachige Zeilen sauber.
  - **`.lrc`**: Liedtexte — entfernt `[00:12.34]`-Zeitstempel automatisch.
- **Kodierung & mehrsprachige Erkennung**:
  - Automatische Erkennung von **UTF-8** und **GB18030**.
  - Standardtitel und -beschreibungen werden passend zur gewählten App-Sprache erzeugt.
  - Intelligente zweisprachige Trennung unterstützt **Chinesisch, Japanisch, Koreanisch, Hindi (Devanagari)** sowie akzentuierte **französische, deutsche und spanische** Übersetzungen.

---

## 5. Einstellungen im Überblick (`Optionen`)

- **Schreiben & Darstellung**:
  - **3 Farbthemen**: **Studio-Pastell**, **Reinweiß** und **Tintenblau**.
  - **Nur S Pen (Handballenschutz)**: Für S Pen aktiviert lassen; für Finger/Standardstifte ausschalten.
  - **App-Sprache**: Auswahl aus 7 Sprachen oder **Systemsprache**.
- **Sprachausgabe**:
  - Auswahl der 4 Offline-Piper-Stimmen (`Lessac`, `Kristin`, `Bryce`, `Joe`), Sprechtempo **`0,60x–1,25x`** sowie automatischer System-TTS-Fallback.
- **Erkennung & Bibliothek**:
  - **Prüfen**: Lädt oder überprüft das Offline-ML-Kit-Handschriftmodell `en-US` (~20 MB) und verwaltet eigene Lernstapel.

---

## 6. Häufige Fragen (FAQ)

- **F: Warum fragt die Diktatprüfung beim ersten Mal nach einer Internetverbindung?**  
  **A:** Die Handschrifterkennung nutzt das ML-Kit-Modell `en-US` (~20 MB), das zur Reduzierung der APK-Größe nicht vorab gebündelt ist. Tippen Sie einmal mit Internet auf **Prüfen** unter **Optionen**; danach läuft alles zu 100 % offline.
- **F: Ich kann mit dem Finger oder einem normalen Stift nicht schreiben. Warum?**  
  **A:** **Nur S Pen (Handballenschutz)** ist standardmäßig aktiv. Deaktivieren Sie den Schalter unter **Optionen → Schreiben & Darstellung**.
- **F: Müssen Sprachpakete separat heruntergeladen werden?**  
  **A:** Nein. Alle 4 Piper-Neuralstimmen (`Lessac`, `Kristin`, `Bryce`, `Joe`) sind fest im APK integriert.
- **F: Warum fordert Write & Learn keinen Vollzugriff auf alle Dateien an?**  
  **A:** Zum Schutz Ihrer Privatsphäre nutzt die App ausschließlich das Android-SAF-Dateiauswahlmenü und liest nur die von Ihnen aktiv gewählte Datei.
- **F: Gehen beim Upgrade von v1.0.0 oder beim Sprachwechsel Fortschritte verloren?**  
  **A:** Nein. Beim Drüberinstallieren über `v1.0.0` (`com.writeandlearn.app`) sowie beim Wechsel zwischen den 7 Sprachen bleiben 100 % Ihrer Fortschritte, Striche, FSRS-Pläne und eigenen Stapel erhalten, ohne dass das Standard-Übungsbuch doppelt angelegt wird.

---

## 7. Datenschutz & Open-Source-Hinweise

- **Keine Telemetrie**: `android.permission.INTERNET` wird ausschließlich für den optionalen Download des ML-Kit-`en-US`-Modells genutzt. Keine Werbung, keine Analyse-SDKs, keine Cloud-Synchronisation.
- **Open-Source-Lizenzen**: Quellcode unter **MIT-Lizenz**. Verwendet Sherpa-ONNX, ONNX Runtime, eSpeak NG, Piper TTS (das enthaltene Modell `en_US-lessac-medium` ist nur für kostenlose, nicht-kommerzielle Bildungszwecke bestimmt), 6 SIL-OFL-1.1-Schriften, FSRS v4.5, Kotlin / Android Jetpack und Google ML Kit. Details stehen in `THIRD_PARTY_NOTICES.md`.
