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

        private const val BUILTIN_HANDWRITING_TITLE = "英文字母、数字与常用符号专项练字帖（Aa–Zz & Symbols）"
        private const val BUILTIN_HANDWRITING_ASSET = "decks/builtin_alphabet_symbols_handwriting.json"

        /**
         * 清理旧版本内置演示词库，并确保新版内置常驻练字模版已预置且不可删除
         */
        suspend fun ensureBuiltInHandwritingDeck(context: Context, db: AppDatabase) = withContext(Dispatchers.IO) {
            val deckDao = db.deckDao()
            deckDao.deleteLegacyBuiltInDecksExcept(BUILTIN_HANDWRITING_TITLE)

            val existing = deckDao.getBuiltInDecks().any { it.title == BUILTIN_HANDWRITING_TITLE }
            if (existing) return@withContext

            val rawJson = runCatching {
                context.assets.open(BUILTIN_HANDWRITING_ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }.getOrNull() ?: return@withContext

            val parsed = TextImportParser.parseDetailed(rawJson, BUILTIN_HANDWRITING_ASSET)
            if (parsed.items.isEmpty()) return@withContext

            val deckId = deckDao.insertDeck(
                DeckEntity(
                    title = parsed.title.ifBlank { BUILTIN_HANDWRITING_TITLE },
                    category = parsed.category ?: "BASIC",
                    description = parsed.description,
                    isBuiltIn = true
                )
            )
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
