**English** | [简体中文](USER_GUIDE_zh-CN.md) | [繁體中文](USER_GUIDE_zh-TW.md) | [Français](USER_GUIDE_fr.md) | [Deutsch](USER_GUIDE_de.md) | [Español](USER_GUIDE_es.md) | [हिन्दी](USER_GUIDE_hi.md)

# Write & Learn User Guide (v1.1.0)

> **A 100% offline Android tablet app for English handwriting practice, copybook tracing, and spaced-repetition dictation.**  
> Zero ads · No account required · No personal data uploaded · Free & Open Source

---

## 1. Introduction & Key Highlights

**Write & Learn** turns your Android tablet into a dedicated digital copybook and dictation studio:

- **100% Offline & Zero Ads**: No sign-in, no tracking, no subscriptions. Your handwriting strokes, imported decks, and review history remain strictly on your device.
- **4096-Level S Pen Pressure Canvas**: Powered by offscreen bitmap incremental caching and midpoint quadratic Bézier smoothing for crisp, lag-free strokes. Supports S Pen side-button/eraser-tip erasing, hover cursor preview, and **S Pen only (palm rejection)** (with easy toggle for finger or capacitive stylus writing).
- **FSRS v4.5 Scientific Dictation**: Schedules reviews with the FSRS v4.5 spaced-repetition algorithm and grades handwritten answers completely offline using Google ML Kit Digital Ink Recognition.
- **Offline Piper Neural Voices**: Bundles 4 natural American English neural TTS voices (`Lessac`, `Kristin`, `Bryce`, `Joe`) inside the APK — speak any word or sentence offline.
- **7 UI Languages with Instant Zero-Restart Switching**: Switch effortlessly among `English`, `简体中文`, `繁體中文`, `Français`, `Deutsch`, `Español`, and `हिन्दी` (or **Follow System**) without losing your current canvas strokes or study page.

---

## 2. System Requirements, Installation & Upgrading from v1.0.0

### Device & OS Requirements
- **Minimum OS**: Android 9.0 (API 28) or higher, `arm64-v8a` architecture.
- **Android 15/16 Ready**: Built with 16 KB page-size alignment for modern Android releases.
- **Recommended Hardware**: 10-inch or larger Android tablet — optimized and tested on **Samsung Galaxy Tab** devices with **S Pen** (such as Galaxy Tab S9 FE).
- **Finger / Capacitive Stylus Users**: No S Pen? Go to **Settings → Writing & Appearance** and turn off **S Pen only (palm rejection)** to write with your finger or any capacitive stylus.

### Installation & Lossless Upgrade from v1.0.0
1. Download `WriteAndLearn-Public-v1.1.0.apk` and optionally verify its checksum against `WriteAndLearn-Public-v1.1.0.apk.sha256.txt`.
2. Tap the APK to install (allow *"Install unknown apps"* if prompted by Android).
3. **Upgrading from v1.0.0**: Install directly over your existing **Write & Learn** (`com.writeandlearn.app`) installation — do **not** uninstall first. All learning progress, canvas history, custom decks, and FSRS schedules are **100% preserved**, and the built-in 52-page copybook will **not** be duplicated.

---

## 3. Quick Start: Switching App Language

**Write & Learn** supports **7 built-in languages** (`English`, `简体中文`, `繁體中文`, `Français`, `Deutsch`, `Español`, `हिन्दी`) plus **Follow System**.

You can switch languages at any time via two entry points:
1. **Top Bar Quick Switcher**: Tap the globe icon + live language badge (`EN` / `简` / `繁` / `FR` / `DE` / `ES` / `हिं`) next to **Language** on the right side of the top navigation bar.
2. **Settings Page**: Open **Settings → Writing & Appearance → App Language** and choose **Select Language** (or **Follow System**).

### Behavior & Compatibility
- **Zero-Restart Hot Switch**: Changes apply immediately without restarting the app. Any handwriting strokes on your current canvas and your current page stay intact, while status banners, voice prompts, dictation diagnostics, and FSRS interval previews update in real time.
- **System Sync**: Synchronizes bidirectionally with Android 13+ per-app language settings, and persists locally on Android 9–12.
- **Built-in Workbook Localization**: The built-in *Alphabet, Numbers & Common Symbols Copybook (Aa–Zz)* dynamically updates its title, unit labels, and all 52 pages of writing guidance to your chosen language.

