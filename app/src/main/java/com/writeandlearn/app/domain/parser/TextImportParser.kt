package com.writeandlearn.app.domain.parser

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.annotations.SerializedName

/**
 * 导入解析后的标准化学习条目（单词、句子、电影台词或教材课文句）
 */
data class ImportedItem(
    val text: String,
    val translation: String = "",
    val phonetic: String = "",
    val exampleSentence: String = "",
    val note: String = "",
    val cefrLevel: String = ""
)

/**
 * JSON 教材包标准结构（保留供内置 assets 兼容）
 */
data class JsonDeckPayload(
    @SerializedName("title") val title: String = "",
    @SerializedName("category") val category: String = "CUSTOM",
    @SerializedName("description") val description: String = "",
    @SerializedName("items") val items: List<ImportedItem> = emptyList()
)

/**
 * 完整解析结果（包含自动识别出的标题、分类、简介与标准化条目列表）
 */
data class ParsedDeckResult(
    val title: String,
    val category: String?,
    val description: String,
    val items: List<ImportedItem>
)

/**
 * 解析器本地化文案包（无 Context 单元测试默认使用英文）
 */
data class ImportParserStrings(
    val untitled: String = "Untitled Import",
    val customDeck: String = "Custom Deck",
    val movieImport: String = "Movie Subtitles",
    val lrcImport: String = "LRC Audio Text",
    val plainImport: String = "Custom Text / Vocab",
    val jsonImport: String = "JSON Deck",
    val noteMovie: String = "Movie dialogue",
    val noteLrc: String = "Audio sync line"
) {
    companion object {
        val DEFAULT_EN = ImportParserStrings()
    }
}

/**
 * 离线文本与字幕导入解析器（100% Null-Safe，绝不因 JSON 省略可选字段导致空指针崩溃）
 * 支持格式：
 * 1. .json 结构化教材包（含 json_decks/ 标准包、新概念 1-4 册、以及通用数组 JSON）
 * 2. .csv 表格词表（支持带表头或无表头，兼容双引号字段与 UTF-8 BOM）
 * 3. .srt 电影/美剧字幕（自动剥离编号、时间轴、HTML标签与音乐符号，保留纯净双语台词）
 * 4. .lrc 歌词/同步音频文本（自动剥离 [00:12.34] 时间戳）
 * 5. .txt / 直接粘贴纯文本（支持 "英文 | 中文"、"英文｜中文"、"英文\t中文" 双语对照与英文段落自动分句）
 */
object TextImportParser {

    private val srtTimeRegex = Regex("""^\d{2}:\d{2}:\d{2}[,.]\d{3}\s*-->\s*\d{2}:\d{2}:\d{2}[,.]\d{3}.*$""")
    private val pureNumberRegex = Regex("""^\d+$""")
    private val htmlTagRegex = Regex("""<[^>]+>""")
    private val lrcTimeRegex = Regex("""\[\d{1,2}:\d{2}(?:\.\d{1,3})?\]""")
    private val sentenceSplitRegex = Regex("""(?<=[.!?])\s+""")

    fun parse(
        rawContent: String,
        fileName: String = "",
        strings: ImportParserStrings = ImportParserStrings.DEFAULT_EN
    ): Pair<String, List<ImportedItem>> {
        val result = parseDetailed(rawContent, fileName, strings)
        return Pair(result.title, result.items)
    }

