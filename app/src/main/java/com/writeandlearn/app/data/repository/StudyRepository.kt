package com.writeandlearn.app.data.repository

import android.content.Context
import com.writeandlearn.app.data.db.AppDatabase
import com.writeandlearn.app.data.db.DeckEntity
import com.writeandlearn.app.data.db.DeckWithCount
import com.writeandlearn.app.data.db.ReviewLogEntity
import com.writeandlearn.app.data.db.StudyCardEntity
import com.writeandlearn.app.domain.fsrs.CardState
import com.writeandlearn.app.domain.fsrs.FsrsCardSnapshot
import com.writeandlearn.app.domain.fsrs.FsrsScheduler
import com.writeandlearn.app.domain.fsrs.ReviewRating
import com.writeandlearn.app.domain.parser.ImportParserStrings
import com.writeandlearn.app.domain.parser.TextImportParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Calendar

class StudyRepository(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val deckDao = db.deckDao()
    private val cardDao = db.studyCardDao()
    private val logDao = db.reviewLogDao()

    suspend fun initializeOfflineData() {
        AppDatabase.ensureBuiltInHandwritingDeck(context, db)
    }

    fun observeDecks(): Flow<List<DeckWithCount>> =
        deckDao.observeDecksWithCount(System.currentTimeMillis())

    fun observeCardsByDeck(deckId: Long): Flow<List<StudyCardEntity>> =
        cardDao.observeCardsByDeck(deckId)

    fun observeAllCards(): Flow<List<StudyCardEntity>> =
        cardDao.observeAllCards()

    fun observeNewCount(): Flow<Int> = cardDao.observeNewCount()

    fun observeDueReviewCount(): Flow<Int> =
        cardDao.observeDueReviewCount(System.currentTimeMillis())

    fun observeReinforceCount(): Flow<Int> = cardDao.observeReinforceCount()

    fun observeTodayReviewCount(): Flow<Int> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return logDao.observeTodayReviewCount(cal.timeInMillis)
    }

    suspend fun getStudyQueue(deckId: Long? = null, reinforceOnly: Boolean = false): List<StudyCardEntity> =
        withContext(Dispatchers.IO) {
            if (reinforceOnly) {
                cardDao.getReinforcementQueue()
            } else {
                cardDao.getStudyQueue(deckId, System.currentTimeMillis())
            }
        }

    /**
     * 提交一次练习/听写结果，并用 FSRS v4.5 计算下一次科学复习时间
     */
    suspend fun submitReview(
        card: StudyCardEntity,
        rating: ReviewRating,
        recognizedText: String = "",
        isExactMatch: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val nowMs = System.currentTimeMillis()
        val snapshot = FsrsCardSnapshot(
            state = CardState.fromCode(card.fsrsState),
            stability = card.stability,
            difficulty = card.difficulty,
            reps = card.reps,
            lapses = card.lapses,
            lastReviewAtMs = card.lastReviewAtMs,
            dueAtMs = card.dueAtMs
        )
        val scheduled = FsrsScheduler.schedule(snapshot, rating, nowMs)
        val updated = card.copy(
            fsrsState = scheduled.nextState.code,
            stability = scheduled.nextStability,
            difficulty = scheduled.nextDifficulty,
            reps = scheduled.nextReps,
            lapses = scheduled.nextLapses,
            lastReviewAtMs = nowMs,
            dueAtMs = scheduled.nextDueAtMs,
            practiceCount = card.practiceCount + 1
        )
        cardDao.updateCard(updated)
        logDao.insertLog(
            ReviewLogEntity(
                cardId = card.id,
                rating = rating.value,
                recognizedText = recognizedText,
                isExactMatch = isExactMatch,
                reviewedAtMs = nowMs
            )
        )
    }

    /**
     * 从文本、双语对照 TXT、CSV、电影 SRT 字幕、LRC 或 JSON 教材包导入新学习本
     */
    suspend fun importTextAsDeck(
        rawText: String,
        customTitle: String,
        category: String,
        fileName: String = "",
        parserStrings: ImportParserStrings = ImportParserStrings.DEFAULT_EN,
        defaultDescriptionBuilder: (Int) -> String = { count -> "Imported offline · $count cards" }
    ): Pair<Long, Int> = withContext(Dispatchers.IO) {
        val parsed = TextImportParser.parseDetailed(rawText, fileName, parserStrings)
        val items = parsed.items
        if (items.isEmpty()) return@withContext Pair(-1L, 0)

        val finalTitle = customTitle.ifBlank { parsed.title }.ifBlank { parserStrings.customDeck }
        val finalCategory = category.ifBlank { parsed.category ?: "CUSTOM" }
        val finalDesc = parsed.description.ifBlank { defaultDescriptionBuilder(items.size) }

        val deckId = deckDao.insertDeck(
            DeckEntity(
                title = finalTitle,
                category = finalCategory,
                description = finalDesc,
                isBuiltIn = false
            )
        )
        val entities = items.map { item ->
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
        cardDao.insertCards(entities)
        Pair(deckId, entities.size)
    }

    suspend fun deleteCustomDeck(deckId: Long) = withContext(Dispatchers.IO) {
        deckDao.deleteCustomDeck(deckId)
    }
}
