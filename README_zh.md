[English](README.md) | **简体中文**

> **全 7 语完整使用指南 / User Guides in 7 Languages**：  
> [English](docs/guides/USER_GUIDE_en.md) | [简体中文](docs/guides/USER_GUIDE_zh-CN.md) | [繁體中文](docs/guides/USER_GUIDE_zh-TW.md) | [Français](docs/guides/USER_GUIDE_fr.md) | [Deutsch](docs/guides/USER_GUIDE_de.md) | [Español](docs/guides/USER_GUIDE_es.md) | [हिन्दी](docs/guides/USER_GUIDE_hi.md)

# Write & Learn（墨语练字）

> **专为安卓平板与 S Pen 手写笔打造的完全离线英文练字、文章抄写与记忆听写应用**  
> 零广告 · 无账号 · 不上传任何个人数据 · 开源免费公益分享

---

## 一、核心特性

- **7 语完整界面与零重启热切换（`v1.1.0` 新增）**：
  - 完整支持 **English**、**简体中文**、**繁體中文**、**Français**、**Deutsch**、**Español**、**हिन्दी** 与 **跟随系统**。
  - 通过顶栏右侧地球按钮（`EN / 简 / 繁 / FR / DE / ES / हिं`）或 **设置 → 书写与外观 → 界面语言** 一键切语，**零重启即时生效**，当前画布笔迹与学习进度完整保留。
  - 支持 Android 13+ 系统「应用专属语言」双向同步（Android 9–12 本地持久化）、多语言单行自适应防截断及印地语天城体行高优化（`>= 1.45×`）。
- **内置常驻 52 页专项练字帖（全 7 语本地化）**：预置《英文字母、数字与常用符号专项练字帖（Aa–Zz & Symbols）》（52 页，涵盖 26 字母精练、易混淆字母对比、数字 `0–9`、全套英文标点符号与全字母句 Pangrams），`v1.1.0` 起标题、单元标签与全部 52 页书写指导动态适配 7 种语言，常驻书架不可误删。
- **低延迟压感手写画布**：
  - 支持 **4096 级压感笔锋**、**离屏位图增量缓存**与**中点二次贝塞尔平滑**，连续写满整页不迟滞、不颤动。
  - 默认开启「仅 S Pen / 手写笔书写（防手掌误触）」，支持笔身侧键或橡皮头瞬时擦除、悬停光标预览。
  - **普通手指/电容笔用户**：可在「设置 → 仅 S Pen 书写（防手掌误触）」关闭开关，即可用手指或普通电容笔书写。
- **6 款真实手写字体 + 4 种纸张底纹**：
  - 字体：标准印刷体（Andika）、手写印刷体（Patrick Hand）、自然钢笔体（Kalam）、随性手写体（Caveat）、优雅连笔体（Dancing Script）、清秀手账体（Indie Flower）。
  - 底纹：四线三格（含英文红基线）、单横线、点阵纸、纯白纸。
- **4 种离线神经语音朗读（Piper TTS）**：内置 4 套美式男女声（`Lessac`、`Kristin`、`Bryce`、`Joe`），无需联网即可逐句朗读与调速。
- **离线手写识别与 FSRS 遗忘曲线听写**：支持端侧手写识别判卷、逐字红绿纠错，按 FSRS v4.5 记忆曲线安排复习。

---

## 二、开发与实测设备（Tested Device）

本软件针对 **Samsung Galaxy Tab S9 FE（带 S Pen）** 深度调优，以下为开发与实测真机规格：

| 项目 | 实测规格 |
| :--- | :--- |
| **设备型号** | Samsung Galaxy Tab S9 FE (Wi-Fi) / `SM-X510`（10.9" 90Hz + EMR S Pen） |
| **运行内存** | 6 GB RAM |
| **屏幕分辨率** | `1440 × 2304`（WUXGA+） |
| **实测系统** | Android 16（API 36）/ One UI 8.5 |
| **最低兼容** | Android 9.0（API 28）及以上 · `arm64-v8a` |

---

## 三、界面预览

| 7 语切换弹窗与学习书架 | S Pen 调浅临摹与 6 款字体 |
| :---: | :---: |
| <img src="docs/images/01_multilingual_shelf.png" width="320" alt="7 语切换弹窗与学习书架" /> | <img src="docs/images/02_spen_tracing.png" width="320" alt="S Pen 调浅临摹与 6 款字体" /> |

| 零重启热切换（同笔迹零丢失） | FSRS 离线听写与单字母精准批改 |
| :---: | :---: |
| <img src="docs/images/03_hot_switch.png" width="320" alt="零重启热切换（同笔迹零丢失）" /> | <img src="docs/images/04_fsrs_dictation.png" width="320" alt="FSRS 离线听写与单字母精准批改" /> |

---

## 四、下载与安装

> [!IMPORTANT]
> **从 `v1.0.0` 无损覆盖升级提示**：`v1.1.0` 保持完全相同的公开包名（`com.writeandlearn.app`）与公开签名证书（`SHA-256: 18b6852e2027651ba90133ef04c6ddd6eceb654e60fa49ee167a6cfc726d7872`）。**请直接覆盖安装 `WriteAndLearn-Public-v1.1.0.apk`，无需卸载旧版！** 升级后 **100% 无损保留**所有本地词库、手写偏好与 FSRS 复习进度，且不会重复建帖。