    fun parseDetailed(
        rawContent: String,
        fileName: String = "",
        strings: ImportParserStrings = ImportParserStrings.DEFAULT_EN
    ): ParsedDeckResult {
        val trimmed = rawContent.removePrefix("\uFEFF").trim()
        if (trimmed.isEmpty()) {
            return ParsedDeckResult(
                title = fileName.ifBlank { strings.untitled },
                category = null,
                description = "",
                items = emptyList()
            )
        }

        val lowerName = fileName.lowercase()
        val baseTitle = fileName.substringBeforeLast('.').ifBlank { strings.customDeck }
        return when {
            lowerName.endsWith(".json") ||
                (trimmed.startsWith("{") && trimmed.endsWith("}")) ||
                (trimmed.startsWith("[") && trimmed.endsWith("]")) -> {
                parseJsonDeckSafe(trimmed, fileName, strings)
            }
            lowerName.endsWith(".csv") -> {
                ParsedDeckResult(baseTitle, null, "", parseCsv(trimmed))
            }
            lowerName.endsWith(".srt") || srtTimeRegex.containsMatchIn(trimmed) -> {
                val title = if (fileName.isNotBlank()) baseTitle else strings.movieImport
                ParsedDeckResult(title, "MOVIE_AND_READING", "", parseSrtSubtitles(trimmed, strings.noteMovie))
            }
            lowerName.endsWith(".lrc") || lrcTimeRegex.containsMatchIn(trimmed) -> {
                val title = if (fileName.isNotBlank()) baseTitle else strings.lrcImport
                ParsedDeckResult(title, "MOVIE_AND_READING", "", parseLrcLyrics(trimmed, strings.noteLrc))
            }
            else -> {
                val title = if (fileName.isNotBlank()) baseTitle else strings.plainImport
                ParsedDeckResult(title, null, "", parsePlainText(trimmed))
            }
        }
    }

    /**
     * 100% Null-Safe JSON 解析器：
     * 手动通过 JsonElement 安全取值，彻底杜绝 Gson 反射绕过 Kotlin 默认参数写入 null 导致 Room 闪退的问题。
     */
    private fun parseJsonDeckSafe(
        json: String,
        fallbackFileName: String,
        strings: ImportParserStrings
    ): ParsedDeckResult {
        val fallbackTitle = fallbackFileName.substringBeforeLast('.').ifBlank { strings.jsonImport }
        return try {
            val root: JsonElement = JsonParser.parseString(json)
            when {
                root.isJsonObject -> {
                    val obj = root.asJsonObject
                    val title = obj.optString("title", "name", "deckName").ifBlank { fallbackTitle }
                    val category = obj.optString("category", "type").ifBlank { null }
                    val description = obj.optString("description", "desc")
                    val array = obj.optArray("items", "cards", "words", "entries", "data", "sentences")
                    val items = parseJsonItemsArray(array)
                    ParsedDeckResult(title, category, description, items)
                }
                root.isJsonArray -> {
                    val items = parseJsonItemsArray(root.asJsonArray)
                    ParsedDeckResult(fallbackTitle, null, "", items)
                }
                else -> ParsedDeckResult(fallbackTitle, null, "", parsePlainText(json))
            }
        } catch (_: Throwable) {
            ParsedDeckResult(fallbackTitle, null, "", emptyList())
        }
    }

    private fun parseJsonItemsArray(array: JsonArray?): List<ImportedItem> {
        if (array == null) return emptyList()
        val list = mutableListOf<ImportedItem>()
        for (elem in array) {
            if (elem == null || elem.isJsonNull) continue
            if (elem.isJsonPrimitive && elem.asJsonPrimitive.isString) {
                val s = elem.asString.trim()
                if (s.isNotEmpty()) list.add(ImportedItem(text = s))
            } else if (elem.isJsonObject) {
                val itemObj = elem.asJsonObject
                val text = itemObj.optString("text", "word", "english", "en", "term", "front", "sentence")
                if (text.isBlank()) continue
                list.add(
                    ImportedItem(
                        text = text,
                        translation = itemObj.optString("translation", "meaning", "chinese", "zh", "cn", "back"),
                        phonetic = itemObj.optString("phonetic", "ipa", "pronunciation"),
                        exampleSentence = itemObj.optString("exampleSentence", "example_sentence", "example"),
                        note = itemObj.optString("note", "notes", "remark", "tag"),
                        cefrLevel = itemObj.optString("cefrLevel", "cefr_level", "cefr", "level")
                    )
                )
            }
        }
        return list
    }

    private fun JsonObject.optString(vararg keys: String): String {
        for (key in keys) {
            val el = get(key)
            if (el != null && !el.isJsonNull && el.isJsonPrimitive) {
                val value = el.asString.trim()
                if (value.isNotEmpty()) return value
            }
        }
        return ""
    }

    private fun JsonObject.optArray(vararg keys: String): JsonArray? {
        for (key in keys) {
            val el = get(key)
            if (el != null && el.isJsonArray) return el.asJsonArray
        }
        return null
    }

