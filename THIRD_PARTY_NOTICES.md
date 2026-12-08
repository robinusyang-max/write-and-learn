# Third-Party Notices & Open Source Acknowledgements

**Write & Learn** (`com.writeandlearn.app`) is a free, offline English handwriting & dictation learning application.  
We gratefully acknowledge the following open-source projects, models, fonts, and libraries included in or used by this software.

---

## 1. Offline Neural Speech Synthesis & Phonemization

| Component | Version / Project | License | Repository / Source |
| :--- | :--- | :--- | :--- |
| **Sherpa-ONNX** | `1.13.8` (`k2-fsa/sherpa-onnx`) | Apache License 2.0 | https://github.com/k2-fsa/sherpa-onnx |
| **ONNX Runtime** | `microsoft/onnxruntime` | MIT License | https://github.com/microsoft/onnxruntime |
| **eSpeak NG** | `espeak-ng/espeak-ng` (`espeak-ng-data`) | GPL-3.0-or-later | https://github.com/espeak-ng/espeak-ng |

---

## 2. Offline Voice Models (Piper TTS)

Voice models are derived from the **Piper** project (`rhasspy/piper` / `OHF-Voice/piper1-gpl`):

- **en_US-lessac-medium** — Based on the Blizzard Challenge 2013 Lessac dataset (`https://www.cstr.ed.ac.uk/projects/blizzard/2013/lessac_blizzard2013/`). Used strictly for **free, non-commercial educational & personal study purposes** in accordance with the dataset license.
- **en_US-bryce-medium** — Piper `en_US` medium neural voice model.
- **en_US-joe-medium** — Piper `en_US` medium neural voice model.
- **en_US-kristin-medium** — Piper `en_US` medium neural voice model.

---

## 3. Built-in Open-Source English Fonts (SIL OFL 1.1)

All 6 handwriting & print fonts bundled in `assets/fonts/` are licensed under the **SIL Open Font License, Version 1.1 (SIL OFL 1.1)**:

| Font | Designer / Copyright | License |
| :--- | :--- | :--- |
| **Andika** (`Andika-Regular.ttf`) | Copyright © SIL International | SIL OFL 1.1 |
| **Patrick Hand** (`PatrickHand-Regular.ttf`) | Copyright © Patrick Wagesreiter | SIL OFL 1.1 |
| **Kalam** (`Kalam-Regular.ttf`) | Copyright © Indian Type Foundry | SIL OFL 1.1 |
| **Caveat** (`Caveat-Regular.ttf`) | Copyright © Pablo Impallari / Cyreal | SIL OFL 1.1 |
| **Dancing Script** (`DancingScript-Regular.ttf`) | Copyright © Impallari Type | SIL OFL 1.1 |
| **Indie Flower** (`IndieFlower-Regular.ttf`) | Copyright © Kimberly Geswein | SIL OFL 1.1 |

> Under SIL OFL 1.1, these fonts may be freely used, studied, modified, and redistributed, provided that no font is sold by itself and any modified version does not use a Reserved Font Name.

---

## 4. Spaced Repetition Algorithm & Open-Source Libraries

- **FSRS (Free Spaced Repetition Scheduler v4.5)** — Scheduling logic inspired by `open-spaced-repetition/fsrs4anki` (MIT License).
- **Kotlin** (`2.1.0`) & **Kotlinx Coroutines** (`1.9.0`) — Apache License 2.0.
- **Android Jetpack** (Compose BOM `2024.12.01`, Material 3, Material Icons Extended, Room `2.6.1`, DataStore `1.1.1`, Lifecycle `2.8.7`, Activity Compose `1.9.3`, Core KTX `1.15.0`) — Apache License 2.0.
- **KSP** (`2.1.0-1.0.29`) & **Google Gson** (`2.11.0`) — Apache License 2.0.
- **JUnit 4** (`4.13.2`, test only) — Eclipse Public License 1.0.

---

## 5. Third-Party Free Proprietary SDK (Non-Open-Source)

- **Google ML Kit Digital Ink Recognition** (`com.google.mlkit:digital-ink-recognition:18.1.0`) — Governed by the Google APIs Terms of Service. Used solely for on-device offline English handwriting recognition (`en-US` model downloaded on first use).
