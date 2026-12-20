package com.writeandlearn.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.writeandlearn.app.domain.parser.TextImportParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [DeckEntity::class, StudyCardEntity::class, ReviewLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deckDao(): DeckDao
    abstract fun studyCardDao(): StudyCardDao
    abstract fun reviewLogDao(): ReviewLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pen_english_lab.db"
                ).build().also { INSTANCE = it }
            }
        }

        // 保留 v4 老版本内置标题常量，仅用于识别并无损保留历史数据库记录与 FSRS 学习进度
        private const val LEGACY_BUILTIN_HANDWRITING_TITLE = "英文字母、数字与常用符号专项练字帖（Aa–Zz & Symbols）"
        private const val BUILTIN_HANDWRITING_ASSET = "decks/builtin_alphabet_symbols_handwriting.json"

        /**
         * 清理旧版本演示内置词库，并确保新版内置常驻练字帖已预置且不可删除。
         * 关键保证：同时兼容 v4 旧中文标题与全部 7 语标题，绝不因切换语言误删或重复创建内置帖，100% 保留老 FSRS 进度。
         */
        suspend fun ensureBuiltInHandwritingDeck(context: Context, db: AppDatabase) = withContext(Dispatchers.IO) {
            BuiltInDeckLocalizer.ensureLoaded(context)
            val knownTitles = BuiltInDeckLocalizer.getKnownBuiltInTitles(context) + LEGACY_BUILTIN_HANDWRITING_TITLE

            val deckDao = db.deckDao()
            val builtIns = deckDao.getBuiltInDecks()
            val matchedDeck = builtIns.firstOrNull { deck ->
                deck.title in knownTitles
            } ?: builtIns.firstOrNull { deck ->
                deckDao.countCardsInDeck(deck.id) == 52
            }

            if (matchedDeck != null) {
                // 仅清理其他过时的演示内置库，保留现有内置练字帖及其全部 52 条卡片 ID 与 FSRS 进度
                deckDao.deleteLegacyBuiltInDecksExceptId(matchedDeck.id)
                return@withContext
            }

            val rawJson = runCatching {
                context.assets.open(BUILTIN_HANDWRITING_ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }.getOrNull() ?: return@withContext

            val parsed = TextImportParser.parseDetailed(rawJson, BUILTIN_HANDWRITING_ASSET)
            if (parsed.items.isEmpty()) return@withContext

            val deckId = deckDao.insertDeck(
                DeckEntity(
                    title = parsed.title.ifBlank { LEGACY_BUILTIN_HANDWRITING_TITLE },
                    category = parsed.category ?: "BASIC",
                    description = parsed.description,
                    isBuiltIn = true
                )
            )
            // 先确保新帖落库后再清理任何历史遗留演示库
            deckDao.deleteLegacyBuiltInDecksExceptId(deckId)

            val entities = parsed.items.map { item ->
                StudyCardEntity(
                    deckId = deckId,
                    text = item.text,
                    translation = item.translation,
                    phonetic = item.phonetic,
                    exampleSentence = item.exampleSentence,
                    note = item.note,
                    cefrLevel = item.cefrLevel
                )
            }
            db.studyCardDao().insertCards(entities)
        }
    }
}