---

## 4. Guide to the Five Core Modules

The top navigation bar provides instant access to **Home**, **Trace**, **Dictate**, **Texts**, **Settings**, **Language**, and **Exit**.

### 4.1 Home (`My Shelf`)
Your learning hub displays 4 real-time progress counters at a glance:
- **New**: Items not yet studied.
- **Due**: Items scheduled for review today by FSRS.
- **Weak**: Items marked difficult or needing extra reinforcement.
- **Today**: Total items practiced today.

**Key Actions on `My Shelf`:**
- **Review** button (top bar): Jump directly into a focused reinforcement session for weak/due words.
- **Import Deck** button: Open the multi-format import dialog.
- **Deck Cards**: Each deck card shows three direct entry buttons — **Trace**, **Dictate**, and **Copy**.
- **Built-in Workbook Protection**: The *Alphabet, Numbers & Common Symbols Copybook (Aa–Zz)* (52 pages covering `A–Z`, `a–z`, confusing pairs, digits `0–9`, punctuation, and pangrams) is pinned permanently and protected from accidental deletion. Custom imported decks can be deleted anytime.

### 4.2 Tracing Practice (`Trace`)
- **Auto-Bookmarking**: Automatically saves your last practiced page per deck.
- **Voice Playback (`Speak`)**: Listen to the current item offline using the 4 built-in Piper neural voices (`Lessac`, `Kristin`, `Bryce`, `Joe`).
- **6 Handwriting Fonts (`Font`)**: Switch between *Andika* (print), *Patrick Hand*, *Kalam*, *Caveat*, *Dancing Script* (cursive), and *Indie Flower*.
- **4 Paper Styles (`Paper`)**: Choose **4-Line Grid** (with red English baseline), **Ruled**, **Dot Grid**, or **Blank**.
- **Bottom Canvas Toolbar**:
  - **4 Ink Colors**: Quick-switch ink palette.
  - **Eraser**: Erase strokes manually, or use your S Pen side button / eraser tip for instant erasing.
  - **Undo** & **Clear**: Step backward or clear the active page.
  - **Tune**: Fine-tune **guide opacity (`0%–60%`)**, **font size (`28–78sp`)**, **stroke width (`3–16px`)**, or enter **custom English text** on the spot for ad-hoc tracing practice.

### 4.3 FSRS Scientific Dictation (`Dictate`)
- **FSRS v4.5 Scheduling Priority**: Automatically queues **Due** reviews, **Weak** items, and **New** items for optimal memory retention.
- **Dictation Controls**:
  - **Speak**: Replay the target word or sentence.
  - **Example**: Listen to or reveal the contextual example sentence.
  - **Hint** / **Hide**: Toggle visual clues when you need a quick nudge.
  - **Check**: Grade your handwritten answer offline with Google ML Kit Digital Ink Recognition.
- **Diagnostic Card & Manual Override**:
  - After tapping **Check**, a diagnostic card displays character-level comparison highlighting matches and mismatches.
  - If your handwriting was correct in spirit (e.g., stylized cursive or minor recognition quirk), tap **Mark Correct** to override the result fairly.
- **4-Tier FSRS Rating with Live Interval Preview**: Rate your recall as **Again**, **Hard**, **Good**, or **Easy** — each button previews the exact next review interval calculated by FSRS v4.5.

### 4.4 Texts & Subtitle Copybook (`Texts`)
Designed for long-form articles, speeches, bilingual transcripts, movie subtitles, and song lyrics:
- **Line-by-Line Practice**: Auto-saves your reading/writing position across long passages.
- **Contents Drawer**: Open the drawer to jump immediately to any sentence or paragraph.
- **Trace / Free Toggle**: Switch seamlessly between **Trace** (semi-transparent guide under your pen) and **Free** (blank paper copy from reference text above).
- **Quick Import**: Tap import directly from the toolbar to load new `.txt`, `.srt`, or `.lrc` materials.