    /**
     * 解析标准 .csv 词表或句库（兼容带引号含逗号字段、自动识别表头或无表头双列）
     */
    fun parseCsv(csvText: String): List<ImportedItem> {
        val lines = csvText.replace("\r\n", "\n").lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        val rows = lines.map { parseCsvLine(it) }.filter { row -> row.any { it.isNotBlank() } }
        if (rows.isEmpty()) return emptyList()

        val headerTokens = setOf(
            "text", "word", "english", "en", "term", "front", "sentence",
            "translation", "meaning", "chinese", "zh", "cn", "back",
            "phonetic", "ipa", "example", "examplesentence", "example_sentence",
            "cefr", "level", "note"
        )
        val firstRowLower = rows.first().map { it.trim().lowercase().replace(" ", "") }
        val hasHeader = firstRowLower.any { it in headerTokens }

        var textIdx = 0
        var transIdx = 1
        var phoneticIdx = -1
        var exampleIdx = -1
        var cefrIdx = -1
        var noteIdx = -1

        val dataRows = if (hasHeader) {
            firstRowLower.forEachIndexed { idx, col ->
                when (col) {
                    "text", "word", "english", "en", "term", "front", "sentence" -> textIdx = idx
                    "translation", "meaning", "chinese", "zh", "cn", "back" -> transIdx = idx
                    "phonetic", "ipa" -> phoneticIdx = idx
                    "example", "examplesentence", "example_sentence" -> exampleIdx = idx
                    "cefr", "level", "cefrlevel", "cefr_level" -> cefrIdx = idx
                    "note", "notes", "remark" -> noteIdx = idx
                }
            }
            rows.drop(1)
        } else {
            rows
        }

        val results = mutableListOf<ImportedItem>()
        for (row in dataRows) {
            val text = row.getOrNull(textIdx)?.trim().orEmpty()
            if (text.isEmpty()) continue
            results.add(
                ImportedItem(
                    text = text,
                    translation = if (transIdx >= 0) row.getOrNull(transIdx)?.trim().orEmpty() else "",
                    phonetic = if (phoneticIdx >= 0) row.getOrNull(phoneticIdx)?.trim().orEmpty() else "",
                    exampleSentence = if (exampleIdx >= 0) row.getOrNull(exampleIdx)?.trim().orEmpty() else "",
                    note = if (noteIdx >= 0) row.getOrNull(noteIdx)?.trim().orEmpty() else "",
                    cefrLevel = if (cefrIdx >= 0) row.getOrNull(cefrIdx)?.trim().orEmpty() else ""
                )
            )
        }
        return results
    }

