**English** | [简体中文](README_zh.md)

> **User Guides in 7 Languages / 全 7 语完整使用指南**:  
> [English](docs/guides/USER_GUIDE_en.md) | [简体中文](docs/guides/USER_GUIDE_zh-CN.md) | [繁體中文](docs/guides/USER_GUIDE_zh-TW.md) | [Français](docs/guides/USER_GUIDE_fr.md) | [Deutsch](docs/guides/USER_GUIDE_de.md) | [Español](docs/guides/USER_GUIDE_es.md) | [हिन्दी](docs/guides/USER_GUIDE_hi.md)

# Write & Learn

> **A 100% offline Android tablet app for English handwriting practice, copybook tracing, and spaced-repetition dictation — purpose-built for Samsung tablets & S Pen.**  
> Zero ads · No account required · No personal data uploaded · Free & Open Source

---

## 1. Key Features

- **7-Language UI & Zero-Restart Hot Switching (`v1.1.0`)**:
  - Full interface localization in **English**, **简体中文**, **繁體中文**, **Français**, **Deutsch**, **Español**, and **हिन्दी**, plus **Follow System**.
  - Instant hot-switching via the top-bar globe selector (`EN / 简 / 繁 / FR / DE / ES / हिं`) or **Settings → Writing & Appearance → App Language** — active canvas strokes and study progress stay intact with zero restart.
  - Bidirectional sync with **Android 13+ Per-App Language** settings (local persistence on Android 9–12), adaptive single-line text scaling, and Devanagari line-height optimization (`>= 1.45×`).
- **Built-in Permanent 52-Page Workbook (All 7 Languages Localized)**: Preloaded with *English Alphabet, Numbers & Common Symbols Workbook (Aa–Zz & Symbols)* (52 pages covering all 26 letters, easily confused pairs, digits `0–9`, full ASCII punctuation, and pangrams). In `v1.1.0`, its title, unit labels, and all 52 pages of writing guidance dynamically adapt across all 7 languages, pinned and protected from accidental deletion.
- **Low-Latency Pressure-Sensitive Canvas**:
  - Supports **4096-level S Pen pressure**, **offscreen bitmap incremental caching**, and **midpoint quadratic Bézier smoothing** for lag-free, jitter-free writing even on dense pages.
  - **Palm rejection** enabled by default ("S Pen Only"), with instant side-button/eraser-tip erasing and hover cursor preview.
  - **Finger / Capacitive Stylus Users**: Toggle off *"S Pen Only (Palm Rejection)"* in **Settings** to write with your finger or any standard stylus.
- **6 Authentic Handwriting Fonts + 4 Paper Styles**:
  - Fonts: Standard Print (*Andika*), Handwritten Print (*Patrick Hand*), Natural Pen (*Kalam*), Casual Hand (*Caveat*), Cursive Script (*Dancing Script*), Notebook Hand (*Indie Flower*).
  - Paper: 4-line English ruled (with red baseline), single ruled line, dot grid, blank paper.
- **4 Offline Neural TTS Voices (Piper TTS)**: Built-in American English voices (`Lessac`, `Kristin`, `Bryce`, `Joe`) with adjustable speech rate — works completely offline.
- **Offline Handwriting Recognition & FSRS v4.5 Dictation**: On-device handwriting recognition with character-level diff highlighting and spaced-repetition scheduling.

---

## 2. Tested Device

Optimized and verified on **Samsung Galaxy Tab S9 FE (with S Pen)**:

| Item | Verified Specification |
| :--- | :--- |
| **Device Model** | Samsung Galaxy Tab S9 FE (Wi-Fi) / `SM-X510` (10.9" 90Hz + EMR S Pen) |
| **RAM** | 6 GB RAM |
| **Resolution** | `1440 × 2304` (WUXGA+) |
| **Tested OS** | Android 16 (API 36) / One UI 8.5 |
| **Minimum Requirement** | Android 9.0 (API 28)+ · `arm64-v8a` |

---

## 3. Screenshots

| 7-Language Switcher & Bookshelf | S Pen Tracing (0%–60% Opacity) & 6 Fonts |
| :---: | :---: |
| <img src="docs/images/01_multilingual_shelf.png" width="320" alt="7-Language Switcher & Bookshelf" /> | <img src="docs/images/02_spen_tracing.png" width="320" alt="S Pen Tracing (0%–60% Opacity) & 6 Fonts" /> |

| Live UI Hot-Switch (Zero Restart, Same Ink) | FSRS v4.5 Dictation & Offline ML Kit Diff |
| :---: | :---: |
| <img src="docs/images/03_hot_switch.png" width="320" alt="Live UI Hot-Switch (Zero Restart, Same Ink)" /> | <img src="docs/images/04_fsrs_dictation.png" width="320" alt="FSRS v4.5 Dictation & Offline ML Kit Diff" /> |

---

## 4. Download & Installation

> [!IMPORTANT]
> **Lossless Over-the-Top Upgrade from `v1.0.0`**: `v1.1.0` keeps the exact same package ID (`com.writeandlearn.app`) and public release signing certificate (`SHA-256: 18b6852e2027651ba90133ef04c6ddd6eceb654e60fa49ee167a6cfc726d7872`). **Install `WriteAndLearn-Public-v1.1.0.apk` directly over `v1.0.0` without uninstalling** — 100% of your local decks, handwriting preferences, and FSRS review schedules are preserved losslessly without duplicating the built-in workbook.

1. Download `WriteAndLearn-Public-v1.1.0.apk` from **[Releases](../../releases)** (`arm64-v8a` single-ABI build, **336.6 MB** / `352,994,912` bytes, Android 15/16 16 KB page-size aligned, bundling all 4 offline Piper neural voice models and 6 fonts).
2. Verify integrity with `WriteAndLearn-Public-v1.1.0.apk.sha256.txt`:
   - APK SHA-256: `62a6c20d0c6cb3397f71b2b469be5b1b2d51ab457762f732ce1d73faa049ce8a`
   - Signing Certificate SHA-256: `18b6852e2027651ba90133ef04c6ddd6eceb654e60fa49ee167a6cfc726d7872`
3. Allow *"Install unknown apps"* when prompted by Android.
4. For offline handwriting dictation grading, tap **Check Update** once in **Settings** (with internet) to download the ~20 MB `en-US` ML Kit Digital Ink model; afterwards the app runs 100% offline.

---

## 5. Importing Custom Study Materials

Import your own word lists, articles, bilingual notes, or movie subtitles via **Bookshelf → Import**, **Copybook → Import**, or **Settings → Import**.

1. Tap **Choose Local File** (`.json`, `.txt`, `.csv`, `.srt`, `.lrc`; auto-detects UTF-8 & GB18030) or paste text directly.
2. Preview the first 3 parsed items and total count in real time.
3. Confirm title & category, then tap **Confirm Import**.

### Supported Formats & Samples ([`samples/`](samples/))

1. **`.json` Structured Deck (Recommended)** — see [`samples/sample_handwriting_deck.json`](samples/sample_handwriting_deck.json):
   ```json
   {
     "title": "Daily Spoken English",
     "category": "CUSTOM",
     "description": "Custom handwriting & dictation deck",
     "items": [
       {
         "text": "Practice makes progress.",
         "translation": "练习带来进步。",
         "phonetic": "/ˈpræktɪs meɪks ˈprɑːɡrəs/",
         "exampleSentence": "Keep writing every day, because practice makes progress.",
         "note": "Motivation",
         "cefrLevel": "A2"
       }
     ]
   }
   ```
   > All fields except `text` are optional; plain string arrays `["Apple", "Banana"]` are also supported.
2. **`.txt` Bilingual / Plain English** — see [`samples/sample_bilingual.txt`](samples/sample_bilingual.txt) (supports `|`, `｜`, or `Tab` delimiters; plain paragraphs auto-split into sentences).
3. **`.csv` Spreadsheet Vocabulary** — see [`samples/sample_vocab.csv`](samples/sample_vocab.csv) (with or without header row).
4. **`.srt` Movie / TV Subtitles** — strips timestamps & HTML tags, separates bilingual lines (including CJK, Hindi Devanagari, and accented French/German/Spanish), and deduplicates.
5. **`.lrc` Lyrics / Synced Audio Text** — strips `[00:12.34]` timestamps.

### AI Prompt to Generate Custom JSON Decks
> Generate an English handwriting & study deck in pure UTF-8 JSON about **[Your Topic]**:  
> `{ "title": "Deck Title", "category": "CUSTOM", "description": "Description", "items": [ { "text": "English text", "translation": "Translation", "phonetic": "IPA", "exampleSentence": "Example", "cefrLevel": "Level" } ] }`

---

## 6. Build from Source

Large binary dependencies and voice models are excluded from Git:
1. Place `sherpa-onnx-1.13.8.aar` into `app/libs/` (from [k2-fsa/sherpa-onnx Releases](https://github.com/k2-fsa/sherpa-onnx/releases)).
2. Place the 4 Piper `en_US` `.onnx` models (`en_US-lessac-medium.onnx`, `en_US-kristin-medium.onnx`, `en_US-bryce-medium.onnx`, `en_US-joe-medium.onnx`) into `app/src/main/assets/piper_en_us/`.
3. Set `sdk.dir` in `local.properties` (and optionally pass `WAL_SIGNING_STORE_FILE`, `WAL_SIGNING_STORE_PASSWORD`, `WAL_SIGNING_KEY_ALIAS`, `WAL_SIGNING_KEY_PASSWORD` for release signing), then run `gradle assembleRelease`.

---

## 7. Privacy, Acknowledgements & License

- **Privacy**: `android.permission.INTERNET` is used solely for on-demand download of the Google ML Kit `en-US` offline handwriting model. Zero analytics, zero ads, zero cloud sync.
- **Acknowledgements**: Powered by **Sherpa-ONNX** (Apache-2.0), **ONNX Runtime** (MIT), **eSpeak NG** (GPL-3.0-or-later), **Piper TTS**, **6 SIL OFL 1.1 fonts**, **FSRS v4.5** (MIT), **Kotlin / Android Jetpack** (Apache-2.0), and **Google ML Kit**. Full notices in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
- **License**: Source code is licensed under the [MIT License](LICENSE). The bundled `en_US-lessac-medium` voice dataset is strictly for **free, non-commercial educational use**.
