package com.writeandlearn.app.domain.fsrs

import androidx.annotation.StringRes
import com.writeandlearn.app.R
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * 复习自评等级（对应 FSRS 四档标准）
 * AGAIN: 忘记 / 拼写错误，立即进入错词强化队列
 * HARD:  困难 / 勉强写对，缩短复习间隔
 * GOOD:  良好 / 正常写出，按科学记忆曲线推进
 * EASY:  简单 / 脱口而出且书写流畅，拉长复习间隔
 */
enum class ReviewRating(val value: Int, @StringRes val labelResId: Int) {
    AGAIN(1, R.string.fsrs_again),
    HARD(2, R.string.fsrs_hard),
    GOOD(3, R.string.fsrs_good),
    EASY(4, R.string.fsrs_easy)
}

/**
 * 卡片记忆状态机
 */
enum class CardState(val code: Int, @StringRes val labelResId: Int) {
    NEW(0, R.string.fsrs_state_new),
    LEARNING(1, R.string.fsrs_state_learning),
    REVIEW(2, R.string.fsrs_state_review),
    RELEARNING(3, R.string.fsrs_state_relearning);

    companion object {
        fun fromCode(code: Int): CardState = entries.firstOrNull { it.code == code } ?: NEW
    }
}

enum class IntervalUnit { MINUTES, HOURS, DAYS }

data class IntervalPreview(val amount: Int, val unit: IntervalUnit)

/**
 * 卡片当前 FSRS 记忆参数快照
 */
data class FsrsCardSnapshot(
    val state: CardState = CardState.NEW,
    val stability: Double = 0.0,
    val difficulty: Double = 0.0,
    val reps: Int = 0,
    val lapses: Int = 0,
    val lastReviewAtMs: Long = 0L,
    val dueAtMs: Long = 0L
)

/**
 * 调度计算结果
 */
data class FsrsScheduleResult(
    val nextState: CardState,
    val nextStability: Double,
    val nextDifficulty: Double,
    val nextReps: Int,
    val nextLapses: Int,
    val intervalDays: Double,
    val nextDueAtMs: Long,
    val retrievability: Double
)

/**
 * 原生离线 FSRS v4.5（Free Spaced Repetition Scheduler）科学记忆算法引擎
 * 完全在本地计算遗忘曲线（记忆稳定性 Stability、难度 Difficulty、可提取率 Retrievability），
 * 相比传统 SM-2 算法可减少约 20%~30% 无效重复，同时精准捕捉错词强化节奏。
 */
object FsrsScheduler {

    // FSRS v4.5 默认优化权重参数（开源标准 19 维参数）
    private val w = doubleArrayOf(
        0.4072, 1.1829, 3.1262, 15.4722,
        7.2102, 0.5316, 1.0651, 0.0234,
        1.616, 0.1544, 1.0824, 1.9813,
        0.0953, 0.2975, 2.2042, 0.2407,
        2.9466, 0.5034, 0.6567
    )

    // 目标记忆保留率 90%
    private const val REQUEST_RETENTION = 0.90
    private const val DECAY = -0.5
    private const val FACTOR = 19.0 / 81.0
    private const val MILLIS_PER_DAY = 86_400_000L
    private const val MILLIS_PER_MINUTE = 60_000L

    /**
     * 计算某次练习后的下一次科学复习时间与记忆参数
     */
    fun schedule(
        card: FsrsCardSnapshot,
        rating: ReviewRating,
        nowMs: Long = System.currentTimeMillis()
    ): FsrsScheduleResult {
        val elapsedDays = if (card.lastReviewAtMs > 0L) {
            max(0.0, (nowMs - card.lastReviewAtMs).toDouble() / MILLIS_PER_DAY)
        } else {
            0.0
        }

        // 1. 首次学习（NEW）
        if (card.state == CardState.NEW || card.reps == 0) {
            val initS = initStability(rating)
            val initD = initDifficulty(rating)
            val (nextState, intervalDays, nextDueMs) = when (rating) {
                ReviewRating.AGAIN -> Triple(
                    CardState.LEARNING,
                    0.0,
                    nowMs + 5 * MILLIS_PER_MINUTE // 5 分钟后强化重练
                )
                ReviewRating.HARD -> Triple(
                    CardState.LEARNING,
                    0.0,
                    nowMs + 15 * MILLIS_PER_MINUTE // 15 分钟后巩固
                )
                ReviewRating.GOOD -> {
                    val days = nextInterval(initS)
                    Triple(CardState.REVIEW, days, nowMs + (days * MILLIS_PER_DAY).toLong())
                }
                ReviewRating.EASY -> {
                    val days = max(4.0, nextInterval(initS))
                    Triple(CardState.REVIEW, days, nowMs + (days * MILLIS_PER_DAY).toLong())
                }
            }
            return FsrsScheduleResult(
                nextState = nextState,
                nextStability = initS,
                nextDifficulty = initD,
                nextReps = 1,
                nextLapses = if (rating == ReviewRating.AGAIN) 1 else 0,
                intervalDays = intervalDays,
                nextDueAtMs = nextDueMs,
                retrievability = 1.0
            )
        }

        // 2. 非首次复习：计算当前记忆提取率 R
        val s = max(0.1, card.stability)
        val d = clampDifficulty(card.difficulty)
        val retrievability = forgettingCurve(elapsedDays, s)
        val nextD = nextDifficulty(d, rating)

        return if (rating == ReviewRating.AGAIN) {
            // 写错或忘记：转入「错词强化」状态，短间隔高频强化
            val nextS = nextForgetStability(nextD, s, retrievability)
            FsrsScheduleResult(
                nextState = CardState.RELEARNING,
                nextStability = nextS,
                nextDifficulty = nextD,
                nextReps = card.reps + 1,
                nextLapses = card.lapses + 1,
                intervalDays = 0.0,
                nextDueAtMs = nowMs + 10 * MILLIS_PER_MINUTE,
                retrievability = retrievability
            )
        } else {
            // 回忆成功：按难度与提取率动态拉长间隔
            val nextS = nextRecallStability(nextD, s, retrievability, rating)
            val intervalDays = when (rating) {
                ReviewRating.HARD -> max(1.0, nextInterval(nextS) * 0.8)
                ReviewRating.GOOD -> max(1.0, nextInterval(nextS))
                ReviewRating.EASY -> max(2.0, nextInterval(nextS) * 1.3)
                ReviewRating.AGAIN -> 0.0
            }
            FsrsScheduleResult(
                nextState = CardState.REVIEW,
                nextStability = nextS,
                nextDifficulty = nextD,
                nextReps = card.reps + 1,
                nextLapses = card.lapses,
                intervalDays = intervalDays,
                nextDueAtMs = nowMs + (intervalDays * MILLIS_PER_DAY).toLong(),
                retrievability = retrievability
            )
        }
    }

