package com.writeandlearn.app.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 教材 / 词库 / 电影台词本分组实体
 */
@Entity(tableName = "decks")
data class DeckEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    /** 分类：BASIC / BUSINESS / NCE / MOVIE_AND_READING / CUSTOM */
    val category: String,
    val description: String = "",
    val isBuiltIn: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

/**
 * 学习卡片实体（集成了 FSRS v4.5 科学记忆调度字段）
 */
@Entity(
    tableName = "study_cards",
    foreignKeys = [
        ForeignKey(
            entity = DeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("deckId"), Index("dueAtMs"), Index("fsrsState")]
)
data class StudyCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val deckId: Long,
    val text: String,
    val translation: String = "",
    val phonetic: String = "",
    val exampleSentence: String = "",
    val note: String = "",
    val cefrLevel: String = "",
    /** 0=NEW, 1=LEARNING, 2=REVIEW, 3=RELEARNING(错词强化) */
    val fsrsState: Int = 0,
    val stability: Double = 0.0,
    val difficulty: Double = 0.0,
    val reps: Int = 0,
    val lapses: Int = 0,
    val lastReviewAtMs: Long = 0L,
    val dueAtMs: Long = 0L,
    val practiceCount: Int = 0
)

/**
 * 复习与练字历史记录
 */
@Entity(
    tableName = "review_logs",
    indices = [Index("cardId"), Index("reviewedAtMs")]
)
data class ReviewLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val cardId: Long,
    val rating: Int,
    val recognizedText: String = "",
    val isExactMatch: Boolean = false,
    val reviewedAtMs: Long = System.currentTimeMillis()
)
