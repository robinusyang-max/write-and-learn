# Changelog / 更新日志

## [v1.1.0] - 2026-12-19

### English

**Write & Learn v1.1.0** introduces complete 7-language internationalization with zero-restart switching, localized copybook guidance, and upgraded multilingual import parsing.

#### ✨ What's New
- **7 UI Languages + Follow System**: Full localization in `English`, `简体中文`, `繁體中文`, `Français`, `Deutsch`, `Español`, and `हिन्दी`, with instant hot-switching that preserves active canvas strokes and study progress.
- **Android 13+ Per-App Language Sync**: Bidirectional sync with Android 13+ system app-language settings, plus automatic local persistence on Android 9–12.
- **Dual-Entry Language Selector**: Quick-switch globe button with live language badge (`EN / 简 / 繁 / FR / DE / ES / हिं`) in the top bar, alongside **Settings → Writing & Appearance → App Language**.
- **Localized 52-Page Built-in Workbook**: *Alphabet, Numbers & Common Symbols Copybook (Aa–Zz)* dynamically renders titles, unit labels, and all 52 pages of writing guidance in all 7 languages without creating duplicate entries upon upgrade.
- **Adaptive Typography & Devanagari Optimization**: Single-line auto-scaling prevents clipping in long German/French/Spanish labels, while `>= 1.45×` line-height headroom ensures clean rendering of Hindi Devanagari vowel signs.
- **Upgraded Multilingual Import**: Auto-generates default deck titles/descriptions in the active UI language and improves bilingual `.srt` / text parsing for CJK, Hindi (Devanagari), French, German, and Spanish.
- **7-Language User Guides**: Added full user manuals in `docs/guides/USER_GUIDE_*.md`.

---

### 简体中文

**Write & Learn（墨语练字）v1.1.0** 正式带来全 7 语完整界面国际化、零重启即时切换、内置字帖多语本地化与多语种导入解析升级。

#### ✨ 本版新增与优化
- **7 语完整界面 + 跟随系统**：新增 `English`、`简体中文`、`繁體中文`、`Français`、`Deutsch`、`Español`、`हिन्दी` 完整界面，切换时零重启即时生效，不丢失当前画布笔迹与页面进度；支持 Android 13+「应用专属语言」双向同步，Android 9–12 本地自动持久化。
- **双入口语言选择器**：顶栏右侧新增地球图标 + 语种徽标（`EN / 简 / 繁 / FR / DE / ES / हिं`）快捷入口，设置页「书写与外观 → 界面语言」同步支持。
- **内置 52 页专项练字帖全 7 语本地化**：《英文字母、数字与常用符号专项练字帖（Aa–Zz & Symbols）》标题、简介、单元标签与全部 52 页指导动态适配 7 种语言；从 `v1.0.0`（`com.writeandlearn.app`）覆盖升级或切语均 100% 保留学习进度与 FSRS 曲线，不重复建帖。
- **多语言防溢出与天城体排版优化**：引入单行字号自适应微缩防止德/法/西语长词截断，印地语天城体行高冗余提升至 `>= 1.45×` 防止上下元音附标被裁切。
- **多语种导入解析升级**：自定义导入默认库名/简介跟随当前语言生成，增强 `.srt` 字幕与双语文本对中日韩、印地语天城体及带重音法/德/西语译文的智能识别与分离。
- **全 7 语使用指南**：在 `docs/guides/USER_GUIDE_*.md` 补齐 7 种语言完整用户手册。

---

### 📦 Installation & Verification / 安装与校验
- **OS & ABI**: Android 9.0 (API 28)+, `arm64-v8a` single-ABI build (`336.6 MB` / `352,994,912` bytes), Android 15/16 16 KB ELF page-size aligned.
- **Lossless Over-the-Top Upgrade**: **Direct over-the-top installation from `v1.0.0` (`com.writeandlearn.app`) with identical release signing key (`18b6852e2027651ba90133ef04c6ddd6eceb654e60fa49ee167a6cfc726d7872`) preserves 100% of local decks, handwriting preferences, and FSRS review schedules — no uninstall required.**
- **Checksum (`WriteAndLearn-Public-v1.1.0.apk`)**: `62a6c20d0c6cb3397f71b2b469be5b1b2d51ab457762f732ce1d73faa049ce8a` (verified via `WriteAndLearn-Public-v1.1.0.apk.sha256.txt`).

---

## [v1.0.0] - Public Release / 公开首发版

## English

**Write & Learn** is a 100% offline Android tablet app for English handwriting practice, copybook tracing, and spaced-repetition dictation (zero ads, no account, no data upload).

### ✨ Highlights
- **Built-in Workbook**: Preloaded with *English Alphabet, Numbers & Common Symbols Workbook (Aa–Zz & Symbols)* (52 pages, protected from deletion).
- **Low-Latency S Pen Canvas**: 4096-level pressure sensitivity, offscreen bitmap incremental caching, Bézier smoothing, and palm rejection (`arm64-v8a` build, ~336 MB). Finger/capacitive stylus users can toggle off *"S Pen Only"* in Settings.
- **6 Fonts + 4 Paper Styles**: Andika, Patrick Hand, Kalam, Caveat, Dancing Script, Indie Flower; 4-line English ruled, single ruled, dot grid, blank.
- **4 Offline Piper Neural Voices**: `Lessac`, `Kristin`, `Bryce`, `Joe` with adjustable speed.
- **Multi-Format Import & FSRS Dictation**: Supports `.json`, `.txt`, `.csv`, `.srt`, `.lrc` + offline ML Kit handwriting grading.

---

## 简体中文

**Write & Learn（墨语练字）** 是一款专为安卓平板与手写笔打造的**完全离线**英文练字、文章抄写与记忆听写应用（零广告、无账号、不上传任何个人数据）。

### ✨ 本版核心特性
- **内置专项练字帖**：默认内置《英文字母、数字与常用符号专项练字帖（Aa–Zz & Symbols）》（52 页，不可误删）。
- **低延迟压感手写画布**：支持 4096 级压感笔锋、离屏位图增量缓存、贝塞尔平滑与防手掌误触；普通用户也可在设置中关闭「仅 S Pen 书写」改用手指/电容笔。安装包已针对真机 `arm64-v8a` 架构精简至约 **336 MB**。
- **6 款真实手写字体 + 4 种纸张底纹**：Andika、Patrick Hand、Kalam、Caveat、Dancing Script、Indie Flower；四线三格、单横线、点阵纸、纯白纸。
- **4 种离线 Piper 神经语音**：内置 4 套美式男女声，断网即可朗读与调速。
- **多格式自定义导入 & FSRS 听写**：支持 `.json` / `.txt` / `.csv` / `.srt` / `.lrc` 导入与离线手写识别判卷。

---

## 📦 Installation & Verification / 安装与校验
- Android 9.0 (API 28)+, `arm64-v8a`.
- See [README.md](README.md) / [README_zh.md](README_zh.md) and `samples/` for detailed import guides.
- Verify APK checksum with `WriteAndLearn-Public-v1.0.0.apk.sha256.txt`.
- Full open-source notices: [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
