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

    fun parse(rawContent: String, fileName: String = ""): Pair<String, List<ImportedItem>> {
        val result = parseDetailed(rawContent, fileName)
        return Pair(result.title, result.items)
    }

    fun parseDetailed(rawContent: String, fileName: String = ""): ParsedDeckResult {
        val trimmed = rawContent.removePrefix("\uFEFF").trim()
        if (trimmed.isEmpty()) {
            return ParsedDeckResult(
                title = fileName.ifBlank { "未命名导入" },
                category = null,
                description = "",
                items = emptyList()
            )
        }

        val lowerName = fileName.lowercase()
        val baseTitle = fileName.substringBeforeLast('.').ifBlank { "自定义学习库" }
        return when {
            lowerName.endsWith(".json") ||
                (trimmed.startsWith("{") && trimmed.endsWith("}")) ||
                (trimmed.startsWith("[") && trimmed.endsWith("]")) -> {
                parseJsonDeckSafe(trimmed, fileName)
            }
            lowerName.endsWith(".csv") -> {
                ParsedDeckResult(baseTitle, null, "", parseCsv(trimmed))
            }
            lowerName.endsWith(".srt") || srtTimeRegex.containsMatchIn(trimmed) -> {
                val title = if (fileName.isNotBlank()) baseTitle else "电影台词导入"
                ParsedDeckResult(title, "MOVIE_AND_READING", "", parseSrtSubtitles(trimmed))
            }
            lowerName.endsWith(".lrc") || lrcTimeRegex.containsMatchIn(trimmed) -> {
                val title = if (fileName.isNotBlank()) baseTitle else "LRC 音频文本导入"
                ParsedDeckResult(title, "MOVIE_AND_READING", "", parseLrcLyrics(trimmed))
            }
            else -> {
                val title = if (fileName.isNotBlank()) baseTitle else "自定义文章/词库"
                ParsedDeckResult(title, null, "", parsePlainText(trimmed))
            }
        }
    }

    /**
     * 100% Null-Safe JSON 解析器：
     * 手动通过 JsonElement 安全取值，彻底杜绝 Gson 反射绕过 Kotlin 默认参数写入 null 导致 Room 闪退的问题。
     */
    private fun parseJsonDeckSafe(json: String, fallbackFileName: String): ParsedDeckResult {
        val fallbackTitle = fallbackFileName.substringBeforeLast('.').ifBlank { "JSON 学习库" }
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
     * 解析 .srt 电影字幕：合并同一时间段内的多行台词，剥离时间轴与样式标签
     */
    fun parseSrtSubtitles(srt: String): List<ImportedItem> {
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

            val englishLines = lines.filter { containsLatin(it) && !isMostlyChinese(it) }
            val chineseLines = lines.filter { isMostlyChinese(it) }

            val enText = englishLines.joinToString(" ").replace(Regex("""\s+"""), " ").trim()
            val zhText = chineseLines.joinToString(" ").trim()

            if (enText.length >= 2 && seen.add(enText.lowercase())) {
                results.add(
                    ImportedItem(
                        text = enText,
                        translation = zhText,
                        note = "电影台词"
                    )
                )
            }
        }
        return results
    }

    /**
     * 解析 .lrc 文本
     */
    fun parseLrcLyrics(lrc: String): List<ImportedItem> {
        val results = mutableListOf<ImportedItem>()
        for (rawLine in lrc.replace("\r\n", "\n").lines()) {
            val cleaned = rawLine.replace(lrcTimeRegex, "").trim()
            if (cleaned.length >= 2 && containsLatin(cleaned)) {
                results.add(ImportedItem(text = cleaned, note = "音频同步句"))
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

    private fun isMostlyChinese(s: String): Boolean {
        val zhCount = s.count { it.code in 0x4E00..0x9FFF }
        return zhCount > 0 && zhCount * 2 >= s.length.coerceAtLeast(1)
    }
}
