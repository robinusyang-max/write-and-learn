package com.writeandlearn.app

import com.writeandlearn.app.domain.fsrs.CardState
import com.writeandlearn.app.domain.fsrs.FsrsCardSnapshot
import com.writeandlearn.app.domain.fsrs.FsrsScheduler
import com.writeandlearn.app.domain.fsrs.ReviewRating
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FsrsSchedulerTest {

    @Test
    fun newCardRatedGoodSchedulesFutureReview() {
        val now = 1_700_000_000_000L
        val res = FsrsScheduler.schedule(FsrsCardSnapshot(), ReviewRating.GOOD, now)
        assertEquals(CardState.REVIEW, res.nextState)
        assertTrue(res.intervalDays >= 1.0)
        assertTrue(res.nextDueAtMs > now)
        assertEquals(1, res.nextReps)
        assertEquals(0, res.nextLapses)
    }

    @Test
    fun forgottenReviewCardEntersRelearningReinforcement() {
        val now = 1_700_000_000_000L
        val reviewed = FsrsCardSnapshot(
            state = CardState.REVIEW,
            stability = 6.0,
            difficulty = 5.0,
            reps = 3,
            lapses = 0,
            lastReviewAtMs = now - 5L * 86_400_000L,
            dueAtMs = now
        )
        val res = FsrsScheduler.schedule(reviewed, ReviewRating.AGAIN, now)
        assertEquals(CardState.RELEARNING, res.nextState)
        assertEquals(1, res.nextLapses)
        assertTrue(res.nextDueAtMs > now)
    }
}