    private fun parseCsvLine(line: String): List<String> {
        val cols = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == ',' && !inQuotes -> {
                    cols.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        cols.add(current.toString())
        return cols
    }

    /**
     * 解析 .srt 电影字幕：合并同一时间段内的多行台词，剥离时间轴与样式标签。
     * 同时兼容中英/印英等非拉丁双语字幕，以及英法/英德/英西等含变音符的双行拉丁字幕。
     */
    fun parseSrtSubtitles(
        srt: String,
        defaultNote: String = ImportParserStrings.DEFAULT_EN.noteMovie
    ): List<ImportedItem> {
        val blocks = srt.replace("\r\n", "\n").split(Regex("""\n\s*\n"""))
        val results = mutableListOf<ImportedItem>()
        val seen = HashSet<String>()

        for (block in blocks) {
            val lines = block.lines()
                .map { it.trim() }
                .filter { line ->
                    line.isNotEmpty() &&
                        !pureNumberRegex.matches(line) &&
                        !srtTimeRegex.matches(line)
                }
                .map { it.replace(htmlTagRegex, "").replace("♪", "").trim() }
                .filter { it.isNotEmpty() }

            if (lines.isEmpty()) continue

            val nonLatinLines = lines.filter { isMostlyNonLatinTranslation(it) }
            val latinLines = lines.filter { containsLatin(it) && !isMostlyNonLatinTranslation(it) }

            val (enText, transText) = when {
                nonLatinLines.isNotEmpty() && latinLines.isNotEmpty() -> {
                    latinLines.joinToString(" ").replace(Regex("""\s+"""), " ").trim() to
                        nonLatinLines.joinToString(" ").trim()
                }
                lines.size == 2 && latinLines.size == 2 -> {
                    val l0Diacritic = hasExtendedLatinDiacritic(lines[0])
                    val l1Diacritic = hasExtendedLatinDiacritic(lines[1])
                    when {
                        !l0Diacritic && l1Diacritic -> lines[0] to lines[1]
                        l0Diacritic && !l1Diacritic -> lines[1] to lines[0]
                        else -> latinLines.joinToString(" ").replace(Regex("""\s+"""), " ").trim() to ""
                    }
                }
                else -> {
                    latinLines.joinToString(" ").replace(Regex("""\s+"""), " ").trim() to ""
                }
            }

            if (enText.length >= 2 && seen.add(enText.lowercase())) {
                results.add(
                    ImportedItem(
                        text = enText,
                        translation = transText,
                        note = defaultNote
                    )
                )
            }
        }
        return results
    }

    /**
     * 解析 .lrc 文本
     */
    fun parseLrcLyrics(
        lrc: String,
        defaultNote: String = ImportParserStrings.DEFAULT_EN.noteLrc
    ): List<ImportedItem> {
        val results = mutableListOf<ImportedItem>()
        for (rawLine in lrc.replace("\r\n", "\n").lines()) {
            val cleaned = rawLine.replace(lrcTimeRegex, "").trim()
            if (cleaned.length >= 2 && containsLatin(cleaned)) {
                results.add(ImportedItem(text = cleaned, note = defaultNote))
            }
        }
        return results
    }

    /**
     * 解析纯文本文章或双语对照行：
     * - 支持 "English | 中文"、"English ｜ 中文"、"English\t中文"（含可选第3列音标/注释）
     * - 普通英文段落自动按标点分句，适合逐句抄写练字
     */
    fun parsePlainText(text: String): List<ImportedItem> {
        val results = mutableListOf<ImportedItem>()
        val lines = text.replace("\r\n", "\n").lines().map { it.trim() }.filter { it.isNotEmpty() }

        for (line in lines) {
            val sep = when {
                line.contains("|") -> "|"
                line.contains("｜") -> "｜"
                line.contains("\t") -> "\t"
                else -> null
            }
            if (sep != null) {
                val parts = line.split(sep).map { it.trim() }
                if (parts.isNotEmpty() && parts[0].isNotEmpty()) {
                    results.add(
                        ImportedItem(
                            text = parts[0],
                            translation = parts.getOrElse(1) { "" },
                            phonetic = if (parts.size >= 3 && parts[2].startsWith("/")) parts[2] else "",
                            note = if (parts.size >= 3 && !parts[2].startsWith("/")) parts[2] else ""
                        )
                    )
                }
            } else {
                val sentences = line.split(sentenceSplitRegex)
                    .map { it.trim() }
                    .filter { it.length >= 2 }
                for (sentence in sentences) {
                    results.add(ImportedItem(text = sentence))
                }
            }
        }
        return results
    }

    private fun containsLatin(s: String): Boolean = s.any { it in 'a'..'z' || it in 'A'..'Z' }

    private fun isMostlyNonLatinTranslation(s: String): Boolean {
        val nonLatinCount = s.count { ch ->
            val code = ch.code
            code in 0x4E00..0x9FFF || // CJK Unified Ideographs
                code in 0x3400..0x4DBF || // CJK Extension A
                code in 0x0900..0x097F || // Devanagari (Hindi)
                code in 0x3040..0x30FF || // Japanese Kana
                code in 0xAC00..0xD7AF    // Hangul
        }
        val compactLen = s.count { !it.isWhitespace() }.coerceAtLeast(1)
        return nonLatinCount > 0 && nonLatinCount * 2 >= compactLen
    }

    private fun hasExtendedLatinDiacritic(s: String): Boolean =
        s.any { it in EXTENDED_LATIN_DIACRITICS }

    private const val EXTENDED_LATIN_DIACRITICS =
        "àâäãåæçéèêëíìîïñóòôöõøœúùûüßÿÀÂÄÃÅÆÇÉÈÊËÍÌÎÏÑÓÒÔÖÕØŒÚÙÛÜŸ¿¡"
}