### 4.5 Importing Custom Study Materials (`Import Deck`)
Import materials from **My Shelf → Import Deck**, **Texts → Import**, or **Settings → Recognition & Library**. You can pick a local file via the system **Storage Access Framework (SAF)** (no broad storage permission required) or paste text directly.

- **Supported Formats**:
  - **`.json`**: Structured decks with optional `translation`, `phonetic`, `exampleSentence`, `note`, and `cefrLevel` fields (or simple string arrays).
  - **`.txt`**: Bilingual lines separated by `|`, `｜`, or `Tab`, or plain English paragraphs auto-split into sentences.
  - **`.csv`**: Vocabulary tables (with or without header row).
  - **`.srt`**: Movie/TV subtitles — strips timestamps/HTML tags and separates bilingual lines cleanly.
  - **`.lrc`**: Synced lyrics — strips `[00:12.34]` timestamps.
- **Smart Encoding & Multilingual Support**:
  - Automatically handles **UTF-8** and **GB18030** encodings.
  - Default deck titles and descriptions are automatically localized to your current UI language.
  - Intelligent bilingual line separation supports **Chinese, Japanese, Korean, Hindi (Devanagari)**, as well as **accented French, German, and Spanish** translations.

---

## 5. Settings Overview (`Settings`)

- **Writing & Appearance**:
  - **3 Color Themes**: **Warm Studio**, **Pure White**, and **Ink Blue**.
  - **S Pen only (palm rejection)**: Keep enabled for S Pen palm rejection, or turn off to write with your finger / capacitive stylus.
  - **App Language**: Choose from the 7 UI languages or **Follow System**.
- **Voice & Speech**:
  - Select from the 4 offline Piper neural voices (`Lessac`, `Kristin`, `Bryce`, `Joe`), adjust speech rate from **`0.60x` to `1.25x`**, with automatic system TTS fallback if needed.
- **Recognition & Library**:
  - **Check Update**: Download or verify the offline ML Kit `en-US` Digital Ink recognition model (~20 MB), and manage or import custom study decks.

---

## 6. Frequently Asked Questions (FAQ)

- **Q: Why does dictation grading ask for internet the first time?**  
  **A:** Handwritten grading relies on Google ML Kit's `en-US` Digital Ink model (~20 MB), which is not bundled to keep APK size lean. Tap **Check Update** in **Settings** (or when prompted in **Dictate**) once while online; after downloading, dictation grading runs 100% offline.
- **Q: I cannot draw on the canvas with my finger or a regular stylus. Why?**  
  **A:** **S Pen only (palm rejection)** is enabled by default for EMR styluses. Open **Settings → Writing & Appearance** and turn off **S Pen only (palm rejection)** to draw with your finger or any capacitive pen.
- **Q: Do I need to download voice packs separately?**  
  **A:** No. All 4 Piper neural voices (`Lessac`, `Kristin`, `Bryce`, `Joe`) are pre-bundled inside the APK and work offline right after installation.
- **Q: Why doesn't Write & Learn request broad "All Files Access" storage permission?**  
  **A:** To protect your privacy, the app uses Android's built-in **Storage Access Framework (SAF)** file picker so it only reads the exact file you choose during import.
- **Q: Will upgrading from v1.0.0 or switching UI languages erase my progress?**  
  **A:** No. Upgrading over `v1.0.0` (`com.writeandlearn.app`) and switching among the 7 languages 100% preserves your study progress, strokes, FSRS review schedules, and custom decks without duplicating the built-in copybook.

---

## 7. Privacy & Open-Source Notices

- **Zero Telemetry**: `android.permission.INTERNET` is used exclusively to download the optional ML Kit `en-US` offline handwriting model on demand. Zero ads, zero analytics, zero cloud sync.
- **Open-Source Acknowledgements**: Source code is licensed under the **MIT License**. Powered by Sherpa-ONNX, ONNX Runtime, eSpeak NG, Piper TTS (the bundled `en_US-lessac-medium` dataset is for free non-commercial educational use), 6 SIL OFL 1.1 fonts, FSRS v4.5, Kotlin / Android Jetpack, and Google ML Kit. See `THIRD_PARTY_NOTICES.md` in the repository for full license texts.