    /**
     * 计算四个按钮对应的下次复习紧凑时间结构（供 UI 层按当前语言格式化为 10m / 10分 / 10 Min 等）
     */
    fun previewInterval(card: FsrsCardSnapshot, rating: ReviewRating, nowMs: Long = System.currentTimeMillis()): IntervalPreview {
        val result = schedule(card, rating, nowMs)
        val diffMs = max(0L, result.nextDueAtMs - nowMs)
        val minutes = (diffMs / MILLIS_PER_MINUTE).toInt()
        return when {
            minutes < 60 -> IntervalPreview(max(1, minutes), IntervalUnit.MINUTES)
            minutes < 60 * 24 -> IntervalPreview((minutes / 60.0).roundToInt(), IntervalUnit.HOURS)
            else -> IntervalPreview(max(1, result.intervalDays.roundToInt()), IntervalUnit.DAYS)
        }
    }

    /**
     * 预览四个按钮对应的下次复习英文紧凑标签（无 Context 时使用，如 "10m" / "2h" / "3d"）
     */
    fun previewIntervalLabel(card: FsrsCardSnapshot, rating: ReviewRating, nowMs: Long = System.currentTimeMillis()): String {
        val preview = previewInterval(card, rating, nowMs)
        return when (preview.unit) {
            IntervalUnit.MINUTES -> "${preview.amount}m"
            IntervalUnit.HOURS -> "${preview.amount}h"
            IntervalUnit.DAYS -> "${preview.amount}d"
        }
    }

    private fun initStability(rating: ReviewRating): Double = max(0.1, w[rating.value - 1])

    private fun initDifficulty(rating: ReviewRating): Double {
        val d = w[4] - exp(w[5] * (rating.value - 1)) + 1.0
        return clampDifficulty(d)
    }

    private fun forgettingCurve(elapsedDays: Double, stability: Double): Double {
        return (1.0 + FACTOR * elapsedDays / stability).pow(DECAY)
    }

    private fun nextInterval(stability: Double): Double {
        val raw = stability / FACTOR * (REQUEST_RETENTION.pow(1.0 / DECAY) - 1.0)
        return max(1.0, min(3650.0, raw.roundToInt().toDouble()))
    }

    private fun nextDifficulty(d: Double, rating: ReviewRating): Double {
        val deltaD = -w[6] * (rating.value - 3.0)
        val meanReversion = w[7] * (initDifficulty(ReviewRating.EASY) - d)
        return clampDifficulty(d + deltaD + meanReversion)
    }

    private fun nextRecallStability(
        d: Double,
        s: Double,
        r: Double,
        rating: ReviewRating
    ): Double {
        val hardPenalty = if (rating == ReviewRating.HARD) w[15] else 1.0
        val easyBonus = if (rating == ReviewRating.EASY) w[16] else 1.0
        val growth = exp(w[8]) *
            (11.0 - d) *
            s.pow(-w[9]) *
            (exp((1.0 - r) * w[10]) - 1.0) *
            hardPenalty *
            easyBonus
        return max(0.1, s * (1.0 + growth))
    }

    private fun nextForgetStability(d: Double, s: Double, r: Double): Double {
        val next = w[11] *
            d.pow(-w[12]) *
            ((s + 1.0).pow(w[13]) - 1.0) *
            exp((1.0 - r) * w[14])
        return max(0.1, min(s, next))
    }

    private fun clampDifficulty(d: Double): Double = max(1.0, min(10.0, d))
}
