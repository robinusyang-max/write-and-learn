package com.writeandlearn.app.data.db

import android.content.Context
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.writeandlearn.app.i18n.AppLanguage

data class LocalizedCardText(
    val translation: String,
    val note: String
)

data class LocalizedDeckMeta(
    val title: String,
    val description: String
)

/**
 * 内置 52 条「英文字母、数字与常用符号练字帖」7 语本地化读取器：
 * - 直接复用 assets/decks/builtin_alphabet_symbols_handwriting.json 中的 i18n 节点（SSOT）
 * - 使用 JsonParser 手动 Null-Safe 解析
 * - 按 item.text 精准匹配卡片，100% 兼容 v4 老数据库（无需删库或改动 card.id / FSRS 进度）
 * - 用户自行导入的外部教材原样返回，不做改写
 */
object BuiltInDeckLocalizer {

    private const val ASSET_PATH = "decks/builtin_alphabet_symbols_handwriting.json"

    @Volatile
    private var loaded = false
    private var deckMetaByLang: Map<String, LocalizedDeckMeta> = emptyMap()
    private var itemTextByKey: Map<String, Map<String, LocalizedCardText>> = emptyMap()
    private var knownTitles: Set<String> = emptySet()

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            runCatching {
                val raw = context.applicationContext.assets.open(ASSET_PATH)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val root = JsonParser.parseString(raw)
                if (!root.isJsonObject) return@runCatching
                val obj = root.asJsonObject

                val titleSet = mutableSetOf<String>()
                obj.safeString("title").takeIf { it.isNotBlank() }?.let { titleSet.add(it) }

                val metaMap = mutableMapOf<String, LocalizedDeckMeta>()
                val i18nObj = obj.safeObject("i18n")
                if (i18nObj != null) {
                    for ((langTag, el) in i18nObj.entrySet()) {
                        if (!el.isJsonObject) continue
                        val langObj = el.asJsonObject
                        val title = langObj.safeString("title")
                        val desc = langObj.safeString("description")
                        if (title.isNotBlank()) {
                            metaMap[langTag] = LocalizedDeckMeta(title, desc)
                            titleSet.add(title)
                        }
                    }
                }

                val itemMap = mutableMapOf<String, Map<String, LocalizedCardText>>()
                val itemsEl = obj.get("items")
                if (itemsEl != null && itemsEl.isJsonArray) {
                    for (el in itemsEl.asJsonArray) {
                        if (el == null || !el.isJsonObject) continue
                        val itemObj = el.asJsonObject
                        val textKey = normalizeKey(itemObj.safeString("text"))
                        if (textKey.isEmpty()) continue
                        val itemI18n = itemObj.safeObject("i18n") ?: continue
                        val perLang = mutableMapOf<String, LocalizedCardText>()
                        for ((langTag, langEl) in itemI18n.entrySet()) {
                            if (!langEl.isJsonObject) continue
                            val lObj = langEl.asJsonObject
                            perLang[langTag] = LocalizedCardText(
                                translation = lObj.safeString("translation"),
                                note = lObj.safeString("note")
                            )
                        }
                        if (perLang.isNotEmpty()) {
                            itemMap[textKey] = perLang
                        }
                    }
                }

                deckMetaByLang = metaMap
                itemTextByKey = itemMap
                knownTitles = titleSet
                loaded = true
            }
        }
    }

    fun getKnownBuiltInTitles(context: Context): Set<String> {
        ensureLoaded(context)
        return knownTitles
    }

    fun isBuiltInHandwritingDeck(deck: DeckEntity, context: Context): Boolean {
        if (!deck.isBuiltIn) return false
        ensureLoaded(context)
        return deck.title in knownTitles
    }

    fun isBuiltInHandwritingDeck(deck: DeckWithCount, context: Context): Boolean {
        if (!deck.isBuiltIn) return false
        ensureLoaded(context)
        return deck.title in knownTitles
    }

    fun localizeDeckTitle(deck: DeckWithCount, language: AppLanguage, context: Context): String {
        if (!deck.isBuiltIn) return deck.title
        ensureLoaded(context)
        if (deck.title !in knownTitles) return deck.title
        return deckMetaByLang[language.bcp47Tag]?.title
            ?: deckMetaByLang["en"]?.title
            ?: deck.title
    }

    fun localizeDeckDescription(deck: DeckWithCount, language: AppLanguage, context: Context): String {
        if (!deck.isBuiltIn) return deck.description
        ensureLoaded(context)
        if (deck.title !in knownTitles) return deck.description
        return deckMetaByLang[language.bcp47Tag]?.description
            ?: deckMetaByLang["en"]?.description
            ?: deck.description
    }

    fun localizeCard(card: StudyCardEntity, language: AppLanguage, context: Context): StudyCardEntity {
        ensureLoaded(context)
        val perLang = itemTextByKey[normalizeKey(card.text)] ?: return card
        val hit = perLang[language.bcp47Tag] ?: perLang["en"] ?: return card
        return card.copy(
            translation = hit.translation.ifBlank { card.translation },
            note = hit.note.ifBlank { card.note }
        )
    }

    fun localizeCards(
        cards: List<StudyCardEntity>,
        language: AppLanguage,
        context: Context
    ): List<StudyCardEntity> {
        ensureLoaded(context)
        return cards.map { localizeCard(it, language, context) }
    }

    private fun normalizeKey(text: String): String =
        text.replace("\r\n", "\n").trim()

    private fun JsonObject.safeString(key: String): String {
        val el = get(key) ?: return ""
        return if (!el.isJsonNull && el.isJsonPrimitive) el.asString else ""
    }

    private fun JsonObject.safeObject(key: String): JsonObject? {
        val el = get(key) ?: return null
        return if (el.isJsonObject) el.asJsonObject else null
    }
}