1. 前往本仓库右侧 **[Releases](../../releases)** 页面下载最新安装包 `WriteAndLearn-Public-v1.1.0.apk`（`arm64-v8a` 单架构精简包，精确大小 **336.6 MB** / `352,994,912` 字节，已通过 Android 15/16 16 KB ELF 页面对齐，完整内置 4 套离线 Piper 神经语音模型与 6 款字体）。
2. 可使用同页面的 `WriteAndLearn-Public-v1.1.0.apk.sha256.txt` 校验安装包完整性：
   - APK SHA-256：`62a6c20d0c6cb3397f71b2b469be5b1b2d51ab457762f732ce1d73faa049ce8a`
   - 签名证书 SHA-256：`18b6852e2027651ba90133ef04c6ddd6eceb654e60fa49ee167a6cfc726d7872`
3. 国产平板/手机安装时如提示「未知来源应用」或安全检测，选择「允许本次安装 / 继续安装」即可。
4. 若使用「听写手写判卷」功能，首次进入设置或听写页时联网点击一次「检查更新」下载约 20MB 的 `en-US` 离线手写模型，之后即可全程断网使用。

---

## 五、如何导入自定义学习资料（详细教程）

你可以随时把自己的**单词表、英文文章、双语笔记、电影/美剧字幕**导入软件变成专属练字帖或听写库。

### 5.1 导入入口与步骤
软件内有 3 个入口：**书架页右上角「导入学习库」**、**抄写本工具栏「导入」**、**设置页「导入学习库」**。
1. 点击「选择本地文件」（支持 `.json` / `.txt` / `.csv` / `.srt` / `.lrc`，自动兼容 UTF-8 与 GB18030 编码），或直接在下方文本框粘贴内容。
2. 弹窗会**实时解析并预览前 3 条内容**与总条数。
3. 确认标题与分类后，点击「确认导入」即可立即使用。

### 5.2 五种支持格式与示例（见 [`samples/`](samples/) 目录）

1. **`.json` 结构化教材 / 字帖包（最推荐）**：见 [`samples/sample_handwriting_deck.json`](samples/sample_handwriting_deck.json)
   ```json
   {
     "title": "日常口语与高频短句练习",
     "category": "CUSTOM",
     "description": "个人整理的日常口语练字帖",
     "items": [
       {
         "text": "Practice makes progress.",
         "translation": "练习带来进步。",
         "phonetic": "/ˈpræktɪs meɪks ˈprɑːɡrəs/",
         "exampleSentence": "Keep writing every day, because practice makes progress.",
         "note": "励志短句",
         "cefrLevel": "A2"
       }
     ]
   }
   ```
   > 除 `text` 外其余字段均可省略；也支持纯字符串数组 `["Apple", "Banana"]`。

2. **`.txt` 双语对照 / 纯英文段落**：见 [`samples/sample_bilingual.txt`](samples/sample_bilingual.txt)
   - 双语行支持 `|`、`｜` 或 `Tab` 分隔，可选第 3 列音标或注释：`Practice makes progress. | 练习带来进步。 | /ˈpræktɪs meɪks ˈprɑːɡrəs/`
   - 纯英文段落会自动按 `.`、`!`、`?` 拆分成逐句卡片。
3. **`.csv` 表格词表**：见 [`samples/sample_vocab.csv`](samples/sample_vocab.csv)（支持带表头或无表头，兼容 Excel/WPS 导出）。
4. **`.srt` 电影/美剧双语字幕**：自动剥离序号、时间轴与 HTML 标签，智能分离中日韩、印地语天城体及带重音法/德/西语双语台词并去重。
5. **`.lrc` 歌词/音频同步文本**：自动剥离 `[00:12.34]` 时间戳。

### 5.3 用 AI 一键生成专属字帖 JSON 的提示词
> 请帮我生成一份用于英文练字与记忆的 JSON 数据，主题是【填写你的主题】。严格输出纯 JSON（UTF-8）：  
> `{ "title": "词库标题", "category": "CUSTOM", "description": "简介", "items": [ { "text": "英文内容", "translation": "中文意思", "phonetic": "音标", "exampleSentence": "例句", "cefrLevel": "等级" } ] }`

---

## 六、从源码构建（Build from Source）

为保持 Git 仓库轻量，大体积二进制依赖与语音模型未直接提交到仓库中，构建前请按以下路径放置：
1. 将 `sherpa-onnx-1.13.8.aar` 放入 `app/libs/`（可从 [k2-fsa/sherpa-onnx Releases](https://github.com/k2-fsa/sherpa-onnx/releases) 获取）。
2. 将 4 个 Piper `en_US` 模型文件（`en_US-lessac-medium.onnx`、`en_US-kristin-medium.onnx`、`en_US-bryce-medium.onnx`、`en_US-joe-medium.onnx`）放入 `app/src/main/assets/piper_en_us/`。
3. 配置 `local.properties` 中的 `sdk.dir`（如需签名可配置 `WAL_SIGNING_STORE_FILE`、`WAL_SIGNING_STORE_PASSWORD`、`WAL_SIGNING_KEY_ALIAS`、`WAL_SIGNING_KEY_PASSWORD` 环境变量），执行 `./gradlew assembleRelease` 或 `gradle assembleRelease` 即可编译。

---

## 七、隐私、开源致谢与许可

- **隐私承诺**：`android.permission.INTERNET` 仅用于首次按需下载 Google ML Kit `en-US` 离线手写模型；无任何统计埋点、广告或账号上传，所有学习数据仅存于本地。
- **开源致谢**：本项目集成了 **Sherpa-ONNX** (Apache-2.0)、**ONNX Runtime** (MIT)、**eSpeak NG** (GPL-3.0-or-later)、**Piper TTS** 语音模型、**6 款 SIL OFL 1.1 开源字体**、**FSRS v4.5** (MIT)、**Kotlin / Android Jetpack** (Apache-2.0) 及 **Google ML Kit**。完整声明见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
- **许可证**：本仓库源码采用 [MIT License](LICENSE) 开源；其中内置 `en_US-lessac-medium` 模型数据集仅限**免费非商业学习用途**。
