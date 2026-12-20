package com.writeandlearn.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class DeckWithCount(
    val id: Long,
    val title: String,
    val category: String,
    val description: String,
    val isBuiltIn: Boolean,
    val totalCards: Int,
    val dueCards: Int
)

@Dao
interface DeckDao {
    @Query(
        """
        SELECT d.id, d.title, d.category, d.description, d.isBuiltIn,
               COUNT(c.id) AS totalCards,
               SUM(CASE WHEN c.fsrsState != 0 AND c.dueAtMs <= :nowMs THEN 1 ELSE 0 END) AS dueCards
        FROM decks d
        LEFT JOIN study_cards c ON d.id = c.deckId
        GROUP BY d.id
        HAVING COUNT(c.id) > 0
        ORDER BY d.isBuiltIn DESC, d.createdAtMs DESC
        """
    )
    fun observeDecksWithCount(nowMs: Long): Flow<List<DeckWithCount>>

    @Query("SELECT COUNT(*) FROM decks")
    suspend fun countDecks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeck(deck: DeckEntity): Long

    @Query("DELETE FROM decks WHERE id = :deckId AND isBuiltIn = 0")
    suspend fun deleteCustomDeck(deckId: Long)

    @Query("SELECT * FROM decks WHERE isBuiltIn = 1")
    suspend fun getBuiltInDecks(): List<DeckEntity>

    @Query("DELETE FROM decks WHERE isBuiltIn = 1 AND id != :keepId")
    suspend fun deleteLegacyBuiltInDecksExceptId(keepId: Long)

    @Query("SELECT COUNT(*) FROM study_cards WHERE deckId = :deckId")
    suspend fun countCardsInDeck(deckId: Long): Int
}

@Dao
interface StudyCardDao {
    @Query("SELECT * FROM study_cards WHERE deckId = :deckId ORDER BY id ASC")
    fun observeCardsByDeck(deckId: Long): Flow<List<StudyCardEntity>>

    @Query("SELECT * FROM study_cards ORDER BY id ASC")
    fun observeAllCards(): Flow<List<StudyCardEntity>>

    /**
     * 科学学习队列优先级：
     * 1. 错词强化（RELEARNING = 3）且已到期
     * 2. 初学强化（LEARNING = 1）且已到期
     * 3. 科学复习（REVIEW = 2）且已到期
     * 4. 新学卡片（NEW = 0）
     */
    @Query(
        """
        SELECT * FROM study_cards
        WHERE (:deckId IS NULL OR deckId = :deckId)
          AND (fsrsState = 0 OR dueAtMs <= :nowMs)
        ORDER BY
          CASE fsrsState
            WHEN 3 THEN 0
            WHEN 1 THEN 1
            WHEN 2 THEN 2
            ELSE 3
          END,
          dueAtMs ASC,
          id ASC
        LIMIT :limit
        """
    )
    suspend fun getStudyQueue(deckId: Long?, nowMs: Long, limit: Int = 30): List<StudyCardEntity>

    /** 仅查询错词强化与高错率卡片 */
    @Query(
        """
        SELECT * FROM study_cards
        WHERE fsrsState = 3 OR lapses > 0
        ORDER BY lapses DESC, dueAtMs ASC
        LIMIT :limit
        """
    )
    suspend fun getReinforcementQueue(limit: Int = 30): List<StudyCardEntity>

    @Query("SELECT COUNT(*) FROM study_cards WHERE fsrsState = 0")
    fun observeNewCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM study_cards WHERE fsrsState IN (1, 2) AND dueAtMs <= :nowMs")
    fun observeDueReviewCount(nowMs: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM study_cards WHERE fsrsState = 3 OR lapses > 0")
    fun observeReinforceCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<StudyCardEntity>)

    @Update
    suspend fun updateCard(card: StudyCardEntity)
}

@Dao
interface ReviewLogDao {
    @Insert
    suspend fun insertLog(log: ReviewLogEntity)

    @Query("SELECT COUNT(*) FROM review_logs WHERE reviewedAtMs >= :sinceMs")
    fun observeTodayReviewCount(sinceMs: Long): Flow<Int>
}
